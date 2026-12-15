package dev.azurite.spigot.optimizations;

import com.google.common.base.Function;
import com.google.common.base.Predicate;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.*;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class PlayerMap {

    public static final int CHUNK_BITS = 5;
    public final Long2ObjectOpenHashMap<ObjectMapList<EntityPlayer>> map = new Long2ObjectOpenHashMap<>();
    public static long xzToKey(long x, long z) {
        return (x << 32) + z - Integer.MIN_VALUE;
    }

    public void add(EntityPlayer player) {
        int x = MathHelper.floor(player.locX) >> CHUNK_BITS;
        int z = MathHelper.floor(player.locZ) >> CHUNK_BITS;
        long key = xzToKey(x, z);
        ObjectMapList<EntityPlayer> list = map.get(key);
        if (list == null) {
            list = new ObjectMapList<>(EntityPlayer.class);
            map.put(key, list);
        }
        list.add(player);
        player.playerMapX = x;
        player.playerMapZ = z;
    }

    public void move(EntityPlayer player) {
        int x = MathHelper.floor(player.locX) >> CHUNK_BITS;
        int z = MathHelper.floor(player.locZ) >> CHUNK_BITS;

        // did we move?
        if (x == player.playerMapX && z == player.playerMapZ) {
            return;
        }

        // do remove
        long key = xzToKey(player.playerMapX, player.playerMapZ);
        ObjectMapList<EntityPlayer> list = map.get(key);
        if (list != null) {
            list.remove(player);
            if (list.isEmpty()) {
                map.remove(key);
            }
        }

        // do add
        key = xzToKey(x, z);
        list = map.get(key);
        if (list == null) {
            list = new ObjectMapList<>(EntityPlayer.class);
            map.put(key, list);
        }
        list.add(player);
        player.playerMapX = x;
        player.playerMapZ = z;
    }

    public void remove(EntityPlayer player) {
        long key = xzToKey(player.playerMapX, player.playerMapZ);
        List<EntityPlayer> list = map.get(key);
        if (list == null) {
            // player has not yet been added to this playermap, this happens when teleporting to another world during PlayerJoinEvent
            return;
        }
        list.remove(player);
        if (list.isEmpty()) {
            map.remove(key);
        }
    }

    public void forEachNearby(double x, double y, double z, double distance, boolean useRadius, Consumer<EntityPlayer> function) {
        for (int chunkX = MathHelper.floor(x - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));

                if (players != null) {
                    for (EntityPlayer player : players) {
                        if (!useRadius || player.e(x, y, z) < distance * distance) {
                            function.accept(player);
                        }
                    }
                }
            }
        }
    }

    public EntityPlayer getNearestPlayer(double x, double y, double z, double distance) {
        double bestDistanceSqrd = -1.0;
        EntityPlayer bestPlayer = null;

        for (int chunkX = MathHelper.floor(x - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));
                if (players != null) {
                    for (EntityPlayer player : players) {
                        double playerDistSqrd = player.e(x, y, z);
                        if (playerDistSqrd < distance * distance && (bestDistanceSqrd == -1.0 || playerDistSqrd < bestDistanceSqrd)) {
                            bestDistanceSqrd = playerDistSqrd;
                            bestPlayer = player;
                        }
                    }
                }
            }
        }
        return bestPlayer;
    }

    public boolean isPlayerNearby(double x, double y, double z, double distance, boolean respectSpawningApi) {
        for (int chunkX = MathHelper.floor(x - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));
                if (players != null) {
                    for (EntityPlayer player : players) {
                        if (player != null && !player.dead && (!respectSpawningApi || player.affectsSpawning)) {
                            double playerDistSqrd = player.e(x, y, z);
                            if (playerDistSqrd < distance * distance) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public EntityPlayer getNearbyPlayer(double x, double y, double z, double distance, boolean respectSpawningApi) {
        return getNearbyPlayer(x, y, z, distance, respectSpawningApi, true);
    }

    public EntityPlayer getNearbyPlayer(double x, double y, double z, double distance, boolean respectSpawningApi, boolean best) {
        double bestDistanceSqrd = -1.0;
        EntityPlayer bestPlayer = null;

        for (int chunkX = MathHelper.floor(x - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));
                if (players != null) {
                    for (EntityPlayer player : players) {
                        if (player != null && !player.dead && (!respectSpawningApi || player.affectsSpawning)) {
                            double playerDistSqrd = player.e(x, y, z);
                            if (playerDistSqrd < distance * distance && (bestDistanceSqrd == -1.0 || playerDistSqrd < bestDistanceSqrd)) {
                                bestDistanceSqrd = playerDistSqrd;
                                if (!best) return player;
                                bestPlayer = player;
                            }
                        }
                    }
                }
            }
        }

        return bestPlayer;
    }

    public boolean shouldActivate(Entity entity, double distance, boolean respectSpawningApi) {
        double entityX = entity.locX;
        double entityY = entity.locY;
        double entityZ = entity.locZ;

        for (int chunkX = MathHelper.floor(entityX - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(entityX + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(entityZ - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(entityZ + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));

                if (players == null) continue;

                for (EntityPlayer player : players) {
                    if (player != null && !player.dead && (!respectSpawningApi || player.affectsSpawning)) {
                        double playerX1 = player.locX - distance;
                        double playerY1 = player.locY - distance;
                        double playerZ1 = player.locZ - distance;

                        double playerX2 = player.locX + distance;
                        double playerY2 = player.locY + distance;
                        double playerZ2 = player.locZ + distance;

                        // Bounding box
                        if (entityX >= playerX1 && entityY >= playerY1 && entityZ >= playerZ1 && entityX <= playerX2 && entityY <= playerY2 && entityZ <= playerZ2) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public List<EntityPlayer> getNearbyPlayersIgnoreHeight(double x, double z, double distance) {
        List<EntityPlayer> toReturn = null;

        for (int chunkX = MathHelper.floor(x - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));
                if (players != null) {
                    for (EntityPlayer player : players) {
                        if (player != null && !player.dead && Math.abs(player.locX - x) <= distance && Math.abs(player.locZ - z) <= distance) {
                            if (toReturn == null) {
                                toReturn = new ObjectMapList<>(EntityPlayer.class);
                            }
                            toReturn.add(player);
                        }
                    }
                }
            }
        }

        return toReturn == null ? Collections.emptyList() : toReturn;
    }

    public EntityPlayer getNearestAttackablePlayer(double x, double y, double z, double maxXZ, double maxY, Function<EntityHuman, Double> visibility) {
        return getNearestAttackablePlayer(x, y, z, maxXZ, maxY, visibility, null);
    }

    public EntityPlayer getNearestAttackablePlayer(double x, double y, double z, double maxXZ, double maxY, Function<EntityHuman, Double> visibility, Predicate<EntityHuman> condition) {
        double bestDistanceSqrd = -1.0;
        EntityPlayer bestPlayer = null;

        for (int chunkX = MathHelper.floor(x - maxXZ) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + maxXZ) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - maxXZ) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + maxXZ) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));
                if (players != null) {
                    for (EntityPlayer player : players) {
                        if (!player.abilities.isInvulnerable && player.isAlive() && (condition == null || condition.apply(player))) {
                            double dx = player.locX - x;
                            double dz = player.locZ - z;
                            double playerDistSqrd = dx * dx + dz * dz;
                            double dy = Math.abs(player.locY - y);
                            double distForPlayer = maxXZ;

                            if (player.isSneaking()) {
                                distForPlayer *= 0.8;
                            }

                            if (visibility != null) {
                                Double v = visibility.apply(player);
                                if (v != null) {
                                    distForPlayer *= v;
                                }
                            }

                            // mojang mistake squaring maxY?
                            if ((maxY < 0.0 || dy < maxY * maxY) && playerDistSqrd < distForPlayer * distForPlayer && (bestDistanceSqrd == -1.0 || playerDistSqrd < bestDistanceSqrd)) {
                                bestDistanceSqrd = playerDistSqrd;
                                bestPlayer = player;
                            }
                        }
                    }
                }
            }
        }

        return bestPlayer;
    }

    public void sendPacketNearby(EntityPlayer source, double x, double y, double z, double distance, Packet<?> packet) {
        this.sendPacketNearby(source, x, y, z, distance, packet, false);
    }

    public void sendPacketNearby(EntityPlayer source, double x, double y, double z, double distance, Packet<?> packet, boolean self) {
        for (int chunkX = MathHelper.floor(x - distance) >> CHUNK_BITS; chunkX <= MathHelper.floor(x + distance) >> CHUNK_BITS; chunkX++) {
            for (int chunkZ = MathHelper.floor(z - distance) >> CHUNK_BITS; chunkZ <= MathHelper.floor(z + distance) >> CHUNK_BITS; chunkZ++) {
                List<EntityPlayer> players = map.get(xzToKey(chunkX, chunkZ));
                if (players != null) {
                    for (EntityPlayer player : players) {
                        // don't send self
                        if (!self && player == source) {
                            continue;
                        }

                        // bukkit visibility api
                        if (source != null && !player.getBukkitEntity().canSee(source.getBukkitEntity())) {
                            continue;
                        }

                        double playerDistSqrd = player.e(x, y, z);
                        if (playerDistSqrd < distance * distance) {
                            player.playerConnection.sendPacket(packet);
                        }
                    }
                }
            }
        }
    }
}