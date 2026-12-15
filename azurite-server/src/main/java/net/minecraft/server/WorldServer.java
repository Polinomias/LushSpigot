package net.minecraft.server;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.ListenableFuture;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.utils.ChunkProviderVoid;
import dev.azurite.spigot.utils.Utils;
import dev.azurite.spigot.utils.VoidChunkGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.Location;
import org.bukkit.WeatherType;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.util.HashTreeSet;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.weather.LightningStrikeEvent;

import java.util.*;
import java.util.logging.Level;

public class WorldServer extends World implements IAsyncTaskHandler {

    private static final Logger a = LogManager.getLogger();
    private static final List<StructurePieceTreasure> U = Lists.newArrayList(new StructurePieceTreasure(Items.STICK, 0, 1, 3, 10), new StructurePieceTreasure(Item.getItemOf(Blocks.PLANKS), 0, 1, 3, 10), new StructurePieceTreasure(Item.getItemOf(Blocks.LOG), 0, 1, 3, 10), new StructurePieceTreasure(Items.STONE_AXE, 0, 1, 1, 3), new StructurePieceTreasure(Items.WOODEN_AXE, 0, 1, 1, 5), new StructurePieceTreasure(Items.STONE_PICKAXE, 0, 1, 1, 3), new StructurePieceTreasure(Items.WOODEN_PICKAXE, 0, 1, 1, 5), new StructurePieceTreasure(Items.APPLE, 0, 2, 3, 5), new StructurePieceTreasure(Items.BREAD, 0, 2, 3, 3), new StructurePieceTreasure(Item.getItemOf(Blocks.LOG2), 0, 1, 3, 10));
    // CraftBukkit start
    public final int dimension;
    protected final VillageSiege siegeManager = new VillageSiege(this);
    private final MinecraftServer server;
    private final PlayerChunkMap manager;
    private final HashTreeSet<NextTickListEntry> M = new HashTreeSet<>(); // CraftBukkit - HashTreeSet
    private final Map<UUID, Entity> entitiesByUUID = Maps.newHashMap();
    private final PortalTravelAgent Q;
    private final SpawnerCreature R = new SpawnerCreature();
    private final BlockActionDataList[] S = new BlockActionDataList[]{new BlockActionDataList(null), new BlockActionDataList(null)};
    private final List<NextTickListEntry> V = Lists.newArrayList();
    public EntityTracker tracker;
    public ChunkProviderServer chunkProviderServer;
    public boolean savingDisabled;
    private boolean O;
    private int T;

