package net.minecraft.server;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class EntityTrackerPlayerEntry extends EntityTrackerEntry {

    public EntityTrackerPlayerEntry(Entity entity, int b, int c, boolean flag) {
        super(entity, b, c, flag);
    }

    @Override
    public void track(List<EntityHuman> list, int trackerThread) {
        Packet<?> vehicleUpdate = null;
        Packet<?> movementPacketUpdate = null;
        Packet<?> dataUpdate = null;
        Packet<?> headYawUpdate = null;

        // --- Check for vehicle updates ---
        if (this.w != tracker.vehicle || tracker.vehicle != null && this.m % 60 == 0) {
            this.w = tracker.vehicle;
            vehicleUpdate = new PacketPlayOutAttachEntity(0, tracker, tracker.vehicle);
        }

        // --- Check for movement updates ---
        if (this.m % this.c == 0 || tracker.ai) {
            int newEncodedX = (int) Math.round(tracker.locX * 32.0D);
            int newEncodedY = (int) Math.round(tracker.locY * 32.0D);
            int newEncodedZ = (int) Math.round(tracker.locZ * 32.0D);

            if (tracker.vehicle == null) {
                ++this.v;
                int newEncodedYaw = Math.round(tracker.yaw * 256.0F / 360.0F);
                int newEncodedPitch = Math.round(tracker.pitch * 256.0F / 360.0F);
                int encodedDeltaX = newEncodedX - this.xLoc;
                int encodedDeltaY = newEncodedY - this.yLoc;
                int encodedDeltaZ = newEncodedZ - this.zLoc;

                int trackerAccuracy = Math.min(Math.max(AzuriteConfig.trackerDeltaAccuracy.getValue(), 1), 4);
                boolean posChanged = Math.abs(encodedDeltaX) >= trackerAccuracy || Math.abs(encodedDeltaY) >= trackerAccuracy || Math.abs(encodedDeltaZ) >= trackerAccuracy;
                boolean rotChanged = Math.abs(newEncodedYaw - this.yRot) >= trackerAccuracy || Math.abs(newEncodedPitch - this.xRot) >= trackerAccuracy;

                if (this.m > 0) { // PaperSpigot - Moved up
                    if (posChanged) {
                        this.xLoc = newEncodedX;
                        this.yLoc = newEncodedY;
                        this.zLoc = newEncodedZ;
                        ((EntityPlayer) tracker).interpolationData.setNewTarget((double) newEncodedX / 32.0D, (double) newEncodedY / 32.0D, (double) newEncodedZ / 32.0D);
                    }

                    if (rotChanged) {
                        this.yRot = newEncodedYaw;
                        this.xRot = newEncodedPitch;
                    }

                    if (encodedDeltaX >= -128 && encodedDeltaX < 128 && encodedDeltaY >= -128 && encodedDeltaY < 128 && encodedDeltaZ >= -128 && encodedDeltaZ < 128 && this.v <= 150 && !this.x) {
                        if (posChanged && rotChanged) {
                            movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook(tracker.getId(), (byte) encodedDeltaX, (byte) encodedDeltaY, (byte) encodedDeltaZ, (byte) newEncodedYaw, (byte) newEncodedPitch, tracker.onGround);
                        } else {
                            if (posChanged) {
                                movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutRelEntityMove(tracker.getId(), (byte) encodedDeltaX, (byte) encodedDeltaY, (byte) encodedDeltaZ, tracker.onGround);
                            } else if (rotChanged) {
                                movementPacketUpdate = new PacketPlayOutEntity.PacketPlayOutEntityLook(tracker.getId(), (byte) newEncodedYaw, (byte) newEncodedPitch, tracker.onGround);
                            }
                        }
                    } else {
                        this.y = tracker.onGround;
                        this.v = 0;
                        movementPacketUpdate = new PacketPlayOutEntityTeleport(tracker.getId(), newEncodedX, newEncodedY, newEncodedZ, (byte) newEncodedYaw, (byte) newEncodedPitch, tracker.onGround);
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
            if (Math.abs(encodedHeadRotation - this.i) >= 1) {
                headYawUpdate = new PacketPlayOutEntityHeadRotation(tracker, (byte) encodedHeadRotation);
                this.i = encodedHeadRotation;
            }

            tracker.ai = false;
        }

        ++this.m;

        // --- Check for datawatcher updates ---
        if (tracker.getDataWatcher().a()) {
            // We create 2 packets
            // A normal packet:
            // A modified packet: stripped health metadata so that people don't abuse health name tags
            List<DataWatcher.WatchableObject> changedMetadata = tracker.getDataWatcher().b();
            PacketPlayOutEntityMetadata selfPacket = new PacketPlayOutEntityMetadata(this.tracker.getId(), new ArrayList<>(changedMetadata));
            selfPacket.fixHealth();
            if (!AzuriteConfig.selfPotionParticles.getValue()) {
                selfPacket.removePotionParticles();
            }

            if (Azurite.getInstance().getBetterSlowdown().handleEntityMetadata(tracker.getUniqueID(), selfPacket)) {
                // Only send if needed
                ((EntityPlayer) this.tracker).playerConnection.queueEntityTrackerPacket(selfPacket, trackerThread);
            }


            changedMetadata.removeIf(watchable -> watchable.a() == 6 && (float) watchable.b() > 0);
            if (!changedMetadata.isEmpty()) {
                dataUpdate = new PacketPlayOutEntityMetadata(this.tracker.getId(), changedMetadata);
            }
        }


        // --- Check for attributes updates (only for self) ---
        EntityPlayer entityPlayer = ((EntityPlayer) this.tracker);
        Set<AttributeInstance> changedAttributes = ((AttributeMapServer) entityPlayer.getAttributeMap()).getAttributes();
        if (!changedAttributes.isEmpty()) {
            // CraftBukkit start - Send scaled max health
            entityPlayer.getBukkitEntity().injectScaledMaxHealth(changedAttributes, false);
            // CraftBukkit end

            // Azurite - only send player attributes to yourself
            // Beanes - better slowdown
            PacketPlayOutUpdateAttributes packet = new PacketPlayOutUpdateAttributes(tracker.getId(), changedAttributes);
            if (Azurite.getInstance().getBetterSlowdown().handleAttributes(tracker.getUniqueID(), packet)) {
                entityPlayer.playerConnection.queueEntityTrackerPacket(packet, trackerThread);
            }

            changedAttributes.clear();
        }

        // --- Check for velocity updates (only for self) ---
        if (tracker.velocityChanged) {
            boolean cancelled = false;

            Player bukkitPlayer = (Player) tracker.getBukkitEntity();
            Vector velocity = bukkitPlayer.getVelocity();

            PlayerVelocityEvent event = new PlayerVelocityEvent(bukkitPlayer, velocity);
            tracker.world.getServer().getPluginManager().callEvent(event);

            if (event.isCancelled()) {
                cancelled = true;
            } else if (!velocity.equals(event.getVelocity())) {
                bukkitPlayer.setVelocity(velocity);
            }

            if (!cancelled) {
                entityPlayer.playerConnection.queueEntityTrackerPacket(new PacketPlayOutEntityVelocity(tracker), trackerThread);
            }

            tracker.velocityChanged = false;
        }

        if (vehicleUpdate != null || movementPacketUpdate != null || dataUpdate != null || headYawUpdate != null) {
            this.queueToWatchersPlayer(trackerThread, vehicleUpdate, movementPacketUpdate, dataUpdate, headYawUpdate);
        }
    }

    @Override
    public void updatePlayer(EntityPlayer watcher, int trackerThread, boolean immediate) {
        if (c(watcher)) {
            if (!trackedPlayers.contains(watcher) && e(watcher)) {
                EntityPlayer player = (EntityPlayer) tracker;
                if (!watcher.getBukkitEntity().canSee(player.getBukkitEntity())) {
                    return;
                }

                trackedPlayers.add(watcher);

                if (tracker.dead) {  // Vortex - Don't send packet if the entity is died
                    return;
                }

                List<Packet<?>> queue = immediate ? new ArrayList<>(10) : watcher.trackerQueueRef[trackerThread];

                // Beanes
                // We need to set the spawn positions to the tracker last recorded position
                // If we used the actual entity position then the next tracker update would be out of sync as we don't know how much "delta" movement has already been sent
                // Paper fixes this by sending an absolute teleport but that adds an extra performance cost, this is faster
                Packet<?> packet = new PacketPlayOutNamedEntitySpawn(player, this.xLoc, this.yLoc, this.zLoc, this.yRot, this.xRot);
                queue.add(packet);

                if (player.isSleeping()) {
                    queue.add(new PacketPlayOutBed(player, new BlockPosition(tracker)));
                }

                int id = tracker.getId();

                if (!tracker.getDataWatcher().d()) {
                    PacketPlayOutEntityMetadata meta = new PacketPlayOutEntityMetadata(id, tracker.getDataWatcher(), true);
                    if (tracker.isAlive()) meta.obfuscateHealth();
                    queue.add(meta);
                }

                EntityLiving livingEntity = (EntityLiving) tracker;

                for (int i = 0; i < 5; i++) {
                    ItemStack equipment = livingEntity.getEquipment(i);
                    if (equipment != null) {
                        queue.add(new PacketPlayOutEntityEquipment(id, i, equipment, AzuriteConfig.obfuscateEntityEquipment.getValue()));
                    }
                }

                queue.add(new PacketPlayOutEntityHeadRotation(tracker, (byte) Math.round(tracker.getHeadRotation() * 256.0F / 360.0F)));

                if (tracker.vehicle != null) {
                    queue.add(new PacketPlayOutAttachEntity(0, tracker, tracker.vehicle));
                }

                if (immediate) {
                    watcher.playerConnection.sendPackets(queue);
                }
            }
        } else if (trackedPlayers.remove(watcher)) {
            watcher.d(tracker);
        }
    }

    @Override
    public boolean c(EntityPlayer entityplayer) {
        return super.c(entityplayer) && tracker.a(entityplayer);
    }

    @Override
    public void broadcastIncludingSelf(Packet<?> packet) {
        broadcast(packet);
        ((EntityPlayer) tracker).playerConnection.sendPacket(packet);
    }

    @Override
    public void broadcastWithPredicate(Packet<?> packet, Predicate<EntityPlayer> predicate) {
        if (predicate.test(((EntityPlayer) tracker))) {
            ((EntityPlayer) tracker).playerConnection.sendPacket(packet);
        }

        super.broadcastWithPredicate(packet, predicate);
    }

    @Override
    protected Packet<PacketListenerPlayOut> c() {
        return tracker.dead ? null : new PacketPlayOutNamedEntitySpawn((EntityHuman) tracker);
    }

    private void queueToWatchersPlayer(int trackerThread, Packet<?> a, Packet<?> b, Packet<?> c, Packet<?> d) {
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
        }
    }
}
