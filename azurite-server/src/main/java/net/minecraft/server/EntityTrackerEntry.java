package net.minecraft.server;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.ObjectMapList;
import dev.azurite.spigot.optimizations.PlayerMap;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class EntityTrackerEntry {

    public final Entity tracker;
    public final Set<EntityPlayer> trackedPlayers = new ObjectMapList<>(EntityPlayer.class); // Azurite - Object Map List faster iteration
    public final ObjectMapList<EntityPlayer> trackedPlayersMapList = (ObjectMapList<EntityPlayer>) trackedPlayers; // Renaming above to object map list breaks compat with many plugins
    protected final boolean u; // Send velocity updates
    private final int addRemoveRate;
    public int b; // Range
    public int c; // Update frequency
    public int xLoc;
    public int yLoc;
    public int zLoc;
    public int yRot;
    public int xRot;
    public int i; // Head yaw
    public double j; // motX
    public double k; // motY
    public double l; // motZ
    public int m; // tracked ticks
    public boolean n;
    public int addRemoveCooldown; // Azurite -> public
    protected double q; // x
    protected double r; // y
    protected double s; // z
    protected boolean isMoving;
    protected int v; // Ticks since last forced teleport
    protected Entity w; // Vehicle
    protected boolean x; // Is riding in vehicle
    protected boolean y; // onGround
    protected boolean npcEntity; // Whether the tracker entry is a npc

    public EntityTrackerEntry(Entity entity, int b, int c, boolean flag) {
        tracker = entity;
        this.b = b;
        this.c = c;
        this.u = flag;
        this.xLoc = (int) Math.round(entity.locX * 32.0D);
        this.yLoc = (int) Math.round(entity.locY * 32.0D);
        this.zLoc = (int) Math.round(entity.locZ * 32.0D);
        this.yRot = Math.round(entity.yaw * 256.0F / 360.0F);
        this.xRot = Math.round(entity.pitch * 256.0F / 360.0F);
        this.i = Math.round(entity.getHeadRotation() * 256.0F / 360.0F);

        if (this.tracker instanceof EntityArrow || this.tracker instanceof EntityProjectile) {
            this.addRemoveRate = 5; // projectile things
        } else if (this.tracker instanceof EntityPlayer) {
            this.addRemoveRate = 5; // players
        } else {
            this.addRemoveRate = 10; // default
        }
        this.addRemoveCooldown = this.tracker.getId() % addRemoveRate;
        this.npcEntity = Bukkit.getPlayer(entity.getUniqueID()) == null;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof EntityTrackerEntry && ((EntityTrackerEntry) object).tracker.getId() == this.tracker.getId();
    }

    @Override
    public int hashCode() {
        return this.tracker.getId();
    }

    public void update(int trackerThread) {
        if (--this.addRemoveCooldown <= 0) {
            this.removeFarPlayers();
            this.addNearPlayers(trackerThread, false);
            this.addRemoveCooldown = this.addRemoveRate;
        }

        this.track(null, trackerThread);
    }

    private void removeFarPlayers() {
        if (withinNoTrack()) {
            for (int index = 0; index < trackedPlayersMapList.count; index++) {
                EntityPlayer player = trackedPlayersMapList.elements[index];

                if (player != tracker) {
                    player.playerConnection.writePacketLazily(new PacketPlayOutEntityDestroy(tracker.getId()));
                }
            }
            trackedPlayers.clear();
        } else {
            for (int index = trackedPlayersMapList.count - 1; index >= 0; index--) {
                EntityPlayer player = trackedPlayersMapList.elements[index];

                if (!c(player)) {
                    trackedPlayersMapList.remove(index);
                    player.playerConnection.writePacketLazily(new PacketPlayOutEntityDestroy(tracker.getId())); // Azurite - Write lazily to keep order of packets
                }
            }
        }
    }

    public void addNearPlayers(int trackerThread, boolean immediate) {
        if (withinNoTrack()) {
            return;
        }

        double distance = this.getRange();

        for (int chunkX = MathHelper.floor(this.tracker.locX - distance) >> PlayerMap.CHUNK_BITS; chunkX <= MathHelper.floor(this.tracker.locX + distance) >> PlayerMap.CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(this.tracker.locZ - distance) >> PlayerMap.CHUNK_BITS; chunkZ <= MathHelper.floor(this.tracker.locZ + distance) >> PlayerMap.CHUNK_BITS; chunkZ++) {
                ObjectMapList<EntityPlayer> players = this.tracker.world.playerMap.map.get(PlayerMap.xzToKey(chunkX, chunkZ));

                if (players != null) {
                    for (int index = 0; index < players.count; index++) {
                        EntityPlayer player = players.elements[index];

                        if (player != tracker) {
                            updatePlayer(player, trackerThread, immediate);
                        }
                    }
                }
            }
        }
    }

    private boolean withinNoTrack() {
        if (!(tracker instanceof EntityPlayer)) return false; // ensure all non-players are always tracked
        if (npcEntity) return false; // Ensure NPC entities are tracked.

        int noTrack = Azurite.getInstance().getNoTrackRange();
        if (noTrack == 0) {
            return false;
        }

        double xDist = tracker.locX * tracker.locX;
        double zDist = tracker.locZ * tracker.locZ;
        int noTrackDist = noTrack * noTrack;
        return xDist <= noTrackDist && zDist <= noTrackDist;
    }

    public void track(List<EntityHuman> list, int trackerThread) {
        Packet<?> vehicleUpdate = null;
        Packet<?> movementPacketUpdate = null;
        Packet<?> velocityPacketUpdate = null;
        Packet<?> dataUpdate = null;
        Packet<?> headYawUpdate = null;

        this.n = false;

        if (!this.isMoving || this.tracker.e(this.q, this.r, this.s) > 16.0D) {
            this.q = this.tracker.locX;
            this.r = this.tracker.locY;
            this.s = this.tracker.locZ;
            this.isMoving = true;
            this.n = true;
        }

        if (this.w != this.tracker.vehicle || this.tracker.vehicle != null && this.m % 60 == 0) {
            this.w = this.tracker.vehicle;
            vehicleUpdate = new PacketPlayOutAttachEntity(0, tracker, tracker.vehicle);
        }

        if (this.tracker instanceof EntityItemFrame /*&& this.m % 10 == 0*/) { // CraftBukkit - Moved below, should always enter this block
            EntityItemFrame entityitemframe = (EntityItemFrame) this.tracker;
            ItemStack itemstack = entityitemframe.getItem();

            if (this.m % 10 == 0 && itemstack != null && itemstack.getItem() instanceof ItemWorldMap) { // CraftBukkit - Moved this.m % 10 logic here so item frames do not enter the other blocks
                WorldMap worldmap = Items.FILLED_MAP.getSavedMap(itemstack, this.tracker.world);
                // CraftBukkit

                for (EntityPlayer entityplayer : this.trackedPlayers) {
                    worldmap.a(entityplayer, itemstack);
                    Packet<?> packet = Items.FILLED_MAP.c(itemstack, this.tracker.world, entityplayer);

                    if (packet != null) {
                        entityplayer.playerConnection.queueEntityTrackerPacket(packet, trackerThread);
                    }
                }
            }
        }

        boolean projectile = this.tracker instanceof EntityArrow || (this.tracker instanceof EntityFishingHook && this.c == Integer.MAX_VALUE) || this.tracker instanceof EntityProjectile;
        if (this.m % this.c == 0 || this.tracker.ai || projectile) {
            int newEncodedX = (int) Math.round(tracker.locX * 32.0D);
            int newEncodedY = (int) Math.round(tracker.locY * 32.0D);
            int newEncodedZ = (int) Math.round(tracker.locZ * 32.0D);

            if (this.tracker.vehicle == null) {
                ++this.v;
                int newEncodedYaw = Math.round(tracker.yaw * 256.0F / 360.0F);
                int newEncodedPitch = Math.round(tracker.pitch * 256.0F / 360.0F);
                int encodedDeltaX = newEncodedX - this.xLoc;
                int encodedDeltaY = newEncodedY - this.yLoc;
                int encodedDeltaZ = newEncodedZ - this.zLoc;

                int trackerAccuracy = Math.min(Math.max(AzuriteConfig.trackerDeltaAccuracy.getValue(), 1), 4);
                boolean posChanged = Math.abs(encodedDeltaX) >= trackerAccuracy || Math.abs(encodedDeltaY) >= trackerAccuracy || Math.abs(encodedDeltaZ) >= trackerAccuracy || (tracker instanceof EntityItem && this.m % 60 == 0);
                boolean rotChanged = Math.abs(newEncodedYaw - this.yRot) >= trackerAccuracy || Math.abs(newEncodedPitch - this.xRot) >= trackerAccuracy;

                if (this.m > 0 && !(projectile)) {
                    if (posChanged) {
                        this.xLoc = newEncodedX;
                        this.yLoc = newEncodedY;
                        this.zLoc = newEncodedZ;
                    }

                    if (rotChanged) {
                        this.yRot = newEncodedYaw;
                        this.xRot = newEncodedPitch;
                    }

                    if (encodedDeltaX >= -128 && encodedDeltaX < 128 && encodedDeltaY >= -128 && encodedDeltaY < 128 && encodedDeltaZ >= -128 && encodedDeltaZ < 128 && this.v <= 400 && !this.x && this.y == this.tracker.onGround && !(this.tracker instanceof EntityFishingHook)) {
                        if (!posChanged || !rotChanged) {
                            if (posChanged) {
                                movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutRelEntityMove(this.tracker.getId(), (byte) encodedDeltaX, (byte) encodedDeltaY, (byte) encodedDeltaZ, this.tracker.onGround);
                            } else if (rotChanged) {
                                movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutEntityLook(this.tracker.getId(), (byte) newEncodedYaw, (byte) newEncodedPitch, this.tracker.onGround);
                            }
                        } else {
                            movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook(this.tracker.getId(), (byte) encodedDeltaX, (byte) encodedDeltaY, (byte) encodedDeltaZ, (byte) newEncodedYaw, (byte) newEncodedPitch, this.tracker.onGround);
                        }
                    } else {
                        this.y = this.tracker.onGround;
                        this.v = 0;
                        movementPacketUpdate = new PacketPlayOutEntityTeleport(this.tracker.getId(), newEncodedX, newEncodedY, newEncodedZ, (byte) newEncodedYaw, (byte) newEncodedPitch, this.tracker.onGround);
                    }
                } else if (projectile) {
                    if (posChanged) {
                        this.xLoc = newEncodedX;
                        this.yLoc = newEncodedY;
                        this.zLoc = newEncodedZ;
                    }

                    if (rotChanged) {
                        this.yRot = newEncodedYaw;
                        this.xRot = newEncodedPitch;
                    }
                }

                if (this.u) {
                    double d0 = this.tracker.motX - this.j;
                    double d1 = this.tracker.motY - this.k;
                    double d2 = this.tracker.motZ - this.l;
                    double d3 = 0.02D;
                    double d4 = d0 * d0 + d1 * d1 + d2 * d2;

                    if (d4 > d3 * d3 || d4 > 0.0D && this.tracker.motX == 0.0D && this.tracker.motY == 0.0D && this.tracker.motZ == 0.0D) {
                        this.j = this.tracker.motX;
                        this.k = this.tracker.motY;
                        this.l = this.tracker.motZ;
                        velocityPacketUpdate = new PacketPlayOutEntityVelocity(this.tracker.getId(), this.j, this.k, this.l);
                    }
                }
                this.x = false;

            } else {
                // We have a vehicle only send yaw & pitch
                int encodedYaw = Math.round(tracker.yaw * 256.0F / 360.0F);
                int encodedPitch = Math.round(tracker.pitch * 256.0F / 360.0F);
                if (Math.abs(encodedYaw - this.yRot) >= 4 || Math.abs(encodedPitch - this.xRot) >= 4) {
                    movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutEntityLook(tracker.getId(), (byte) encodedYaw, (byte) encodedPitch, tracker.onGround);
                    this.yRot = encodedYaw;
                    this.xRot = encodedPitch;
                }

                this.xLoc = newEncodedX;
                this.yLoc = newEncodedY;
                this.zLoc = newEncodedZ;
                this.x = true;
            }

            int encodedHeadRotation = Math.round(this.tracker.getHeadRotation() * 256.0F / 360.0F);
            if (Math.abs(encodedHeadRotation - this.i) >= 1 && !projectile) {
                headYawUpdate = new PacketPlayOutEntityHeadRotation(tracker, (byte) encodedHeadRotation);
                this.i = encodedHeadRotation;
            }

            tracker.ai = false;
        }

        ++this.m;

        DataWatcher datawatcher = tracker.getDataWatcher();

        // If metadata is changed, broadcast it
        if (datawatcher.a()) {
            dataUpdate = new PacketPlayOutEntityMetadata(tracker.getId(), datawatcher.b());
        }

        if (tracker instanceof EntityLiving) {
            // Azurite - only send useful attributes
            AttributeMapServer attributemapserver = (AttributeMapServer) ((EntityLiving) this.tracker).getAttributeMap();
            Set<AttributeInstance> updatedAttributes = attributemapserver.getAttributes();

            // Only send attributes if the player is riding
            if (this.tracker.passenger instanceof EntityPlayer) {
                List<AttributeInstance> usefulAttributes = new ArrayList<>();

                for (AttributeInstance updatedAttribute : updatedAttributes) {
                    // Azurite - Movement speed is only useful for horses
                    if (updatedAttribute.getAttribute() == GenericAttributes.MOVEMENT_SPEED && !(this.tracker instanceof EntityHorse)) {
                        continue;
                    }

                    usefulAttributes.add(updatedAttribute);
                }

                if (!updatedAttributes.isEmpty()) {
                    // MineHQ - Beanes - only send attribute changes to passenger
                    ((EntityPlayer) this.tracker.passenger).playerConnection.queueEntityTrackerPacket(new PacketPlayOutUpdateAttributes(this.tracker.getId(), usefulAttributes), trackerThread);
                }
            }
            updatedAttributes.clear();
        }

        if (this.tracker.velocityChanged) {
            velocityPacketUpdate = new PacketPlayOutEntityVelocity(this.tracker);
            this.tracker.velocityChanged = false;
        }

        if (vehicleUpdate != null || movementPacketUpdate != null || velocityPacketUpdate != null || dataUpdate != null || headYawUpdate != null) {
            this.queueToWatchers(trackerThread, vehicleUpdate, movementPacketUpdate, velocityPacketUpdate, dataUpdate, headYawUpdate);
        }
    }

    public void broadcast(Packet<?> packet) {
        for (EntityPlayer p : trackedPlayers) {
            p.playerConnection.sendPacket(packet);
        }
    }

    // Beanes - optimized way to queue packets
    private void queueToWatchers(int trackerThread, Packet<?> a, Packet<?> b, Packet<?> c, Packet<?> d, Packet<?> e) {
        for (int i = 0; i < trackedPlayersMapList.count; i++) {
            List<Packet<?>> queue = trackedPlayersMapList.elements[i].trackerQueueRef[trackerThread];

            if (a != null) {
                queue.add(a);
            }

            if (b != null) {
                queue.add(b);
            }

            if (c != null) {
                queue.add(c);
            }

            if (d != null) {
                queue.add(d);
            }

            if (e != null) {
                queue.add(e);
            }
        }
    }

    public void queueBroadcastTracked(Packet<?> packet, int trackerThread) {
        for (int index = 0; index < trackedPlayersMapList.count; index++) {
            EntityPlayer player = trackedPlayersMapList.elements[index];
            player.playerConnection.queueEntityTrackerPacket(packet, trackerThread);
        }
    }

    public void broadcastIncludingSelf(Packet<?> packet) {
        this.broadcast(packet);
    }

    public void broadcastWithPredicate(Packet<?> packet, Predicate<EntityPlayer> predicate) {
        for (EntityPlayer p : trackedPlayers) {
            if (predicate.test(p)) {
                p.playerConnection.sendPacket(packet);
            }
        }
    }

    public void a() {
        for (EntityPlayer p : trackedPlayers) {
            p.d(tracker);
        }
    }

    public void updatePlayer(EntityPlayer entityplayer, int trackerThread, boolean immediate) {
        if (!c(entityplayer)) {
            if (trackedPlayers.remove(entityplayer)) entityplayer.d(tracker);
            return;
        }

        if (!trackedPlayers.contains(entityplayer) && (e(entityplayer) || tracker.attachedToPlayer)) {
            if (!entityplayer.canSee(tracker))
                return;

            trackedPlayers.add(entityplayer);

            Packet<?> packet = getSpawnPacketFixed(this.xLoc, this.yLoc, this.zLoc, this.yRot, this.xRot); // Beanes - better spawn packet

            if (packet == null)  // Vortex - Don't send packet if the entity is died
                return;

            List<Packet<?>> queue = immediate ? new ArrayList<>(10) : entityplayer.trackerQueueRef[trackerThread];
            queue.add(packet);
            int id = tracker.getId();

            if (!tracker.getDataWatcher().d())
                queue.add(new PacketPlayOutEntityMetadata(id, tracker.getDataWatcher(), true));

            j = tracker.motX;
            k = tracker.motY;
            l = tracker.motZ;

            // Beanes - only send these motions one time
            boolean oneTimeMotion = this.tracker instanceof EntityFishingHook
                    || this.tracker instanceof EntityPotion
                    || this.tracker instanceof EntityEnderPearl
                    || this.tracker instanceof EntitySnowball
                    || this.tracker instanceof EntityEgg;

            if ((u && !(packet instanceof PacketPlayOutSpawnEntityLiving)) || oneTimeMotion)
                queue.add(new PacketPlayOutEntityVelocity(id, tracker.motX, tracker.motY, tracker.motZ));

            if (tracker instanceof EntityLiving) {
                EntityLiving entityliving = (EntityLiving) tracker;

                for (int i = 0; i < 5; i++) {
                    ItemStack itemstack = entityliving.getEquipment(i);
                    if (itemstack != null)
                        queue.add(new PacketPlayOutEntityEquipment(id, i, itemstack, AzuriteConfig.obfuscateEntityEquipment.getValue()));
                }

                if (tracker instanceof EntityInsentient && ((EntityInsentient) tracker).getLeashHolder() != null)
                    queue.add(new PacketPlayOutAttachEntity(1, tracker, ((EntityInsentient) tracker).getLeashHolder()));

                queue.add(new PacketPlayOutEntityHeadRotation(tracker, (byte) (this.i = Math.round(tracker.getHeadRotation() * 256.0F / 360.0F)))); // Beanes - round
            }

            if (tracker.vehicle != null)
                queue.add(new PacketPlayOutAttachEntity(0, tracker, tracker.vehicle));

            if (immediate) {
                entityplayer.playerConnection.sendPackets(queue);
            }
        }
    }

    protected boolean e(EntityPlayer entityplayer) {
        return entityplayer.u().getPlayerChunkMap().a(entityplayer, tracker.ae, tracker.ag);
    }

    protected Packet<PacketListenerPlayOut> c() {
        int encodedX = (int) Math.round(tracker.locX * 32.0D);
        int encodedY = (int) Math.round(tracker.locY * 32.0D);
        int encodedZ = (int) Math.round(tracker.locZ * 32.0D);
        int encodedYaw = Math.round(tracker.yaw * 256.0F / 360.0F);
        int encodedPitch = Math.round(tracker.pitch * 256.0F / 360.0F);
        return getSpawnPacketFixed(encodedX, encodedY, encodedZ, encodedYaw, encodedPitch);
    }

    // Beanes - a method that return s spawn packet with the tracker last used position
    // If we used the actual entity position then the next tracker update would be out of sync as we don't know how much "delta" movement has already been sent
    // Paper fixes this by sending an absolute teleport but that adds an extra performance cost, this is faster
    // Also player check is removed here as that is not used
    protected Packet<PacketListenerPlayOut> getSpawnPacketFixed(int xLoc, int yLoc, int zLoc, int yRot, int xRot) {
        if (tracker.dead) {
            return null;
        } else if (tracker instanceof EntityPlayer) {
            return new PacketPlayOutNamedEntitySpawn((EntityHuman) tracker, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityItem) {
            return new PacketPlayOutSpawnEntity(tracker, 2, 1, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityPotion) {
            return new PacketPlayOutSpawnEntity(tracker, 73, ((EntityPotion) tracker).getPotionValue(), xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityArrow) {
            Entity entity = ((EntityArrow) tracker).shooter;
            return new PacketPlayOutSpawnEntity(tracker, 60, entity != null ? entity.getId() : tracker.getId(), xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityFishingHook) {
            EntityHuman entityhuman = ((EntityFishingHook) tracker).owner;
            return new PacketPlayOutSpawnEntity(tracker, 90, entityhuman != null ? entityhuman.getId() : tracker.getId(), xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityEnderPearl) {
            return new PacketPlayOutSpawnEntity(tracker, 65, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityMinecartAbstract) {
            EntityMinecartAbstract entityminecartabstract = (EntityMinecartAbstract) tracker;
            return new PacketPlayOutSpawnEntity(tracker, 10, entityminecartabstract.s().a(), xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityBoat) {
            return new PacketPlayOutSpawnEntity(tracker, 1, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof IAnimal) {
            return new PacketPlayOutSpawnEntityLiving((EntityLiving) tracker, xLoc, yLoc, zLoc, yRot, xRot, this.i);
        } else if (tracker instanceof EntitySnowball) {
            return new PacketPlayOutSpawnEntity(tracker, 61, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityThrownExpBottle) {
            return new PacketPlayOutSpawnEntity(tracker, 75, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityEnderSignal) {
            return new PacketPlayOutSpawnEntity(tracker, 72, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityTNTPrimed) {
            return new PacketPlayOutSpawnEntity(tracker, 50, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityFallingBlock) {
            EntityFallingBlock entityfallingblock = (EntityFallingBlock) tracker;
            return new PacketPlayOutSpawnEntity(tracker, 70, Block.getCombinedId(entityfallingblock.getBlock()), xLoc, yLoc, zLoc, yRot, xRot);
        } else if (tracker instanceof EntityFireworks) {
            return new PacketPlayOutSpawnEntity(tracker, 76, 0, xLoc, yLoc, zLoc, yRot, xRot);
        } else {
            PacketPlayOutSpawnEntity packetplayoutspawnentity;

            if (tracker instanceof EntityFireball) {
                EntityFireball entityfireball = (EntityFireball) tracker;

                int type = 63;

                if (tracker instanceof EntitySmallFireball) {
                    type = 64;
                } else if (tracker instanceof EntityWitherSkull) {
                    type = 66;
                }

                if (entityfireball.shooter != null) {
                    packetplayoutspawnentity = new PacketPlayOutSpawnEntity(tracker, type, ((EntityFireball) tracker).shooter.getId(), xLoc, yLoc, zLoc, yRot, xRot);
                } else {
                    packetplayoutspawnentity = new PacketPlayOutSpawnEntity(tracker, type, 0, xLoc, yLoc, zLoc, yRot, xRot);
                }

                // Beanes - round
                packetplayoutspawnentity.d((int) Math.round(entityfireball.dirX * 8000.0D));
                packetplayoutspawnentity.e((int) Math.round(entityfireball.dirY * 8000.0D));
                packetplayoutspawnentity.f((int) Math.round(entityfireball.dirZ * 8000.0D));
                return packetplayoutspawnentity;
            } else if (tracker instanceof EntityEgg) {
                return new PacketPlayOutSpawnEntity(tracker, 62, 0, xLoc, yLoc, zLoc, yRot, xRot);
            } else if (tracker instanceof EntityEnderCrystal) {
                return new PacketPlayOutSpawnEntity(tracker, 51, 0, xLoc, yLoc, zLoc, yRot, xRot);
            } else if (tracker instanceof EntityArmorStand) {
                return new PacketPlayOutSpawnEntity(tracker, 78, 0, xLoc, yLoc, zLoc, yRot, xRot);
            } else if (tracker instanceof EntityPainting) {
                return new PacketPlayOutSpawnEntityPainting((EntityPainting) tracker);
            } else {
                if (tracker instanceof EntityItemFrame) {
                    EntityItemFrame frame = (EntityItemFrame) tracker;
                    BlockPosition blockposition = frame.getBlockPosition();
                    packetplayoutspawnentity = new PacketPlayOutSpawnEntity(tracker, 71, frame.direction.b(),
                            MathHelper.d((float) (blockposition.getX() * 32)),
                            MathHelper.d((float) (blockposition.getY() * 32)),
                            MathHelper.d((float) (blockposition.getZ() * 32)),
                            Math.round(tracker.pitch * 256.0F / 360.0F),
                            Math.round(tracker.yaw * 256.0F / 360.0F)
                    );

                    return packetplayoutspawnentity;
                } else if (tracker instanceof EntityLeash) {
                    EntityLeash leash = (EntityLeash) tracker;
                    BlockPosition blockposition = leash.getBlockPosition();
                    packetplayoutspawnentity = new PacketPlayOutSpawnEntity(tracker, 77, 0,
                            MathHelper.d((float) (blockposition.getX() * 32)),
                            MathHelper.d((float) (blockposition.getY() * 32)),
                            MathHelper.d((float) (blockposition.getZ() * 32)),
                            Math.round(tracker.pitch * 256.0F / 360.0F),
                            Math.round(tracker.yaw * 256.0F / 360.0F)
                    );
                    return packetplayoutspawnentity;
                } else if (tracker instanceof EntityExperienceOrb) {
                    return new PacketPlayOutSpawnEntityExperienceOrb((EntityExperienceOrb) tracker, xLoc, yLoc, zLoc);
                } else {
                    throw new IllegalArgumentException("Don't know how to add " + tracker.getClass() + "!");
                }
            }
        }
    }

    public boolean c(EntityPlayer entityplayer) {
        double d0 = entityplayer.locX - tracker.locX;
        double d1 = entityplayer.locZ - tracker.locZ;
        return d0 >= -b && d0 <= b && d1 >= -b && d1 <= b;
    }

    public void clear(EntityPlayer entityplayer) {
        if (trackedPlayers.remove(entityplayer)) {
            entityplayer.d(tracker);
        }
    }

    // Vortex - obf helper
    @SuppressWarnings("unused")
    public void scanPlayers(List<EntityHuman> playerList) {
    }

    // Azurite start - obf helpers
    public void updatePlayer(EntityPlayer entityPlayer) {
        if (entityPlayer != this.tracker) {
            this.updatePlayer(entityPlayer, 3, true);
        }
    }

    @SuppressWarnings("unused")
    public void track(List<EntityHuman> list) {
        this.track(list, 3);
    }
    // Azurite end

    public int getRange() {
        if (this.tracker.passenger == null) {
            return this.b;
        }
        return Math.max(this.b, org.spigotmc.TrackingRange.getEntityTrackingRange(this.tracker.passenger, 0));
    }
}
