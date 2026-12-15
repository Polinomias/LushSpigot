package net.minecraft.server;

import com.google.common.collect.Lists;
import dev.azurite.spigot.configs.AzuriteConfig;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;

import java.util.List;

public abstract class MobSpawnerAbstract {

    public int spawnDelay = 20;
    private String mobName = "Pig";
    private final List<MobSpawnerAbstract.a> mobs = Lists.newArrayList();
    private MobSpawnerAbstract.a spawnData;
    private int tickDelay = 0; // PaperSpigot

    public MobSpawnerAbstract() {
    }

    public String getMobName() {
        if (i() == null) {
            if (mobName == null)
                mobName = "Pig";
            else if (mobName.equals("Minecart"))
                mobName = "MinecartRideable";
            return mobName;
        }
        return i().d;
    }

    public void setMobName(String s) {
        this.mobName = s;
    }

    private boolean g() {
        BlockPosition blockposition = b();
        return a().isPlayerNearbyWhoAffectsSpawning(blockposition.getX() + 0.5D, blockposition.getY() + 0.5D, blockposition.getZ() + 0.5D, AzuriteConfig.playerSpawnRange.getValue());
    }

    public void c() {
        // PaperSpigot start - Configurable mob spawner tick rate
        if (spawnDelay > 0 && --tickDelay > 0)
            return;
        World world = a();

        tickDelay = world.paperSpigotConfig.mobSpawnerTickRate;
        // PaperSpigot end

        BlockPosition blockposition = b();

        if (AzuriteConfig.playerSpawnRange.getValue() <= 0 || g()) {
            if (spawnDelay < -tickDelay) { // PaperSpigot
                h();
            }

            if (spawnDelay > 0) {
                spawnDelay -= tickDelay; // PaperSpigot
                return;
            }

            boolean spawned = false;

            for (int i = 0; i < AzuriteConfig.spawnCount.getValue(); ++i) {
                int chunkMobLimit = AzuriteConfig.chunkMobLimit.getValue();

                if (chunkMobLimit > 0) {
                    Chunk chunk = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()).getChunk();
                    int amount = 0;
                    for (org.bukkit.entity.Entity e : chunk.getEntities()) {
                        if (e instanceof LivingEntity && !e.isDead()) {
                            if (amount++ > chunkMobLimit)
                                return;
                        }
                    }
                }

                Entity entity = EntityTypes.createEntityByName(getMobName(), world);

                if (entity == null) {
                    return;
                }

                double range = AzuriteConfig.spawnRange.getValue();
                int nearbyEntitiesLimit = AzuriteConfig.maximumNearbyEntities.getValue();

                if (nearbyEntitiesLimit > 0) {
                    int entityCount = world.a(entity.getClass(), new AxisAlignedBB(blockposition.getX(), blockposition.getY(), blockposition.getZ(), blockposition.getX() + 1, blockposition.getY() + 1, blockposition.getZ() + 1).grow(range, range, range)).size();
                    if (entityCount >= nearbyEntitiesLimit) {
                        h();
                        return;
                    }
                }

                double locX = blockposition.getX() + (world.random.nextDouble() - world.random.nextDouble()) * range + 0.5D;
                double locY = (blockposition.getY() + world.random.nextInt(3) - 1);
                double locZ = blockposition.getZ() + (world.random.nextDouble() - world.random.nextDouble()) * range + 0.5D;

                EntityInsentient entityinsentient = entity instanceof EntityInsentient ? (EntityInsentient) entity : null;

                entity.fromMobSpawner = true;
                entity.setPosition(locX, locY, locZ);

                if (entityinsentient == null || entityinsentient.canSpawn() && (!AzuriteConfig.lightLevelCheck.getValue() || entityinsentient.bR())) {
                    a(entity, false);
                    if (AzuriteConfig.spawnerParticles.getValue()) {
                        world.triggerEffect(2004, blockposition, 0);
                        if (entityinsentient != null)
                            entityinsentient.y();
                    }
                    spawned = true;
                }
            }

            if (spawned) {
                h();
            }
        }
    }

    private Entity a(Entity entity, boolean flag) {
        MobSpawnerAbstract.a spawnData = i();
        if (spawnData != null) {
            NBTTagCompound nbttagcompound = new NBTTagCompound();

            entity.d(nbttagcompound);

            for (String s : spawnData.c.c()) {
                nbttagcompound.set(s, spawnData.c.get(s).clone());
            }

            entity.f(nbttagcompound);

            if (entity.world != null) {
                SpawnerSpawnEvent event = CraftEventFactory.callSpawnerSpawnEvent(entity, b().getX(), b().getY(), b().getZ());
                if (!event.isCancelled()) {
                    if (entity instanceof EntityInsentient && AzuriteConfig.mobAISpawners.getValue()) {
                        ((EntityInsentient) entity).intelligence = true;
                    }

                    entity.fromMobSpawner = true;
                    entity.world.addEntity(entity, CreatureSpawnEvent.SpawnReason.SPAWNER);
                }
            }

            NBTTagCompound nbttagcompound1;

            for (Entity entity1 = entity; nbttagcompound.hasKeyOfType("Riding", 10); nbttagcompound = nbttagcompound1) {
                nbttagcompound1 = nbttagcompound.getCompound("Riding");
                Entity entity2 = EntityTypes.createEntityByName(nbttagcompound1.getString("id"), entity.world);

                if (entity2 != null) {
                    if (entity2 instanceof EntityInsentient && AzuriteConfig.mobAISpawners.getValue()) {
                        ((EntityInsentient) entity2).intelligence = true;
                    }

                    NBTTagCompound nbttagcompound2 = new NBTTagCompound();

                    entity2.d(nbttagcompound2);

                    for (String s1 : nbttagcompound1.c()) {
                        NBTBase nbtbase1 = nbttagcompound1.get(s1);

                        nbttagcompound2.set(s1, nbtbase1.clone());
                    }

                    entity2.f(nbttagcompound2);
                    entity2.setPositionRotation(entity1.locX, entity1.locY, entity1.locZ, entity1.yaw, entity1.pitch);
                    // CraftBukkit start - call SpawnerSpawnEvent, skip if cancelled
                    SpawnerSpawnEvent event = CraftEventFactory.callSpawnerSpawnEvent(entity2, b().getX(), b().getY(), b().getZ());
                    if (event.isCancelled()) {
                        continue;
                    }
                    if (entity.world != null) {
                        entity.world.addEntity(entity2, CreatureSpawnEvent.SpawnReason.SPAWNER); // CraftBukkit
                    }

                    entity1.mount(entity2);
                }

                entity1 = entity2;
            }
        } else if (entity instanceof EntityLiving && entity.world != null) {
            if (entity instanceof EntityInsentient) {
                if (AzuriteConfig.mobAISpawners.getValue()) {
                    ((EntityInsentient) entity).intelligence = true;
                }
                ((EntityInsentient) entity).prepare(entity.world.E(MathHelper.floor(entity.locX), MathHelper.floor(entity.locY), MathHelper.floor(entity.locZ)), null);
            }
            SpawnerSpawnEvent event = CraftEventFactory.callSpawnerSpawnEvent(entity, b().getX(), b().getY(), b().getZ());
            if (!event.isCancelled()) {
                entity.fromMobSpawner = true;
                entity.world.addEntity(entity, CreatureSpawnEvent.SpawnReason.SPAWNER);
            }
        }

        return entity;
    }

    private void h() {
        int maxSpawnDelay = AzuriteConfig.maximumSpawnDelay.getValue(), minSpawnDelay = AzuriteConfig.minimumSpawnDelay.getValue();
        if (maxSpawnDelay <= minSpawnDelay) {
            spawnDelay = minSpawnDelay;
        } else {
            spawnDelay = minSpawnDelay + a().random.nextInt(maxSpawnDelay - minSpawnDelay);
        }
        if (!mobs.isEmpty())
            a(WeightedRandom.a(a().random, mobs));
        a(1);
    }

    public void a(NBTTagCompound nbttagcompound) {
        mobName = nbttagcompound.getString("EntityId");
        spawnDelay = nbttagcompound.getShort("Delay");
        mobs.clear();

        if (nbttagcompound.hasKeyOfType("SpawnPotentials", 9)) {
            NBTTagList nbttaglist = nbttagcompound.getList("SpawnPotentials", 10);
            for (int i = 0; i < nbttaglist.size(); ++i) {
                mobs.add(new MobSpawnerAbstract.a(nbttaglist.get(i)));
            }
        }

        if (nbttagcompound.hasKeyOfType("SpawnData", 10)) {
            a(new MobSpawnerAbstract.a(nbttagcompound.getCompound("SpawnData"), this.mobName));
        } else {
            a((MobSpawnerAbstract.a) null);
        }

    }

    public void b(NBTTagCompound nbttagcompound) {
        String s = getMobName();

        if (!StringUtils.isEmpty(s)) {
            nbttagcompound.setString("EntityId", s);
            nbttagcompound.setShort("Delay", (short) spawnDelay);
            nbttagcompound.setShort("MinSpawnDelay", AzuriteConfig.minimumSpawnDelay.getValue().shortValue());
            nbttagcompound.setShort("MaxSpawnDelay", AzuriteConfig.maximumSpawnDelay.getValue().shortValue());
            nbttagcompound.setShort("SpawnCount", AzuriteConfig.spawnCount.getValue().shortValue());
            nbttagcompound.setShort("MaxNearbyEntities", AzuriteConfig.maximumNearbyEntities.getValue().shortValue());
            nbttagcompound.setShort("RequiredPlayerRange", AzuriteConfig.playerSpawnRange.getValue().shortValue());
            nbttagcompound.setShort("SpawnRange", AzuriteConfig.spawnRange.getValue().shortValue());
            if (i() != null) {
                nbttagcompound.set("SpawnData", i().c.clone());
            }

            if (i() != null || !mobs.isEmpty()) {
                NBTTagList nbttaglist = new NBTTagList();

                if (!mobs.isEmpty()) {
                    for (a mob : mobs) {
                        nbttaglist.add(mob.a());
                    }
                } else {
                    nbttaglist.add(i().a());
                }

                nbttagcompound.set("SpawnPotentials", nbttaglist);
            }

        }
    }

    public boolean b(int i) {
        return false;
    }

    private MobSpawnerAbstract.a i() {
        return spawnData;
    }

    public void a(MobSpawnerAbstract.a spawnData) {
        this.spawnData = spawnData;
    }

    public abstract void a(int i);

    public abstract World a();

    public abstract BlockPosition b();

    public class a extends WeightedRandom.WeightedRandomChoice {
        private final NBTTagCompound c;
        private final String d;

        public a(NBTTagCompound nbttagcompound) {
            this(nbttagcompound.getCompound("Properties"), nbttagcompound.getString("Type"), nbttagcompound.getInt("Weight"));
        }

        public a(NBTTagCompound nbttagcompound, String s) {
            this(nbttagcompound, s, 1);
        }

        private a(NBTTagCompound nbttagcompound, String s, int i) {
            super(i);
            if (s.equals("Minecart")) {
                if (nbttagcompound != null) {
                    s = EntityMinecartAbstract.EnumMinecartType.a(nbttagcompound.getInt("Type")).b();
                } else {
                    s = "MinecartRideable";
                }
            }

            this.c = nbttagcompound;
            this.d = s;
        }

        public NBTTagCompound a() {
            NBTTagCompound nbttagcompound = new NBTTagCompound();

            nbttagcompound.set("Properties", this.c);
            nbttagcompound.setString("Type", this.d);
            nbttagcompound.setInt("Weight", this.a);
            return nbttagcompound;
        }
    }
}
