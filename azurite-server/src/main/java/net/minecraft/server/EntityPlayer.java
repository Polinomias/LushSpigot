package net.minecraft.server;

import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.EntityTrackerLinkedList;
import dev.azurite.spigot.utils.CC;
import dev.azurite.spigot.utils.FixHealth;
import dev.azurite.spigot.utils.InterpolationData;
import io.netty.buffer.Unpooled;
import org.bukkit.Bukkit;
import org.bukkit.WeatherType;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityAnimationEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.*;

public class EntityPlayer extends EntityHuman implements ICrafting {

    // Beanes - compensated ticks
    private static final int MAXIMUM_COMPENSATED_TICKS = 3; // To prevent abuse, only allow compensation for 3 ticks
    private static final int PING_COMPENSATION_LENIENCY = 25;
    public final MinecraftServer server;
    public final PlayerInteractManager playerInteractManager;
    public final List<ChunkCoordIntPair> chunkCoordIntPairQueue = new ArrayList<>();
    //public final List<Integer> removeQueue = Lists.newLinkedList(); Vortex - Useless
    private final ServerStatisticManager bK;
    // Azurite - Fix ghost items
    private final Deque<ItemStack> useItemQueue = new ArrayDeque<>();
    public String locale = "en_US"; // Spigot
    public PlayerConnection playerConnection;
    public double d;
    public double e;
    public int lastSentExp = -99999999;
    public int invulnerableTicks = AzuriteConfig.invulnerableTicks.getValue();
    public boolean g;
    public int ping;
    public boolean viewingCredits;
    public String displayName;
    public IChatBaseComponent listName;
    public org.bukkit.Location compassTarget;
    public int newExp = 0;
    public int newLevel = 0;
    public int newTotalExp = 0;
    public boolean keepLevel = false;
    public double maxHealthCache;
    public boolean joining = true;
    // CraftBukkit end
    // Spigot start
    public boolean collidesWithEntities = true;
    public int viewDistance; // PaperSpigot - Player view distance API
    public transient long lastActivity = System.currentTimeMillis();
    // CraftBukkit start - Add per-player time and weather.
    public long timeOffset = 0;
    public boolean relativeTime = true;
    public WeatherType weather = null;
    public int playerMapX;
    public int playerMapZ;
    // Azurite - backpack fix
    public boolean inventoryOpen;
    // Beanes - drop item fix
    public int expectingItemUseTicksExpire;
    public boolean expectingItemUse;
    // Beanes - don't send useless time updates
    public long lastSentPlayerTime = Long.MIN_VALUE;
    // Beanes - since liquid ticks
    public int sinceLiquidTicks = 0;
    // Beanes - toggleable magic crits & normal crits for players
    public boolean serverCriticalSelf = true;
    public boolean serverCriticalEnemy = true;
    public boolean serverCriticalOther = true;
    public boolean serverMagicCriticalSelf = true;
    public boolean serverMagicCriticalEnemy = true;
    public boolean serverMagicCriticalOther = true;
    // Beanes - interpolation data
    public InterpolationData interpolationData;
    // CraftBukkit start
    private boolean bS = true;
    private float bL = Float.MIN_VALUE;
    private float lastHealth = -1.0E8F;
    private int lastFood = -99999999;
    private float lastSaturation = -1.0E8F;
    private EntityHuman.EnumChatVisibility bR;
    private long bT = System.currentTimeMillis();
    // CraftBukkit end
    private Entity bU = null;
    private int containerCounter;
    private int containerUpdateDelay; // PaperSpigot
    // Vortex End
    private float pluginRainPosition;
    // Spigot end
    private float pluginRainPositionPrevious;
    private boolean queuedRelease = false;
    // Beanes - cps penalty cap
    private int swings = 0;
    private int attacks = 0;
    private int ticks = 0;
    private int penaltyTicks = 0;
    // Beanes - creation time
    public long createdAt = MinecraftServer.currentTick;
    // Beanes - ping balance to use compensated potions
    private int fiftyPingBalance = 0;
    // Beanes - instant reference to tracker queue
    public EntityTrackerLinkedList[] trackerQueueRef = null;
    // Beanes - toggle for easier arrows
    public boolean easierArrows = true;

    public EntityPlayer(MinecraftServer minecraftserver, WorldServer worldserver, GameProfile gameprofile, PlayerInteractManager playerinteractmanager) {
        super(worldserver, gameprofile);
        viewDistance = world.spigotConfig.viewDistance; // PaperSpigot - Player view distance API
        playerinteractmanager.player = this;
        playerInteractManager = playerinteractmanager;

        BlockPosition blockposition = worldserver.getSpawn();
        if (!worldserver.worldProvider.o() && worldserver.getWorldData().getGameType() != WorldSettings.EnumGamemode.ADVENTURE) {
            int i = Math.max(5, minecraftserver.getSpawnProtection() - 6);
            int j = MathHelper.floor(worldserver.getWorldBorder().b(blockposition.getX(), blockposition.getZ()));
            if (j < i)
                i = j;
            if (j <= 1)
                i = 1;
            blockposition = worldserver.r(blockposition.a(random.nextInt(i * 2) - i, 0, random.nextInt(i * 2) - i));
        }

        server = minecraftserver;
        bK = minecraftserver.getPlayerList().a((EntityHuman) this);
        S = 0.0F;

        setPositionRotation(blockposition, 0.0F, 0.0F);
        while (!worldserver.getCubes(this, getBoundingBox()).isEmpty() && locY < 255.0D)
            setPosition(locX, locY + 1.0D, locZ);

        displayName = getName();
        maxHealthCache = getMaxHealth();

        this.interpolationData = new InterpolationData(this.locX, this.locY, this.locZ);
    }

    @Override
    public boolean ad() {
        return this.collidesWithEntities && super.ad(); // (first !this.isDead near bottom of EntityLiving)
    }

    public int getPing() {
        return ping;
    }

    @Override
    public boolean ae() {
        return this.collidesWithEntities && super.ae(); // (second !this.isDead near bottom of EntityLiving)
    }

    public void a(NBTTagCompound nbttagcompound) {
        super.a(nbttagcompound);
        if (nbttagcompound.hasKeyOfType("playerGameType", 99)) {
            if (MinecraftServer.getServer().getForceGamemode()) {
                this.playerInteractManager.setGameMode(MinecraftServer.getServer().getGamemode());
            } else {
                this.playerInteractManager.setGameMode(WorldSettings.EnumGamemode.getById(nbttagcompound.getInt("playerGameType")));
            }
        }

        this.getBukkitEntity().readExtraData(nbttagcompound); // CraftBukkit
    }

    public void b(NBTTagCompound nbttagcompound) {
        super.b(nbttagcompound);
        nbttagcompound.setInt("playerGameType", this.playerInteractManager.getGameMode().getId());

        this.getBukkitEntity().setExtraData(nbttagcompound); // CraftBukkit
    }

