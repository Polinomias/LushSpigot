package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.primitives.Doubles;
import com.google.common.primitives.Floats;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.protocol.MovementHandler;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.optimizations.ObjectMapList;
import dev.azurite.spigot.utils.BlockPlaceSignature;
import dev.azurite.spigot.utils.QueuedTeleport;
import io.netty.buffer.Unpooled;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import it.unimi.dsi.fastutil.ints.Int2ShortMap;
import it.unimi.dsi.fastutil.ints.Int2ShortOpenHashMap;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import org.bukkit.craftbukkit.util.Waitable;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.util.NumberConversions;
import org.github.paperspigot.PaperSpigotConfig;
import org.spigotmc.AsyncCatcher;
import org.spigotmc.SpigotConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;

public class PlayerConnection implements PacketListenerPlayIn, IUpdatePlayerListBox {

    private static final Logger c = LogManager.getLogger();
    private static final Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> TELEPORT_NO_ROT = Sets.immutableEnumSet(PacketPlayOutPosition.EnumPlayerTeleportFlags.X_ROT, PacketPlayOutPosition.EnumPlayerTeleportFlags.Y_ROT);
    private static final AtomicIntegerFieldUpdater<PlayerConnection> chatSpamField = AtomicIntegerFieldUpdater.newUpdater(PlayerConnection.class, "chatThrottle");
    private static final int SURVIVAL_PLACE_DISTANCE_SQUARED = 36;
    private static final int CREATIVE_PLACE_DISTANCE_SQUARED = 49;
    private final static List<Integer> invalidItems = Arrays.asList(8, 9, 10, 11, 26, 34, 36, 43, 51, 52, 55, 59, 60, 62, 63, 64, 68, 71, 74, 75, 83, 90, 92, 93, 94, 104, 105, 115, 117, 118, 119, 125, 127, 132, 140, 141, 142, 144); // Vortex - Use arraylist
    public final NetworkManager networkManager;
    protected final org.bukkit.craftbukkit.CraftServer server;
    private final MinecraftServer minecraftServer;
    private final Int2ShortMap n = new Int2ShortOpenHashMap(); // Vortex
    // Azurite - Movement & teleport rework
    private final Queue<QueuedTeleport> teleportQueue = new ArrayDeque<>();
    public EntityPlayer player;
    public boolean processedDisconnect; // CraftBukkit - added
    public int lastDropTick = MinecraftServer.currentTick;
    public long nextValidSwing = 0;
    private int e;
    private int f;
    private int g;
    private int i;
    private long j;
    private long k;
    // CraftBukkit start - multithreaded fields
    private volatile int chatThrottle;
    // CraftBukkit end
    private int m;
    // Azurite - revert the following values back to o, p, q if a plugin uses them, but I doubt any plugin needs those values
    private double lastX;
    private double lastY;
    private double lastZ;
    private int dropCount = 0;
    // Get position of last block hit for BlockDamageLevel.STOPPED
    private double lastPosX = Double.MAX_VALUE;
    private double lastPosY = Double.MAX_VALUE;
    private double lastPosZ = Double.MAX_VALUE;
    private float lastPitch = Float.MAX_VALUE;
    private float lastYaw = Float.MAX_VALUE;
    private boolean justTeleported;
    private boolean hasMoved; // Spigot
    // Spigot start - limit place/interactions
    private long lastPlace = -1;
    private int packets = 0;
    private boolean checkMovement = true;

    public PlayerConnection(MinecraftServer minecraftserver, NetworkManager networkmanager, EntityPlayer entityplayer) {
        networkmanager.a(this);
        this.minecraftServer = minecraftserver;
        this.networkManager = networkmanager;
        this.player = entityplayer;
        entityplayer.playerConnection = this;
        entityplayer.trackerQueueRef = networkmanager.fastNetworkManager.trackerQueue;

        // CraftBukkit start - add fields and methods
        this.server = minecraftserver.server;
    }

    public CraftPlayer getPlayer() {
        return player.getBukkitEntity();
    }

    public int getTeleportQueueSize() {
        return teleportQueue.size();
    }

    public boolean isCheckMovement() {
        return checkMovement;
    }

    public void forceRespawn(EntityPlayer entityPlayer) {
        this.minecraftServer.getPlayerList().forceRespawn(entityPlayer);
    }

    // Beanes - extract
    public void sendKeepAlive(boolean lazily) {
        j = d();
        this.i = (int) (this.j & 0xFFFFFFFFL);

        if (lazily) {
            writePacketLazily(new PacketPlayOutKeepAlive(i));
        } else {
            sendPacket(new PacketPlayOutKeepAlive(i));
        }

    }

    public void c() {
        if (++e - k > AzuriteConfig.keepAliveUpdateFrequency.getValue()) {
            k = e;
            this.sendKeepAlive(false);
        }

        for (int spam; (spam = chatThrottle) > 0 && !chatSpamField.compareAndSet(this, spam, spam - 1); ) ;

        if (m > 0) {
            --m;
        }

        if (AzuriteConfig.playerIdleTimer.getValue() && player.D() > 0L && minecraftServer.getIdleTimeout() > 0 && MinecraftServer.az() - player.D() > (minecraftServer.getIdleTimeout() * 1000L * 60L)) {
            player.resetIdleTimer();
            disconnect("You have been idle for too long!");
        }
    }

    public NetworkManager a() {
        return this.networkManager;
    }

    public void disconnect(String s) {

        PlayerKickEvent event = new PlayerKickEvent(player.getBukkitEntity().getPlayer(), s, EnumChatFormat.YELLOW + player.getName() + " left the game.");

        if (server.getServer().isRunning()) {
            server.getPluginManager().callEvent(event);
        }

        if (event.isCancelled()) {
            return;
        }

        ChatComponentText chatcomponenttext = new ChatComponentText(event.getReason());
        networkManager.a(new PacketPlayOutKickDisconnect(chatcomponenttext), (GenericFutureListener<? extends Future<? super Void>>) future -> { // CraftBukkit - fix decompile error
            networkManager.close(chatcomponenttext);
        });

        a(chatcomponenttext);

        networkManager.k();

        minecraftServer.postToLoginTasks(networkManager::l);

    }

    public void a(PacketPlayInSteerVehicle packetplayinsteervehicle) {
        PlayerConnectionUtils.ensureMainThread(packetplayinsteervehicle, this, this.player.u());
        if (packetplayinsteervehicle.a() >= Float.MAX_VALUE || packetplayinsteervehicle.b() >= Float.MAX_VALUE) // Vortex - Anticrash
            this.disconnect("Invalid vehicle move packet received");

        this.player.a(packetplayinsteervehicle.a(), packetplayinsteervehicle.b(), packetplayinsteervehicle.c(), packetplayinsteervehicle.d());
    }

    private boolean b(PacketPlayInFlying packetplayinflying) {
        return this.isIllegal(packetplayinflying);
    }

    private boolean isIllegal(PacketPlayInFlying packetplayinflying) {
        return !Doubles.isFinite(packetplayinflying.x) || !Doubles.isFinite(packetplayinflying.y) || !Doubles.isFinite(packetplayinflying.z) || !Floats.isFinite(packetplayinflying.pitch) || !Floats.isFinite(packetplayinflying.yaw) || Math.abs(packetplayinflying.x) > 3.0E7D || Math.abs(packetplayinflying.z) > 3.0E7D;
    }

    private boolean hasDoneFastKeepAlive = false;

