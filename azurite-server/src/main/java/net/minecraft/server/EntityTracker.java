package net.minecraft.server;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.ObjectMapList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spigotmc.AsyncCatcher;
import org.spigotmc.TrackingRange;

import java.util.function.Predicate;

public class EntityTracker {
    private static final Logger a = LogManager.getLogger();

    private final ObjectMapList<EntityTrackerEntry> c = new ObjectMapList<>(EntityTrackerEntry.class);
    public final IntHashMap<EntityTrackerEntry> trackedEntities = new IntHashMap<>();
    private final WorldServer world; // Vortex - obf helper
    private final int e;

    public EntityTracker(WorldServer worldserver) {
        this.world = worldserver;
        this.e = 128;
    }

    public void track(Entity entity) {
        if (entity instanceof EntityPlayer) {
            addEntity(entity, 512, AzuriteConfig.trackerTicks.getValue());
        } else if (entity instanceof EntityFishingHook) {
            addEntity(entity, 64, Integer.MAX_VALUE, false); // Beanes - smooth rods
        } else if (entity instanceof EntityPotion) {
            addEntity(entity, 64, Integer.MAX_VALUE, false); // Azurite - don't update short-lived projectiles as it only makes them look worse
        } else if (entity instanceof EntityEnderPearl) {
            addEntity(entity, 64, Integer.MAX_VALUE, false); // Azurite - don't update short-lived projectiles as it only makes them look worse
        } else if (entity instanceof EntityArrow) {
            addEntity(entity, 64, Integer.MAX_VALUE, false); // Azurite - don't update short-lived projectiles as it only makes them look worse
        } else if (entity instanceof EntitySmallFireball) {
            addEntity(entity, 64, 10, false);
        } else if (entity instanceof EntityFireball) {
            addEntity(entity, 64, 10, false);
        } else if (entity instanceof EntitySnowball) {
            addEntity(entity, 64, Integer.MAX_VALUE, false); // Azurite - don't update short-lived projectiles as it only makes them look worse
        } else if (entity instanceof EntityEnderSignal) {
            addEntity(entity, 64, 4, true);
        } else if (entity instanceof EntityEgg) {
            addEntity(entity, 64, Integer.MAX_VALUE, false); // Azurite - don't update short-lived projectiles as it only makes them look worse
        } else if (entity instanceof EntityThrownExpBottle) {
            addEntity(entity, 64, 10, true);
        } else if (entity instanceof EntityFireworks) {
            addEntity(entity, 64, 10, true);
        } else if (entity instanceof EntityItem) {
            addEntity(entity, 64, 20, true);
        } else if (entity instanceof EntityMinecartAbstract) {
            addEntity(entity, 80, 3, true);
        } else if (entity instanceof EntityBoat) {
            addEntity(entity, 80, 3, true);
        } else if (entity instanceof EntitySquid) {
            addEntity(entity, 64, 3, true);
        } else if (entity instanceof EntityWither) {
            addEntity(entity, 80, 3, false);
        } else if (entity instanceof EntityBat) {
            addEntity(entity, 80, 3, false);
        } else if (entity instanceof EntityEnderDragon) {
            addEntity(entity, 160, 3, true);
        } else if (entity instanceof IAnimal) {
            addEntity(entity, 80, 3, true);
        } else if (entity instanceof EntityTNTPrimed) {
            addEntity(entity, 160, 10, true);
        } else if (entity instanceof EntityFallingBlock) {
            addEntity(entity, 160, 20, true);
        } else if (entity instanceof EntityHanging) {
            addEntity(entity, 160, Integer.MAX_VALUE, false);
        } else if (entity instanceof EntityArmorStand) {
            addEntity(entity, 160, 3, true);
        } else if (entity instanceof EntityExperienceOrb) {
            addEntity(entity, 160, 20, true);
        } else if (entity instanceof EntityEnderCrystal) {
            addEntity(entity, 256, Integer.MAX_VALUE, false);
        }
    }

    public void addEntity(Entity entity, int trackingRange, int updateFrequency) {
        addEntity(entity, trackingRange, updateFrequency, false);
    }