    // CraftBukkit start - World fallback code, either respawn location or global spawn
    public void spawnIn(World world) {
        super.spawnIn(world);
        if (world == null) {
            this.dead = false;
            BlockPosition position = null;
            if (this.spawnWorld != null && !this.spawnWorld.isEmpty()) {
                CraftWorld cworld = (CraftWorld) Bukkit.getServer().getWorld(this.spawnWorld);
                if (cworld != null && getBed() != null) {
                    world = cworld.getHandle();
                    position = EntityHuman.getBed(cworld.getHandle(), getBed(), false);
                }
            }
            if (world == null || position == null) {
                world = ((CraftWorld) Bukkit.getServer().getWorlds().get(0)).getHandle();
                position = world.getSpawn();
            }
            this.world = world;
            setPosition(position.getX() + 0.5D, position.getY(), position.getZ() + 0.5D);
        }
        this.dimension = ((WorldServer) this.world).dimension;
        this.playerInteractManager.a((WorldServer) world);
    }

    public void levelDown(int i) {
        super.levelDown(i);
        this.lastSentExp = -1;
    }

    public void enchantDone(int i) {
        super.enchantDone(i);
        this.lastSentExp = -1;
    }

    public void syncInventory() {
        this.activeContainer.addSlotListener(this);
    }

    public void t_() {
        // CraftBukkit start
        if (this.joining) {
            this.joining = false;
        }

        // CraftBukkit end
        this.playerInteractManager.a();
        --this.invulnerableTicks;

        if (this.noDamageTicks > 0) {
            --this.noDamageTicks;
        }

        if (this.noDamageTicksArrow > 0) {
            --this.noDamageTicksArrow; // Azurite
        }

        // PaperSpigot start - Configurable container update tick rate
        if (--containerUpdateDelay <= 0) {
            this.activeContainer.b();
            containerUpdateDelay = world.paperSpigotConfig.containerUpdateTickRate;
        }
        // PaperSpigot end
        if (!this.activeContainer.a(this)) {
            this.closeInventory();
            this.activeContainer = this.defaultContainer;
        }

        if (!this.chunkCoordIntPairQueue.isEmpty()) {
            int limit = Math.min(this.chunkCoordIntPairQueue.size(), world.spigotConfig.maxBulkChunk);

            if (limit > 0) {
                List<Chunk> chunksToSend = new ArrayList<>(limit);
                Iterator<ChunkCoordIntPair> chunkQueueIterator = this.chunkCoordIntPairQueue.iterator();

                while (chunkQueueIterator.hasNext() && chunksToSend.size() <= limit) { // Spigot
                    ChunkCoordIntPair chunkcoordintpair = chunkQueueIterator.next();

                    if (chunkcoordintpair != null) {
                        if (world.isValidLocation(chunkcoordintpair.x << 4, chunkcoordintpair.z << 4)) {
                            Chunk chunk = world.getChunkIfLoaded(chunkcoordintpair.x, chunkcoordintpair.z);

                            if (chunk != null && chunk.isReady()) {
                                chunksToSend.add(chunk);
                                chunkQueueIterator.remove();
                            }
                        }
                    } else {
                        chunkQueueIterator.remove();
                    }
                }

                if (!chunksToSend.isEmpty()) {
                    if (chunksToSend.size() == 1) {
                        this.playerConnection.sendPacket(new PacketPlayOutMapChunk(chunksToSend.get(0), true, '\uffff'));
                    } else {
                        this.playerConnection.sendPacket(new PacketPlayOutMapChunkBulk(chunksToSend));
                    }

                    for (Chunk c : chunksToSend) {
                        for (TileEntity tile : c.tileEntities.values()) {
                            this.a(tile);
                        }
                    }
                }
            }
        }

        Entity entity = this.C();

        if (entity != this) {
            if (!entity.isAlive()) {
                this.setSpectatorTarget(this);
            } else {
                this.setLocation(entity.locX, entity.locY, entity.locZ, entity.yaw, entity.pitch);
                this.server.getPlayerList().d(this);
                if (this.isSneaking()) {
                    this.setSpectatorTarget(this);
                }
            }
        }

        // Beanes - lava ticks
        if (this.inLava || this.inWater) {
            this.sinceLiquidTicks = 0;
        } else {
            this.sinceLiquidTicks++;
        }

        // Beanes - interpolation
        this.interpolationData.tick();
    }