    // Azurite - movement & teleport rework
    public void a(PacketPlayInFlying packet) {
        PlayerConnectionUtils.ensureMainThread(packet, this, player.u());

        if (isIllegal(packet)) {
            disconnect("Invalid move packet received");
            return;
        }

        // Beanes - fast keepalive
        if (!hasDoneFastKeepAlive && AzuriteConfig.fastKeepAlive.getValue()) {
            hasDoneFastKeepAlive = true;
            sendKeepAlive(true);
        }

        // Beanes - check drop eat run bug
        player.checkDropEatRunBug();

        // Beanes - cps cap, we don't really care about client ticks in response of teleports as they'll just give more leniency
        player.registerTickForCpsPenalty();

        // Beanes - constant knockback tick
        player.constantKnockbackTick(packet.f());

        // Beanes - ping balance
        player.calculatePingBalance();

        // Azurite - item queue
        player.processItemQueue(packet);

        if (AzuriteConfig.playerTeleportTracker.getValue()) {
            QueuedTeleport peek = teleportQueue.peek();

            // There is a queued teleport
            if (peek != null) {
                if (packet.hasPos && packet.hasLook) {
                    boolean correct = peek.isRelative() || (peek.getX() == packet.x && Math.abs(peek.getY() - packet.y) < 1.0E-3 && peek.getZ() == packet.z);

                    if (correct) {
                        checkMovement = true;
                        teleportQueue.remove();
                        lastX = peek.getX();
                        lastY = peek.getY();
                        lastZ = peek.getZ();
                        player.setPosition(peek.getX(), peek.getY(), peek.getZ());

                        // Don't tick a teleport
                    } else {
                        // Player pos is not the teleport pos -> just tick
                        player.onGround = packet.f();
                        player.l();
                    }
                } else {
                    // Player did not have flags set for teleport -> just tick
                    player.onGround = packet.f();
                    player.l();
                }
                return;
            }

            // The player still has teleports to accept, don't accept the position update but do tick
            if (!teleportQueue.isEmpty()) {
                player.onGround = packet.f();
                player.l();
                return;
            }
        }

        if (player.viewingCredits) {
            return;
        }

        WorldServer worldserver = minecraftServer.getWorldServer(player.dimension);
        CraftPlayer craftPlayer = getPlayer();

        double diffSquared = 0.0D;
        double diffXPrevious = packet.x - lastX;
        double diffYPrevious = packet.y - lastY;
        double diffZPrevious = packet.z - lastZ;

        if (packet.hasPos) {
            diffSquared = diffXPrevious * diffXPrevious + diffYPrevious * diffYPrevious + diffZPrevious * diffZPrevious;
            if (!checkMovement && diffSquared < 0.25D)
                checkMovement = true;
        }

        if (!hasMoved) {
            Location curPos = craftPlayer.getLocation();
            lastPosX = curPos.getX();
            lastPosY = curPos.getY();
            lastPosZ = curPos.getZ();
            lastYaw = curPos.getYaw();
            lastPitch = curPos.getPitch();
            hasMoved = true;
        }

        if (PlayerMoveEvent.getHandlerList().getRegisteredListeners().length > 0 || !Azurite.getInstance().getMovementHandlers().isEmpty()) {
            Location from = new Location(craftPlayer.getWorld(), lastPosX, lastPosY, lastPosZ, lastYaw, lastPitch);
            Location to = craftPlayer.getLocation().clone();

            if (packet.hasPos && packet.y != -999.0D) {
                to.setX(packet.x);
                to.setY(packet.y);
                to.setZ(packet.z);
            }

            if (packet.hasLook) {
                to.setYaw(packet.yaw);
                to.setPitch(packet.pitch);
            }

            // Prevent 40 event-calls for less than a single pixel of movement >.>
            double delta = Math.pow(this.lastPosX - to.getX(), 2) + Math.pow(this.lastPosY - to.getY(), 2) + Math.pow(this.lastPosZ - to.getZ(), 2);
            float deltaAngle = Math.abs(this.lastYaw - to.getYaw()) + Math.abs(this.lastPitch - to.getPitch());

            if ((delta > 1f / 256 || deltaAngle > 10f) && (this.checkMovement && !this.player.dead)) {
                lastPosX = to.getX();
                lastPosY = to.getY();
                lastPosZ = to.getZ();
                lastYaw = to.getYaw();
                lastPitch = to.getPitch();

                boolean hasLook = packet.hasLook && deltaAngle > 0.0F, hasPos = packet.hasPos && delta > 0.0F;
                ObjectMapList<MovementHandler> movementHandlers = Azurite.getInstance().getMovementHandlers();

                for (int m = 0; m < movementHandlers.count; m++) {
                    MovementHandler handler = movementHandlers.elements[m];
                    if (hasPos) {
                        handler.handleUpdateLocation(craftPlayer, from, to, packet);
                        if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ())
                            handler.handleBlockUpdateLocation(craftPlayer, from, to);
                    }
                    if (hasLook) {
                        handler.handleUpdateRotation(craftPlayer, from, to, packet);
                    }
                }

                if (AzuriteConfig.firePlayerMoveEvent.getValue()) {
                    Location oldTo = to.clone();
                    PlayerMoveEvent event = new PlayerMoveEvent(craftPlayer, from, to);
                    server.getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        // Azurite - Smooth Teleportation (PandaSpigot)
                        this.player.playerConnection.sendPacket(new PacketPlayOutPosition(from.getX(), from.getY(), from.getZ(), 0, 0, TELEPORT_NO_ROT));
                        return;
                    }

                    if (!oldTo.equals(event.getTo()) && !event.isCancelled()) {
                        player.getBukkitEntity().teleport(event.getTo(), PlayerTeleportEvent.TeleportCause.UNKNOWN);
                        return;
                    }
                }

                if (!from.equals(getPlayer().getLocation()) && justTeleported) {
                    justTeleported = false;
                    return;
                }
            }
        }

        if (checkMovement && !player.dead) {
            f = e;

            if (player.vehicle != null) {
                float yaw = player.yaw;
                float pitch = player.pitch;
                player.vehicle.al();

                double savedX = player.locX;
                double savedY = player.locY;
                double savedZ = player.locZ;

                if (packet.hasLook) {
                    yaw = packet.yaw;
                    pitch = packet.pitch;
                }

                player.onGround = packet.f();
                player.l(); // tick
                player.setLocation(savedX, savedY, savedZ, yaw, pitch);

                if (player.vehicle != null)
                    player.vehicle.al();

                minecraftServer.getPlayerList().d(player);

                if (player.vehicle != null) {
                    player.vehicle.ai = true;
                    if (diffSquared > 4.0D) {
                        Entity entity = player.vehicle;
                        player.playerConnection.sendPacket(new PacketPlayOutEntityTeleport(entity));
                        a(player.locX, player.locY, player.locZ, player.yaw, player.pitch);
                    }
                }

                if (checkMovement) {
                    lastX = player.locX;
                    lastY = player.locY;
                    lastZ = player.locZ;
                }

                worldserver.g(player);
                return;
            }

            if (player.isSleeping()) {
                player.l();
                player.setLocation(lastX, lastY, lastZ, player.yaw, player.pitch);
                worldserver.g(player);
                return;
            }

            double savedY = player.locY;

            lastX = player.locX;
            lastY = player.locY;
            lastZ = player.locZ;

            double locX = player.locX;
            double locY = player.locY;
            double locZ = player.locZ;
            float yaw = player.yaw;
            float pitch = player.pitch;

            // Prevents vehicle desync
            if (packet.hasPos && packet.y == -999.0D) {
                packet.hasPos = false;
            }

            if (packet.hasPos) {
                locX = packet.x;
                locY = packet.y;
                locZ = packet.z;

                if (Math.abs(packet.x) > 3.0E7D || Math.abs(packet.z) > 3.0E7D) {
                    this.disconnect("Illegal position");
                    return;
                }
            }

            if (packet.hasLook) {
                yaw = packet.yaw;
                pitch = packet.pitch;
            }

            player.l();
            player.setLocation(lastX, lastY, lastZ, yaw, pitch);

            if (!this.checkMovement) {
                return;
            }

            double phaseLeniency = AzuriteConfig.playerPhaseLeniency.getValue();
            double diffY = locY - player.locY;
            double diffX = locX - player.locX;
            double diffZ = locZ - player.locZ;
            double deltaSquared = diffX * diffX + diffY * diffY + diffZ * diffZ;

            if (AzuriteConfig.playerMovedTooQuicklyCheck.getValue()) {
                double motionSquared = player.motX * player.motX + player.motY * player.motY + player.motZ * player.motZ;

                if (deltaSquared - motionSquared > SpigotConfig.movedTooQuicklyThreshold && checkMovement && (!this.minecraftServer.T() || !this.minecraftServer.S().equals(this.player.getName()))) {
                    c.warn("{} moved too quickly! {},{},{}", player.getName(), diffX, diffY, diffZ);
                    a(lastX, lastY, lastZ, player.yaw, player.pitch);
                    return;
                }
            }

            boolean couldHavePhased = packet.hasPos && !player.noclip;
            List<BlockPosition> oldCollisions = couldHavePhased ? worldserver.getCollisionBlocks(player, player.getBoundingBox().shrink(phaseLeniency, phaseLeniency, phaseLeniency)) : null;

            // Process jump
            if (player.onGround && !packet.f() && diffY > 0.0D) {
                player.bF();
            }

            player.onGround = packet.f();

            // Authorize the client position (also used for phase check)
            player.setLocation(locX, locY, locZ, yaw, pitch);
            player.checkMovement(locX - lastX, locY - lastY, locZ - lastZ);

            if (checkMovement && couldHavePhased) {
                List<BlockPosition> newCollisions = worldserver.getCollisionBlocks(player, player.getBoundingBox().shrink(phaseLeniency, phaseLeniency, phaseLeniency));

                if (newCollisions.size() > oldCollisions.size() || worldserver.isThroughBlock(new Vec3D(lastX, lastY + 0.6D, lastZ), new Vec3D(locX, locY + 0.6D, locZ), oldCollisions)) {
                    a(lastX, lastY, lastZ, yaw, pitch);
                    return;
                }
            }

            AxisAlignedBB axisalignedbb = player.getBoundingBox().grow(0.0625F, 0.0625F, 0.0625F).a(0.0D, -0.55D, 0.0D);
            if (!minecraftServer.getAllowFlight() && !player.abilities.canFly && !worldserver.c(axisalignedbb)) {
                if (diffY >= -0.03125D) {
                    g++;
                    if (g > 80) {
                        c.warn("{} was kicked for floating too long!", player.getName());
                        disconnect("Flying is not enabled on this server");
                        return;
                    }
                }
            } else {
                g = 0;
            }

            minecraftServer.getPlayerList().d(player); // send chunk packet updates
            player.a(player.locY - savedY, packet.f()); // send dust particles

            if (packet.hasPos && AzuriteConfig.footstepSounds.getValue() && !player.abilities.isFlying && player.vehicle == null && !player.isSneaking()) {
                player.N = (float) (player.N + MathHelper.sqrt(deltaSquared) * 0.6D);
                emulateFootstepSound();
            }
        } else if (!AzuriteConfig.playerTeleportTracker.getValue() && this.e - this.f > 20) {
            this.a(this.lastX, this.lastY, this.lastZ, this.player.yaw, this.player.pitch);
        }
    }

    // Beanes - we have to emulate the footstep sounds as we don't run move (which is shit anyways)
    private void emulateFootstepSound() {
        BlockPosition blockposition = new BlockPosition(MathHelper.floor(player.locX), MathHelper.floor(player.locY - 0.20000000298023224D), MathHelper.floor(player.locZ));
        Block block = player.world.getType(blockposition).getBlock();

        if (player.N > player.getH() && block != Blocks.AIR) {
            player.setH((int) player.N + 1);
            player.a(blockposition.getX(), blockposition.getY(), blockposition.getZ(), block);
        }
    }

    public void a(double d0, double d1, double d2, float f, float f1) {
        this.a(d0, d1, d2, f, f1, Collections.emptySet());
    }

    public void a(double d0, double d1, double d2, float f, float f1,
                  Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> set) {
        // CraftBukkit start - Delegate to teleport(Location)
        Player player = this.getPlayer();
        Location from = player.getLocation();

        double x = d0;
        double y = d1;
        double z = d2;
        float yaw = f;
        float pitch = f1;
        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X)) {
            x += from.getX();
        }
        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y)) {
            y += from.getY();
        }
        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Z)) {
            z += from.getZ();
        }
        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y_ROT)) {
            yaw += from.getYaw();
        }
        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X_ROT)) {
            pitch += from.getPitch();
        }

        Location to = new Location(this.getPlayer().getWorld(), x, y, z, yaw, pitch);
        PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.clone(), to.clone(),
                PlayerTeleportEvent.TeleportCause.UNKNOWN);
        this.server.getPluginManager().callEvent(event);

        if (event.isCancelled() || to.equals(event.getTo())) {
            set.clear(); // Can't relative teleport
            to = event.isCancelled() ? event.getFrom() : event.getTo();
            d0 = to.getX();
            d1 = to.getY();
            d2 = to.getZ();
            f = to.getYaw();
            f1 = to.getPitch();
        }

        this.internalTeleport(d0, d1, d2, f, f1, set);
    }

    public void teleport(Location dest) {
        this.teleport(dest, true);
    }

    // Azurite - add the option to teleport the player without rotation
    public void teleport(Location dest, boolean rotation) {
        internalTeleport(dest.getX(), dest.getY(), dest.getZ(), rotation ? dest.getYaw() : 0, rotation ? dest.getPitch() : 0, rotation ? Collections.emptySet() : TELEPORT_NO_ROT);
    }

    private void internalTeleport(double d0, double d1, double d2, float f, float f1, Set<PacketPlayOutPosition.EnumPlayerTeleportFlags> set) {
        if (Float.isNaN(f)) {
            f = 0;
        }

        if (Float.isNaN(f1)) {
            f1 = 0;
        }
        this.justTeleported = true;
        // CraftBukkit end
        this.checkMovement = false;
        this.lastX = d0;
        this.lastY = d1;
        this.lastZ = d2;

        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X)) {
            this.lastX += this.player.locX;
        }

        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y)) {
            this.lastY += this.player.locY;
        }

        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Z)) {
            this.lastZ += this.player.locZ;
        }

        float f2 = f;
        float f3 = f1;

        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y_ROT)) {
            f2 = f + this.player.yaw;
        }

        if (set.contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X_ROT)) {
            f3 = f1 + this.player.pitch;
        }

        // CraftBukkit start - update last location
        this.lastPosX = this.lastX;
        this.lastPosY = this.lastY;
        this.lastPosZ = this.lastZ;
        this.lastYaw = f2;
        this.lastPitch = f3;
        // CraftBukkit end

        this.player.setLocation(this.lastX, this.lastY, this.lastZ, f2, f3);
        this.player.playerConnection.sendPacket(new PacketPlayOutPosition(d0, d1, d2, f, f1, set));
    }

    public void a(PacketPlayInBlockDig packetplayinblockdig) {
        PlayerConnectionUtils.ensureMainThread(packetplayinblockdig, this, this.player.u());
        if (this.player.dead)
            return; // CraftBukkit
        this.player.resetIdleTimer();
        // CraftBukkit start
        switch (SyntheticClass_1.a[packetplayinblockdig.c().ordinal()]) {
            case 1: // DROP_ITEM
                if (!this.player.isSpectator()) {
                    // limit how quickly items can be dropped
                    // If the ticks aren't the same then the count starts from 0 and we update the
                    // lastDropTick.
                    if (lastDropTick != MinecraftServer.currentTick) {
                        dropCount = 0;
                        lastDropTick = MinecraftServer.currentTick;
                    } else {
                        // Else we increment the drop count and check the amount.
                        dropCount++;
                        if (dropCount >= 20) {
                            c.warn("{} dropped their items too quickly!", this.player.getName());
                            this.disconnect("You dropped your items too quickly (Hacking?)");
                            return;
                        }
                    }
                    // CraftBukkit end
                    if (!AzuriteConfig.patchDropEatRunBug.getValue() && AzuriteConfig.patchDropEatBug.getValue() && player.isEating()) {
                        player.bU(); // stopUsingItem | VortexSpigot - Fix for eating and blocking and etc while // running
                    }
                    player.a(false);
                }

                return;

            case 2: // DROP_ALL_ITEMS
                if (!this.player.isSpectator()) {
                    this.player.a(true);
                }

                return;

            case 3: // RELEASE_USE_ITEM
                if (AzuriteConfig.patchBowMisdirection.getValue() && player.isBowing()) {
                    player.queueItemRelease();
                } else {
                    player.bU();
                }
                return;

            case 4: // START_DESTROY_BLOCK
            case 5: // ABORT_DESTROY_BLOCK
            case 6: // STOP_DESTROY_BLOCK
                BlockPosition blockposition = packetplayinblockdig.a();

                double d0 = this.player.locX - (blockposition.getX() + 0.5D);
                double d1 = this.player.locY - (blockposition.getY() + 0.5D) + 1.5D;
                double d2 = this.player.locZ - (blockposition.getZ() + 0.5D);
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;

                if (d3 <= 36.0D) {
                    //Vortex - Don't have to get the chunk twice or more
                    WorldServer worldserver = this.minecraftServer.getWorldServer(this.player.dimension);
                    Chunk chunk = worldserver.getChunkAtWorldCoords(blockposition);
                    IBlockData iblockdata = worldserver.getType(chunk, blockposition);

                    if (packetplayinblockdig.c() == PacketPlayInBlockDig.EnumPlayerDigType.START_DESTROY_BLOCK) {
                        if (!minecraftServer.a(worldserver, blockposition, player) && worldserver.getWorldBorder().a(blockposition)) {
                            player.playerInteractManager.a(chunk, blockposition, packetplayinblockdig.b());
                        } else {
                            CraftEventFactory.callPlayerInteractEvent(player, Action.LEFT_CLICK_BLOCK, chunk.bukkitChunk.getBlock(blockposition.getX(), blockposition.getY(), blockposition.getZ()), blockposition, packetplayinblockdig.b(), this.player.inventory.getItemInHand(), false);
                            sendPacket(new PacketPlayOutBlockChange(worldserver, blockposition));
                            TileEntity tileentity = worldserver.getTileEntity(chunk, blockposition, iblockdata.getBlock());
                            if (tileentity != null) {
                                sendPacket(tileentity.getUpdatePacket());
                            }
                        }
                    } else {
                        if (packetplayinblockdig.c() == PacketPlayInBlockDig.EnumPlayerDigType.STOP_DESTROY_BLOCK) {
                            this.player.playerInteractManager.a(chunk, iblockdata, blockposition);
                        } else if (packetplayinblockdig.c() == PacketPlayInBlockDig.EnumPlayerDigType.ABORT_DESTROY_BLOCK) {
                            this.player.playerInteractManager.e();
                            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(blockposition, iblockdata));
                        }
                    }
                }
                return;
            default:
                throw new IllegalArgumentException("Invalid player action");
        }
        // CraftBukkit end
    }

    private BlockPlaceSignature lastBlock; // Rivals

    public void a(PacketPlayInBlockPlace packetplayinblockplace) {
        PlayerConnectionUtils.ensureMainThread(packetplayinblockplace, this, this.player.u());

        // Beanes - patch item drop bug
        player.expectingItemUse = false;

        WorldServer worldserver = this.minecraftServer.getWorldServer(this.player.dimension);
        boolean throttled = false;
        // PaperSpigot - Allow disabling the player interaction limiter
        if (PaperSpigotConfig.interactLimitEnabled && lastPlace != -1
                && packetplayinblockplace.timestamp - lastPlace < 30 && packets++ >= 4) {
            throttled = true;
        } else if (packetplayinblockplace.timestamp - lastPlace >= 30 || lastPlace == -1) {
            lastPlace = AzuriteConfig.optimizePlayerPrinter.getValue() ? -1L : packetplayinblockplace.timestamp;
            packets = 0;
        }
        // Spigot end

        // CraftBukkit start
        if (this.player.dead)
            return;
        // CraftBukkit - if rightclick decremented the item, always send the update
        // packet. */
        // this is not here for CraftBukkit's own functionality; rather it is to fix
        // a notch bug where the item doesn't update correctly.
        boolean always = false;
        // CraftBukkit end

        ItemStack itemstack = this.player.inventory.getItemInHand();
        BlockPosition blockposition = packetplayinblockplace.a();
        EnumDirection enumdirection = EnumDirection.fromType1(packetplayinblockplace.getFace());

        this.player.resetIdleTimer();
        if (packetplayinblockplace.getFace() == 255) {
            if (itemstack == null) {
                return;
            }

            // CraftBukkit start
            int itemstackAmount = itemstack.count;
            // Spigot start - skip the event if throttled
            if (!throttled) {
                // Raytrace to look for 'rogue armswings'
                float f1 = this.player.pitch;
                float f2 = this.player.yaw;
                Vec3D vec3d = new Vec3D(player.locX, player.locY + player.getHeadHeight(), player.locZ);

                float f3 = MathHelper.cos(-f2 * 0.017453292F - 3.1415927F);
                float f4 = MathHelper.sin(-f2 * 0.017453292F - 3.1415927F);
                float f5 = -MathHelper.cos(-f1 * 0.017453292F);
                double d3 = player.playerInteractManager.getGameMode() == WorldSettings.EnumGamemode.CREATIVE ? 5.0D : 4.5D;
                Vec3D vec3d1 = vec3d.add(f4 * f5 * d3, MathHelper.sin(-f1 * 0.017453292F) * d3, f3 * f5 * d3);
                MovingObjectPosition movingobjectposition = this.player.world.rayTrace(vec3d, vec3d1, false);

                // Rivals start
                boolean blockPlaceInteract = player.playerInteractManager.firedInteract && (lastBlock != null && lastBlock.matches(packetplayinblockplace));
                if (blockPlaceInteract)
                    lastBlock = null;
                // Rivals end

                boolean cancelled;
                if (!blockPlaceInteract) { // Imanity
                    org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_AIR, itemstack);
                    cancelled = event.useItemInHand() == Event.Result.DENY;
                } else {
                    if (player.playerInteractManager.firedInteract) {
                        player.playerInteractManager.firedInteract = false;
                        cancelled = player.playerInteractManager.interactResult;
                    } else {
                        org.bukkit.event.player.PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, movingobjectposition.a(), movingobjectposition.direction, itemstack, true);
                        cancelled = event.useItemInHand() == Event.Result.DENY;
                    }
                }

                if (!cancelled) {
                    Item item = itemstack.getItem();
                    boolean shouldQueue = (AzuriteConfig.patchGhostBuckets.getValue() && item instanceof ItemBucket) ||
                            (AzuriteConfig.patchProjectileMisdirection.getValue() &&
                                    (item instanceof ItemFishingRod || item instanceof ItemEnderPearl ||
                                            item instanceof ItemSnowball || item instanceof ItemEgg || item instanceof ItemPotion));

                    // Azurite - item queue
                    if (shouldQueue) {
                        this.player.addToUseItemQueue(itemstack);
                        return;
                    } else {
                        this.player.playerInteractManager.useItem(this.player, this.player.world, itemstack);
                    }
                } else {
                    this.player.updateInventory(this.player.activeContainer);
                }
            }
            // Spigot end

            // CraftBukkit - notch decrements the counter by 1 in the above method with food,
            // snowballs and so forth, but he does it in a place that doesn't cause the
            // inventory update packet to get sent
            always = (itemstack.count != itemstackAmount) || itemstack.getItem() == Item.getItemOf(Blocks.WATERLILY) || itemstack.getItem().getName().contains("bucket"); // Vortex - bucket
            // CraftBukkit end
        } else {
            // CraftBukkit start - Check if we can actually do something over this large a
            // distance
            Location eyeLoc = this.getPlayer().getEyeLocation();
            double reachDistance = NumberConversions.square(eyeLoc.getX() - blockposition.getX()) + NumberConversions.square(eyeLoc.getY() - blockposition.getY()) + NumberConversions.square(eyeLoc.getZ() - blockposition.getZ());
            if (reachDistance > (this.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE ? CREATIVE_PLACE_DISTANCE_SQUARED : SURVIVAL_PLACE_DISTANCE_SQUARED)) {
                return;
            }

            if (!worldserver.getWorldBorder().a(blockposition)) {
                return;
            }

            if (this.checkMovement && this.player.e(blockposition.getX() + 0.5D, blockposition.getY() + 0.5D, blockposition.getZ() + 0.5D) < 64.0D && !this.minecraftServer.a(worldserver, blockposition, this.player) && worldserver.getWorldBorder().a(blockposition)) {
                always = throttled || !this.player.playerInteractManager.interact(this.player, worldserver, itemstack, blockposition, enumdirection, packetplayinblockplace.d(), packetplayinblockplace.e(), packetplayinblockplace.f());
                // Rivals start
                if (player.playerInteractManager.firedInteract)
                    lastBlock = new BlockPlaceSignature(packetplayinblockplace);
                // Rivals end
            }

            sendPacket(new PacketPlayOutBlockChange(worldserver, blockposition));
            sendPacket(new PacketPlayOutBlockChange(worldserver, blockposition.shift(enumdirection)));
        }

        itemstack = this.player.inventory.getItemInHand();
        if (itemstack != null && itemstack.count == 0) {
            this.player.inventory.items[this.player.inventory.itemInHandIndex] = null;
            itemstack = null;
        }

        if (itemstack == null || itemstack.l() == 0) {
            this.player.g = true;
            this.player.inventory.items[this.player.inventory.itemInHandIndex] = ItemStack.b(this.player.inventory.items[this.player.inventory.itemInHandIndex]);
            Slot slot = this.player.activeContainer.getSlot(this.player.inventory, this.player.inventory.itemInHandIndex);

            this.player.activeContainer.b();
            this.player.g = false;
            // CraftBukkit - TODO CHECK IF NEEDED -- new if structure might not need
            // 'always'. Kept it in for now, but may be able to remove in future

            if (!ItemStack.matches(this.player.inventory.getItemInHand(), packetplayinblockplace.getItemStack()) || always)
                sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, slot.rawSlotIndex, this.player.inventory.getItemInHand()));
        }
    }

    public void a(PacketPlayInSpectate packetplayinspectate) {
        PlayerConnectionUtils.ensureMainThread(packetplayinspectate, this, this.player.u());
        if (this.player.isSpectator()) {
            Entity entity = null;

            // CraftBukkit - use the worlds array list
            for (WorldServer worldserver : minecraftServer.worlds) {
                if (worldserver != null) {
                    entity = packetplayinspectate.a(worldserver);
                    if (entity != null) {
                        break;
                    }
                }
            }

            if (entity != null) {
                this.player.setSpectatorTarget(this.player);
                this.player.mount(null);
                this.player.getBukkitEntity().teleport(entity.getBukkitEntity(), PlayerTeleportEvent.TeleportCause.SPECTATE);
            }
        }
    }
    // CraftBukkit end

    // CraftBukkit start
    public void a(PacketPlayInResourcePackStatus packetplayinresourcepackstatus) {
        PlayerConnectionUtils.ensureMainThread(packetplayinresourcepackstatus, this, this.player.u());
        PlayerResourcePackStatusEvent.Status status = PlayerResourcePackStatusEvent.Status
                .values()[packetplayinresourcepackstatus.b.ordinal()];

        this.server.getPluginManager()
                .callEvent(new PlayerResourcePackStatusEvent(getPlayer(), status, packetplayinresourcepackstatus.a));
    }

    public void a(IChatBaseComponent ichatbasecomponent) {
        // CraftBukkit start - Rarely it would send a disconnect line twice
        if (processedDisconnect) {
            return;
        } else {
            processedDisconnect = true;
        }

        PlayerConnection.c.info("{} lost connection: {}", player.getName(), ichatbasecomponent.c());
        player.q();

        String quitMessage = minecraftServer.getPlayerList().disconnect(player);
        if (quitMessage != null && !quitMessage.isEmpty()) {
            minecraftServer.getPlayerList().sendMessage(CraftChatMessage.fromString(quitMessage));
        }
    }

    // Azurite start - lazily/queue send packet method
    public void sendPackets(List<Packet<?>> packets) {
        if (!packets.isEmpty()) {
            networkManager.handle(packets);
        }
    }

    public void writePacketLazily(Packet<?> packet) {
        networkManager.writePacketLazily(packet);
    }

    // We use this if there are packets that should not block entity tracker updating
    public void queueEntityTrackerPacket(Packet<?> packet, int trackerThread) {
        if (networkManager.shouldSend(packet)) {
            player.trackerQueueRef[trackerThread].add(packet);
        }
    }
    // Azurite end

    public void sendPacket(Packet<?> packet) {
        if (packet == null || processedDisconnect)
            return;

        if (networkManager.shouldSend(packet)) {
            sendPacketSilently(packet);
        }
    }

    public void sendPacketSilently(Packet<?> packet) {
        if (packet == null || processedDisconnect)
            return;

        if (packet instanceof PacketPlayOutChat) {
            EntityHuman.EnumChatVisibility vis = player.getChatFlags();
            if (vis == EntityHuman.EnumChatVisibility.HIDDEN || vis == EntityHuman.EnumChatVisibility.SYSTEM && !((PacketPlayOutChat) packet).b())
                return;
        } else if (packet instanceof PacketPlayOutSpawnPosition) {
            PacketPlayOutSpawnPosition spawnPos = (PacketPlayOutSpawnPosition) packet;
            player.compassTarget = new Location(getPlayer().getWorld(), spawnPos.position.getX(), spawnPos.position.getY(), spawnPos.position.getZ());
        } else if (packet instanceof PacketPlayOutTileEntityData) {
            // Beanes - don't send useless packets
            PacketPlayOutTileEntityData wrapper = (PacketPlayOutTileEntityData) packet;
            if (wrapper.b == 3) { // Don't send beacons if ticking is off for it
                if (!AzuriteConfig.tickBeacons.getValue()) {
                    return;
                }
            } else if (wrapper.b == 2) { // Don't send command block data if it's disabled
                if (!MinecraftServer.getServer().getEnableCommandBlock()) {
                    return;
                }
            }
        } else if (packet instanceof PacketPlayOutSetSlot) {
            /* if (player.isEating() && packet.getId() == ) {
                // Beanes - patch run & eating
                if (AzuriteConfig.patchDropEatRunBug.getValue()) {
                    PacketPlayOutTransaction transaction = new PacketPlayOutTransaction(0, (short) (Short.MAX_VALUE - 1), false);
                    player.playerConnection.networkManager.writePacketLazily(transaction);
                } else
            } */

        }

        if (AzuriteConfig.playerTeleportTracker.getValue() && packet instanceof PacketPlayOutPosition) {
            PacketPlayOutPosition positionUpdate = (PacketPlayOutPosition) packet;

            boolean relative = positionUpdate.getFlags().contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.X) || positionUpdate.getFlags().contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Y) || positionUpdate.getFlags().contains(PacketPlayOutPosition.EnumPlayerTeleportFlags.Z);

            AsyncCatcher.catchOp("Teleportation should never happen async");
            teleportQueue.add(new QueuedTeleport(positionUpdate.getX(), positionUpdate.getY(), positionUpdate.getZ(), relative));
        }

        networkManager.handle(packet);

        // Beanes - fix backpacking
        if (packet instanceof PacketPlayOutOpenWindow) {
            PacketPlayOutTransaction packetplayouttransaction = new PacketPlayOutTransaction(((PacketPlayOutOpenWindow) packet).getWindowId(), Short.MAX_VALUE, false);
            sendPacket(packetplayouttransaction);
        }
    }

    public void a(PacketPlayInHeldItemSlot packetplayinhelditemslot) {
        PlayerConnectionUtils.ensureMainThread(packetplayinhelditemslot, this, this.player.u());

        // CraftBukkit start
        if (this.player.dead)
            return;

        int slot = packetplayinhelditemslot.a();
        if (slot >= 0 && slot < PlayerInventory.getHotbarSize()) { // Vortex - Anti crash
            PlayerItemHeldEvent event = new PlayerItemHeldEvent(this.getPlayer(), this.player.inventory.itemInHandIndex, slot);
            this.server.getPluginManager().callEvent(event);
            this.player.resetIdleTimer();
            if (event.isCancelled()) {
                this.sendPacket(new PacketPlayOutHeldItemSlot(this.player.inventory.itemInHandIndex));
                return;
            }
            // CraftBukkit end
            this.player.inventory.itemInHandIndex = slot;

            // Rivals start
            if (player.hookedFish != null) {
                player.hookedFish.die();
            }
            // Rivals end

            // Beanes - patch drop eat run bug
            player.expectingItemUse = false;

            // Beanes - update hand attributes on held item slot change
            player.checkHandAttributes();
        } else {
            PlayerConnection.c.warn("{} tried to set an invalid carried item", this.player.getName());
            this.disconnect("Invalid hotbar selection (Hacking?)"); // CraftBukkit //Spigot "Nope" -> Descriptive reason
        }
    }

    public void a(PacketPlayInChat packetplayinchat) {
        // CraftBukkit start - async chat
        boolean isSync = packetplayinchat.a().startsWith("/");
        if (isSync) {
            PlayerConnectionUtils.ensureMainThread(packetplayinchat, this, this.player.u());
        }
        // CraftBukkit end
        if (this.player.dead || this.player.getChatFlags() == EntityHuman.EnumChatVisibility.HIDDEN) {
            ChatMessage chatmessage = new ChatMessage("chat.cannotSend");
            chatmessage.getChatModifier().setColor(EnumChatFormat.RED);
            this.sendPacket(new PacketPlayOutChat(chatmessage));
        } else {
            this.player.resetIdleTimer();
            String s = StringUtils.normalizeSpace(packetplayinchat.a());

            for (int i = 0; i < s.length(); ++i) {
                if (!SharedConstants.isAllowedChatCharacter(s.charAt(i))) {
                    // CraftBukkit start - threadsafety
                    if (!isSync) {
                        Waitable<?> waitable = new Waitable<Object>() {
                            @Override
                            protected Object evaluate() {
                                PlayerConnection.this.disconnect("Illegal characters in chat");
                                return null;
                            }
                        };

                        this.minecraftServer.postToMainThreadRunnable(waitable);

                        try {
                            waitable.get();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } catch (ExecutionException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        this.disconnect("Illegal characters in chat");
                    }
                    // CraftBukkit end
                    return;
                }
            }

            // CraftBukkit start
            if (isSync) {
                try {
                    this.minecraftServer.server.playerCommandState = true;
                    this.handleCommand(s);
                } finally {
                    this.minecraftServer.server.playerCommandState = false;
                }
            } else if (s.isEmpty()) {
                c.warn("{} tried to send an empty message", this.player.getName());
            } else if (getPlayer().isConversing()) {
                // Spigot start
                final String message = s;
                this.minecraftServer.postToMainThreadRunnable(new Waitable<Object>() {
                    @Override
                    protected Object evaluate() {
                        getPlayer().acceptConversationInput(message);
                        return null;
                    }
                });
                // Spigot end
            } else if (this.player.getChatFlags() == EntityHuman.EnumChatVisibility.SYSTEM) { // Re-add "Command Only"
                // flag check
                ChatMessage chatmessage = new ChatMessage("chat.cannotSend");

                chatmessage.getChatModifier().setColor(EnumChatFormat.RED);
                this.sendPacket(new PacketPlayOutChat(chatmessage));
            } else {
                this.chat(s, true);
                // CraftBukkit end - the below is for reference. :)
            }

            // Spigot start - spam exclusions
            boolean counted = true;
            for (String exclude : org.spigotmc.SpigotConfig.spamExclusions) {
                if (exclude != null && s.startsWith(exclude)) {
                    counted = false;
                    break;
                }
            }
            // Spigot end
            // CraftBukkit start - replaced with thread safe throttle
            // this.chatThrottle += 20;
            if (counted && chatSpamField.addAndGet(this, 20) > 200 && !this.minecraftServer.getPlayerList().isOp(this.player.getProfile())) { // Spigot
                if (!isSync) {
                    Waitable<Object> waitable = new Waitable<Object>() {
                        @Override
                        protected Object evaluate() {
                            PlayerConnection.this.disconnect(LanguageConfig.disconnectSpam.getValue());
                            return null;
                        }
                    };

                    this.minecraftServer.postToMainThreadRunnable(waitable);

                    try {
                        waitable.get();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    this.disconnect(LanguageConfig.disconnectSpam.getValue());
                }
                // CraftBukkit end
            }

        }
    }
// CraftBukkit end

    // CraftBukkit start - add method
    public void chat(String s, boolean async) {
        if (s.isEmpty() || this.player.getChatFlags() == EntityHuman.EnumChatVisibility.HIDDEN) {
            return;
        }

        if (!async && s.startsWith("/")) {
            // PaperSpigot Start
            if (!org.bukkit.Bukkit.isPrimaryThread()) {
                final String fCommandLine = s;
                MinecraftServer.LOGGER.log(org.apache.logging.log4j.Level.ERROR,
                        "Command Dispatched Async: " + fCommandLine);
                MinecraftServer.LOGGER.log(org.apache.logging.log4j.Level.ERROR,
                        "Please notify author of plugin causing this execution to fix this bug! see: http://bit.ly/1oSiM6C",
                        new Throwable());
                Waitable<Object> wait = new Waitable<Object>() {
                    @Override
                    protected Object evaluate() {
                        chat(fCommandLine, false);
                        return null;
                    }
                };
                minecraftServer.postToMainThreadRunnable(wait);
                try {
                    wait.get();
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // This is proper habit for java. If we aren't handling it, pass it on!
                } catch (Exception e) {
                    throw new RuntimeException("Exception processing chat command", e.getCause());
                }
            }
            // PaperSpigot End
            this.handleCommand(s);
        } else if (this.player.getChatFlags() != EntityHuman.EnumChatVisibility.SYSTEM) {
            Player player = this.getPlayer();
            AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(async, player, s, new LazyPlayerSet());
            this.server.getPluginManager().callEvent(event);
            if (PlayerChatEvent.getHandlerList().getRegisteredListeners().length != 0) {
                // Evil plugins still listening to deprecated event
                final PlayerChatEvent queueEvent = new PlayerChatEvent(player, event.getMessage(), event.getFormat(), event.getRecipients());
                queueEvent.setCancelled(event.isCancelled());
                Waitable<Object> waitable = new Waitable<Object>() {
                    @Override
                    protected Object evaluate() {
                        org.bukkit.Bukkit.getPluginManager().callEvent(queueEvent);

                        if (queueEvent.isCancelled()) {
                            return null;
                        }

                        String message = String.format(queueEvent.getFormat(), queueEvent.getPlayer().getDisplayName(), queueEvent.getMessage());
                        PlayerConnection.this.minecraftServer.console.sendMessage(message);
                        if (((LazyPlayerSet) queueEvent.getRecipients()).isLazy()) {
                            for (EntityPlayer player : PlayerConnection.this.minecraftServer.getPlayerList().players) {
                                player.sendMessage(CraftChatMessage.fromString(message));
                            }
                        } else {
                            for (Player player : queueEvent.getRecipients()) {
                                player.sendMessage(message);
                            }
                        }
                        return null;
                    }
                };
                if (async) {
                    minecraftServer.postToMainThreadRunnable(waitable);
                } else {
                    waitable.run();
                }
                try {
                    waitable.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // This is proper habit for java. If we aren't handling it, pass it on!
                } catch (ExecutionException e) {
                    throw new RuntimeException("Exception processing chat event", e.getCause());
                }
            } else {
                if (event.isCancelled()) {
                    return;
                }

                s = String.format(event.getFormat(), event.getPlayer().getDisplayName(), event.getMessage());
                minecraftServer.console.sendMessage(s);
                if (((LazyPlayerSet) event.getRecipients()).isLazy()) {
                    for (EntityPlayer recipient : minecraftServer.getPlayerList().players) {
                        recipient.sendMessage(CraftChatMessage.fromString(s));
                    }
                } else {
                    for (Player recipient : event.getRecipients()) {
                        recipient.sendMessage(s);
                    }
                }
            }
        }
    }

    private void handleCommand(String s) {
        // CraftBukkit start - whole method
        if (org.spigotmc.SpigotConfig.logCommands) // Spigot
            c.info("{} issued server command: {}", this.player.getName(), s);

        CraftPlayer player = this.getPlayer();

        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, s, new LazyPlayerSet());
        this.server.getPluginManager().callEvent(event);

        getPlayer().getHandle().lastActivity = System.currentTimeMillis();

        if (event.isCancelled()) {
            return;
        }

        try {
            this.server.dispatchCommand(event.getPlayer(), event.getMessage().substring(1));
        } catch (org.bukkit.command.CommandException ex) {
            player.sendMessage(
                    org.bukkit.ChatColor.RED + "An internal error occurred while attempting to perform this command");
            java.util.logging.Logger.getLogger(PlayerConnection.class.getName()).log(java.util.logging.Level.SEVERE,
                    null, ex);
        }
    }

    public void a(PacketPlayInArmAnimation packetplayinarmanimation) {
        PlayerConnectionUtils.ensureMainThread(packetplayinarmanimation, this, this.player.u());

        if (this.player.dead)
            return;

        this.player.resetIdleTimer();

        // Beanes - fix backpacking
        this.player.checkBackpacking();

        final float f1 = this.player.pitch;
        final float f2 = this.player.yaw;

        Vec3D vec3d = new Vec3D(player.locX, player.locY + this.player.getHeadHeight(), player.locZ);

        float f5 = -MathHelper.cos(-f1 * 0.017453292F);
        double d3 = player.playerInteractManager.getGameMode() == WorldSettings.EnumGamemode.CREATIVE ? 5.0D : 4.5D;

        MovingObjectPosition movingobjectposition = this.player.world.rayTrace(vec3d, vec3d.add(MathHelper.sin(-f2 * 0.017453292F - 3.1415927F) * f5 * d3, MathHelper.sin(-f1 * 0.017453292F) * d3, MathHelper.cos(-f2 * 0.017453292F - 3.1415927F) * f5 * d3), false);

        // Beanes - cps cap
        if (movingobjectposition == null || movingobjectposition.type != MovingObjectPosition.EnumMovingObjectType.BLOCK) {
            ItemStack stack = player.inventory.getItemInHand();
            if (stack == null || (stack.getItem() != Items.FISHING_ROD && stack.getItem() != Items.FLINT_AND_STEEL)) {
                if (!AzuriteConfig.cpsCapSwordOnly.getValue() || (stack != null && stack.getItem() instanceof ItemSword)) {
                    this.player.registerSwing(); // Beanes - cps penalty cap
                }
            }
            CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.inventory.getItemInHand());
        }

        // Arm swing animation
        PlayerAnimationEvent event = new PlayerAnimationEvent(this.getPlayer());
        this.server.getPluginManager().callEvent(event);

        if (event.isCancelled())
            return;
        // CraftBukkit end
        if ((System.currentTimeMillis() >= this.nextValidSwing)) {
            this.player.justSwing();
            this.nextValidSwing = System.currentTimeMillis() + 5L * 50;
        }
    }

    public void a(PacketPlayInEntityAction packetplayinentityaction) {
        PlayerConnectionUtils.ensureMainThread(packetplayinentityaction, this, this.player.u());

        // Beanes - better slowdown
        if (packetplayinentityaction.b() == PacketPlayInEntityAction.EnumPlayerAction.START_SPRINTING) {
            Azurite.getInstance().getBetterSlowdown().startSprint(player.getUniqueID());
        } else if (packetplayinentityaction.b() == PacketPlayInEntityAction.EnumPlayerAction.STOP_SPRINTING) {
            Azurite.getInstance().getBetterSlowdown().stopSprint(player.getUniqueID());
        }

        // CraftBukkit start
        if (this.player.dead) return;
        switch (packetplayinentityaction.b()) {
            case START_SNEAKING:
            case STOP_SNEAKING:
                PlayerToggleSneakEvent event = new PlayerToggleSneakEvent(this.getPlayer(), packetplayinentityaction.b() == PacketPlayInEntityAction.EnumPlayerAction.START_SNEAKING);
                this.server.getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return;
                }
                break;
            case START_SPRINTING:
            case STOP_SPRINTING:
                PlayerToggleSprintEvent e2 = new PlayerToggleSprintEvent(this.getPlayer(), packetplayinentityaction.b() == PacketPlayInEntityAction.EnumPlayerAction.START_SPRINTING);
                this.server.getPluginManager().callEvent(e2);

                if (e2.isCancelled()) {
                    return;
                }
                break;
        }
        // CraftBukkit end
        this.player.resetIdleTimer();
        switch (PlayerConnection.SyntheticClass_1.b[packetplayinentityaction.b().ordinal()]) {
            case 1:
                // Beanes - fix backpacking
                this.player.checkBackpacking();
                this.player.setSneaking(true);
                break;

            case 2:
                this.player.setSneaking(false);
                break;

            case 3:
                this.player.setSneaking(false); // Beanes - you can't sneak and sprint :P
                this.player.setSprinting(true);

                // Beanes - constant kb
                player.shouldDealSprintKnockbackForConstantKnockback = true;

                // Beanes - fix backpacking
                this.player.checkBackpacking();

                // Azurite - stop using item if you sprint
                if (!AzuriteConfig.patchDropEatRunBug.getValue() && (player.isBlocking() || (AzuriteConfig.patchRunEatBug.getValue() && player.isEating()))) {
                    player.bU(); // stopUsingItem
                }
                break;

            case 4:
                // Beanes - constant kb
                player.shouldDealSprintKnockbackForConstantKnockback = false;

                this.player.setSneaking(false);
                this.player.setSprinting(false);
                break;

            case 5:
                this.player.a(false, true, true);
                break;

            case 6:
                if (this.player.vehicle instanceof EntityHorse) {
                    ((EntityHorse) this.player.vehicle).v(packetplayinentityaction.c());
                }
                break;

            case 7:
                if (this.player.vehicle instanceof EntityHorse) {
                    ((EntityHorse) this.player.vehicle).g(this.player);
                }
                break;

            default:
                throw new IllegalArgumentException("Invalid client command!");
        }

    }

    public void betterHitsAttack(int entityId) {
        PacketPlayInUseEntity packet = new PacketPlayInUseEntity();
        packet.a = entityId;
        packet.action = PacketPlayInUseEntity.EnumEntityUseAction.ATTACK;
        this.player.u().postToMainThreadRunnable(() -> this.useEntity(packet, false));
    }

    public void a(PacketPlayInUseEntity packetplayinuseentity) {
        PlayerConnectionUtils.ensureMainThread(packetplayinuseentity, this, this.player.u());
        useEntity(packetplayinuseentity, true);
    }

    public void useEntity(PacketPlayInUseEntity packetplayinuseentity, boolean cpsCap) {
        if (this.player.dead)
            return; // CraftBukkit

        // Beanes - cps cap
        if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.ATTACK && cpsCap) {
            ItemStack stack = player.inventory.getItemInHand();
            if (!AzuriteConfig.cpsCapSwordOnly.getValue() || (stack != null && stack.getItem() instanceof ItemSword)) {
                player.registerAttack();
            }
        }

        WorldServer worldserver = this.minecraftServer.getWorldServer(this.player.dimension);
        Entity entity = packetplayinuseentity.a(worldserver);
        // Spigot Start
        if (entity == player && !player.isSpectator()) {
            disconnect("Cannot interact with self!");
            return;
        }
        // Spigot End
        this.player.resetIdleTimer();
        if (entity != null) {
            double d0 = 81.0D;
            if (AzuriteConfig.serverSideHitDetection.getValue() && !this.player.hasLineOfSight(entity)) {
                d0 = 9.0D;
            }
            if (this.player.h(entity) < d0) {
                ItemStack itemInHand = this.player.inventory.getItemInHand(); // CraftBukkit

                if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT
                        || packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT_AT) {
                    // CraftBukkit start
                    boolean triggerLeashUpdate = itemInHand != null && itemInHand.getItem() == Items.LEAD
                            && entity instanceof EntityInsentient;
                    Item origItem = this.player.inventory.getItemInHand() == null ? null
                            : this.player.inventory.getItemInHand().getItem();
                    PlayerInteractEntityEvent event;
                    if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT) {
                        event = new PlayerInteractEntityEvent(this.getPlayer(), entity.getBukkitEntity());
                    } else {
                        Vec3D target = packetplayinuseentity.b();
                        event = new PlayerInteractAtEntityEvent(this.getPlayer(), entity.getBukkitEntity(),
                                new org.bukkit.util.Vector(target.a, target.b, target.c));
                    }
                    this.server.getPluginManager().callEvent(event);

                    if (triggerLeashUpdate && (event.isCancelled() || this.player.inventory.getItemInHand() == null
                            || this.player.inventory.getItemInHand().getItem() != Items.LEAD)) {
                        // Refresh the current leash state
                        this.sendPacket(
                                new PacketPlayOutAttachEntity(1, entity, ((EntityInsentient) entity).getLeashHolder()));
                    }

                    if (event.isCancelled() || this.player.inventory.getItemInHand() == null
                            || this.player.inventory.getItemInHand().getItem() != origItem) {
                        // Refresh the current entity metadata
                        PacketPlayOutEntityMetadata metadata = new PacketPlayOutEntityMetadata(entity.getId(), entity.datawatcher, true);
                        metadata.fixHealth(); // Beanes - correctly scale health
                        if (!AzuriteConfig.selfPotionParticles.getValue()) {
                            metadata.removePotionParticles();
                        }
                        this.sendPacket(metadata);
                    }

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
                }
                if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT) {
                    this.player.u(entity);

                    // CraftBukkit start
                    if (itemInHand != null && itemInHand.count <= -1) {
                        this.player.updateInventory(this.player.activeContainer);
                    }
                    // CraftBukkit end
                } else if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.INTERACT_AT) {
                    entity.a(this.player, packetplayinuseentity.b());

                    // CraftBukkit start
                    if (itemInHand != null && itemInHand.count <= -1) {
                        this.player.updateInventory(this.player.activeContainer);
                    }
                    // CraftBukkit end
                } else if (packetplayinuseentity.a() == PacketPlayInUseEntity.EnumEntityUseAction.ATTACK) {
                    if (entity instanceof EntityItem || entity instanceof EntityExperienceOrb || entity instanceof EntityArrow || (entity == this.player && !player.isSpectator())) { // CraftBukkit
                        this.disconnect("Attempting to attack an invalid entity");
                        this.minecraftServer.warning("Player " + this.player.getName() + " tried to attack an invalid entity");
                        return;
                    }

                    this.player.attack(entity);

                    // CraftBukkit start
                    if (itemInHand != null && itemInHand.count <= -1) {
                        this.player.updateInventory(this.player.activeContainer);
                    }
                    // CraftBukkit end
                }
            }
        }
    }

    public void a(PacketPlayInClientCommand packetplayinclientcommand) {
        PlayerConnectionUtils.ensureMainThread(packetplayinclientcommand, this, this.player.u());
        this.player.resetIdleTimer();
        PacketPlayInClientCommand.EnumClientCommand packetplayinclientcommand_enumclientcommand = packetplayinclientcommand
                .a();

        switch (SyntheticClass_1.c[packetplayinclientcommand_enumclientcommand.ordinal()]) {
            case 1:
                if (this.player.viewingCredits) {
                    // CraftBukkit - reroute logic through custom
                    // portal management
                    this.minecraftServer.getPlayerList().changeDimension(this.player, 0, PlayerTeleportEvent.TeleportCause.END_PORTAL);
                } else if (this.player.u().getWorldData().isHardcore()) {
                    GameProfileBanEntry gameprofilebanentry = new GameProfileBanEntry(this.player.getProfile(), null,
                            "(You just lost the game)", null, "Death in Hardcore");

                    this.minecraftServer.getPlayerList().getProfileBans().add(gameprofilebanentry);
                    this.player.playerConnection.disconnect("You have died. Game over, man, it's game over!");
                } else if (this.player.getHealth() <= 0.0F) {
                    this.player = this.minecraftServer.getPlayerList().moveToWorld(this.player, 0, false);
                }
                break;

            case 2:
                this.player.getStatisticManager().a(this.player);
                break;
            case 3:
                this.player.inventoryOpen = true; // Beanes - fix backpacking
                this.player.b(AchievementList.f);
        }
    }

    public void a(PacketPlayInCloseWindow packetplayinclosewindow) {
        PlayerConnectionUtils.ensureMainThread(packetplayinclosewindow, this, this.player.u());
        if (this.player.dead)
            return; // CraftBukkit

        this.player.inventoryOpen = false;

        if (packetplayinclosewindow.id == player.activeContainer.windowId) {
            CraftEventFactory.handleInventoryCloseEvent(this.player);
            this.player.p();
            if (this.player.isAnimating()) {
                this.player.bU(); // stopUsingItem | Vortex - Fix for eating and blocking and etc while running
            }
        }
    }

    public void a(PacketPlayInWindowClick packetplayinwindowclick) {
        PlayerConnectionUtils.ensureMainThread(packetplayinwindowclick, this, player.u());
        if (player.dead)
            return; // CraftBukkit

        player.resetIdleTimer();
        if (player.activeContainer.windowId == packetplayinwindowclick.a() && player.activeContainer.c(player)) {
            int b = packetplayinwindowclick.b();
            boolean cancelled = player.isSpectator();

            if (b < 0 && b != -999 && b != -1) { // Vortex - Anticrash
                return;
            }

            InventoryView inventory = player.activeContainer.getBukkitView();

            // Vortex - Anticrash
            int maxSlots = inventory.countSlots();
            if (inventory.getBottomInventory().getType() == InventoryType.PLAYER &&
                    inventory.getTopInventory().getType() == InventoryType.CRAFTING) {
                maxSlots += 4;
            }
            if (b >= maxSlots)
                return;

            SlotType type = CraftInventoryView.getSlotType(inventory, b);

            InventoryClickEvent event;
            ClickType click = ClickType.UNKNOWN;
            InventoryAction action = InventoryAction.UNKNOWN;

            ItemStack itemstack = null;
            int c = packetplayinwindowclick.c();
            int f = packetplayinwindowclick.f();
            if (b == -1) {
                type = SlotType.OUTSIDE; // override
                click = c == 0 ? ClickType.WINDOW_BORDER_LEFT : ClickType.WINDOW_BORDER_RIGHT;
                action = InventoryAction.NOTHING;
            } else if (f == 0) {
                if (c == 0) {
                    click = ClickType.LEFT;
                } else if (c == 1) {
                    click = ClickType.RIGHT;
                }
                if (c == 0 || c == 1) {
                    action = InventoryAction.NOTHING; // Don't want to repeat ourselves
                    if (b < 0) { // Paper
                        if (player.inventory.getCarried() != null) {
                            action = c == 0 ? InventoryAction.DROP_ALL_CURSOR : InventoryAction.DROP_ONE_CURSOR;
                        }
                    } else {
                        Slot slot = this.player.activeContainer.getSlot(b);
                        if (slot != null) {
                            ItemStack clickedItem = slot.getItem();
                            ItemStack cursor = player.inventory.getCarried();
                            if (clickedItem == null) {
                                if (cursor != null) {
                                    action = c == 0 ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_ONE;
                                }
                            } else if (slot.isAllowed(player)) {
                                if (cursor == null) {
                                    action = c == 0 ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF;
                                } else if (slot.isAllowed(cursor)) {
                                    if (clickedItem.doMaterialsMatch(cursor) && ItemStack.equals(clickedItem, cursor)) {
                                        int toPlace = c == 0 ? cursor.count : 1;
                                        toPlace = Math.min(toPlace, clickedItem.getMaxStackSize() - clickedItem.count);
                                        toPlace = Math.min(toPlace,
                                                slot.inventory.getMaxStackSize() - clickedItem.count);
                                        if (toPlace == 1) {
                                            action = InventoryAction.PLACE_ONE;
                                        } else if (toPlace == cursor.count) {
                                            action = InventoryAction.PLACE_ALL;
                                        } else if (toPlace < 0) {
                                            action = toPlace != -1 ? InventoryAction.PICKUP_SOME
                                                    : InventoryAction.PICKUP_ONE; // this happens with oversized stacks
                                        } else if (toPlace != 0) {
                                            action = InventoryAction.PLACE_SOME;
                                        }
                                    } else if (cursor.count <= slot.getMaxStackSize()) {
                                        action = InventoryAction.SWAP_WITH_CURSOR;
                                    }
                                } else if (cursor.getItem() == clickedItem.getItem()
                                        && (!cursor.usesData() || cursor.getData() == clickedItem.getData())
                                        && ItemStack.equals(cursor, clickedItem)) {
                                    if (clickedItem.count >= 0) {
                                        if (clickedItem.count + cursor.count <= cursor.getMaxStackSize()) {
                                            // As of 1.5, this is result slots only
                                            action = InventoryAction.PICKUP_ALL;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (f == 1) {
                if (c == 0) {
                    click = ClickType.SHIFT_LEFT;
                } else if (c == 1) {
                    click = ClickType.SHIFT_RIGHT;
                }
                if (c == 0 || c == 1) {
                    if (b < 0) {
                        action = InventoryAction.NOTHING;
                    } else {
                        Slot slot = this.player.activeContainer.getSlot(b);
                        if (slot != null && slot.isAllowed(this.player) && slot.hasItem()) {
                            action = InventoryAction.MOVE_TO_OTHER_INVENTORY;
                        } else {
                            action = InventoryAction.NOTHING;
                        }
                    }
                }
            } else if (f == 2) {
                if (c >= 0 && c < 9) {
                    click = ClickType.NUMBER_KEY;
                    Slot clickedSlot = this.player.activeContainer.getSlot(b);
                    if (clickedSlot.isAllowed(player)) {
                        ItemStack hotbar = this.player.inventory.getItem(c);
                        boolean canCleanSwap = hotbar == null || (clickedSlot.inventory == player.inventory && clickedSlot.isAllowed(hotbar));
                        if (clickedSlot.hasItem()) {
                            if (canCleanSwap) {
                                action = InventoryAction.HOTBAR_SWAP;
                            } else {
                                int firstEmptySlot = player.inventory.getFirstEmptySlotIndex();
                                if (firstEmptySlot > -1) {
                                    action = InventoryAction.HOTBAR_MOVE_AND_READD;
                                } else {
                                    action = InventoryAction.NOTHING; // This is not sane! Mojang: You should test for
                                    // other slots of same type
                                }
                            }
                        } else if (!clickedSlot.hasItem() && hotbar != null && clickedSlot.isAllowed(hotbar)) {
                            action = InventoryAction.HOTBAR_SWAP;
                        } else {
                            action = InventoryAction.NOTHING;
                        }
                    } else {
                        action = InventoryAction.NOTHING;
                    }
                }
            } else if (f == 3) {
                if (c == 2) {
                    click = ClickType.MIDDLE;
                    if (b == -999) {
                        action = InventoryAction.NOTHING;
                    } else {
                        Slot slot = this.player.activeContainer.getSlot(b);
                        if (slot != null && slot.hasItem() && player.abilities.canInstantlyBuild
                                && player.inventory.getCarried() == null) {
                            action = InventoryAction.CLONE_STACK;
                        } else {
                            action = InventoryAction.NOTHING;
                        }
                    }
                }
            } else if (f == 4) {
                if (b >= 0) {
                    if (c == 0) {
                        click = ClickType.DROP;
                        Slot slot = this.player.activeContainer.getSlot(b);
                        if (slot != null && slot.hasItem() && slot.isAllowed(player) && slot.getItem() != null
                                && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                            action = InventoryAction.DROP_ONE_SLOT;
                        } else {
                            action = InventoryAction.NOTHING;
                        }
                    } else if (c == 1) {
                        click = ClickType.CONTROL_DROP;
                        Slot slot = this.player.activeContainer.getSlot(b);
                        if (slot != null && slot.hasItem() && slot.isAllowed(player) && slot.getItem() != null
                                && slot.getItem().getItem() != Item.getItemOf(Blocks.AIR)) {
                            action = InventoryAction.DROP_ALL_SLOT;
                        } else {
                            action = InventoryAction.NOTHING;
                        }
                    }
                } else {
                    // Sane default (because this happens when they are holding nothing. Don't ask
                    // why.)
                    click = ClickType.LEFT;
                    if (c == 1) {
                        click = ClickType.RIGHT;
                    }
                    action = InventoryAction.NOTHING;
                }
            } else if (f == 5) {
                itemstack = this.player.activeContainer.clickItem(b, c, 5, this.player);
            } else if (f == 6) {
                click = ClickType.DOUBLE_CLICK;
                action = InventoryAction.NOTHING;
                if (packetplayinwindowclick.b() >= 0 && this.player.inventory.getCarried() != null) {
                    ItemStack cursor = this.player.inventory.getCarried();
                    // Quick check for if we have any of the item
                    if (inventory.getTopInventory()
                            .contains(org.bukkit.Material.getMaterial(Item.getId(cursor.getItem())))
                            || inventory.getBottomInventory()
                            .contains(org.bukkit.Material.getMaterial(Item.getId(cursor.getItem())))) {
                        action = InventoryAction.COLLECT_TO_CURSOR;
                    }
                }
            }

            if (f != 5) {
                if (click == ClickType.NUMBER_KEY) {
                    event = new InventoryClickEvent(inventory, type, b, click, action, c);
                } else {
                    event = new InventoryClickEvent(inventory, type, b, click, action);
                }

                org.bukkit.inventory.Inventory top = inventory.getTopInventory();
                if (packetplayinwindowclick.b() == 0 && top instanceof CraftingInventory) {
                    org.bukkit.inventory.Recipe recipe = ((CraftingInventory) top).getRecipe();
                    if (recipe != null) {
                        if (click == ClickType.NUMBER_KEY) {
                            event = new CraftItemEvent(recipe, inventory, type, b, click, action, c);
                        } else {
                            event = new CraftItemEvent(recipe, inventory, type, b, click, action);
                        }
                    }
                }

                event.setCancelled(cancelled || (AzuriteConfig.oldEnchantingSystem.getValue() &&
                        inventory.getType() == InventoryType.ENCHANTING && b == 1));
                server.getPluginManager().callEvent(event);
                switch (event.getResult()) {
                    case ALLOW:
                    case DEFAULT:
                        itemstack = this.player.activeContainer.clickItem(b, c, f, this.player);
                        // PaperSpigot start - Stackable Buckets
                        if (itemstack != null && ((itemstack.getItem() == Items.LAVA_BUCKET && PaperSpigotConfig.stackableLavaBuckets) || (itemstack.getItem() == Items.WATER_BUCKET && PaperSpigotConfig.stackableWaterBuckets) || (itemstack.getItem() == Items.MILK_BUCKET && PaperSpigotConfig.stackableMilkBuckets))) {
                            if (action == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                                this.player.updateInventory(this.player.activeContainer);
                            } else {
                                sendPacket(new PacketPlayOutSetSlot(-1, -1, this.player.inventory.getCarried()));
                                sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, b, this.player.activeContainer.getSlot(b).getItem()));
                            }
                        }
                        // PaperSpigot end
                        break;
                    case DENY:
                        switch (action) {
                            // Modified other slots
                            case PICKUP_ALL:
                            case MOVE_TO_OTHER_INVENTORY:
                            case HOTBAR_MOVE_AND_READD:
                            case HOTBAR_SWAP:
                            case COLLECT_TO_CURSOR:
                            case UNKNOWN:
                                this.player.updateInventory(this.player.activeContainer);
                                break;
                            // Modified cursor and clicked
                            case PICKUP_SOME:
                            case PICKUP_HALF:
                            case PICKUP_ONE:
                            case PLACE_ALL:
                            case PLACE_SOME:
                            case PLACE_ONE:
                            case SWAP_WITH_CURSOR:
                                sendPacket(new PacketPlayOutSetSlot(-1, -1, this.player.inventory.getCarried()));
                                sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, b,
                                        this.player.activeContainer.getSlot(b).getItem()));
                                break;
                            // Modified clicked only
                            case DROP_ALL_SLOT:
                            case DROP_ONE_SLOT:
                                sendPacket(new PacketPlayOutSetSlot(this.player.activeContainer.windowId, b,
                                        this.player.activeContainer.getSlot(b).getItem()));
                                break;
                            // Modified cursor only
                            case DROP_ALL_CURSOR:
                            case DROP_ONE_CURSOR:
                            case CLONE_STACK:
                                sendPacket(new PacketPlayOutSetSlot(-1, -1, this.player.inventory.getCarried()));
                                break;
                            // Nothing
                            case NOTHING:
                                break;
                        }
                        return;
                }

                if (event instanceof CraftItemEvent) {
                    // Need to update the inventory on crafting to
                    // correctly support custom recipes
                    player.updateInventory(player.activeContainer);
                }
            }
            // CraftBukkit end

            if (ItemStack.matches(packetplayinwindowclick.e(), itemstack)) {
                // Beanes - don't send this useless packet
                // sendPacket(new PacketPlayOutTransaction(packetplayinwindowclick.a(), packetplayinwindowclick.d(), true));
                player.g = true;
                player.activeContainer.b();
                player.broadcastCarriedItem();
                player.g = false;
            } else {
                n.put(this.player.activeContainer.windowId, packetplayinwindowclick.d());
                sendPacket(new PacketPlayOutTransaction(packetplayinwindowclick.a(), packetplayinwindowclick.d(), false));
                player.activeContainer.a(player, false);
                ArrayList<ItemStack> arraylist1 = Lists.newArrayList();

                for (int j = 0; j < player.activeContainer.c.size(); ++j) {
                    arraylist1.add(player.activeContainer.c.get(j).getItem());
                }

                player.a(player.activeContainer, arraylist1);
            }
        }

    }

    public void a(PacketPlayInEnchantItem packetplayinenchantitem) {
        PlayerConnectionUtils.ensureMainThread(packetplayinenchantitem, this, this.player.u());
        this.player.resetIdleTimer();
        if (this.player.activeContainer.windowId == packetplayinenchantitem.a()
                && this.player.activeContainer.c(this.player) && !this.player.isSpectator()) {
            this.player.activeContainer.a(this.player, packetplayinenchantitem.b());
            this.player.activeContainer.b();
        }

    }

    public void a(PacketPlayInSetCreativeSlot packetplayinsetcreativeslot) {
        PlayerConnectionUtils.ensureMainThread(packetplayinsetcreativeslot, this, this.player.u());
        if (this.player.playerInteractManager.isCreative()) {
            boolean flag = packetplayinsetcreativeslot.a() < 0;
            ItemStack itemstack = packetplayinsetcreativeslot.getItemStack();

            if (itemstack != null && itemstack.hasTag() && itemstack.getTag().hasKeyOfType("BlockEntityTag", 10)) {
                NBTTagCompound nbttagcompound = itemstack.getTag().getCompound("BlockEntityTag");

                if (nbttagcompound.hasKey("x") && nbttagcompound.hasKey("y") && nbttagcompound.hasKey("z")) {
                    BlockPosition blockposition = new BlockPosition(nbttagcompound.getInt("x"), nbttagcompound.getInt("y"), nbttagcompound.getInt("z"));
                    TileEntity tileentity = this.player.world.getTileEntity(blockposition);

                    if (tileentity != null) {
                        NBTTagCompound nbttagcompound1 = new NBTTagCompound();

                        tileentity.b(nbttagcompound1);
                        nbttagcompound1.remove("x");
                        nbttagcompound1.remove("y");
                        nbttagcompound1.remove("z");
                        itemstack.a("BlockEntityTag", nbttagcompound1);
                    }
                }
            }

            boolean flag1 = packetplayinsetcreativeslot.a() >= 1 && packetplayinsetcreativeslot.a() < 36 + PlayerInventory.getHotbarSize();
            // CraftBukkit - Add invalidItems check
            boolean flag2 = itemstack == null || itemstack.getItem() != null && (!invalidItems.contains(Item.getId(itemstack.getItem())) || !org.spigotmc.SpigotConfig.filterCreativeItems); // Spigot
            boolean flag3 = itemstack == null || itemstack.getData() >= 0 && itemstack.count <= 64 && itemstack.count > 0;
            // CraftBukkit start - Call click event
            if (flag || (flag1 && !ItemStack.matches(this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.a()).getItem(), packetplayinsetcreativeslot.getItemStack()))) { // Insist on valid slot

                org.bukkit.entity.HumanEntity player = this.player.getBukkitEntity();
                InventoryView inventory = new CraftInventoryView(player, player.getInventory(), this.player.defaultContainer);
                org.bukkit.inventory.ItemStack item = CraftItemStack.asBukkitCopy(packetplayinsetcreativeslot.getItemStack());

                SlotType type = SlotType.QUICKBAR;
                if (flag) {
                    type = SlotType.OUTSIDE;
                } else if (packetplayinsetcreativeslot.a() < 36) {
                    if (packetplayinsetcreativeslot.a() >= 5 && packetplayinsetcreativeslot.a() < 9) {
                        type = SlotType.ARMOR;
                    } else {
                        type = SlotType.CONTAINER;
                    }
                }
                InventoryCreativeEvent event = new InventoryCreativeEvent(inventory, type, flag ? -999 : packetplayinsetcreativeslot.a(), item);
                server.getPluginManager().callEvent(event);

                itemstack = CraftItemStack.asNMSCopy(event.getCursor());

                switch (event.getResult()) {
                    case ALLOW:
                        // Plugin cleared the id / stacksize checks
                        flag2 = flag3 = true;
                        break;
                    case DEFAULT:
                        break;
                    case DENY:
                        // Reset the slot
                        if (packetplayinsetcreativeslot.a() >= 0) {
                            sendPacket(new PacketPlayOutSetSlot(this.player.defaultContainer.windowId, packetplayinsetcreativeslot.a(), this.player.defaultContainer.getSlot(packetplayinsetcreativeslot.a()).getItem()));
                            sendPacket(new PacketPlayOutSetSlot(-1, -1, null));
                        }
                        return;
                }
            }
            // CraftBukkit end

            if (flag1 && flag2 && flag3) {
                this.player.defaultContainer.setItem(packetplayinsetcreativeslot.a(), itemstack);

                this.player.defaultContainer.a(this.player, true);
            } else if (flag && flag2 && flag3 && this.m < 200) {
                this.m += 20;
                EntityItem entityitem = this.player.drop(itemstack, true);

                if (entityitem != null) {
                    entityitem.j();
                }
            }
        }

    }

    public void a(PacketPlayInTransaction packetplayintransaction) {
        PlayerConnectionUtils.ensureMainThread(packetplayintransaction, this, this.player.u());
        if (this.player.dead)
            return; // CraftBukkit

        short oshort = this.n.getOrDefault(this.player.activeContainer.windowId, Short.MIN_VALUE);

        // Beanes - fix backpacking
        if (packetplayintransaction.b() == Short.MAX_VALUE) {
            this.player.inventoryOpen = true;
        }

        // Beanes - fix drop eat run bug
        if (packetplayintransaction.b() == (Short.MAX_VALUE - 1)) {
            this.player.expectingItemUse = true;
            this.player.expectingItemUseTicksExpire = 4;
        }

        if (oshort != Short.MIN_VALUE && packetplayintransaction.b() == oshort && this.player.activeContainer.windowId == packetplayintransaction.a() && !this.player.activeContainer.c(this.player) && !this.player.isSpectator()) {
            this.player.activeContainer.a(this.player, true);
        }
    }

    public void a(PacketPlayInUpdateSign packetplayinupdatesign) {
        PlayerConnectionUtils.ensureMainThread(packetplayinupdatesign, this, this.player.u());
        if (this.player.dead)
            return;

        this.player.resetIdleTimer();
        WorldServer worldserver = this.minecraftServer.getWorldServer(this.player.dimension);
        BlockPosition blockposition = packetplayinupdatesign.a();

        if (worldserver.isLoaded(blockposition)) {
            TileEntity tileentity = worldserver.getTileEntity(blockposition);

            if (!(tileentity instanceof TileEntitySign)) {
                return;
            }

            TileEntitySign tileentitysign = (TileEntitySign) tileentity;

            if (!tileentitysign.b() || tileentitysign.c() != this.player) {
                this.minecraftServer.warning("Player " + this.player.getName() + " just tried to change non-editable sign");
                this.sendPacket(new PacketPlayOutUpdateSign(tileentity.world, packetplayinupdatesign.a(), tileentitysign.lines)); // CraftBukkit
                return;
            }

            IChatBaseComponent[] aichatbasecomponent = packetplayinupdatesign.b();

            // CraftBukkit start
            Player player = this.server.getPlayer(this.player);
            String[] lines = new String[4];

            for (int i = 0; i < aichatbasecomponent.length; ++i) {
                // PandaSpigot start - cap line length - modified clients can send longer data than normal
                String line = aichatbasecomponent[i].c();
                if (line.length() > TileEntitySign.MAX_SIGN_LINE_LENGTH && TileEntitySign.MAX_SIGN_LINE_LENGTH > 0) {
                    int offset = line.codePoints().limit(TileEntitySign.MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                    if (line.length() > offset) {
                        line = line.substring(0, offset);
                    }
                }
                lines[i] = EnumChatFormat.a(line);
               // PandaSpigot end
            }

            BlockPosition a = packetplayinupdatesign.a();
            SignChangeEvent event = new SignChangeEvent(player.getWorld().getBlockAt(a.getX(), a.getY(), a.getZ()), this.server.getPlayer(this.player), lines);
            this.server.getPluginManager().callEvent(event);

            if (!event.isCancelled()) {
                System.arraycopy(org.bukkit.craftbukkit.block.CraftSign.sanitizeLines(event.getLines()), 0, tileentitysign.lines, 0, 4);
                tileentitysign.isEditable = false;
            }
            // CraftBukkit end

            tileentitysign.update();
            worldserver.notify(blockposition);
        }

    }

    public void a(PacketPlayInKeepAlive packetplayinkeepalive) {
        if (packetplayinkeepalive.a() == this.i) {
            int responseTime = (int) (this.d() - this.j);

            // Beanes - fix ping "interpolation" at first keep alive
            if (this.player.ping == 0 || !AzuriteConfig.playerPingInterpolation.getValue()) {
                this.player.ping = responseTime;
            } else {
                this.player.ping = (this.player.ping * 3 + responseTime) / 4;
            }
        }
    }

    private long d() {
        return System.nanoTime() / 1000000L;
    }

    public void a(PacketPlayInAbilities packetplayinabilities) {
        PlayerConnectionUtils.ensureMainThread(packetplayinabilities, this, this.player.u());
        // CraftBukkit start
        if (this.player.abilities.canFly && this.player.abilities.isFlying != packetplayinabilities.isFlying()) {
            PlayerToggleFlightEvent event = new PlayerToggleFlightEvent(this.server.getPlayer(this.player), packetplayinabilities.isFlying());
            this.server.getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                this.player.abilities.isFlying = packetplayinabilities.isFlying(); // Actually set the player's flying status
            } else {
                this.player.updateAbilities(); // Tell the player their ability was reverted
            }
        }
        // CraftBukkit end
    }

    public void a(PacketPlayInTabComplete packetplayintabcomplete) {
        PlayerConnectionUtils.ensureMainThread(packetplayintabcomplete, this, this.player.u());
        // CraftBukkit start
        if (chatSpamField.addAndGet(this, 10) > 500 && !this.minecraftServer.getPlayerList().isOp(this.player.getProfile())) {
            this.disconnect(LanguageConfig.disconnectSpam.getValue());
            return;
        }
        // CraftBukkit end
        List<String> arraylist = minecraftServer.tabCompleteCommand(this.player, packetplayintabcomplete.a(), packetplayintabcomplete.b()); // Vortex - Don't copy the list
        sendPacket(new PacketPlayOutTabComplete(arraylist.toArray(new String[0])));
    }

    public void a(PacketPlayInSettings packetplayinsettings) {
        PlayerConnectionUtils.ensureMainThread(packetplayinsettings, this, this.player.u());
        this.player.a(packetplayinsettings);
    }

    public void a(PacketPlayInCustomPayload packetplayincustompayload) {
        PlayerConnectionUtils.ensureMainThread(packetplayincustompayload, this, this.player.u());
        PacketDataSerializer pds = packetplayincustompayload.b();

        String tag = packetplayincustompayload.a();

        // Vortex start - Anticrash
        int capacity = pds.capacity();
        if (tag == null || tag.trim().isEmpty()) {
            disconnect("Invalid payload tag!");
            return;
        } else if (capacity > 8192 || capacity < 1) {
            disconnect("Invaid payload capacity! (" + capacity + ")");
            return;
        } else if (pds.refCnt() < 1) {
            disconnect("refCnt is lower than 1! (" + pds.refCnt() + ")");
            return;
        } else if (pds.readableBytes() > 8192) {
            disconnect("Too big packet! (" + pds.readableBytes() + ")");
            return;
        }
        // Vortex end

        // Vortex - use switch instead of "else if"
        switch (tag) {
            case "MC|BEdit": {
                PacketDataSerializer packetdataserializer = new PacketDataSerializer(Unpooled.wrappedBuffer(pds));

                try {
                    ItemStack itemstack = packetdataserializer.i();
                    if (itemstack == null) {
                        return;
                    }

                    if (!ItemBookAndQuill.b(itemstack.getTag())) {
                        throw new IOException("Invalid book tag!");
                    }

                    ItemStack itemstack1 = this.player.inventory.getItemInHand();
                    if (itemstack1 != null && itemstack.getItem() == Items.WRITABLE_BOOK && itemstack.getItem() == itemstack1.getItem()) {
                        ItemStack newBook = itemstack1.cloneItemStack();
                        if (!newBook.hasTag()) {
                            newBook.setTag(new NBTTagCompound());
                        }
                        newBook.getTag().set("pages", itemstack.getTag().getList("pages", 8));
                    }

                } catch (Exception exception) {
                    PlayerConnection.c.error("Couldn't handle book info", exception);
                    this.disconnect("Invalid book data!"); // CraftBukkit
                    return;
                }
                break;
            }

            case "MC|BSign": {
                PacketDataSerializer packetdataserializer = new PacketDataSerializer(Unpooled.wrappedBuffer(pds));

                try {
                    ItemStack itemstack = packetdataserializer.i();
                    if (itemstack == null) {
                        return;
                    }
                    if (!ItemWrittenBook.b(itemstack.getTag())) {
                        throw new IOException("Invalid book tag!");
                    }

                    ItemStack itemstack1 = this.player.inventory.getItemInHand();
                    if (itemstack1 != null) {
                        if (itemstack.getItem() == Items.WRITTEN_BOOK && itemstack1.getItem() == Items.WRITABLE_BOOK) {
                            ItemStack newBook = itemstack1.cloneItemStack();
                            NBTTagCompound tag1;
                            if (!newBook.hasTag()) {
                                newBook.setTag((tag1 = new NBTTagCompound()));
                            } else {
                                tag1 = newBook.getTag();
                            }
                            tag1.set("author", new NBTTagString(this.player.getName()));
                            tag1.set("title", new NBTTagString(itemstack.getTag().getString("title")));
                            tag1.set("pages", itemstack.getTag().getList("pages", 8));
                            newBook.setItem(Items.WRITTEN_BOOK);
                            CraftEventFactory.handleEditBookEvent(player, newBook); // CraftBukkit
                        }
                    }
                } catch (Exception exception1) {
                    PlayerConnection.c.error("Couldn't sign book", exception1);
                    this.disconnect("Invalid book data!"); // CraftBukkit
                    return;
                }
                break;
            }

            case "MC|TrSel": {
                try {
                    Container container = this.player.activeContainer;
                    if (container instanceof ContainerMerchant) {
                        ((ContainerMerchant) container).d(pds.readInt());
                    }
                } catch (Exception exception2) {
                    PlayerConnection.c.error("Couldn't select trade", exception2);
                    this.disconnect("Invalid trade data!"); // CraftBukkit
                    return;
                }
                break;
            }

            case "MC|AdvCdm": {
                if (!this.minecraftServer.getEnableCommandBlock()) {
                    this.player.sendMessage(new ChatMessage("advMode.notEnabled"));
                } else if (this.player.getBukkitEntity().isOp() && this.player.abilities.canInstantlyBuild) {
                    try {
                        byte b0 = pds.readByte();
                        CommandBlockListenerAbstract commandblocklistenerabstract = null;

                        if (b0 == 0) {
                            TileEntity tileentity = this.player.world.getTileEntity(new BlockPosition(pds.readInt(), pds.readInt(), pds.readInt()));

                            if (tileentity instanceof TileEntityCommand) {
                                commandblocklistenerabstract = ((TileEntityCommand) tileentity).getCommandBlock();
                            }
                        } else if (b0 == 1) {
                            Entity entity = this.player.world.a(pds.readInt());

                            if (entity instanceof EntityMinecartCommandBlock) {
                                commandblocklistenerabstract = ((EntityMinecartCommandBlock) entity).getCommandBlock();
                            }
                        }

                        String s = pds.c(pds.readableBytes());
                        boolean flag = pds.readBoolean();

                        if (commandblocklistenerabstract != null) {
                            commandblocklistenerabstract.setCommand(s);
                            commandblocklistenerabstract.a(flag);
                            if (!flag) {
                                commandblocklistenerabstract.b((IChatBaseComponent) null);
                            }

                            commandblocklistenerabstract.h();
                            this.player.sendMessage(new ChatMessage("advMode.setCommand.success", s));
                        }
                    } catch (Exception exception3) {
                        PlayerConnection.c.error("Couldn't set command block", exception3);
                        this.disconnect("Invalid CommandBlock data!"); // CraftBukkit
                        return;
                    }
                } else {
                    this.player.sendMessage(new ChatMessage("advMode.notAllowed"));
                }

                break;
            }

            case "MC|Beacon": {

                if (this.player.activeContainer instanceof ContainerBeacon) {
                    try {
                        ContainerBeacon containerbeacon = (ContainerBeacon) this.player.activeContainer;
                        Slot slot = containerbeacon.getSlot(0);

                        if (slot.hasItem()) {
                            slot.a(1);
                            IInventory iinventory = containerbeacon.e();

                            iinventory.b(1, pds.readInt());
                            iinventory.b(2, pds.readInt());
                            iinventory.update();
                        }
                    } catch (Exception exception4) {
                        PlayerConnection.c.error("Couldn't set beacon", exception4);
                        this.disconnect("Invalid beacon data!"); // CraftBukkit
                        return;
                    }
                }

                break;
            }

            case "MC|ItemName": {

                if (player.activeContainer instanceof ContainerAnvil) {
                    ContainerAnvil containeranvil = (ContainerAnvil) this.player.activeContainer;

                    if (pds.readableBytes() >= 1) {
                        String s1 = SharedConstants.a(pds.c(32767));

                        if (s1.length() <= 30) {
                            containeranvil.a(s1);
                        }
                    } else {
                        containeranvil.a("");
                    }
                }

                break;
            }

            case "REGISTER": {
                String[] channels = pds.toString(Charsets.UTF_8).split("\0");
                if (channels.length > 124) {
                    disconnect("Too many channels"); // Vortex - Anti channel register spam crash
                    return;
                }
                for (String channel : channels) {
                    getPlayer().addChannel(channel);
                }
                break;
            }

            case "UNREGISTER": {
                String[] channels = pds.toString(Charsets.UTF_8).split("\0");

                if (channels.length > 124) {
                    disconnect("Too many channels"); // Vortex - Anti channel register spam crash
                    return;
                }

                for (String channel : channels) {
                    getPlayer().removeChannel(channel);
                }
                break;
            }

            default: {
                byte[] data = new byte[pds.readableBytes()];
                pds.readBytes(data);
                server.getMessenger().dispatchIncomingMessage(player.getBukkitEntity(), tag, data);
                break;
            }

        }

        pds.release();
    }

    // CraftBukkit start - Add "isDisconnected" method
    public boolean isDisconnected() { // Spigot
        return !this.player.joining && !this.networkManager.channel.config().isAutoRead();
    }

    static class SyntheticClass_1 {

        static final int[] a;
        static final int[] b;
        static final int[] c = new int[PacketPlayInClientCommand.EnumClientCommand.values().length];

        static {
            try {
                SyntheticClass_1.c[PacketPlayInClientCommand.EnumClientCommand.PERFORM_RESPAWN
                        .ordinal()] = 1;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.c[PacketPlayInClientCommand.EnumClientCommand.REQUEST_STATS
                        .ordinal()] = 2;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.c[PacketPlayInClientCommand.EnumClientCommand.OPEN_INVENTORY_ACHIEVEMENT
                        .ordinal()] = 3;
            } catch (NoSuchFieldError ignored) {
            }

            b = new int[PacketPlayInEntityAction.EnumPlayerAction.values().length];

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.START_SNEAKING
                        .ordinal()] = 1;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.STOP_SNEAKING
                        .ordinal()] = 2;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.START_SPRINTING
                        .ordinal()] = 3;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.STOP_SPRINTING
                        .ordinal()] = 4;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.STOP_SLEEPING
                        .ordinal()] = 5;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.RIDING_JUMP
                        .ordinal()] = 6;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.b[PacketPlayInEntityAction.EnumPlayerAction.OPEN_INVENTORY
                        .ordinal()] = 7;
            } catch (NoSuchFieldError ignored) {

            }

            a = new int[PacketPlayInBlockDig.EnumPlayerDigType.values().length];

            try {
                SyntheticClass_1.a[PacketPlayInBlockDig.EnumPlayerDigType.DROP_ITEM.ordinal()] = 1;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.a[PacketPlayInBlockDig.EnumPlayerDigType.DROP_ALL_ITEMS
                        .ordinal()] = 2;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.a[PacketPlayInBlockDig.EnumPlayerDigType.RELEASE_USE_ITEM
                        .ordinal()] = 3;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.a[PacketPlayInBlockDig.EnumPlayerDigType.START_DESTROY_BLOCK
                        .ordinal()] = 4;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.a[PacketPlayInBlockDig.EnumPlayerDigType.ABORT_DESTROY_BLOCK
                        .ordinal()] = 5;
            } catch (NoSuchFieldError ignored) {

            }

            try {
                SyntheticClass_1.a[PacketPlayInBlockDig.EnumPlayerDigType.STOP_DESTROY_BLOCK
                        .ordinal()] = 6;
            } catch (NoSuchFieldError ignored) {

            }

        }
    }

}