    public void addEntity(Entity entity, int trackingRange, int trackingFrequency, boolean flag) {
        if (AzuriteConfig.hideSandEntity.getValue() && entity instanceof EntityFallingBlock || AzuriteConfig.hideTntEntity.getValue() && entity instanceof EntityTNTPrimed) {
            return;
        }

        AsyncCatcher.catchOp("entity track");
        trackingRange = TrackingRange.getEntityTrackingRange(entity, trackingRange);
        if (trackingRange > e)
            trackingRange = e;

        try {
            if (trackedEntities.b(entity.getId()))
                throw new IllegalStateException("Entity is already tracked!");

            EntityTrackerEntry entitytrackerentry = entity.getEntry(trackingRange, trackingFrequency, flag);
            trackedEntities.a(entity.getId(), entitytrackerentry);
            c.add(entitytrackerentry);
            entitytrackerentry.addNearPlayers(-1, true); // Azurite

        } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.a(throwable, "Adding entity to track");
            CrashReportSystemDetails crashreportsystemdetails = crashreport.a("Entity To Track");
            crashreportsystemdetails.a("Tracking range", trackingRange + " blocks");
            final int finalI = trackingRange;
            crashreportsystemdetails.a("Update interval", () -> {
                String s = "Once per " + finalI + " ticks";
                if (finalI == Integer.MAX_VALUE)
                    s = "Maximum (" + s + ")";
                return s;
            });
            entity.appendEntityCrashDetails(crashreportsystemdetails);
            CrashReportSystemDetails crashreportsystemdetails1 = crashreport.a("Entity That Is Already Tracked");
            trackedEntities.get(entity.getId()).tracker.appendEntityCrashDetails(crashreportsystemdetails1);
            try {
                throw new ReportedException(crashreport);
            } catch (ReportedException reportedexception) {
                a.error("\"Silently\" catching entity tracking error.", reportedexception);
            }
        }
    }

    public void untrackEntity(Entity entity) {
        AsyncCatcher.catchOp("entity untrack");
        if (entity instanceof EntityPlayer) {
            EntityPlayer entityplayer = (EntityPlayer) entity;
            for (EntityTrackerEntry entitytrackerentry : c) {
                entitytrackerentry.clear(entityplayer);
            }
        }
        EntityTrackerEntry entitytrackerentry1 = trackedEntities.d(entity.getId());
        if (entitytrackerentry1 != null) {
            c.remove(entitytrackerentry1);
            entitytrackerentry1.a();
        }
    }

    public void updatePlayers() {
        Azurite.getInstance().getThreadingManager().getTrackerExecutor().updatePlayers(c); // Azurite
    }

    public void a(EntityPlayer entityplayer) { // void B() EntityPlayer
    }

    public void a(EntityPlayer entityplayer, Chunk chunk) {
        for (EntityTrackerEntry entitytrackerentry : this.c) {
            if (entitytrackerentry.tracker != entityplayer && entitytrackerentry.tracker.ae == chunk.locX && entitytrackerentry.tracker.ag == chunk.locZ)
                entitytrackerentry.updatePlayer(entityplayer);
        }
    }

    public void a(Entity entity, Packet<?> packet) {
        EntityTrackerEntry entitytrackerentry = trackedEntities.get(entity.getId());
        if (entitytrackerentry != null)
            entitytrackerentry.broadcast(packet);
    }

    public void sendPacketToEntity(Entity entity, Packet<?> packet) {
        EntityTrackerEntry entitytrackerentry = trackedEntities.get(entity.getId());
        if (entitytrackerentry != null)
            entitytrackerentry.broadcastIncludingSelf(packet);
    }

    public void broadcastWithPredicate(Entity entity, Packet<?> packet, Predicate<EntityPlayer> predicate) {
        EntityTrackerEntry entitytrackerentry = trackedEntities.get(entity.getId());
        if (entitytrackerentry != null)
            entitytrackerentry.broadcastWithPredicate(packet, predicate);
    }

    public void untrackPlayer(EntityPlayer entityplayer) {
        for (EntityTrackerEntry entitytrackerentry : this.c) {
            entitytrackerentry.clear(entityplayer);
        }
    }
}