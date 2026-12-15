package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.utils.Utils;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongListIterator;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.util.NumberConversions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Explosion {

    public static double[] densityVectors;
    public static double[] blockVectors;

    static {
        final DoubleArrayList coords = new DoubleArrayList();
        float f = 0.0f;
        while (f <= 1.0f) {
            float f1 = 0.0f;
            while (f1 <= 1.0f) {
                float f2 = 0.0f;
                while (f2 <= 1.0f) {
                    coords.add(f);
                    coords.add(f1);
                    coords.add(f2);
                    f2 += 0.3378378334839559F;
                }
                f1 += 0.3378378334839559F;
            }
            f += 0.3378378334839559F;
        }
        densityVectors = coords.toDoubleArray();
    }

    static {
        final DoubleArrayList coords = new DoubleArrayList();
        for (int k = 0; k < 16; k++) {
            for (int i = 0; i < 16; i++) {
                for (int j = 0; j < 16; j++) {
                    if (k == 0 || k == 15 || i == 0 || i == 15 || j == 0 || j == 15) {
                        double d0 = (k / 15.0F * 2.0F - 1.0F);
                        double d1 = (i / 15.0F * 2.0F - 1.0F);
                        double d2 = (j / 15.0F * 2.0F - 1.0F);
                        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                        coords.add(d0 / d3 * 0.30000001192092896D);
                        coords.add(d1 / d3 * 0.30000001192092896D);
                        coords.add(d2 / d3 * 0.30000001192092896D);
                    }
                }
            }
        }
        blockVectors = coords.toDoubleArray();
    }

    public final Entity source;
    private final boolean a;
    private final boolean b;
    private final World world;
    private final double posX;
    private final double posY;
    private final double posZ;
    private final float size;
    private final LongArrayList blocks = new LongArrayList(); // Azurite - Store the position in long value instead of block position allocations
    private final Map<EntityHuman, Vec3D> k = Maps.newHashMap();
    public boolean wasCanceled;

    public Explosion(World world, Entity entity, double d0, double d1, double d2, float f, boolean flag, boolean flag1) {
        this.world = world;
        this.source = entity;
        this.size = (float) Math.max(f, 0.0);
        this.posX = d0;
        this.posY = d1;
        this.posZ = d2;
        this.a = flag;
        this.b = flag1;
    }

    public void a() {
        if (size < 0.1f)
            return;

        int floorPosX = MathHelper.floor(posX), floorPosY = MathHelper.floor(posY), floorPosZ = MathHelper.floor(posZ);
        Chunk chunk = world.getChunkAt(floorPosX >> 4, floorPosZ >> 4);

        if (!chunk.getBlockData(floorPosX, floorPosY, floorPosZ).getBlock().getMaterial().isLiquid()) {
            handleBlocks(chunk);
        }

        float strength = size * AzuriteConfig.explosionEntityPower.getValue().floatValue();
        Vec3D vec3d = new Vec3D(posX, posY, posZ);

        int minX = MathHelper.floor(posX - strength - 1.0D) >> 4;
        int maxX = MathHelper.floor(posX + strength + 1.0D) >> 4;

        int minY = MathHelper.clamp(MathHelper.floor(posY - strength - 1.0D) >> 4, 0, 15);
        int maxY = MathHelper.clamp(MathHelper.floor(posY + strength + 1.0D) >> 4, 0, 15);

        int minZ = MathHelper.floor(posZ - strength - 1.0D) >> 4;
        int maxZ = MathHelper.floor(posZ + strength + 1.0D) >> 4;

        for (int chunkX = minX; chunkX <= maxX; chunkX++) {
            for (int chunkZ = minZ; chunkZ <= maxZ; chunkZ++) {
                if (Utils.isInvalidChunk(chunk, chunkX, chunkZ))
                    chunk = world.getChunkIfLoaded(chunkX, chunkZ);

                if (chunk != null)
                    for (int chunkY = minY; chunkY <= maxY; chunkY++)
                        handleEntities(new ArrayList<>(chunk.entitySlices[chunkY]), vec3d, strength);
            }
        }
    }

    public void a(boolean flag) {
        if (AzuriteConfig.explosionSounds.getValue())
            world.makeSound(posX, posY, posZ, "random.explode", source instanceof EntityTNTPrimed ? world.paperSpigotConfig.tntExplosionVolume : 4.0f, (1.0f + (world.random.nextFloat() - world.random.nextFloat()) * 0.2f) * 0.7f);

        if (AzuriteConfig.explosionParticles.getValue()) {
            if (size >= 2.0f && b) {
                world.addParticle(EnumParticle.EXPLOSION_HUGE, posX, posY, posZ, 1.0, 0.0, 0.0, EnumParticle.EMPTY_ARRAY);
            } else {
                world.addParticle(EnumParticle.EXPLOSION_LARGE, posX, posY, posZ, 1.0, 0.0, 0.0, EnumParticle.EMPTY_ARRAY);
            }
        }

        Chunk chunk = null;
        if (b) {
            List<org.bukkit.block.Block> bukkitBlocks;
            boolean cancelled;

            CraftWorld bworld = world.getWorld();
            CraftEntity explode = source == null ? null : source.getBukkitEntity();
            Location location = new Location(bworld, posX, posY, posZ);
            float yield;

            List<org.bukkit.block.Block> blockList = Lists.newArrayList();
            for (int i = blocks.size() - 1; i >= 0; i--) {
                long cpos = blocks.getLong(i); // Azurite
                org.bukkit.block.Block bblock = bworld.getBlockAt(BlockPosition.getXFromLong(cpos), BlockPosition.getYFromLong(cpos), BlockPosition.getZFromLong(cpos));
                if (bblock.getType() != org.bukkit.Material.AIR)
                    blockList.add(bblock);
            }

            if (explode != null) {
                EntityExplodeEvent event = new EntityExplodeEvent(explode, location, blockList, 0.3F);
                world.getServer().getPluginManager().callEvent(event);
                cancelled = event.isCancelled();
                bukkitBlocks = event.blockList();
                yield = event.getYield();
            } else {
                BlockExplodeEvent event = new BlockExplodeEvent(location.getBlock(), blockList, 0.3F);
                world.getServer().getPluginManager().callEvent(event);
                cancelled = event.isCancelled();
                bukkitBlocks = event.blockList();
                yield = event.getYield();
            }

            blocks.clear();

            for (org.bukkit.block.Block bblock : bukkitBlocks) {
                blocks.add(BlockPosition.asLong(bblock.getX(), bblock.getY(), bblock.getZ())); // Azurite
            }

            if (cancelled) {
                wasCanceled = true;
                return;
            }

            LongListIterator iterator = blocks.iterator();

            while (iterator.hasNext()) {
                long position = iterator.nextLong();
                BlockPosition blockPosition = BlockPosition.fromLong(position);
                int x = blockPosition.getX(), y = blockPosition.getY(), z = blockPosition.getZ();
                int chunkX = x >> 4, chunkZ = z >> 4;

                if (Utils.isInvalidChunk(chunk, chunkX, chunkZ))
                    chunk = world.getChunkAt(chunkX, chunkZ);

                IBlockData iblockdata = world.getType(chunk, x, y, z, true);
                Block block = iblockdata.getBlock();
                if (block.getMaterial() != Material.AIR) {
                    if (block.explosionDurability > 0) {
                        int durability = world.getDurability(chunk, x, y, z) - 1;

                        if (durability > 0) {
                            world.setDurability(chunk, x, y, z, durability);
                            iterator.remove();
                            continue;
                        }
                    }

                    if (AzuriteConfig.dropExplosionBlocks.getValue() && block.a(this))
                        block.dropNaturally(world, blockPosition, iblockdata, yield, 0);

                    world.setTypeAndData(chunk, blockPosition, Blocks.AIR.getBlockData(), 3, true, false);
                    block.wasExploded(world, blockPosition, this);

                } else {
                    if (a) {
                        if (world.random.nextInt(3) == 0 && world.getType(chunk, x, y - 1, z, true).getBlock().o()
                                && !CraftEventFactory.callBlockIgniteEvent(world, chunk, x, y, z, this).isCancelled()) {
                            world.setTypeAndData(chunk, blockPosition, Blocks.FIRE.getBlockData(), 3, true, false);
                        }
                    }
                }
            }
        }
    }

    public void handleEntities(List<Entity> list, Vec3D vec3d, float strength) {
        double lastX = Integer.MAX_VALUE, // always cache first iteration
                lastY = 0,
                lastZ = 0,
                density = 0,
                distance = 0;

        for (Entity entity : list) {
            if (!entity.aW() && !entity.dead) {
                double distX = entity.locX - posX,
                        distY = (entity.locY + entity.getHeadHeight()) - posY,
                        distZ = entity.locZ - posZ;
                if (lastX != entity.locX || lastY != entity.locY || lastZ != entity.locZ) {

                    // If distance is higher than 8 or equal 0 we skip the entity
                    double distSquared = distX * distX + distY * distY + distZ * distZ;
                    if (distSquared > 64 || distSquared == 0)
                        continue;

                    lastX = entity.locX;
                    lastY = entity.locY;
                    lastZ = entity.locZ;

                    distance = Math.sqrt(distSquared); // get the real distance
                    density = (1.0D - distance / strength) * getBlockDensity(vec3d, entity.boundingBox);
                }

                distX /= distance;
                distY /= distance;
                distZ /= distance;

                if (entity instanceof EntityTNTPrimed || entity instanceof EntityFallingBlock) {
                    entity.g(distX * density, distY * density, distZ * density);
                    continue;
                }

                CraftEventFactory.entityDamage = this.source;
                entity.forceExplosionKnockback = false;
                boolean wasDamaged = entity.damageEntity(DamageSource.explosion(this), (int) ((density * density + density) / 2 * 8 * strength + 1));
                CraftEventFactory.entityDamage = null;

                if (wasDamaged || entity.forceExplosionKnockback) {
                    double multiplier = (entity instanceof EntityPlayer && world.paperSpigotConfig.disableExplosionKnockback) ? 0 : EnchantmentProtection.a(entity, density);
                    entity.g(distX * multiplier, distY * multiplier * AzuriteConfig.tntYVelocityMultiplier.getValue(), distZ * multiplier);
                    if (entity instanceof EntityHuman && !((EntityHuman) entity).abilities.isInvulnerable && !world.paperSpigotConfig.disableExplosionKnockback)
                        k.put((EntityHuman) entity, new Vec3D(distX * density, distY * density, distZ * density));
                }
            }
        }
        world.rayTraceCache.clear();
    }

    private void handleBlocks(Chunk chunk) {
        int lastX = 0, lastY = 0, lastZ = 0;

        float explosionPower = AzuriteConfig.explosionBlockPower.getValue().floatValue();
        for (int i = 0, length = blockVectors.length; i < length;) {
            float power = size * explosionPower, resistance = 0.0F;
            double stepX = posX, stepY = posY, stepZ = posZ;
            double x = blockVectors[i], y = blockVectors[i + 1], z = blockVectors[i + 2];
            i += 3;

            for (; power > 0.0F; power -= 0.22500001F) {
                int floorX = NumberConversions.floor(stepX), floorY = NumberConversions.floor(stepY), floorZ = NumberConversions.floor(stepZ);
                if (lastX != floorX || lastY != floorY || lastZ != floorZ) {
                    lastX = floorX;
                    lastY = floorY;
                    lastZ = floorZ;

                    int chunkX = floorX >> 4, chunkZ = floorZ >> 4;
                    if (Utils.isInvalidChunk(chunk, chunkX, chunkZ))
                        chunk = world.getChunkAt(chunkX, chunkZ);

                    Block block = chunk.getBlockData(floorX, floorY, floorZ).getBlock();
                    if (block.getMaterial().isLiquid())
                        break;

                    if (block != Blocks.AIR && floorY < 256 && floorY >= 0) {
                        if (block.explosionDurability > 0) {
                            if (AzuriteConfig.damageOnlyByTNT.getValue() && !(source instanceof EntityTNTPrimed))
                                break;

                            int durability = world.getDurability(chunk, floorX, floorY, floorZ);
                            if (durability < 0) // skip block with invalid durability
                                break;

                            // if the time is to break the block, we just set this,
                            // otherwise we skip the block
                            if (durability <= 1)
                                resistance = block.explosionResistance;
                        } else {
                            resistance = block.explosionResistance;
                        }
                        power -= resistance;
                        if (power > 0.0F) {
                            long position = BlockPosition.asLong(floorX, floorY, floorZ); // Azurite

                            if (!blocks.contains(position)) {
                                blocks.add(position);
                            }
                        }
                    }
                } else {
                    power -= resistance;
                }
                stepX += x;
                stepY += y;
                stepZ += z;
            }
        }
    }

    public Map<EntityHuman, Vec3D> b() {
        return this.k;
    }

    public LongArrayList getBlocks() {
        return this.blocks;
    }

    private float getBlockDensity(Vec3D vec3d, AxisAlignedBB aabb) {
        int key = genKey(this, aabb);
        float blockDensity = world.explosionDensityCache.get(key);
        if (blockDensity == -1.0F) {
            blockDensity = world.getExplosionDensity(vec3d, aabb);
            world.explosionDensityCache.put(key, blockDensity);
        }
        return blockDensity;
    }

    private int genKey(Explosion explosion, AxisAlignedBB aabb) {
        int result = explosion.world.hashCode();
        long temp = Double.doubleToLongBits(explosion.posX);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(explosion.posY);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(explosion.posZ);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(aabb.a);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(aabb.b);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(aabb.c);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(aabb.d);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(aabb.e);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        temp = Double.doubleToLongBits(aabb.f);
        result = 31 * result + (int) (temp ^ temp >>> 32L);
        return result;
    }

    public EntityLiving getSource() {
        return this.source == null ? null : (this.source instanceof EntityTNTPrimed ? ((EntityTNTPrimed) this.source).getSource() : (this.source instanceof EntityLiving ? (EntityLiving) this.source : (this.source instanceof EntityFireball ? ((EntityFireball) this.source).shooter : null)));
    }

    public Explosion cancel() {
        wasCanceled = true;
        return this;
    }

    public void clearBlocks() {
        this.blocks.clear();
    }
}