    public void l() {
        try {
            super.t_();

            for (int i = 0; i < this.inventory.getSize(); ++i) {
                ItemStack itemstack = this.inventory.getItem(i);

                if (itemstack != null && itemstack.getItem().f()) {
                    Packet<?> packet = ((ItemWorldMapBase) itemstack.getItem()).c(itemstack, this.world, this);

                    if (packet != null) {
                        this.playerConnection.sendPacket(packet);
                    }
                }
            }

            // Beanes - packet reduce
            this.updateHealthAndFood();

            if (this.getHealth() + this.getAbsorptionHearts() != this.bL) {
                this.bL = this.getHealth() + this.getAbsorptionHearts();
                for (ScoreboardObjective scoreboardObjective : getScoreboard().getObjectivesForCriteria(IScoreboardCriteria.g)) {
                    this.getScoreboard().getPlayerScoreForObjective(this.getName(), scoreboardObjective).updateForList(Arrays.asList(new EntityHuman[]{this}));
                }
                // CraftBukkit - Update ALL the scores!
                this.world.getServer().getScoreboardManager().updateAllScoresForList(IScoreboardCriteria.g, this.getName(), com.google.common.collect.ImmutableList.of(this));
            }
            // CraftBukkit start - Force max health updates
            if (this.maxHealthCache != this.getMaxHealth()) {
                this.getBukkitEntity().updateScaledHealth();
            }
            // CraftBukkit end

            if (this.expTotal != this.lastSentExp) {
                this.lastSentExp = this.expTotal;
                this.playerConnection.sendPacket(new PacketPlayOutExperience(this.exp, this.expTotal, this.expLevel));
            }

            if (AzuriteConfig.trackPlayerStatistics.getValue() && this.ticksLived % 20 * 5 == 0 && !this.getStatisticManager().hasAchievement(AchievementList.L)) {
                this.i_();
            }

            // CraftBukkit start - initialize oldLevel and fire PlayerLevelChangeEvent
            if (this.oldLevel == -1) {
                this.oldLevel = this.expLevel;
            }

            if (this.oldLevel != this.expLevel) {
                CraftEventFactory.callPlayerLevelChangeEvent(this.world.getServer().getPlayer(this), this.oldLevel, this.expLevel);
                this.oldLevel = this.expLevel;
            }
            // CraftBukkit end
        } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.a(throwable, "Ticking player");
            CrashReportSystemDetails crashreportsystemdetails = crashreport.a("Player being ticked");

            this.appendEntityCrashDetails(crashreportsystemdetails);
            throw new ReportedException(crashreport);
        }
    }

    protected void i_() {
        BiomeBase biomebase = this.world.getBiome(new BlockPosition(MathHelper.floor(this.locX), 0, MathHelper.floor(this.locZ)));
        String s = biomebase.ah;
        AchievementSet achievementset = this.getStatisticManager().b((Statistic) AchievementList.L);

        if (achievementset == null) {
            achievementset = this.getStatisticManager().a(AchievementList.L, new AchievementSet());
        }

        achievementset.add(s);
        if (this.getStatisticManager().b(AchievementList.L) && achievementset.size() >= BiomeBase.n.size()) {
            Set<BiomeBase> hashset = Sets.newHashSet(BiomeBase.n);

            for (String s1 : achievementset) {
                hashset.removeIf(biomebase1 -> biomebase1.ah.equals(s1));

                if (hashset.isEmpty()) {
                    break;
                }
            }

            if (hashset.isEmpty()) {
                this.b(AchievementList.L);
            }
        }
    }

    public void die(DamageSource damagesource) {
        if (this.dead)
            return;

        List<org.bukkit.inventory.ItemStack> loot = new ArrayList<>();
        boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory");
        if (!keepInventory) {
            int i;
            for (i = 0; i < this.inventory.items.length; i++) {
                if (this.inventory.items[i] != null)
                    loot.add(CraftItemStack.asCraftMirror(this.inventory.items[i]));
            }
            for (i = 0; i < this.inventory.armor.length; i++) {
                if (this.inventory.armor[i] != null)
                    loot.add(CraftItemStack.asCraftMirror(this.inventory.armor[i]));
            }
        }

        IChatBaseComponent chatmessage = damagesource == DamageSource.GENERIC ? damagesource.getLocalizedDeathMessage(this) : this.bs().b(); // CraftBukkit
        String deathmessage = chatmessage.c();
        PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, loot, deathmessage, keepInventory);

        closeInventory();
        bs().g();
        this.b(StatisticList.y);
        this.a(StatisticList.h);

        String deathMessage = event.getDeathMessage();
        if (deathMessage != null && !deathMessage.isEmpty() && this.world.getGameRules().getBoolean("showDeathMessages"))
            if (deathMessage.equals(deathmessage)) {
                this.server.getPlayerList().sendMessage(chatmessage);
            } else {
                this.server.getPlayerList().sendMessage(CraftChatMessage.fromString(deathMessage));
            }

        if (!event.getKeepInventory()) {
            int i;
            for (i = 0; i < this.inventory.items.length; i++)
                this.inventory.setItem(i, null);
            for (i = 0; i < this.inventory.armor.length; i++)
                this.inventory.player.setEquipment(i, null);
        }

        setSpectatorTarget(this);

        for (ScoreboardScore scoreboardScore : this.world.getServer().getScoreboardManager().getScoreboardScores(IScoreboardCriteria.d, getName(), new ArrayList<>()))
            scoreboardScore.incrementScore();

        EntityLiving entityliving = bt();
        if (entityliving != null) {
            EntityTypes.MonsterEggInfo entitytypes_monsteregginfo = EntityTypes.eggInfo.get(EntityTypes.a(entityliving));
            if (entitytypes_monsteregginfo != null) {
                this.b(entitytypes_monsteregginfo.e);
            }
            entityliving.b(this, this.aW);
        }

        CraftPlayer entity = getBukkitEntity();

        if (entity.isOnline() && AzuriteConfig.autoRespawnPlayer.getValue()) {
            this.playerConnection.forceRespawn(this);
        }
    }

    public boolean damageEntity(DamageSource damagesource, float f) {
        if (isInvulnerable(damagesource))
            return false;
        boolean flag = cr() && "fall".equals(damagesource.translationIndex);
        if (!flag && invulnerableTicks > 0 && damagesource != DamageSource.OUT_OF_WORLD)
            return false;
        if (damagesource instanceof EntityDamageSource && !damagesource.isExplosion()) {  // Vortex - optimize explosion player damage
            Entity entity = damagesource.getEntity();
            if (entity instanceof EntityHuman && !a((EntityHuman) entity))
                return false;
            if (entity instanceof EntityArrow) {
                EntityArrow entityarrow = (EntityArrow) entity;
                if (entityarrow.shooter instanceof EntityHuman && !a((EntityHuman) entityarrow.shooter))
                    return false;
            }
        }
        return super.damageEntity(damagesource, f);
    }

    public boolean a(EntityHuman entityhuman) {
        return this.cr() && super.a(entityhuman);
    }

    private boolean cr() {
        // CraftBukkit - this.server.getPvP() -> this.world.pvpMode
        return this.world.pvpMode;
    }

    public void c(int i) {
        boolean endPortal = (this.dimension == 1 && i == 1);
        if (endPortal) {
            this.b(AchievementList.D);
            if (!world.paperSpigotConfig.disableEndCredits) {
                world.kill(this);
                viewingCredits = true;
                playerConnection.sendPacket(new PacketPlayOutGameStateChange(4, 0.0F));
            }
        } else {
            if (this.dimension == 0 && i == 1) {
                this.b(AchievementList.C);
            } else {
                this.b(AchievementList.y);
            }
        }
        if (!endPortal || world.paperSpigotConfig.disableEndCredits) {
            PlayerTeleportEvent.TeleportCause cause = (endPortal || this.dimension == 1 || i == 1) ? PlayerTeleportEvent.TeleportCause.END_PORTAL : PlayerTeleportEvent.TeleportCause.NETHER_PORTAL;
            server.getPlayerList().changeDimension(this, i, cause);
            lastSentExp = -1;
            lastHealth = -1.0F;
            lastFood = -1;
        }
    }

    public boolean a(EntityPlayer entityplayer) {
        return entityplayer.isSpectator() ? this.C() == this : (!this.isSpectator() && super.a(entityplayer));
    }

    public void a(TileEntity tileentity) {
        if (tileentity != null) {
            Packet<?> packet = tileentity.getUpdatePacket();

            if (packet != null) {
                this.playerConnection.sendPacket(packet);
            }
        }

    }

    public void receive(Entity entity, int i) {
        super.receive(entity, i);
        this.activeContainer.b();
    }

    public EntityHuman.EnumBedResult a(BlockPosition blockposition) {
        EntityHuman.EnumBedResult entityhuman_enumbedresult = super.a(blockposition);

        if (entityhuman_enumbedresult == EntityHuman.EnumBedResult.OK) {
            PacketPlayOutBed packetplayoutbed = new PacketPlayOutBed(this, blockposition);

            this.u().getTracker().a(this, packetplayoutbed);
            this.playerConnection.a(this.locX, this.locY, this.locZ, this.yaw, this.pitch);
            this.playerConnection.sendPacket(packetplayoutbed);
        }

        return entityhuman_enumbedresult;
    }

    public void a(boolean flag, boolean flag1, boolean flag2) {
        if (!this.sleeping) return; // CraftBukkit - Can't leave bed if not in one!
        if (this.isSleeping()) {
            // Wake-up animation
            this.u().getTracker().sendPacketToEntity(this, new PacketPlayOutAnimation(this, 2));
        }

        super.a(flag, flag1, flag2);
        if (this.playerConnection != null) {
            this.playerConnection.a(this.locX, this.locY, this.locZ, this.yaw, this.pitch);
        }

    }

    public void mount(Entity entity) {
        Entity entity1 = this.vehicle;

        super.mount(entity);
        if (this.vehicle != entity1) { // CraftBukkit
            this.playerConnection.sendPacket(new PacketPlayOutAttachEntity(0, this, this.vehicle));
            this.playerConnection.a(this.locX, this.locY, this.locZ, this.yaw, this.pitch);
            // MineHQ start - Beanes - this only sends attributes when needed (when you mount the entity)
            if (this.vehicle instanceof EntityLiving) {
                AttributeMapServer attributemapserver = (AttributeMapServer) ((EntityLiving) this.vehicle).getAttributeMap();
                Collection<AttributeInstance> collection = attributemapserver.getUsefulAttributes(this.vehicle instanceof EntityHorse);
                if (!collection.isEmpty()) {
                    if (!AzuriteConfig.horseHealthUpdates.getValue() || !(vehicle instanceof EntityHorse)) {
                        PacketPlayOutEntityMetadata metadata = new PacketPlayOutEntityMetadata();
                        metadata.a = this.vehicle.getId();
                        List<DataWatcher.WatchableObject> objects = new ArrayList<>(1);
                        objects.add(new DataWatcher.WatchableObject(3, 6, ((EntityLiving) vehicle).getHealth()));

                        metadata.b = objects;

                        this.playerConnection.sendPacket(metadata);
                    }

                    this.playerConnection.sendPacket(new PacketPlayOutUpdateAttributes(this.vehicle.getId(), collection));
                }
            }
            // MineHQ end
        }

    }

    protected void a(double d0, boolean flag, Block block, BlockPosition blockposition) {
    }

    public void a(double d0, boolean flag) {
        int i = MathHelper.floor(locX), j = MathHelper.floor(locY - 0.20000000298023224D), k = MathHelper.floor(locZ);

        IBlockData iblockdata = world.getType(i, j, k);

        if (iblockdata.getBlock().getMaterial() == Material.AIR) {
            IBlockData down = world.getType(i, j - 1, k);
            Block block = down.getBlock();
            if (block instanceof BlockFence || block instanceof BlockCobbleWall || block instanceof BlockFenceGate) {
                j--;
                iblockdata = down;
            }
        }

        Block block = iblockdata.getBlock();

        if (AzuriteConfig.footstepParticles.getValue() && fallDistance > 3.0F && flag) {
            float f = MathHelper.f(fallDistance - 3.0F);
            if (block.getMaterial() != Material.AIR) {
                double d1 = Math.min(0.2F + f / 15.0F, 10.0F);
                if (d1 > 2.5D)
                    d1 = 2.5D;
                ((WorldServer) world).sendParticles(this, EnumParticle.BLOCK_DUST, false, locX, locY, locZ, (int) (150D * d1), 0, 0, 0, 0.15000000596046448D, Block.getCombinedId(iblockdata));
            }
        }

        super.a(d0, flag, block, new BlockPosition(i, j, k));
    }

    public void openSign(TileEntitySign tileentitysign) {
        tileentitysign.a(this);
        this.playerConnection.sendPacket(new PacketPlayOutOpenSignEditor(tileentitysign.getPosition()));
    }

    public int nextContainerCounter() { // CraftBukkit - private void -> public int
        this.containerCounter = this.containerCounter % 100 + 1;
        return containerCounter; // CraftBukkit
    }

    public void openTileEntity(ITileEntityContainer itileentitycontainer) {
        // CraftBukkit start - Inventory open hook
        Container container = CraftEventFactory.callInventoryOpenEvent(this, itileentitycontainer.createContainer(this.inventory, this));
        if (container == null) {
            return;
        }
        // CraftBukkit end
        this.nextContainerCounter();
        this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(this.containerCounter, itileentitycontainer.getContainerName(), itileentitycontainer.getScoreboardDisplayName()));
        this.activeContainer = container; // CraftBukkit
        this.activeContainer.windowId = this.containerCounter;
        this.activeContainer.addSlotListener(this);
    }

    public void openContainer(IInventory iinventory) {
        // CraftBukkit start - Inventory open hook
        // Copied from below
        boolean cancelled = false;
        if (iinventory instanceof ITileInventory) {
            ITileInventory itileinventory = (ITileInventory) iinventory;
            cancelled = itileinventory.r_() && !this.a(itileinventory.i()) && !this.isSpectator();
        }

        Container container;
        if (iinventory instanceof ITileEntityContainer) {
            container = ((ITileEntityContainer) iinventory).createContainer(this.inventory, this);
        } else {
            container = new ContainerChest(this.inventory, iinventory, this);
        }
        container = CraftEventFactory.callInventoryOpenEvent(this, container, cancelled);
        if (container == null && !cancelled) { // Let pre-cancelled events fall through
            iinventory.closeContainer(this);
            return;
        }
        // CraftBukkit end


        if (this.activeContainer != this.defaultContainer) {
            this.closeInventory();
        }

        if (iinventory instanceof ITileInventory) {
            ITileInventory itileinventory = (ITileInventory) iinventory;

            if (itileinventory.r_() && !this.a(itileinventory.i()) && !this.isSpectator() && container == null) { // CraftBukkit - allow plugins to uncancel the lock
                this.playerConnection.sendPacket(new PacketPlayOutChat(new ChatMessage("container.isLocked", iinventory.getScoreboardDisplayName()), (byte) 2));
                this.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect("random.door_close", this.locX, this.locY, this.locZ, 1.0F, 1.0F));

                iinventory.closeContainer(this); // CraftBukkit
                return;
            }
        }

        // Beanes - update slots to latest
        // Without this you get
        // - Window items
        // - Set slot (removed with this patch)
        // even though the window items cover everything
        if (container != null) {
            container.updateSlotsToLatest();
        }

        this.nextContainerCounter();
        // CraftBukkit
        if (iinventory instanceof ITileEntityContainer) {
            this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(this.containerCounter, ((ITileEntityContainer) iinventory).getContainerName(), iinventory.getScoreboardDisplayName(), iinventory.getSize()));
        } else {
            this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(this.containerCounter, "minecraft:container", iinventory.getScoreboardDisplayName(), iinventory.getSize()));
        }
        this.activeContainer = container; // CraftBukkit

        if (activeContainer != null) {
            this.activeContainer.windowId = this.containerCounter;
            this.activeContainer.addSlotListener(this);
        }
    }
    // CraftBukkit end

    public void openTrade(IMerchant imerchant) {
        // CraftBukkit start - Inventory open hook
        Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerMerchant(this.inventory, imerchant, this.world));
        if (container == null) {
            return;
        }
        // CraftBukkit end
        this.nextContainerCounter();
        this.activeContainer = container; // CraftBukkit
        this.activeContainer.windowId = this.containerCounter;
        this.activeContainer.addSlotListener(this);
        InventoryMerchant inventorymerchant = ((ContainerMerchant) this.activeContainer).e();
        IChatBaseComponent ichatbasecomponent = imerchant.getScoreboardDisplayName();

        this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(this.containerCounter, "minecraft:villager", ichatbasecomponent, inventorymerchant.getSize()));
        MerchantRecipeList merchantrecipelist = imerchant.getOffers(this);

        if (merchantrecipelist != null) {
            PacketDataSerializer packetdataserializer = new PacketDataSerializer(Unpooled.buffer());

            packetdataserializer.writeInt(this.containerCounter);
            merchantrecipelist.a(packetdataserializer);
            this.playerConnection.sendPacket(new PacketPlayOutCustomPayload("MC|TrList", packetdataserializer));
        }

    }

    public void openHorseInventory(EntityHorse entityhorse, IInventory iinventory) {
        // CraftBukkit start - Inventory open hook
        Container container = CraftEventFactory.callInventoryOpenEvent(this, new ContainerHorse(this.inventory, iinventory, entityhorse, this));
        if (container == null) {
            iinventory.closeContainer(this);
            return;
        }
        // CraftBukkit end
        if (this.activeContainer != this.defaultContainer) {
            this.closeInventory();
        }

        this.nextContainerCounter();
        this.playerConnection.sendPacket(new PacketPlayOutOpenWindow(this.containerCounter, "EntityHorse", iinventory.getScoreboardDisplayName(), iinventory.getSize(), entityhorse.getId()));
        this.activeContainer = container;
        this.activeContainer.windowId = this.containerCounter;
        this.activeContainer.addSlotListener(this);
    }

    public void openBook(ItemStack itemstack) {
        Item item = itemstack.getItem();

        if (item == Items.WRITTEN_BOOK) {
            this.playerConnection.sendPacket(new PacketPlayOutCustomPayload("MC|BOpen", new PacketDataSerializer(Unpooled.buffer())));
        }

    }

    public void a(Container container, int i, ItemStack itemstack) {
        if (!(container.getSlot(i) instanceof SlotResult)) {
            if (!this.g) {
                this.playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, i, itemstack));
            }
        }
    }

    public void updateInventory(Container container) {
        this.a(container, container.a());
    }

    public void a(Container container, List<ItemStack> list) {
        playerConnection.sendPacket(new PacketPlayOutWindowItems(container.windowId, list));
        playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, inventory.getCarried()));

        // CraftBukkit start - Send a Set Slot to update the crafting result slot
        InventoryType type = container.getBukkitView().getType(); // Vortex - less object creation
        if (type == InventoryType.CRAFTING || type == InventoryType.WORKBENCH) {
            playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, 0, container.getSlot(0).getItem()));
        }
        // CraftBukkit end
    }

    public boolean canSee(Entity entity) {
        if (!AzuriteConfig.hideEntitiesThrownHidden.getValue())
            return true;

        Player bukkit = getBukkitEntity(), target = null;
        if (entity instanceof EntityProjectile) {
            EntityProjectile projectile = (EntityProjectile) entity;
            if (projectile.shooter instanceof EntityPlayer)
                target = ((EntityPlayer) projectile.shooter).getBukkitEntity();
        } else if (entity instanceof EntityItem) {
            EntityItem item = (EntityItem) entity;
            if (item.owner instanceof EntityPlayer)
                target = ((EntityPlayer) item.owner).getBukkitEntity();
        } else if (entity instanceof EntityArrow) {
            EntityArrow arrow = (EntityArrow) entity;
            if (arrow.shooter instanceof EntityPlayer)
                target = ((EntityPlayer) arrow.shooter).getBukkitEntity();
        } else if (entity instanceof EntityFishingHook) {
            EntityFishingHook hook = (EntityFishingHook) entity;
            if (hook.owner instanceof EntityPlayer)
                target = ((EntityPlayer) hook.owner).getBukkitEntity();
        }

        if (target == null && entity instanceof EntityPlayer)
            target = ((EntityPlayer) entity).getBukkitEntity();

        return target == null || bukkit.equals(target) || bukkit.canSee(target);
    }

    public void setContainerData(Container container, int i, int j) {
        this.playerConnection.sendPacket(new PacketPlayOutWindowData(container.windowId, i, j));
    }

    public void setContainerData(Container container, IInventory iinventory) {
        for (int i = 0; i < iinventory.g(); ++i) {
            this.playerConnection.sendPacket(new PacketPlayOutWindowData(container.windowId, i, iinventory.getProperty(i)));
        }
    }

    public void closeInventory() {
        CraftEventFactory.handleInventoryCloseEvent(this); // CraftBukkit
        this.playerConnection.sendPacket(new PacketPlayOutCloseWindow(this.activeContainer.windowId));
        this.inventoryOpen = false; // Beanes - fix backpacking
        this.p();
    }

    public void broadcastCarriedItem() {
        if (!this.g)
            this.playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, this.inventory.getCarried()));
    }

    public void p() {
        this.activeContainer.b(this);
        this.activeContainer = this.defaultContainer;
    }

    public void a(float f, float f1, boolean flag, boolean flag1) {
        if (this.vehicle != null) {
            if (f >= -1.0F && f <= 1.0F) {
                this.aZ = f;
            }

            if (f1 >= -1.0F && f1 <= 1.0F) {
                this.ba = f1;
            }

            this.aY = flag;
            this.setSneaking(flag1);
        }

    }

    public void a(Statistic statistic, int i) {
        if (!AzuriteConfig.trackPlayerStatistics.getValue()) {
            return;
        }

        if (statistic != null) {
            this.bK.b(this, statistic, i);

            for (ScoreboardObjective scoreboardObjective : this.getScoreboard().getObjectivesForCriteria(statistic.k())) {
                this.getScoreboard().getPlayerScoreForObjective(this.getName(), scoreboardObjective).addScore(i);
            }

            if (this.bK.e()) {
                this.bK.a(this);
            }
        }
    }

    public void a(Statistic statistic) {
        if (!AzuriteConfig.trackPlayerStatistics.getValue()) {
            return;
        }

        if (statistic != null) {
            this.bK.setStatistic(this, statistic, 0);

            for (ScoreboardObjective scoreboardObjective : this.getScoreboard().getObjectivesForCriteria(statistic.k())) {
                this.getScoreboard().getPlayerScoreForObjective(this.getName(), scoreboardObjective).setScore(0);
            }

            if (this.bK.e()) {
                this.bK.a(this);
            }
        }
    }

    public void q() {
        if (this.passenger != null) {
            this.passenger.mount(this);
        }

        if (this.sleeping) {
            this.a(true, false, false);
        }

    }

    public void triggerHealthUpdate() {
        this.lastHealth = -1.0E8F;
        this.lastSentExp = -1; // CraftBukkit - Added to reset
    }

    // CraftBukkit start - Support multi-line messages
    public void sendMessage(IChatBaseComponent[] ichatbasecomponent) {
        for (IChatBaseComponent component : ichatbasecomponent) {
            this.sendMessage(component);
        }
    }

    public void b(IChatBaseComponent ichatbasecomponent) {
        this.playerConnection.sendPacket(new PacketPlayOutChat(ichatbasecomponent));
    }

    protected void s() {
        if (!cancelFinishPacket()) {
            this.playerConnection.sendPacket(new PacketPlayOutEntityStatus(this, (byte) 9));
        }
        super.s();
    }

    public void a(ItemStack itemstack, int i) {
        super.a(itemstack, i);
        if (itemstack != null && itemstack.getItem() != null && itemstack.getItem().e(itemstack) == EnumAnimation.EAT) {
            this.u().getTracker().a(this, new PacketPlayOutAnimation(this, 3)); // Beanes - don't broadcast eating to self
        }
    }

    public void copyTo(EntityHuman entityhuman, boolean flag) {
        super.copyTo(entityhuman, flag);
        this.lastSentExp = -1;
        this.lastHealth = -1.0F;
        this.lastFood = -1;
        //this.removeQueue.addAll(((EntityPlayer)entityhuman).removeQueue);
    }

    protected void a(MobEffect mobeffect) {
        super.a(mobeffect);
        this.playerConnection.sendPacket(new PacketPlayOutEntityEffect(getId(), mobeffect));
    }

    protected void a(MobEffect mobeffect, boolean flag) {
        super.a(mobeffect, flag);
        this.playerConnection.sendPacket(new PacketPlayOutEntityEffect(getId(), mobeffect));
    }

    protected void b(MobEffect mobeffect) {
        super.b(mobeffect);
        this.playerConnection.sendPacket(new PacketPlayOutRemoveEntityEffect(getId(), mobeffect));
    }

    public void enderTeleportTo(double d0, double d1, double d2) {
        this.playerConnection.a(d0, d1, d2, this.yaw, this.pitch);
    }

    public void b(Entity entity) {
        this.u().getTracker().sendPacketToEntity(this, new PacketPlayOutAnimation(entity, 4));
    }

    // Beanes - particle settings
    public void b(Entity entity, EntityHuman attacker) {
        new EntityAnimationEvent(entity.getBukkitEntity(), EntityAnimationEvent.Animation.CRITICAL).callEvent();
        this.u().getTracker().broadcastWithPredicate(this, new PacketPlayOutAnimation(entity, 4), p -> {
            if (p == entity) {
                return p.serverCriticalSelf;
            } else if (p == attacker) {
                return p.serverCriticalEnemy;
            } else {
                return p.serverCriticalOther;
            }
        });
    }

    public void c(Entity entity) {
        this.u().getTracker().sendPacketToEntity(this, new PacketPlayOutAnimation(entity, 5));
    }

    // Beanes - particle settings
    public void c(Entity entity, EntityHuman attacker) {
        new EntityAnimationEvent(entity.getBukkitEntity(), EntityAnimationEvent.Animation.SHARPNESS).callEvent();
        this.u().getTracker().broadcastWithPredicate(this, new PacketPlayOutAnimation(entity, 5), p -> {
            if (p == entity) {
                return p.serverMagicCriticalSelf;
            } else if (p == attacker) {
                return p.serverMagicCriticalEnemy;
            } else {
                return p.serverMagicCriticalOther;
            }
        });
    }

    public void updateAbilities() {
        if (this.playerConnection != null) {
            this.playerConnection.sendPacket(new PacketPlayOutAbilities(this.abilities));
            this.B();
        }
    }

    public WorldServer u() {
        return (WorldServer) this.world;
    }

    public void a(WorldSettings.EnumGamemode worldsettings_enumgamemode) {
        getBukkitEntity().setGameMode(org.bukkit.GameMode.getByValue(worldsettings_enumgamemode.getId()));

    }

    public boolean isSpectator() {
        return this.playerInteractManager.getGameMode().equals(WorldSettings.EnumGamemode.SPECTATOR);
    }

    public void sendMessage(IChatBaseComponent ichatbasecomponent) {
        this.playerConnection.sendPacket(new PacketPlayOutChat(ichatbasecomponent));
    }

    public boolean a(int i, String s) {
        if ("@".equals(s)) {
            return getBukkitEntity().hasPermission("minecraft.command.selector");
        }
        return true;
    }

    public String w() {
        String s = this.playerConnection.networkManager.getSocketAddress().toString();

        s = s.substring(s.indexOf("/") + 1);
        s = s.substring(0, s.indexOf(":"));
        return s;
    }

    public void a(PacketPlayInSettings packetplayinsettings) {
        // PaperSpigot start - Add PlayerLocaleChangeEvent
        String oldLocale = this.locale;
        this.locale = packetplayinsettings.a();
        if (!this.locale.equals(oldLocale)) {
            CraftEventFactory.callPlayerLocaleChangeEvent(this, oldLocale, this.locale);
        }
        // PaperSpigot end
        this.bR = packetplayinsettings.c();
        this.bS = packetplayinsettings.d();
        this.getDataWatcher().watch(10, (byte) packetplayinsettings.e());
    }

    public EntityHuman.EnumChatVisibility getChatFlags() {
        return this.bR;
    }

    public void setResourcePack(String s, String s1) {
        this.playerConnection.sendPacket(new PacketPlayOutResourcePackSend(s, s1));
    }

    public void resetIdleTimer() {
        if (AzuriteConfig.playerIdleTimer.getValue())
            this.bT = MinecraftServer.az();
    }

    public ServerStatisticManager getStatisticManager() {
        return this.bK;
    }

    public void d(Entity entity) {
        playerConnection.writePacketLazily(new PacketPlayOutEntityDestroy(entity.getId())); // Azurite - Write lazily to keep order of packets
    }

    protected void B() {
        if (this.isSpectator()) {
            this.bj();
            this.setInvisible(true);
        } else {
            super.B();
        }
    }

    public Entity C() {
        return (this.bU == null ? this : this.bU);
    }
    // CraftBukkit end

    public void setSpectatorTarget(Entity entity) {
        Entity entity1 = this.C();

        this.bU = (entity == null ? this : entity);
        if (entity1 != this.bU) {
            this.playerConnection.sendPacket(new PacketPlayOutCamera(this.bU));
            this.enderTeleportTo(this.bU.locX, this.bU.locY, this.bU.locZ);
        }

    }

    public void attack(Entity entity) {
        if (this.penaltyTicks > 0) { // Beanes - cancel any attack while the player is cps cap penalized
            return;
        }

        if (this.playerInteractManager.getGameMode() == WorldSettings.EnumGamemode.SPECTATOR) {
            this.setSpectatorTarget(entity);
        } else {
            super.attack(entity);
        }
    }

    public long D() {
        return this.bT;
    }

    public IChatBaseComponent getPlayerListName() {
        return listName; // CraftBukkit
    }

    public long getPlayerTime() {
        if (this.relativeTime) {
            // Adds timeOffset to the current server time.
            return this.world.getDayTime() + this.timeOffset;
        } else {
            // Adds timeOffset to the beginning of this day.
            return this.world.getDayTime() - (this.world.getDayTime() % 24000) + this.timeOffset;
        }
    }

    public WeatherType getPlayerWeather() {
        return this.weather;
    }

    public void setPlayerWeather(WeatherType type, boolean plugin) {
        if (!plugin && this.weather != null) {
            return;
        }

        if (plugin) {
            this.weather = type;
        }

        if (type == WeatherType.DOWNFALL) {
            this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(2, 0));
        } else {
            this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(1, 0));
        }
    }

    public void updateWeather(float oldRain, float newRain, float oldThunder, float newThunder) {
        if (this.weather == null) {
            // Vanilla
            if (oldRain != newRain) {
                this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, newRain));
            }
        } else {
            // Plugin
            if (pluginRainPositionPrevious != pluginRainPosition) {
                this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(7, pluginRainPosition));
            }
        }

        if (oldThunder != newThunder) {
            if (weather == WeatherType.DOWNFALL || weather == null) {
                this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, newThunder));
            } else {
                this.playerConnection.sendPacket(new PacketPlayOutGameStateChange(8, 0));
            }
        }
    }

    public void tickWeather() {
        if (this.weather == null) return;

        pluginRainPositionPrevious = pluginRainPosition;
        if (weather == WeatherType.DOWNFALL) {
            pluginRainPosition += 0.01F;
        } else {
            pluginRainPosition -= 0.01F;
        }

        pluginRainPosition = MathHelper.a(pluginRainPosition, 0.0F, 1.0F);
    }

    public void resetPlayerWeather() {
        this.weather = null;
        this.setPlayerWeather(this.world.getWorldData().hasStorm() ? WeatherType.DOWNFALL : WeatherType.CLEAR, false);
    }

    @Override
    public String toString() {
        return super.toString() + "(" + this.getName() + " at " + this.locX + "," + this.locY + "," + this.locZ + ")";
    }

    public void reset() {
        float exp = 0;
        boolean keepInventory = this.world.getGameRules().getBoolean("keepInventory");

        if (this.keepLevel || keepInventory) {
            exp = this.exp;
            this.newTotalExp = this.expTotal;
            this.newLevel = this.expLevel;
        }

        this.setHealth(this.getMaxHealth());
        this.fireTicks = 0;
        this.fallDistance = 0;
        this.foodData = new FoodMetaData(this);
        this.expLevel = this.newLevel;
        this.expTotal = this.newTotalExp;
        this.exp = 0;
        this.deathTicks = 0;
        this.removeAllEffects();
        this.updateEffects = true;
        this.activeContainer = this.defaultContainer;
        this.killer = null;
        this.lastDamager = null;
        this.combatTracker = new CombatTracker(this);
        this.lastSentExp = -1;
        if (this.keepLevel || keepInventory) {
            this.exp = exp;
        } else {
            this.giveExp(this.newExp);
        }
        this.keepLevel = false;
    }

    @Override
    public CraftPlayer getBukkitEntity() {
        return (CraftPlayer) super.getBukkitEntity();
    }

    // Azurite - a more optimal move entity with heading, the idea is that forward & strafe are always 0, so why waste our time using moveFlying?
    @Override
    public void g(float f, float f1) {
        // Copied from EntityHuman
        double d0 = this.locX;
        double d1 = this.locY;
        double d2 = this.locZ;

        if (this.abilities.isFlying && this.vehicle == null) {
            double d3 = this.motY;
            float f2 = this.aM;

            this.aM = this.abilities.a() * (float) (this.isSprinting() ? 2 : 1);
            this.moveEntityWithNoHeading(); // Replaced to faster method
            this.motY = d3 * 0.6D;
            this.aM = f2;
        } else {
            this.moveEntityWithNoHeading(); // Replaced to faster method
        }

        this.checkMovement(this.locX - d0, this.locY - d1, this.locZ - d2);
    }

    public void moveEntityWithNoHeading() { // Theres no forward / strafe on mc servers, its both zero!
        if (this.bM()) {
            if (this.V() && !this.abilities.isFlying) {
                double d0 = this.locY;
                float waterFriction = 0.8F;
                float depthStriderMultiplier = (float) EnchantmentManager.b(this);
                if (depthStriderMultiplier > 3.0F) {
                    depthStriderMultiplier = 3.0F;
                }

                if (!this.onGround) {
                    depthStriderMultiplier *= 0.5F;
                }

                if (depthStriderMultiplier > 0.0F) {
                    waterFriction += (0.54600006F - waterFriction) * depthStriderMultiplier / 3.0F;
                }

                this.move(this.motX, this.motY, this.motZ);
                this.motX *= waterFriction;
                this.motY *= 0.800000011920929D;
                this.motZ *= waterFriction;
                this.motY -= 0.02D;
                if (this.positionChanged && this.c(this.motX, this.motY + 0.6000000238418579D - this.locY + d0, this.motZ)) {
                    this.motY = 0.30000001192092896D;
                }
            } else if (this.ab() && !this.abilities.isFlying) {
                double d0 = this.locY;
                this.move(this.motX, this.motY, this.motZ);
                this.motX *= 0.5D;
                this.motY *= 0.5D;
                this.motZ *= 0.5D;
                this.motY -= 0.02D;
                if (this.positionChanged && this.c(this.motX, this.motY + 0.6000000238418579D - this.locY + d0, this.motZ)) {
                    this.motY = 0.30000001192092896D;
                }
            } else {
                float blockFriction = 0.91F;
                if (this.onGround) {
                    blockFriction = this.world.getType(MathHelper.floor(this.locX), MathHelper.floor(this.boundingBox.b) - 1, MathHelper.floor(this.locZ)).getBlock().frictionFactor * 0.91F;
                }

                if (this.k_()) { // onLadder check
                    this.motX = MathHelper.a(this.motX, -0.15F, 0.15F);
                    this.motZ = MathHelper.a(this.motZ, -0.15F, 0.15F);
                    this.fallDistance = 0.0F;
                    if (this.motY < -0.15D) {
                        this.motY = -0.15D;
                    }
                    if (isSneaking() && this.motY < 0.0D) {
                        this.motY = 0.0D;
                    }
                }

                move(this.motX, this.motY, this.motZ);
                if (this.positionChanged && this.k_()) {
                    this.motY = 0.2D;
                }

                this.motY -= 0.08D;

                this.motY *= 0.9800000190734863D;
                this.motX *= blockFriction;
                this.motZ *= blockFriction;
            }
        }
    }

    // Azurite - item queue
    public void addToUseItemQueue(ItemStack itemStack) {
        this.useItemQueue.add(itemStack);
    }

    public void queueItemRelease() {
        this.queuedRelease = true;
    }

    public void processItemQueue(PacketPlayInFlying packet) {
        // Save the player coordinates
        float savedYaw = this.yaw;
        float savedPitch = this.pitch;

        if (packet.hasLook) {
            this.yaw = packet.yaw;
            this.pitch = packet.pitch;
        }

        // Process the items at the set place
        ItemStack networkItem;

        while ((networkItem = useItemQueue.poll()) != null) {
            // Just copied nms code
            ItemStack inHand = inventory.getItemInHand(); // Beanes - Shouldnt have changed (I think)

            if (inHand != null)
                this.playerInteractManager.useItem(this, this.world, inHand);

            inHand = this.inventory.getItemInHand();
            if (inHand != null && inHand.count == 0) {
                this.inventory.items[this.inventory.itemInHandIndex] = null;
                inHand = null;
            }

            if (inHand == null || inHand.l() == 0) {
                this.g = true;
                this.inventory.items[this.inventory.itemInHandIndex] = ItemStack.b(this.inventory.items[this.inventory.itemInHandIndex]);
                Slot slot = this.activeContainer.getSlot(this.inventory, this.inventory.itemInHandIndex);

                this.activeContainer.b();
                this.g = false;
                // CraftBukkit - TODO CHECK IF NEEDED -- new if structure might not need
                // 'always'. Kept it in for now, but may be able to remove in future

                if (!ItemStack.matches(this.inventory.getItemInHand(), networkItem))
                    sendPacket(new PacketPlayOutSetSlot(this.activeContainer.windowId, slot.rawSlotIndex, this.inventory.getItemInHand()));
            }
        }

        // Process a possible queued item release;
        if (this.queuedRelease) {
            this.queuedRelease = false;
            this.bU();
        }

        // Restore the player position
        this.yaw = savedYaw;
        this.pitch = savedPitch;
    }

    // Beanes - Fix backpacking
    public void checkBackpacking() {
        if (this.inventoryOpen) {
            this.closeInventory();
        }
    }

    public void registerSwing() {
        swings++;
    }

    public void registerAttack() {
        attacks++;
    }

    public void registerTickForCpsPenalty() {
        ticks++;

        if (penaltyTicks > 0) {
            penaltyTicks--;
        }

        if (ticks >= 20) {
            if (AzuriteConfig.cpsCapEnabled.getValue()) {
                int cap = getKnockbackProfile().getCpsCapOverride() != -1 ? getKnockbackProfile().getCpsCapOverride() : AzuriteConfig.cpsCap.getValue();

                // Give 1 cps leniency for swings as those can be inaccurate
                boolean penalize = this.swings > (cap + 1) || this.attacks > cap;

                if (penalize) {
                    this.penaltyTicks = AzuriteConfig.cpsCapPenaltyTicks.getValue();

                    if (AzuriteConfig.cpsCapSendMessage.getValue()) {
                        getBukkitEntity().sendMessage(CC.t(AzuriteConfig.cpsCapMessage.getValue()
                                .replace("%cps%", String.valueOf(cap))
                        ));
                    }
                }
            }

            this.ticks = 0;
            this.swings = 0;
            this.attacks = 0;
        }
    }

    public int getEatCompensationTicks() {
        double latencyInTicks = (this.ping + PING_COMPENSATION_LENIENCY) / 50.0D;
        int ticks = (int) Math.floor(latencyInTicks);

        return Math.min(ticks, MAXIMUM_COMPENSATED_TICKS);
    }

    public int getPotionCompensationTicks() {
        if (fiftyPingBalance >= 0) {
            return 1;
        }

        return 0;
    }

    // Beanes - constant knockback
    public void constantKnockbackTick(boolean onGround) {
        if (onGround || this.inLava || this.inWater) {
            this.airTicks = 0;
        } else {
            this.airTicks++;
        }
    }



    // Beanes - ping
    public void calculatePingBalance() {
        this.fiftyPingBalance += (this.ping > 50 ? 1 : -1);
    }

    // Beanes - reduce packets
    public void updateHealthAndFood() {
        float health = FixHealth.roundHealth(this.getBukkitEntity().getScaledHealth());
        int food = this.foodData.getFoodLevel();
        float saturation = Math.round(this.foodData.getSaturationLevel());

        if (this.lastHealth != health || this.lastFood != food || saturation != this.lastSaturation) {
            // Round health & saturation -> reduces packets visually
            this.playerConnection.sendPacket(new PacketPlayOutUpdateHealth(health, food, saturation));

            this.lastHealth = health;
            this.lastFood = food;
            this.lastSaturation = saturation;
        }
    }

    // Beanes - better attribute updates
    public ItemStack lastUsedHeldItemAttributes = null;
    public void checkHandAttributes() {
        ItemStack currentItemStack = this.inventory.getItemInHand();

        if (!ItemStack.matches(lastUsedHeldItemAttributes, currentItemStack)) { // Spigot
            if (lastUsedHeldItemAttributes != null) {
                this.getAttributeMap().a(lastUsedHeldItemAttributes.B());
            }

            if (currentItemStack != null) {
                this.getAttributeMap().b(currentItemStack.B());
            }

            lastUsedHeldItemAttributes = currentItemStack != null ? currentItemStack.cloneItemStack() : null; // Clone for safety never know if someone is modifying stuff :P
        }
    }

    // Beanes - patch drop eat run bug
    public void checkDropEatRunBug() {
        if (expectingItemUse) {
            if (isEating()) {
                // Player did not restart the eating -> release the item
                if (--expectingItemUseTicksExpire == 0) {
                    this.bU();
                    expectingItemUse = false;
                }
            } else {
                expectingItemUse = false;
            }
        }
    }
}