    // Vortex - obf helper
    public WorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, WorldData worlddata, int i, MethodProfiler methodprofiler) {
        this(minecraftserver, idatamanager, null, i, methodprofiler, null, null, false);
    }
    // Vortex end

    public WorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, WorldData worlddata, int i, MethodProfiler methodprofiler, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
        this(minecraftserver, idatamanager, worlddata, i, methodprofiler, env, gen, false);
    }

    // Add env and gen to constructor
    public WorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, WorldData worlddata, int i, MethodProfiler methodprofiler, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen, boolean shouldGenerateConfig) {
        super(idatamanager, worlddata, WorldProvider.byDimension(env.getId()), methodprofiler, false, gen, env, shouldGenerateConfig);
        this.dimension = i;
        this.pvpMode = minecraftserver.getPVP();
        worlddata.world = this;
        this.server = minecraftserver;
        this.tracker = new EntityTracker(this);
        this.manager = new PlayerChunkMap(this, spigotConfig.viewDistance); // Spigot
        this.worldProvider.a(this);
        this.chunkProvider = this.k();
        this.Q = ((org.bukkit.craftbukkit.CraftTravelAgent) new org.bukkit.craftbukkit.CraftTravelAgent(this).setSearchRadius(paperSpigotConfig.portalSearchRadius)); // CraftBukkit // Paper - configurable search radius
        this.B();
        this.C();
        this.getWorldBorder().a(minecraftserver.aI());
    }

    public World b() {
        this.worldMaps = new PersistentCollection(this.dataManager);
        String s = PersistentVillage.a(this.worldProvider);
        PersistentVillage persistentvillage = (PersistentVillage) this.worldMaps.get(PersistentVillage.class, s);

        if (persistentvillage == null) {
            this.villages = new PersistentVillage(this);
            this.worldMaps.a(s, this.villages);
        } else {
            this.villages = persistentvillage;
            this.villages.a(this);
        }

        if (getServer().getScoreboardManager() == null) { // CraftBukkit
            this.scoreboard = new ScoreboardServer(this.server);
            PersistentScoreboard persistentscoreboard = (PersistentScoreboard) this.worldMaps.get(PersistentScoreboard.class, "scoreboard");

            if (persistentscoreboard == null) {
                persistentscoreboard = new PersistentScoreboard();
                this.worldMaps.a("scoreboard", persistentscoreboard);
            }

            persistentscoreboard.a(this.scoreboard);
            ((ScoreboardServer) this.scoreboard).a(persistentscoreboard);
            // CraftBukkit start
        } else {
            this.scoreboard = getServer().getScoreboardManager().getMainScoreboard().getHandle();
        }
        // CraftBukkit end
        this.getWorldBorder().setCenter(this.worldData.C(), this.worldData.D());
        this.getWorldBorder().setDamageAmount(this.worldData.I());
        this.getWorldBorder().setDamageBuffer(this.worldData.H());
        this.getWorldBorder().setWarningDistance(this.worldData.J());
        this.getWorldBorder().setWarningTime(this.worldData.K());
        if (this.worldData.F() > 0L) {
            this.getWorldBorder().transitionSizeBetween(this.worldData.E(), this.worldData.G(), this.worldData.F());
        } else {
            this.getWorldBorder().setSize(this.worldData.E());
        }

        // CraftBukkit start
        if (generator != null) {
            getWorld().getPopulators().addAll(generator.getDefaultPopulators(getWorld()));
        }
        // CraftBukkit end

        return this;
    }

    // CraftBukkit start
    @Override
    public TileEntity getTileEntity(BlockPosition pos) {
        return getTileEntity(null, pos, getType(pos).getBlock());
    }

    @Override
    public TileEntity getTileEntity(Chunk chunk, BlockPosition pos) {
        return getTileEntity(chunk, pos, getType(pos).getBlock());
    }

    @Override
    public TileEntity getTileEntity(Chunk chunk, BlockPosition pos, Block type) { // Lags with getCubes for pistons having to push sand
        TileEntity result = super.getTileEntity(chunk, pos);
        if (result instanceof TileEntityPiston) {
            return result;
        }
        if (type == Blocks.CHEST || type == Blocks.TRAPPED_CHEST) { // Spigot
            if (!(result instanceof TileEntityChest)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.HOPPER) { // Moved Hoppers from bottom to top b/c they're so common
            if (!(result instanceof TileEntityHopper)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.FURNACE) {
            if (!(result instanceof TileEntityFurnace)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.DROPPER) {
            if (!(result instanceof TileEntityDropper)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.DISPENSER) {
            if (!(result instanceof TileEntityDispenser)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.JUKEBOX) {
            if (!(result instanceof BlockJukeBox.TileEntityRecordPlayer)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.NOTEBLOCK) {
            if (!(result instanceof TileEntityNote)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.MOB_SPAWNER) {
            if (!(result instanceof TileEntityMobSpawner)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if ((type == Blocks.STANDING_SIGN) || (type == Blocks.WALL_SIGN)) {
            if (!(result instanceof TileEntitySign)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.ENDER_CHEST) {
            if (!(result instanceof TileEntityEnderChest)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.BREWING_STAND) {
            if (!(result instanceof TileEntityBrewingStand)) {
                result = fixTileEntity(pos, type, result);
            }
        } else if (type == Blocks.BEACON) {
            if (!(result instanceof TileEntityBeacon)) {
                result = fixTileEntity(pos, type, result);
            }
        }

        return result;
    }

    private TileEntity fixTileEntity(BlockPosition pos, Block type, TileEntity found) {
        this.getServer().getLogger().log(Level.SEVERE, "Block at {0},{1},{2} is {3} but has {4}" + ". "
                + "Bukkit will attempt to fix this, but there may be additional damage that we cannot recover.", new Object[]{pos.getX(), pos.getY(), pos.getZ(), Objects.requireNonNull(org.bukkit.Material.getMaterial(Block.getId(type))).toString(), found});

        if (type instanceof IContainer) {
            TileEntity replacement = ((IContainer) type).a(this, type.toLegacyData(type.getBlockData()));
            replacement.world = this;
            this.setTileEntity(pos, replacement);
            return replacement;
        } else {
            this.getServer().getLogger().severe("Don't know how to fix for this type... Can't do anything! :(");
            return found;
        }
    }

    private boolean canSpawn(int x, int z) {
        if (generator != null) {
            return generator.canSpawn(getWorld(), x, z);
        } else {
            return worldProvider.canSpawn(x, z);
        }
    }
    // CraftBukkit end

    public void doTick() {
        if (AzuriteConfig.tickWeather.getValue())
            super.doTick();

        if (AzuriteConfig.tickBiomeCache.getValue())
            worldProvider.m().b();

        boolean dayLightCycle = getGameRules().getBoolean("doDaylightCycle");
        if (AzuriteConfig.checkPlayerSleep.getValue() && everyoneDeeplySleeping()) {
            if (dayLightCycle) {
                long i = worldData.getDayTime() + 24000L;
                worldData.setDayTime(i - i % 24000L);
            }
            e();
        }

        long time = worldData.getTime();
        if (AzuriteConfig.naturalMobSpawn.getValue() && (allowMonsters || allowAnimals) && !players.isEmpty()) {
            R.a(this,
                    allowMonsters && (ticksPerMonsterSpawns != 0 && time % ticksPerMonsterSpawns == 0L),
                    allowAnimals && (ticksPerAnimalSpawns != 0 && time % ticksPerAnimalSpawns == 0L),
                    worldData.getTime() % 400L == 0L);
        }

        if (AzuriteConfig.chunkUnloading.getValue()) {
            chunkProvider.unloadChunks();
        }

        int j = a(1.0F);
        if (j != ab()) {
            c(j);
        }

        worldData.setTime(time + 1L);
        if (dayLightCycle)
            worldData.setDayTime(worldData.getDayTime() + 1L);

        if (AzuriteConfig.tickBlocks.getValue())
            a(false);

        if (AzuriteConfig.tickChunks.getValue())
            h();

        spigotConfig.antiXrayInstance.flushUpdates(this); // PaperSpigot
        manager.flush();

        if (AzuriteConfig.tickVillages.getValue()) {
            villages.tick();
            siegeManager.a();
        }

        Q.a(getTime());
        ak();

        if (AzuriteConfig.chunkUnloading.getValue())
            getWorld().processChunkGC(); // CraftBukkit
    }

    // Beanes - method to flush world changes
    public void flushWorldChanges() {
        manager.flush();
    }

    // Azurite start
    public BiomeBase.BiomeMeta a(List<BiomeBase.BiomeMeta> mobs) {
        return mobs != null && !mobs.isEmpty() ? WeightedRandom.a(random, mobs) : null;
    }

    public boolean a(List<BiomeBase.BiomeMeta> mobs, BiomeBase.BiomeMeta biomebase_biomemeta) {
        return mobs != null && !mobs.isEmpty() && mobs.contains(biomebase_biomemeta);
    }
    // Azurite end

    public BiomeBase.BiomeMeta a(EnumCreatureType enumcreaturetype, BlockPosition blockposition) {
        List<BiomeBase.BiomeMeta> list = this.N().getMobsFor(enumcreaturetype, blockposition);
        return list != null && !list.isEmpty() ? WeightedRandom.a(random, list) : null;
    }

    public boolean a(EnumCreatureType enumcreaturetype, BiomeBase.BiomeMeta biomebase_biomemeta, BlockPosition blockposition) {
        List<BiomeBase.BiomeMeta> list = this.N().getMobsFor(enumcreaturetype, blockposition);
        return list != null && !list.isEmpty() && list.contains(biomebase_biomemeta);
    }

    public void everyoneSleeping() {
        if (!AzuriteConfig.checkPlayerSleep.getValue()) return;
        O = false;
        if (!players.isEmpty()) {
            int i = 0;
            int j = 0;

            for (EntityHuman entityhuman : players) {
                if (entityhuman.isSpectator()) {
                    ++i;
                } else if (entityhuman.isSleeping() || entityhuman.fauxSleeping) {
                    ++j;
                }
            }

            O = j > 0 && j >= players.size() - i;
        }
    }

    protected void e() {
        O = false;

        for (EntityHuman entityhuman : this.players) {
            if (entityhuman.isSleeping()) {
                entityhuman.a(false, false, true);
            }
        }

        ag();
    }

    private void ag() {
        worldData.setStorm(false);
        // CraftBukkit start
        // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
        // Not that everyone ever manages to get the whole server to sleep at the same time....
        if (!worldData.hasStorm()) {
            worldData.setWeatherDuration(0);
        }
        // CraftBukkit end
        worldData.setThundering(false);
        // CraftBukkit start
        // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
        // Not that everyone ever manages to get the whole server to sleep at the same time....
        if (!worldData.isThundering()) {
            worldData.setThunderDuration(0);
        }
        // CraftBukkit end
    }

    public boolean everyoneDeeplySleeping() {
        if (O) {
            Iterator<EntityHuman> iterator = players.iterator();

            // CraftBukkit - This allows us to assume that some people are in bed but not really, allowing time to pass in spite of AFKers
            boolean foundActualSleepers = false;

            EntityHuman entityhuman;

            do {
                if (!iterator.hasNext()) {
                    return foundActualSleepers;
                }

                entityhuman = iterator.next();

                // CraftBukkit start
                if (entityhuman.isDeeplySleeping()) {
                    foundActualSleepers = true;
                }
            } while (!entityhuman.isSpectator() || entityhuman.isDeeplySleeping() || entityhuman.fauxSleeping);
            // CraftBukkit end

        }
        return false;
    }

    protected void h() {
        super.h();
        int randomTickSpeed = getRandomTickSpeed();
        boolean triggerFormEvent = BlockFormEvent.getHandlerList().getRegisteredListeners().length > 0;
        boolean isRaining = S();
        boolean isThundering = R();

        for (int chunkI = 0; chunkI < chunkTickList.size(); chunkI++) {
            Chunk chunk = chunkTickList.get(chunkI);

            int worldX = chunk.locX * 16, worldZ = chunk.locZ * 16;

            chunk.m();
            chunk.b(false);

            if (!paperSpigotConfig.disableThunder && isRaining && isThundering && simpleRandom.nextInt(100000) == 0) {
                m = m * 3 + 1013904223;

                int i = m >> 2;
                BlockPosition blockposition = a(worldX + (i & 0xF), worldZ + (i >> 8 & 0xF));
                if (isRainingAt(blockposition)) {
                    strikeLightning(new EntityLightning(this, blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                }
            }

            if (!paperSpigotConfig.disableIceAndSnow && simpleRandom.nextInt(16) == 0) {
                m = m * 3 + 1013904223;

                int i = m >> 2;

                int xSection = i & 0xF;
                int zSection = i >> 8 & 0xF;
                int y = chunk.getPrecipitationHeight(xSection, zSection);
                int yDown = y - 1;

                int x = xSection | worldX;
                int z = zSection | worldZ;

                BiomeBase biome = chunk.getBiome(x, z, this.worldProvider.m());

                if (canBlockFreeze(chunk, biome, x, yDown, z)) {
                    BlockState blockState = getWorld().getBlockAt(x, yDown, z).getState();
                    blockState.setTypeId(Block.getId(Blocks.ICE));

                    if (triggerFormEvent) {
                        BlockFormEvent iceBlockForm = new BlockFormEvent(blockState.getBlock(), blockState);
                        getServer().getPluginManager().callEvent(iceBlockForm);
                        if (!iceBlockForm.isCancelled())
                            blockState.update(true);
                    }
                }

                if (isRaining) {
                    if (canSnowAt(chunk, biome, x, y, z, true)) {
                        BlockState blockState = getWorld().getBlockAt(x, y, z).getState();
                        blockState.setTypeId(Block.getId(Blocks.SNOW_LAYER));

                        if (triggerFormEvent) {
                            BlockFormEvent snow = new BlockFormEvent(blockState.getBlock(), blockState);
                            getServer().getPluginManager().callEvent(snow);
                            if (!snow.isCancelled())
                                blockState.update(true);
                        }
                    }

                    if (biome.e()) {
                        getType(x, yDown, z).getBlock().k(this, new BlockPosition(x, yDown, z));
                    }
                }
            }

            if (randomTickSpeed > 0) {
                for (ChunkSection section : chunk.getSections()) {
                    if (section != null && section.getTickList() != null) {
                        int tickingBlocks = section.getTickingBlockCount();

                        if (tickingBlocks == 0) continue;

                        for (int l1 = 0; l1 < randomTickSpeed; l1++) {
                            int index = simpleRandom.nextInt() & ((16 * 16 * 16) - 1);

                            if (index >= tickingBlocks) {
                                continue;
                            }

                            // Azurite - Add a check for some plugins that replace chunk sections through reflection
                            // but does not call recalcBlockCounts causing tick list to be the incorrect size
                            short loc;

                            try {

                                loc = section.getTickList().getRaw(index);

                            } catch (ArrayIndexOutOfBoundsException e) {
                                section.recalcBlockCounts();
                                break;
                            }

                            IBlockData iblockdata = section.getType(loc);
                            Block block = iblockdata.getBlock();

                            // Vortex - optimize ticking
                            block.optimizedTick(chunk, (loc & 15) | worldX, ((loc >> 8) & 15) | section.getYPosition(), ((loc >> 4) & 15) | worldZ, iblockdata, random);
                        }
                    }
                }
            }
        }

        if (spigotConfig.clearChunksOnTick)
            chunkTickList.clear();
    }

    protected BlockPosition a(BlockPosition blockposition) {
        return a(blockposition.getX(), blockposition.getZ());
    }

    protected BlockPosition a(int x, int z) {
        BlockPosition blockposition1 = q(x, z);
        AxisAlignedBB axisalignedbb = new AxisAlignedBB(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), blockposition1.getX(), getHeight(), blockposition1.getZ()).grow(3.0D, 3.0D, 3.0D);
        List<EntityLiving> list = a(EntityLiving.class, axisalignedbb, (Predicate<EntityLiving>) entityliving -> entityliving != null && entityliving.isAlive() && WorldServer.this.i(entityliving.getChunkCoordinates()));
        return !list.isEmpty() ? list.get(random.nextInt(list.size())).getChunkCoordinates() : blockposition1;
    }

    public boolean a(BlockPosition blockposition, Block block) {
        return V.contains(new NextTickListEntry(blockposition, block));
    }

    public void a(BlockPosition blockposition, Block block, int i) {
        a(blockposition, block, i, 0);
    }

    public void a(BlockPosition blockposition, Block block, int i, int j) {
        a(blockposition, null, block, i, j);
    }

    public void a(BlockPosition blockposition, Chunk chunk, Block block, int i, int j) {
        // Beanes - don't add pending updates if ticking blcoks is disabled
        if (!AzuriteConfig.tickBlocks.getValue()) {
            return;
        }

        NextTickListEntry nextticklistentry = new NextTickListEntry(blockposition, block);

        if (e && block.getMaterial() != Material.AIR) {
            if (block.N()) {
                if (areChunksLoadedBetween(blockposition.a(-8, -8, -8), blockposition.a(8, 8, 8))) {
                    if (chunk == null)
                        chunk = getChunkAtWorldCoords(blockposition);
                    IBlockData iblockdata = getType(chunk, blockposition);
                    Block iblock = iblockdata.getBlock();
                    if (iblock.getMaterial() != Material.AIR && iblock == nextticklistentry.a()) {
                        iblock.b(this, blockposition, iblockdata, random);
                    }
                }
                return;
            }
            i = 1;
        }

        if (chunk == null)
            chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);

        if (chunk != null) {
            if (block.getMaterial() != Material.AIR) {
                nextticklistentry.a(i + this.worldData.getTime());
                nextticklistentry.a(j);
            }
            if (!M.contains(nextticklistentry))
                M.add(nextticklistentry);
        }
    }

    public void b(BlockPosition blockposition, Block block, int i, int j) {
        // Beanes - don't add pending updates if ticking blcoks is disabled
        if (!AzuriteConfig.tickBlocks.getValue()) {
            return;
        }

        NextTickListEntry nextticklistentry = new NextTickListEntry(blockposition, block);
        nextticklistentry.a(j);
        if (block.getMaterial() != Material.AIR)
            nextticklistentry.a(i + worldData.getTime());
        if (!M.contains(nextticklistentry))
            M.add(nextticklistentry);
    }

    public boolean a(boolean flag) {
        int i = M.size();
        if (i > paperSpigotConfig.tickNextTickCap)
            i = paperSpigotConfig.tickNextTickCap;

        NextTickListEntry nextticklistentry;
        for (int j = 0; j < i; ++j) {
            nextticklistentry = this.M.first();
            if (!flag && nextticklistentry.b > this.worldData.getTime())
                break;
            M.remove(nextticklistentry);
            V.add(nextticklistentry);
        }

        if (paperSpigotConfig.tickNextTickListCapIgnoresRedstone) {
            Iterator<NextTickListEntry> iterator1 = M.iterator();
            while (iterator1.hasNext()) {
                nextticklistentry = iterator1.next();
                if (!flag && nextticklistentry.b > worldData.getTime())
                    break;
                Block block = nextticklistentry.a();
                if (block.isPowerSource() || block instanceof IContainer || block instanceof BlockFalling) {
                    iterator1.remove();
                    V.add(nextticklistentry);
                }
            }
        }

        Iterator<NextTickListEntry> iterator = V.iterator();
        Chunk chunk = null; // Azurite - Improve block ticking chunk lookups
        while (iterator.hasNext()) {
            nextticklistentry = iterator.next();
            iterator.remove();
            BlockPosition position = nextticklistentry.a;
            int chunkX = position.getX() >> 4;
            int chunkZ = position.getZ() >> 4;
            if (Utils.isInvalidChunk(chunk, chunkX, chunkZ))
                chunk = getChunkIfLoaded(chunkX, chunkZ);
            if (chunk != null) {
                IBlockData iblockdata = getType(chunk, position);
                Block block = iblockdata.getBlock();
                if (block.getMaterial() != Material.AIR && Block.a(block, nextticklistentry.a())) {
                    try {
                        block.b(this, position, iblockdata, random);
                    } catch (Throwable throwable) {
                        CrashReport crashreport = CrashReport.a(throwable, "Exception while ticking a block");
                        CrashReportSystemDetails crashreportsystemdetails = crashreport.a("Block being ticked");
                        CrashReportSystemDetails.a(crashreportsystemdetails, position, iblockdata);
                        throw new ReportedException(crashreport);
                    }
                }
            } else {
                a(position, nextticklistentry.a(), 0);
            }
        }
        dispatch();
        V.clear();
        return !M.isEmpty();
    }

    public List<NextTickListEntry> a(Chunk chunk, boolean flag) {
        ChunkCoordIntPair chunkcoordintpair = chunk.j();
        int i = (chunkcoordintpair.x << 4) - 2, k = (chunkcoordintpair.z << 4) - 2;
        return a(new StructureBoundingBox(i, 0, k, i + 16 + 2, 256, k + 16 + 2), flag);
    }

    public List<NextTickListEntry> a(StructureBoundingBox structureboundingbox, boolean flag) {
        List<NextTickListEntry> arraylist = null;
        for (int i = 0; i < 2; ++i) {
            Iterator<NextTickListEntry> iterator;
            if (i == 0) {
                iterator = M.iterator();
            } else {
                iterator = V.iterator();
            }
            while (iterator.hasNext()) {
                NextTickListEntry nextticklistentry = iterator.next();
                BlockPosition blockposition = nextticklistentry.a;
                if (blockposition.getX() >= structureboundingbox.a && blockposition.getX() < structureboundingbox.d && blockposition.getZ() >= structureboundingbox.c && blockposition.getZ() < structureboundingbox.f) {
                    if (flag)
                        iterator.remove();
                    if (arraylist == null)
                        arraylist = Lists.newArrayList();
                    arraylist.add(nextticklistentry);
                }
            }
        }
        return arraylist;
    }

    protected IChunkProvider k() {
        IChunkLoader ichunkloader = this.dataManager.createChunkLoader(this.worldProvider);

        // CraftBukkit start
        org.bukkit.craftbukkit.generator.InternalChunkGenerator gen;

        if (AzuriteConfig.forceVoidChunks.getValue() || this.worldData.getType() == WorldType.VOID) {
            gen = new VoidChunkGenerator(this, this.getSeed());
        } else if (this.generator != null) {
            gen = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(this, this.getSeed(), this.generator);
        } else if (this.worldProvider instanceof WorldProviderHell) {
            gen = new org.bukkit.craftbukkit.generator.NetherChunkGenerator(this, this.getSeed());
        } else if (this.worldProvider instanceof WorldProviderTheEnd) {
            gen = new org.bukkit.craftbukkit.generator.SkyLandsChunkGenerator(this, this.getSeed());
        } else {
            gen = new org.bukkit.craftbukkit.generator.NormalChunkGenerator(this, this.getSeed());
        }

        this.chunkProviderServer = new ChunkProviderServer(this, ichunkloader, gen);
        // CraftBukkit end
        return this.chunkProviderServer;
    }

    public List<TileEntity> getTileEntities(int i, int j, int k, int l, int i1, int j1) {
        List<TileEntity> arraylist = Lists.newArrayList();

        int minX = i >> 4, minZ = k >> 4, maxX = (l - 1) >> 4, maxZ = (j1 - 1) >> 4; // Vortex - less calc
        // CraftBukkit start - Get tile entities from chunks instead of world
        for (int chunkX = minX; chunkX <= maxX; chunkX++) {
            for (int chunkZ = minZ; chunkZ <= maxZ; chunkZ++) {
                Chunk chunk = getChunkAt(chunkX, chunkZ);
                if (chunk != null)
                    for (TileEntity tileentity : chunk.tileEntities.values()) {
                        if (tileentity.position.getX() >= i &&
                                tileentity.position.getY() >= j &&
                                tileentity.position.getZ() >= k &&
                                tileentity.position.getX() < l &&
                                tileentity.position.getY() < i1 &&
                                tileentity.position.getZ() < j1) {
                            arraylist.add(tileentity);
                        }
                    }
            }
        }

        return arraylist;
    }

    public boolean a(EntityHuman entityhuman, BlockPosition blockposition) {
        return !this.server.a(this, blockposition, entityhuman) && this.getWorldBorder().a(blockposition);
    }

    public void a(WorldSettings worldsettings) {
        if (!worldData.w()) {
            try {
                b(worldsettings);
                super.a(worldsettings);
            } catch (Throwable throwable) {
                CrashReport crashreport = CrashReport.a(throwable, "Exception initializing level");
                try {
                    a(crashreport);
                } catch (Throwable ignored) {
                }
                throw new ReportedException(crashreport);
            }
            worldData.d(true);
        }
    }

    private void b(WorldSettings worldsettings) {
        if (!this.worldProvider.e()) {
            this.worldData.setSpawn(BlockPosition.ZERO.up(this.worldProvider.getSeaLevel()));
        } else {
            this.isLoading = true;
            WorldChunkManager worldchunkmanager = this.worldProvider.m();
            List<BiomeBase> list = worldchunkmanager.a();
            Random random = new Random(getSeed());
            BlockPosition blockposition = worldchunkmanager.a(0, 0, 256, list, random);
            int i = 0;
            int j = this.worldProvider.getSeaLevel();
            int k = 0;
            if (this.generator != null) {
                Random rand = new Random(getSeed());
                Location spawn = this.generator.getFixedSpawnLocation(getWorld(), rand);
                if (spawn != null) {
                    if (spawn.getWorld() != getWorld())
                        throw new IllegalStateException("Cannot set spawn point for " + this.worldData.getName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                    this.worldData.setSpawn(new BlockPosition(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()));
                    this.isLoading = false;
                    return;
                }
            }
            if (blockposition != null) {
                i = blockposition.getX();
                k = blockposition.getZ();
            } else {
                a.warn("Unable to find spawn biome");
            }
            int l = 0;
            while (!canSpawn(i, k)) {
                i += random.nextInt(64) - random.nextInt(64);
                k += random.nextInt(64) - random.nextInt(64);
                ++l;
                if (l == 1000)
                    break;
            }
            this.worldData.setSpawn(new BlockPosition(i, j, k));
            this.isLoading = false;
            if (worldsettings.c())
                l();
        }
    }

    protected void l() {
        WorldGenBonusChest worldgenbonuschest = new WorldGenBonusChest(WorldServer.U, 10);

        for (int i = 0; i < 10; ++i) {
            int j = this.worldData.c() + random.nextInt(6) - random.nextInt(6);
            int k = this.worldData.e() + random.nextInt(6) - random.nextInt(6);
            BlockPosition blockposition = this.r(j, k).up();

            if (worldgenbonuschest.generate(this, random, blockposition)) {
                break;
            }
        }

    }

    public BlockPosition getDimensionSpawn() {
        return this.worldProvider.h();
    }

    public void saveOnlyLevel(IProgressUpdate iprogressupdate) throws ExceptionWorldConflict {
        if (this.chunkProvider.canSave()) {
            if (iprogressupdate != null) {
                iprogressupdate.a("Saving level");
            }
            this.a();
        }
    }

    public boolean saveOnlyChunks(boolean flag, IProgressUpdate iprogressupdate) {
        if (this.chunkProvider.canSave()) {
            if (iprogressupdate != null) {
                iprogressupdate.c("Saving chunks");
            }
            return this.chunkProvider.saveChunks(flag, iprogressupdate);
        }
        return true;
    }

    public void unloadOnlyUnusedChunks() {
        if (this.chunkProvider.canSave()) {
            for (Chunk chunk : chunkProviderServer.a()) {
                if (chunk != null && !this.manager.a(chunk.locX, chunk.locZ)) {
                    this.chunkProviderServer.queueUnload(chunk.locX, chunk.locZ);
                }
            }
        }
    }

    public void save(boolean flag, IProgressUpdate iprogressupdate) throws ExceptionWorldConflict {
        if (this.chunkProvider.canSave()) {
            org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld()));
            this.saveOnlyLevel(iprogressupdate);
            this.saveOnlyChunks(flag, iprogressupdate);
            this.unloadOnlyUnusedChunks();
        }
    }

    public void flushSave() {
        if (this.chunkProvider.canSave()) {
            this.chunkProvider.c();
        }
    }

    protected void a() throws ExceptionWorldConflict {
        this.checkSession();
        WorldBorder b = getWorldBorder();
        worldData.a(b.getSize());
        worldData.d(b.getCenterX());
        worldData.c(b.getCenterZ());
        worldData.e(b.getDamageBuffer());
        worldData.f(b.getDamageAmount());
        worldData.j(b.getWarningDistance());
        worldData.k(b.getWarningTime());
        worldData.b(b.j());
        worldData.e(b.i());
        // CraftBukkit start - save worldMaps once, rather than once per shared world
        if (!(this instanceof SecondaryWorldServer)) {
            this.worldMaps.a();
        }
        this.dataManager.saveWorldData(this.worldData, this.server.getPlayerList().t());
        // CraftBukkit end
    }

    protected void a(Entity entity) {
        super.a(entity);
        this.entitiesById.a(entity.getId(), entity);
        if (!(entity instanceof EntityTNTPrimed || entity instanceof EntityFallingBlock)) {
            this.entitiesByUUID.put(entity.getUniqueID(), entity);
            Entity[] aentity = entity.aB();

            if (aentity != null) {
                for (Entity value : aentity) {
                    this.entitiesById.a(value.getId(), value);
                }
            }
        }
    }

    protected void b(Entity entity) {
        super.b(entity);
        this.entitiesById.d(entity.getId());
        if (!(entity instanceof EntityTNTPrimed || entity instanceof EntityFallingBlock)) {
            this.entitiesByUUID.remove(entity.getUniqueID());
            Entity[] aentity = entity.aB();

            if (aentity != null) {
                for (Entity value : aentity) {
                    this.entitiesById.d(value.getId());
                }
            }
        }
    }

    public boolean strikeLightning(Entity entity) {
        // CraftBukkit start
        LightningStrikeEvent lightning = new LightningStrikeEvent(this.getWorld(), (org.bukkit.entity.LightningStrike) entity.getBukkitEntity());
        this.getServer().getPluginManager().callEvent(lightning);

        if (lightning.isCancelled()) {
            return false;
        }
        if (super.strikeLightning(entity)) {
            this.server.getPlayerList().sendPacketNearby(entity.locX, entity.locY, entity.locZ, 512.0D, dimension, new PacketPlayOutSpawnEntityWeather(entity));
            // CraftBukkit end
            return true;
        } else {
            return false;
        }
    }

    public void broadcastEntityEffect(Entity entity, byte b0) {
        this.getTracker().sendPacketToEntity(entity, new PacketPlayOutEntityStatus(entity, b0));
    }

    public Explosion createExplosion(Entity entity, double d0, double d1, double d2, float f, boolean flag, boolean flag1) {
        // CraftBukkit start
        Explosion explosion = super.createExplosion(entity, d0, d1, d2, f, flag, flag1);

        if (explosion.wasCanceled) {
            return explosion;
        }

        if (!flag1) {
            explosion.clearBlocks();
        }

        if (AzuriteConfig.explosionParticles.getValue())
            for (EntityHuman entityhuman : players) {
                if (entityhuman.e(d0, d1, d2) < 4096.0D)
                    entityhuman.sendPacket(new PacketPlayOutExplosion(d0, d1, d2, f, explosion.getBlocks(), explosion.b().get(entityhuman)));
            }

        return explosion;
    }

    public void playBlockAction(BlockPosition blockposition, Block block, int i, int j) {
        BlockActionData blockactiondata = new BlockActionData(blockposition, block, i, j);
        Iterator<BlockActionData> iterator = this.S[this.T].iterator();

        BlockActionData blockactiondata1;

        do {
            if (!iterator.hasNext()) {
                this.S[this.T].add(blockactiondata);
                return;
            }

            blockactiondata1 = iterator.next();
        } while (!blockactiondata1.equals(blockactiondata));

    }

    private void ak() {
        while (!S[T].isEmpty()) {
            int i = T;

            T ^= 1;

            for (BlockActionData blockactiondata : S[i]) {
                if (a(blockactiondata)) {
                    if (AzuriteConfig.hidePistonAnimations.getValue() && blockactiondata.d() instanceof BlockPiston || blockactiondata.d() instanceof BlockPistonExtension)
                        continue;
                    server.getPlayerList().sendPacketNearby(blockactiondata.a().getX(), blockactiondata.a().getY(), blockactiondata.a().getZ(), 64.0D, dimension, new PacketPlayOutBlockAction(blockactiondata.a(), blockactiondata.d(), blockactiondata.b(), blockactiondata.c()));
                }
            }

            S[i].clear();
        }
    }

    private boolean a(BlockActionData blockactiondata) {
        IBlockData iblockdata = this.getType(blockactiondata.a());
        Block block = iblockdata.getBlock();
        return block == blockactiondata.d() && block.a(this, blockactiondata.a(), iblockdata, blockactiondata.b(), blockactiondata.c());
    }

    public void saveLevel() {
        this.dataManager.a();
    }

    protected void p() {
        boolean flag = this.S();

        super.p();

        if (flag != this.S()) {
            // Only send weather packets to those affected
            for (EntityHuman player : this.players) {
                if (player.world == this) {
                    ((EntityPlayer) player).setPlayerWeather((!flag ? WeatherType.DOWNFALL : WeatherType.CLEAR), false);
                }
            }
        }
        for (EntityHuman player : this.players) {
            if (player.world == this) {
                ((EntityPlayer) player).updateWeather(this.o, this.p, this.q, this.r);
            }
        }
        // CraftBukkit end
    }

    protected int q() {
        return this.server.getPlayerList().s();
    }

    public MinecraftServer getMinecraftServer() {
        return this.server;
    }

    public EntityTracker getTracker() {
        return this.tracker;
    }

    public PlayerChunkMap getPlayerChunkMap() {
        return this.manager;
    }

    public PortalTravelAgent getTravelAgent() {
        return this.Q;
    }

    public void a(EnumParticle enumparticle, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, int... aint) {
        this.a(enumparticle, false, d0, d1, d2, i, d3, d4, d5, d6, aint);
    }

    public void a(EnumParticle enumparticle, boolean flag, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, int... aint) {
        // CraftBukkit - visibility api support
        sendParticles(null, enumparticle, flag, d0, d1, d2, i, d3, d4, d5, d6, aint);
    }

    public void sendParticles(EntityPlayer sender, EnumParticle enumparticle, boolean flag, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, int... aint) {
        // CraftBukkit end
        PacketPlayOutWorldParticles packetplayoutworldparticles = new PacketPlayOutWorldParticles(enumparticle, flag, (float) d0, (float) d1, (float) d2, (float) d3, (float) d4, (float) d5, (float) d6, i, aint);
        for (EntityHuman p : players) {
            EntityPlayer entityplayer = (EntityPlayer) p;
            if (sender != null && !entityplayer.getBukkitEntity().canSee(sender.getBukkitEntity()))
                continue; // CraftBukkit
            double d7 = entityplayer.getChunkCoordinates().c(d0, d1, d2);

            if (d7 <= 256.0D || flag && d7 <= 65536.0D) {
                entityplayer.playerConnection.sendPacket(packetplayoutworldparticles);
            }
        }
    }

    public Entity getEntity(UUID uuid) {
        return this.entitiesByUUID.get(uuid);
    }

    @Override
    public ListenableFuture<Object> postToMainThread(Runnable paramRunnable) {
        return this.server.postToMainThread(paramRunnable);
    }

    @Override
    public void postToMainThreadRunnable(Runnable runnable) {
        this.server.postToMainThreadRunnable(runnable);
    }

    public boolean isMainThread() {
        return this.server.isMainThread();
    }

    static class BlockActionDataList extends ArrayList<BlockActionData> {

        private BlockActionDataList() {
        }

        BlockActionDataList(Object object) {
            this();
        }
    }
}
