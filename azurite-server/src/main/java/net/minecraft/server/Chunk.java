package net.minecraft.server;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.ObjectMapList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.util.LongHash;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Chunk {

    private static final Logger c = LogManager.getLogger();
    public final World world;
    public final int[] heightMap;
    public final int locX;
    public final int locZ;
    public final Map<BlockPosition, TileEntity> tileEntities;
    public final List<Entity>[] entitySlices;
    private final ChunkSection[] sections;
    private final byte[] e;
    private final int[] f;
    private final boolean[] g;
    private final int[] itemCounts = new int[16];
    private final int[] inventoryEntityCounts = new int[16];
    public AtomicInteger pendingLightUpdates = new AtomicInteger();
    public long lightUpdateTime;
    public org.bukkit.Chunk bukkitChunk;
    public boolean mustSave;
    protected gnu.trove.map.hash.TObjectIntHashMap<Class<?>> entityCount = new gnu.trove.map.hash.TObjectIntHashMap<>(); // Spigot
    private boolean h;
    private boolean k;
    private boolean done;
    private boolean lit;
    public boolean q;
    private boolean r;
    private long lastSaved;
    private int t;
    private long u;
    private int v;
    private PacketPlayOutMapChunk.ChunkMap chunkMap;
    private int emptySectionBits;

    // CraftBukkit start - Neighbor loaded cache for chunk lighting and entity ticking
    private int neighbors = 0x1 << 12;

    // Vortex - start
    public final long chunkHashKey;
    private final BlockPosition chunkPosition;
    private final ChunkCoordIntPair chunkCoord;
    private final Random chunkRandom; // cache random in EntitySlime
    // Vortex - end

    public Chunk(World world, int i, int j) {
        this.sections = new ChunkSection[16];
        this.e = new byte[256];
        this.f = new int[256];
        this.g = new boolean[256];
        this.tileEntities = Maps.newHashMap();
        this.v = 4096;
        this.entitySlices = new List[16]; // Spigot
        this.world = world;
        this.locX = i;
        this.locZ = j;
        this.heightMap = new int[256];

        // Vortex - start
        chunkHashKey = LongHash.toLong(locX, locZ);
        chunkCoord = new ChunkCoordIntPair(locX, locZ);
        chunkRandom = new Random(world.getSeed() + (locX * locX * 4987142L) + (locX * 5947611L) + (locZ * locZ * 4392871L) + (locZ * 389711L) ^ 987234911L);
        chunkPosition = new BlockPosition(locX << 4, 0, locZ << 4);

        for (int k = 0; k < this.entitySlices.length; ++k) {
            this.entitySlices[k] = new ObjectMapList<>(Entity.class); // Azurite - Object map list from SpottedLeaf instead of UnsafeList
        }
        // Vortex - end

        Arrays.fill(this.f, -999);
        Arrays.fill(this.e, (byte) -1);

        // CraftBukkit start
        if (!(this instanceof EmptyChunk)) {
            this.bukkitChunk = new org.bukkit.craftbukkit.CraftChunk(this);
        }
    }

    //Vortex End

    public Chunk(World world, ChunkSnapshot chunksnapshot, int i, int j) {
        this(world, i, j);
        boolean flag = !world.worldProvider.o();

        for (int k = 0; k < 16; ++k) {
            for (int l = 0; l < 16; ++l) {
                for (int i1 = 0; i1 < 256; ++i1) {
                    int j1 = k * 256 * 16 | l * 256 | i1;
                    IBlockData iblockdata = chunksnapshot.a(j1);

                    if (iblockdata.getBlock().getMaterial() != Material.AIR) {
                        int k1 = i1 >> 4;

                        ChunkSection section = sections[k1];
                        if (section == null) {
                            section = new ChunkSection(k1 << 4, flag, world.shouldSectionsHaveTickList());
                            sections[k1] = section;
                        }

                        section.setType(k, i1 & 15, l, iblockdata);
                    }
                }
            }
        }

    }

    public PacketPlayOutMapChunk.ChunkMap getChunkMap(boolean groundUpContinuous, int primaryBitMask) {
        if (!AzuriteConfig.cacheChunkMaps.getValue() || !groundUpContinuous || (primaryBitMask != 0 && primaryBitMask != '\uffff')) {
            return PacketPlayOutMapChunk.serializeToChunkMap(this, groundUpContinuous, !world.worldProvider.o(), primaryBitMask);
        }

        if (primaryBitMask == 0) {
            PacketPlayOutMapChunk.ChunkMap chunkMap = new PacketPlayOutMapChunk.ChunkMap();
            chunkMap.a = new byte[0];
            return chunkMap;
        }

        boolean isDirty = false;
        for (int i = 0; i < sections.length; ++i) {
            ChunkSection section = sections[i];
            if (section == null) {
                if ((emptySectionBits & (1 << i)) == 0) {
                    isDirty = true;
                    emptySectionBits |= (1 << i);
                }
            } else {
                if ((emptySectionBits & (1 << i)) == 1) {
                    isDirty = true;
                    emptySectionBits &= ~(1 << i);
                    section.isDirty = false;
                } else if (section.isDirty) {
                    isDirty = true;
                    section.isDirty = false;
                }
            }
        }

        if (isDirty || chunkMap == null) {
            chunkMap = PacketPlayOutMapChunk.serializeToChunkMap(this, true, !world.worldProvider.o(), '\uffff');
        }

        return chunkMap;
    }
    // CraftBukkit end

    public boolean areNeighborsLoaded(int radius) {
        switch (radius) {
            case 2:
                return neighbors == Integer.MAX_VALUE >> 6;
            case 1:
                final int mask =
                        //       x        z   offset          x        z   offset          x         z   offset
                        (0x1 << (5 + 1 + 12)) | (0x1 << (1 + 12)) | (0x1 << (-1 * 5 + 1 + 12)) |
                                (0x1 << (5 + 12)) | (0x1 << (12)) | (0x1 << (-1 * 5 + 12)) |
                                (0x1 << (5 - 1 + 12)) | (0x1 << (-1 + 12)) | (0x1 << (-1 * 5 - 1 + 12));
                return (neighbors & mask) == mask;
            default:
                throw new UnsupportedOperationException(String.valueOf(radius));
        }
    }

    //Vortex Start
    public IBlockData getBlockData(int x, int y, int z) {
        if (y >= 0 && y >> 4 < this.sections.length) {
            ChunkSection chunksection = this.sections[y >> 4];
            if (chunksection != null) {
                return chunksection.getType(x & 15, y & 15, z & 15);
            }
        }
        return Blocks.AIR.getBlockData();
    }

    public void setNeighborLoaded(int x, int z) {
        neighbors |= 0x1 << (x * 5 + 12 + z);
    }
    // CraftBukkit end

    public void setNeighborUnloaded(int x, int z) {
        neighbors &= ~(0x1 << (x * 5 + 12 + z));
    }

    public boolean a(int i, int j) {
        return i == locX && j == locZ;
    }

    public int f(BlockPosition blockposition) {
        return b(blockposition.getX() & 15, blockposition.getZ() & 15);
    }

    public int f(int x, int z) {
        return b(x & 15, z & 15);
    }

    public int b(int i, int j) {
        return heightMap[j << 4 | i];
    }

    public int g() {
        for (int i = sections.length - 1; i >= 0; --i) {
            ChunkSection section = sections[i];
            if (section != null)
                return section.getYPosition();
        }

        return 0;
    }

    public ChunkSection[] getSections() {
        return this.sections;
    }

    public ChunkSection getSection(int y) {
        if (y >= 0 && y >> 4 < this.sections.length) {
            return this.sections[y >> 4];
        }
        return null;
    }

    public void initLighting() {
        int i = g();

        t = Integer.MAX_VALUE;

        for (int j = 0; j < 16; ++j) {
            int k = 0;

            while (k < 16) {
                this.f[j + (k << 4)] = -999;
                int l = i + 16;

                while (true) {
                    if (l > 0) {
                        if (this.e(j, l - 1, k) == 0) {
                            --l;
                            continue;
                        }

                        this.heightMap[k << 4 | j] = l;
                        if (l < this.t) {
                            this.t = l;
                        }
                    }

                    if (!this.world.worldProvider.o()) {
                        l = 15;
                        int i1 = i + 16 - 1;
                        BlockPosition.MutableBlockPosition blockPosition = new BlockPosition.MutableBlockPosition(); // Azurite

                        do {
                            int j1 = this.e(j, i1, k);

                            if (j1 == 0 && l != 15) {
                                j1 = 1;
                            }

                            l -= j1;
                            if (l > 0) {
                                ChunkSection chunksection = this.sections[i1 >> 4];

                                if (chunksection != null) {
                                    chunksection.a(j, i1 & 15, k, l);
                                    blockPosition.setValues(chunkPosition.getX() + j, i1, chunkPosition.getZ() + k);
                                    this.world.n(blockPosition);
                                }
                            }

                            --i1;
                        } while (i1 > 0 && l > 0);
                    }

                    ++k;
                    break;
                }
            }
        }

        this.q = true;
    }

    private void d(int i, int j) {
        this.g[i + j * 16] = true;
        this.k = true;
    }

    public int a(int x, int y, int z, int i) {
        int j = x & 15;
        int l = z & 15;
        ChunkSection chunksection = this.sections[y >> 4];

        if (chunksection == null) {
            return !this.world.worldProvider.o() && i < EnumSkyBlock.SKY.c ? EnumSkyBlock.SKY.c - i : 0;
        } else {
            int i1 = this.world.worldProvider.o() ? 0 : chunksection.d(j, y & 15, l);

            i1 -= i;
            int j1 = chunksection.e(j, y & 15, l);

            if (j1 > i1) {
                i1 = j1;
            }

            return i1;
        }
    }

    private void h(boolean flag) {
        if (areNeighborsLoaded(1)) {
            for (int i = 0; i < 16; ++i) {
                for (int j = 0; j < 16; ++j) {
                    int index = i + j * 16; // VortexSpigot
                    if (g[index]) {
                        g[index] = false;
                        int k = this.b(i, j);
                        int l = this.locX * 16 + i;
                        int i1 = this.locZ * 16 + j;
                        int j1 = Integer.MAX_VALUE;

                        for (EnumDirection enumdirection : EnumDirection.EnumDirectionLimit.HORIZONTAL) {
                            j1 = Math.min(j1, world.b(l + enumdirection.getAdjacentX(), i1 + enumdirection.getAdjacentZ(), true));
                        }

                        c(l, i1, j1, true);

                        for (EnumDirection enumdirection : EnumDirection.EnumDirectionLimit.HORIZONTAL) {
                            c(l + enumdirection.getAdjacentX(), i1 + enumdirection.getAdjacentZ(), k, true);
                        }

                        if (flag) {
                            return;
                        }
                    }
                }
            }
            this.k = false;
        }
    }

    private void c(int i, int j, int k) {
        c(i, j, k, false);
    }

    private void c(int i, int j, int k, boolean chunkAlreadyLoaded) {
        int l = world.getHighestBlockYAt(i, j, chunkAlreadyLoaded);

        if (l > k) {
            a(i, j, k, l + 1, !AzuriteConfig.disableBlockLighting.getValue());
        } else if (l < k) {
            a(i, j, l, k + 1, !AzuriteConfig.disableBlockLighting.getValue());
        }

    }

    public void a(EnumSkyBlock enumskyblock, int x, int y, int z, int i) {
        ChunkSection chunksection = this.sections[y >> 4];

        if (chunksection == null) {
            chunksection = this.sections[y >> 4] = new ChunkSection(y >> 4 << 4, !this.world.worldProvider.o(), world.shouldSectionsHaveTickList());
            this.initLighting();
        }

        this.q = true;
        if (enumskyblock == EnumSkyBlock.SKY) {
            if (!this.world.worldProvider.o()) {
                chunksection.a(x & 15, y & 15, z & 15, i);
            }
        } else if (enumskyblock == EnumSkyBlock.BLOCK) {
            chunksection.b(x & 15, y & 15, z & 15, i);
        }

    }

    private void a(int i, int j, int k, int l, boolean lightUpdate) {
        if (l > k) {
            Chunk chunk = this.world.getChunkIfLoaded(i >> 4, j >> 4); // Vortex
            if (chunk == null || !chunk.areNeighborsLoaded(1))
                return;
            if (lightUpdate)
                for (int i1 = k; i1 < l; ++i1)
                    this.world.updateLight(EnumSkyBlock.SKY, i, i1, j, chunk); // PaperSpigot - Asynchronous lighting updates
            this.q = true;
        }
    }

    private void d(int i, int j, int k, boolean lightUpdate) {
        int l = this.heightMap[k << 4 | i] & 255;
        int i1 = Math.max(j, l);

        while (i1 > 0 && this.e(i, i1 - 1, k) == 0) {
            --i1;
        }

        if (i1 != l) {
            this.world.a(i + this.locX * 16, k + this.locZ * 16, i1, l);
            this.heightMap[k << 4 | i] = i1;
            int j1 = this.locX * 16 + i;
            int k1 = this.locZ * 16 + k;
            int l1;
            int i2;

            if (!this.world.worldProvider.o()) {
                ChunkSection chunksection;

                if (i1 < l) {
                    for (l1 = i1; l1 < l; ++l1) {
                        chunksection = this.sections[l1 >> 4];
                        if (chunksection != null) {
                            chunksection.a(i, l1 & 15, k, 15);
                            this.world.n(new BlockPosition(chunkPosition.getX() + i, l1, chunkPosition.getZ() + k));
                        }
                    }
                } else {
                    for (l1 = l; l1 < i1; ++l1) {
                        chunksection = this.sections[l1 >> 4];
                        if (chunksection != null) {
                            chunksection.a(i, l1 & 15, k, 0);
                            this.world.n(new BlockPosition(chunkPosition.getX() + i, l1, chunkPosition.getZ() + k));
                        }
                    }
                }

                l1 = 15;

                while (i1 > 0 && l1 > 0) {
                    --i1;
                    i2 = this.e(i, i1, k);
                    if (i2 == 0) {
                        i2 = 1;
                    }

                    l1 -= i2;
                    if (l1 < 0) {
                        l1 = 0;
                    }

                    ChunkSection chunksection1 = this.sections[i1 >> 4];

                    if (chunksection1 != null) {
                        chunksection1.a(i, i1 & 15, k, l1);
                    }
                }
            }

            l1 = this.heightMap[k << 4 | i];
            i2 = l;
            int j2 = l1;

            if (l1 < l) {
                i2 = l1;
                j2 = l;
            }

            if (l1 < this.t) {
                this.t = l1;
            }

            if (!this.world.worldProvider.o()) {
                for (EnumDirection enumdirection : EnumDirection.EnumDirectionLimit.HORIZONTAL) {
                    this.a(j1 + enumdirection.getAdjacentX(), k1 + enumdirection.getAdjacentZ(), i2, j2, lightUpdate);
                }

                this.a(j1, k1, i2, j2, lightUpdate);
            }

            this.q = true;
        }
    }

    public int b(BlockPosition blockposition) {
        return this.getType(blockposition).p();
    }

    private int e(int i, int j, int k) {
        return this.getType(i, j, k).p();
    }

    public Block getType(int i, int j, int k) {
        Block block = Blocks.AIR;

        if (j >= 0 && j >> 4 < this.sections.length) {
            ChunkSection chunksection = this.sections[j >> 4];

            if (chunksection != null) {
                try {
                    block = chunksection.b(i, j & 15, k);
                } catch (Throwable throwable) {
                    CrashReport crashreport = CrashReport.a(throwable, "Getting block");

                    throw new ReportedException(crashreport);
                }
            }
        }

        return block;
    }

    public Block getTypeAbs(int i, int j, int k) {
        try {
            return getType(i & 15, j, k & 15);
        } catch (ReportedException reportedexception) {
            CrashReportSystemDetails crashreportsystemdetails = reportedexception.a().a("Block being got");
            crashreportsystemdetails.a("Location", () -> CrashReportSystemDetails.a(new BlockPosition(Chunk.this.locX * 16 + i, j, Chunk.this.locZ * 16 + k)));
            throw reportedexception;
        }
    }

    public Block getType(BlockPosition blockposition) {
        try {
            return getType(blockposition.getX() & 15, blockposition.getY(), blockposition.getZ() & 15);
        } catch (ReportedException reportedexception) {
            CrashReportSystemDetails crashreportsystemdetails = reportedexception.a().a("Block being got");

            crashreportsystemdetails.a("Location", () -> CrashReportSystemDetails.a(blockposition));
            throw reportedexception;
        }
    }

    public IBlockData a(BlockPosition blockposition, IBlockData iblockdata) {
        return a(blockposition, iblockdata, true);
    }

    public IBlockData a(BlockPosition blockposition, IBlockData iblockdata, boolean lightUpdate) {
        if (lightUpdate && AzuriteConfig.disableBlockLighting.getValue())
            lightUpdate = false;
        int i = blockposition.getX() & 15, j = blockposition.getY(), k = blockposition.getZ() & 15;
        int l = k << 4 | i;

        if (j >= this.f[l] - 1) {
            this.f[l] = -999;
        }

        int i1 = this.heightMap[l];
        IBlockData iblockdata1 = this.getBlockData(blockposition);

        if (iblockdata1 == iblockdata) {
            return null;
        } else {
            Block block = iblockdata.getBlock();
            Block block1 = iblockdata1.getBlock();
            ChunkSection chunksection = this.sections[j >> 4];
            boolean flag = false;

            if (chunksection == null) {
                if (block == Blocks.AIR) {
                    return null;
                }

                chunksection = this.sections[j >> 4] = new ChunkSection(j >> 4 << 4, !this.world.worldProvider.o(), world.shouldSectionsHaveTickList());
                flag = j >= i1;
            }

            chunksection.setType(i, j & 15, k, iblockdata);
            if (block1 != block) {
                block1.remove(this.world, blockposition, iblockdata1);
            }

            if (chunksection.getType(i, j & 15, k).getBlock() != block) {
                return null;
            } else {
                if (flag) {
                    this.initLighting();
                } else {
                    int j1 = block.p();
                    int k1 = block1.p();

                    if (j1 > 0) {
                        if (j >= i1) {
                            this.d(i, j + 1, k, lightUpdate);
                        }
                    } else if (j == i1 - 1) {
                        this.d(i, j, k, lightUpdate);
                    }

                    if (j1 != k1 && (j1 < k1 || this.getBrightness(EnumSkyBlock.SKY, blockposition) > 0 || this.getBrightness(EnumSkyBlock.BLOCK, blockposition) > 0)) {
                        this.d(i, k);
                    }
                }

                TileEntity tileentity;

                if (block1 instanceof IContainer) {
                    tileentity = this.a(blockposition, Chunk.EnumTileEntityState.CHECK);
                    if (tileentity != null) {
                        tileentity.E();
                    }
                }

                // CraftBukkit - Don't place while processing the BlockPlaceEvent, unless it's a
                // BlockContainer. Prevents blocks such as TNT from activating when cancelled.
                if (block1 != block && (!world.captureBlockStates || block instanceof BlockContainer)) {
                    block.onPlace(world, blockposition, iblockdata);
                }

                if (block instanceof IContainer) {
                    tileentity = this.a(blockposition, Chunk.EnumTileEntityState.CHECK);
                    if (tileentity == null) {
                        tileentity = ((IContainer) block).a(this.world, block.toLegacyData(iblockdata));
                        world.setTileEntity(blockposition, tileentity);
                    }

                    if (tileentity != null) {
                        tileentity.E();
                    }
                }

                this.q = true;
                return iblockdata1;
            }
        }
    }

    // PaperSpigot start - Optimize getBlockData
    public IBlockData getBlockData(BlockPosition blockposition) {
        return getBlockData(blockposition.getX(), blockposition.getY(), blockposition.getZ());
    }

    private int g(int i, int j, int k) {
        if (j >> 4 >= this.sections.length) {
            return 0;
        } else {
            ChunkSection chunksection = this.sections[j >> 4];

            return chunksection != null ? chunksection.c(i, j & 15, k) : 0;
        }
    }

    public int c(BlockPosition blockposition) {
        return this.g(blockposition.getX() & 15, blockposition.getY(), blockposition.getZ() & 15);
    }

    public int getBrightness(EnumSkyBlock enumskyblock, int x, int y, int z) {
        int i = x & 15;
        int k = z & 15;
        ChunkSection chunksection = this.sections[y >> 4];
        return chunksection == null ? (this.d(x, y, z) ? enumskyblock.c : 0)
                : (enumskyblock == EnumSkyBlock.SKY ? (this.world.worldProvider.o() ? 0 : chunksection.d(i, y & 15, k))
                : (enumskyblock == EnumSkyBlock.BLOCK ? chunksection.e(i, y & 15, k) : enumskyblock.c));
    }

    public int getBrightness(EnumSkyBlock enumskyblock, BlockPosition blockposition) {
        return getBrightness(enumskyblock, blockposition.getX(), blockposition.getY(), blockposition.getZ());
    }

    public void a(EnumSkyBlock enumskyblock, BlockPosition blockposition, int i) {
        int j = blockposition.getX() & 15, k = blockposition.getY(), l = blockposition.getZ() & 15;
        ChunkSection chunksection = this.sections[k >> 4];

        if (chunksection == null) {
            chunksection = this.sections[k >> 4] = new ChunkSection(k >> 4 << 4, !this.world.worldProvider.o(), world.shouldSectionsHaveTickList());
            this.initLighting();
        }

        this.q = true;
        if (enumskyblock == EnumSkyBlock.SKY) {
            if (!this.world.worldProvider.o()) {
                chunksection.a(j, k & 15, l, i);
            }
        } else if (enumskyblock == EnumSkyBlock.BLOCK) {
            chunksection.b(j, k & 15, l, i);
        }

    }

    // Vortex Start
    public boolean d(int x, int y, int z) {
        return y >= this.heightMap[z & 15 << 4 | x & 15];
    }

    public BiomeBase getBiome(int x, int z, WorldChunkManager worldchunkmanager) {
        int i = x & 15;
        int j = z & 15;
        int k = this.e[j << 4 | i] & 255;
        BiomeBase biomebase;

        if (k == 255) {
            k = BiomeBase.PLAINS.id; // Azurite
            this.e[j << 4 | i] = (byte) (k & 255);
        }

        biomebase = BiomeBase.getBiome(k);
        return biomebase == null ? BiomeBase.PLAINS : biomebase;
    }

    // Vortex End

    public int a(BlockPosition blockposition, int i) {
        return a(blockposition.getX(), blockposition.getY(), blockposition.getZ(), i);
    }

    public void addCannonEntity(Entity entity) {
        r = true;
        int k = MathHelper.floor(entity.locY / 16.0D);
        if (k < 0) {
            k = 0;
        }
        if (k >= entitySlices.length) {
            k = entitySlices.length - 1;
        }
        entity.ad = true;
        entity.ae = locX;
        entity.af = k;
        entity.ag = locZ;
        entitySlices[k].add(entity);
    }

    public void a(Entity entity) {
        this.r = true;
        int i = MathHelper.floor(entity.locX / 16.0D);
        int j = MathHelper.floor(entity.locZ / 16.0D);

        if (i != this.locX || j != this.locZ) {
            // CraftBukkit start
            Bukkit.getLogger().warning("Wrong location for " + entity + " in world '" + world.getWorld().getName() + "'!");
            // Chunk.c.warn("Wrong location! (" + i + ", " + j + ") should be (" + this.locX + ", " + this.locZ + "), " + entity, new Object[] { entity});
            Bukkit.getLogger().warning("Entity is at " + entity.locX + "," + entity.locZ + " (chunk " + i + "," + j + ") but was stored in chunk " + this.locX + "," + this.locZ);
            // CraftBukkit end
            entity.die();
        }

        int k = MathHelper.floor(entity.locY / 16.0D);

        if (k < 0) {
            k = 0;
        }

        if (k >= entitySlices.length) {
            k = entitySlices.length - 1;
        }

        entity.ad = true;
        entity.ae = this.locX;
        entity.af = k;
        entity.ag = this.locZ;

        entitySlices[k].add(entity);

        // PaperSpigot start - update counts
        if (entity instanceof EntityItem) {
            itemCounts[k]++;
        } else if (entity instanceof IInventory) {
            inventoryEntityCounts[k]++;
        }
        // PaperSpigot end

        // Spigot start - increment creature type count
        // Keep this synced up with World.a(Class)
        if (entity instanceof EntityInsentient) {
            EntityInsentient entityinsentient = (EntityInsentient) entity;
            if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                return;
            }
        }
        for (EnumCreatureType creatureType : EnumCreatureType.values()) {
            if (creatureType.a().isAssignableFrom(entity.getClass())) {
                this.entityCount.adjustOrPutValue(creatureType.a(), 1, 1);
            }
        }
        // Spigot end
    }

    public int getBlockDurability(int x, int y, int z) {
        if (y >= 0 && y >> 4 < sections.length) {
            ChunkSection chunksection = sections[y >> 4];
            if (chunksection != null)
                return chunksection.getBlockDurability(x & 0xF, y & 0xF, z & 0xF);
        }
        return 0;
    }

    public void setBlockDurability(int x, int y, int z, int durability) {
        if (y >= 0 && y >> 4 < sections.length) {
            ChunkSection chunksection = sections[y >> 4];
            if (chunksection != null)
                chunksection.setBlockDurability(x & 0xF, y & 0xF, z & 0xF, durability);
        }
    }

    public int getItemCount(BlockPosition blockPosition) {
        int k = MathHelper.floor(blockPosition.getY() / 16.0D);
        k = Math.max(0, k);
        k = Math.min(this.entitySlices.length - 1, k);
        return itemCounts[k];
    }

    public void b(Entity entity) {
        this.a(entity, entity.af);
    }

    public void a(Entity entity, int i) {
        if (i < 0) {
            i = 0;
        }

        if (i >= this.entitySlices.length) {
            i = this.entitySlices.length - 1;
        }

        // PaperSpigot start
        //this.entitySlices[i].remove(entity))
        if (!entitySlices[i].remove(entity))
            return;
        // PaperSpigot end

        // PaperSpigot start - update counts
        if (entity instanceof EntityItem) {
            itemCounts[i]--;
        } else if (entity instanceof IInventory) {
            inventoryEntityCounts[i]--;
        }
        // PaperSpigot end
        // Spigot start - decrement creature type count
        // Keep this synced up with World.a(Class)
        if (entity instanceof EntityInsentient) {
            EntityInsentient entityinsentient = (EntityInsentient) entity;
            if (entityinsentient.isTypeNotPersistent() && entityinsentient.isPersistent()) {
                return;
            }
        }
        for (EnumCreatureType creatureType : EnumCreatureType.values()) {
            if (creatureType.a().isAssignableFrom(entity.getClass())) {
                this.entityCount.adjustValue(creatureType.a(), -1);
            }
        }
        // Spigot end
    }

    public void removeCannonEntity(Entity entity, int i) {
        if (i < 0) {
            i = 0;
        }
        if (i >= entitySlices.length) {
            i = entitySlices.length - 1;
        }
        entitySlices[i].remove(entity);
    }

    public boolean d(BlockPosition blockposition) {
        return d(blockposition.getX(), blockposition.getY(), blockposition.getZ());
    }

    public TileEntity i(BlockPosition blockposition) {
        Block block = this.getType(blockposition);
        return !block.isTileEntity() ? null : ((IContainer) block).a(this.world, this.c(blockposition));
    }

    public TileEntity a(BlockPosition blockposition, Chunk.EnumTileEntityState chunk_enumtileentitystate) {
        // CraftBukkit start
        TileEntity tileentity = null;
        if (world.captureBlockStates) {
            tileentity = world.capturedTileEntities.get(blockposition);
        }
        if (tileentity == null) {
            tileentity = this.tileEntities.get(blockposition);
        }
        // CraftBukkit end

        if (tileentity == null) {
            if (chunk_enumtileentitystate == Chunk.EnumTileEntityState.IMMEDIATE) {
                tileentity = this.i(blockposition);
                this.world.setTileEntity(blockposition, tileentity);
            } else if (chunk_enumtileentitystate == Chunk.EnumTileEntityState.QUEUED) {
                throw new IllegalStateException("Clientside tile entity request");
            }
        } else if (tileentity.x()) {
            this.tileEntities.remove(blockposition);
            return null;
        }

        return tileentity;
    }

    public void a(TileEntity tileentity) {
        this.a(tileentity.getPosition(), tileentity);
        if (this.h) {
            this.world.a(tileentity);
        }

    }

    public void a(BlockPosition blockposition, TileEntity tileentity) {
        tileentity.a(this.world);
        tileentity.a(blockposition);
        if (this.getType(blockposition) instanceof IContainer) {
            if (this.tileEntities.containsKey(blockposition)) {
                this.tileEntities.get(blockposition).y();
            }

            tileentity.D();
            this.tileEntities.put(blockposition, tileentity);
            // CraftBukkit start
            // PaperSpigot start - Remove invalid mob spawner tile entities
        } else if (this.world.paperSpigotConfig.removeInvalidMobSpawnerTEs && tileentity instanceof TileEntityMobSpawner &&
                org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(getType(blockposition)) != org.bukkit.Material.MOB_SPAWNER) {
            this.tileEntities.remove(blockposition);
            // PaperSpigot end
        }
    }

    public void e(BlockPosition blockposition) {
        if (this.h) {
            TileEntity tileentity = this.tileEntities.remove(blockposition);

            if (tileentity != null) {
                tileentity.y();
            }
        }

    }

    public void addEntities() {
        this.h = true;
        this.world.a(this.tileEntities.values());

        for (List<Entity> entitySlice : this.entitySlices) {

            for (Entity entity : entitySlice) {
                entity.ah();
            }

            this.world.b(entitySlice);
        }

    }

    public void removeEntities() {
        h = false;

        for (TileEntity tileentity : this.tileEntities.values()) {
            // Spigot Start
            if (tileentity instanceof IInventory) {
                for (org.bukkit.entity.HumanEntity h : Lists.newArrayList(((IInventory) tileentity).getViewers())) {
                    if (h instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity) {
                        ((org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory();
                    }
                }
            }
            // Spigot End

            world.b(tileentity);
        }

        for (List<Entity> entitySlice : entitySlices) {
            // CraftBukkit start
            List<Entity> newList = Lists.newArrayList(entitySlice);
            Iterator<Entity> iter = newList.iterator();
            while (iter.hasNext()) {
                Entity entity = iter.next();
                // Spigot Start
                if (entity instanceof IInventory) {
                    for (org.bukkit.entity.HumanEntity h : Lists.newArrayList(((IInventory) entity).getViewers())) {
                        if (h instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity) {
                            ((org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory();
                        }
                    }
                }
                // Spigot End

                // Do not pass along players, as doing so can get them stuck outside of time.
                // (which for example disables inventory icon updates and prevents block breaking)
                if (entity instanceof EntityPlayer) {
                    iter.remove();
                }
            }

            world.c(newList);
            // CraftBukkit end
        }

    }

    public void e() {
        this.q = true;
    }

    public void a(Entity entity, AxisAlignedBB axisalignedbb, List<Entity> list, Predicate<? super Entity> predicate) {
        int i = MathHelper.floor((axisalignedbb.b - 2.0D) / 16.0D);
        int j = MathHelper.floor((axisalignedbb.e + 2.0D) / 16.0D);

        i = MathHelper.clamp(i, 0, entitySlices.length - 1);
        j = MathHelper.clamp(j, 0, entitySlices.length - 1);

        for (int k = i; k <= j; ++k) {
            List<Entity> slice = entitySlices[k];
            if (!slice.isEmpty()) {
                Iterator<Entity> iterator = slice.iterator();

                // PaperSpigot start - Don't search for inventories if we have none, and that is all we want
                /*
                 * We check if they want inventories by seeing if it is the static `IEntitySelector.c`
                 *
                 * Make sure the inventory selector stays in sync.
                 * It should be the one that checks `var1 instanceof IInventory && var1.isAlive()`
                 */
                if (predicate == IEntitySelector.c && inventoryEntityCounts[k] <= 0) continue;

                while (iterator.hasNext()) {
                    Entity entity1 = iterator.next();

                    if (entity1.getBoundingBox().b(axisalignedbb) && entity1 != entity) {
                        if (predicate == null || predicate.apply(entity1)) {
                            list.add(entity1);
                        }

                        Entity[] aentity = entity1.aB();

                        if (aentity != null) {
                            for (Entity value : aentity) {
                                entity1 = value;
                                if (entity1 != entity && entity1.getBoundingBox().b(axisalignedbb) && (predicate == null || predicate.apply(entity1))) {
                                    list.add(entity1);
                                }
                            }
                        }
                    }
                }
            }
        }

    }

    public <T extends Entity> void a(Class<? extends T> oclass, AxisAlignedBB axisalignedbb, List<T> list, Predicate<? super T> predicate) {
        int i = MathHelper.floor((axisalignedbb.b - 2.0D) / 16.0D);
        int j = MathHelper.floor((axisalignedbb.e + 2.0D) / 16.0D);

        i = MathHelper.clamp(i, 0, entitySlices.length - 1);
        j = MathHelper.clamp(j, 0, entitySlices.length - 1);

        // PaperSpigot start
        int[] counts;
        if (EntityItem.class.isAssignableFrom(oclass)) { // PandaSpigot
            counts = itemCounts;
        } else if (IInventory.class.isAssignableFrom(oclass)) {
            counts = inventoryEntityCounts;
        } else {
            counts = null;
        }
        // PaperSpigot end

        for (int k = i; k <= j; ++k) {
            if (counts != null && counts[k] <= 0)
                continue; // PaperSpigot - Don't check a chunk if it doesn't have the type we are looking for

            for (Entity entity : entitySlices[k]) {
                if (oclass.isInstance(entity) && entity.getBoundingBox().b(axisalignedbb) && (predicate == null || predicate.apply((T) entity))) { // CraftBukkit - fix decompile error // Spigot
                    list.add((T) entity); // Fix decompile error
                }
            }
        }
    }

    public boolean a(boolean flag) {
        if (flag) {
            return this.r && this.world.getTime() != this.lastSaved || this.q;

        } else if (this.q && this.world.getAutoSaveWorldData().getLastAutosaveTimeStamp() >= this.lastSaved) {
            return true;

        } else {
            return this.r && this.world.getTime() >= this.lastSaved + (MinecraftServer.getServer().autosavePeriod * 4L);
        }
    }

    public Random a(long i) {
        return chunkRandom;
    }

    public boolean isEmpty() {
        return false;
    }

    public void loadNearby(IChunkProvider ichunkprovider, IChunkProvider ichunkprovider1, int i, int j) {
        boolean flag = ichunkprovider.isChunkLoaded(i, j - 1);
        boolean flag1 = ichunkprovider.isChunkLoaded(i + 1, j);
        boolean flag2 = ichunkprovider.isChunkLoaded(i, j + 1);
        boolean flag3 = ichunkprovider.isChunkLoaded(i - 1, j);
        boolean flag4 = ichunkprovider.isChunkLoaded(i - 1, j - 1);
        boolean flag5 = ichunkprovider.isChunkLoaded(i + 1, j + 1);
        boolean flag6 = ichunkprovider.isChunkLoaded(i - 1, j + 1);
        boolean flag7 = ichunkprovider.isChunkLoaded(i + 1, j - 1);

        if (flag1 && flag2 && flag5) {
            if (!this.done) {
                ichunkprovider.getChunkAt(ichunkprovider1, i, j);
            } else {
                ichunkprovider.a(ichunkprovider1, this, i, j);
            }
        }

        Chunk chunk;

        if (flag3 && flag2 && flag6) {
            chunk = ichunkprovider.getOrCreateChunk(i - 1, j);
            if (!chunk.done) {
                ichunkprovider.getChunkAt(ichunkprovider1, i - 1, j);
            } else {
                ichunkprovider.a(ichunkprovider1, chunk, i - 1, j);
            }
        }

        if (flag && flag1 && flag7) {
            chunk = ichunkprovider.getOrCreateChunk(i, j - 1);
            if (!chunk.done) {
                ichunkprovider.getChunkAt(ichunkprovider1, i, j - 1);
            } else {
                ichunkprovider.a(ichunkprovider1, chunk, i, j - 1);
            }
        }

        if (flag4 && flag && flag3) {
            chunk = ichunkprovider.getOrCreateChunk(i - 1, j - 1);
            if (!chunk.done) {
                ichunkprovider.getChunkAt(ichunkprovider1, i - 1, j - 1);
            } else {
                ichunkprovider.a(ichunkprovider1, chunk, i - 1, j - 1);
            }
        }

    }

    public BlockPosition h(BlockPosition blockposition) {
        return h(blockposition.getX(), blockposition.getZ());
    }

    public BlockPosition h(int x, int z) {
        int i = x & 15;
        int j = z & 15;
        int k = i | j << 4;
        int y = f[k];

        if (y == -999) {
            y = g() + 15;

            int i1 = -1;

            while (y > 0 && i1 == -1) {
                Block block = getType(i, y, j);
                Material material = block.getMaterial();

                if (!material.isSolid() && !material.isLiquid()) {
                    y--;
                } else {
                    i1 = y + 1;
                }
            }

            y = i1;
            f[k] = i1;
        }

        return new BlockPosition(x, y, z);
    }

    public int getPrecipitationHeight(int x, int z) {
        int k = x | z << 4;
        int y = f[k];

        if (y == -999) {
            y = g() + 15;

            int i1 = -1;

            while (y > 0 && i1 == -1) {
                Block block = getType(x, y, z);
                Material material = block.getMaterial();

                if (!material.isSolid() && !material.isLiquid()) {
                    y--;
                } else {
                    i1 = y + 1;
                }
            }

            y = i1;
            f[k] = i1;
        }

        return y;
    }

    public void b(boolean flag) {
        if (this.k && !this.world.worldProvider.o() && !flag) {
            this.recheckGaps(false); // PaperSpigot - Asynchronous lighting updates
        }

        if (!this.lit && this.done && this.world.spigotConfig.randomLightUpdates) { // Spigot - also use random light updates setting to determine if we should relight
            this.n();
        }
    }

    /**
     * PaperSpigot - Recheck gaps asynchronously.
     */
    public void recheckGaps(boolean isClientSide) {
        if (!world.paperSpigotConfig.useAsyncLighting) {
            this.h(isClientSide);
            return;
        }

        world.lightingExecutor.submit(() -> h(isClientSide));
    }

    public boolean isReady() {
        // Spigot Start
        /*
         * As of 1.7, Mojang added a check to make sure that only chunks which have been lit are sent to the client.
         * Unfortunately this interferes with our modified chunk ticking algorithm, which will only tick chunks distant from the player on a very infrequent basis.
         * We cannot unfortunately do this lighting stage during chunk gen as it appears to put a lot more noticeable load on the server, than when it is done at play time.
         * For now at least we will simply send all chunks, in accordance with pre 1.7 behaviour.
         */
        return true;
        // Spigot End
    }

    public ChunkCoordIntPair j() { // Vortex - cache
        return chunkCoord;
    }

    public boolean c(int i, int j) {
        if (i < 0) {
            i = 0;
        }

        if (j >= 256) {
            j = 255;
        }

        for (int k = i; k <= j; k += 16) {
            ChunkSection chunksection = this.sections[k >> 4];

            if (chunksection != null && !chunksection.a()) {
                return false;
            }
        }

        return true;
    }

    public void a(ChunkSection[] achunksection) {
        if (this.sections.length != achunksection.length) {
            Chunk.c.warn("Could not set level chunk sections, array length is {} instead of {}", achunksection.length, this.sections.length);
        } else {
            System.arraycopy(achunksection, 0, this.sections, 0, this.sections.length);
        }
    }

    public BiomeBase getBiome(BlockPosition blockposition, WorldChunkManager worldchunkmanager) {
        return getBiome(blockposition.getX(), blockposition.getZ(), worldchunkmanager);
    }

    public byte[] getBiomeIndex() {
        return this.e;
    }

    public void a(byte[] abyte) {
        if (this.e.length != abyte.length) {
            Chunk.c.warn("Could not set level chunk biomes, array length is {} instead of {}", abyte.length, this.e.length);
        } else {
            System.arraycopy(abyte, 0, this.e, 0, this.e.length);
        }
    }

    public void l() {
        this.v = 0;
    }

    public void m() {
        for (int i = 0; i < 8; ++i) {
            if (this.v >= 4096) {
                return;
            }

            int j = this.v % 16;
            int k = this.v / 16 % 16;
            int l = this.v / 256;

            ++this.v;

            for (int i1 = 0; i1 < 16; ++i1) {
                int x = chunkPosition.getX() + k, y = chunkPosition.getY() + ((j << 4) + i1), z = chunkPosition.getZ() + l;
                boolean flag = i1 == 0 || i1 == 15 || k == 0 || k == 15 || l == 0 || l == 15;

                ChunkSection section = sections[j]; // Vortex - only one array iteration
                if (section == null && flag || section != null && section.b(k, i1, l).getMaterial() == Material.AIR) {
                    {
                        if (this.world.getType(x, y - 1, z).getBlock().r() > 0) {
                            this.world.x(x, y - 1, z);
                        }
                    }
                    {
                        if (this.world.getType(x, y + 1, z).getBlock().r() > 0) {
                            this.world.x(x, y + 1, z);
                        }
                    }
                    {
                        if (this.world.getType(x, y, z - 1).getBlock().r() > 0) {
                            this.world.x(x, y, z - 1);
                        }
                    }
                    {
                        if (this.world.getType(x, y, z + 1).getBlock().r() > 0) {
                            this.world.x(x, y, z + 1);
                        }
                    }
                    {
                        if (this.world.getType(x - 1, y, z).getBlock().r() > 0) {
                            this.world.x(x - 1, y, z);
                        }
                    }
                    {
                        if (this.world.getType(x + 1, y, z).getBlock().r() > 0) {
                            this.world.x(x + 1, y, z);
                        }
                    }

                    this.world.x(x, y, z);
                }
            }

            /* for (int i1 = 0; i1 < 16; ++i1) {
                int x = chunkPosition.getX() + k, y = chunkPosition.getY() + ((j << 4) + i1), z = chunkPosition.getZ() + l;
                boolean flag = i1 == 0 || i1 == 15 || k == 0 || k == 15 || l == 0 || l == 15;

                ChunkSection section = sections[j]; // Vortex - only one array iteration
                if (section == null && flag || section != null && section.b(k, i1, l).getMaterial() == Material.AIR) {
                    // Up
                    if (this.world.getType(x, y + 1, z).getBlock().r() > 0) {
                        this.world.x(x, y + 1, z);
                    }
                    // Down
                    if (this.world.getType(x, y - 1, z).getBlock().r() > 0) {
                        this.world.x(x, y - 1, z);
                    }
                    // North
                    if (this.world.getType(x, y, z - 1).getBlock().r() > 0) {
                        this.world.x(x, y, z - 1);
                    }
                    // South
                    if (this.world.getType(x, y, z + 1).getBlock().r() > 0) {
                        this.world.x(x, y, z + 1);
                    }
                    // West
                    if (this.world.getType(x - 1, y, z).getBlock().r() > 0) {
                        this.world.x(x - 1, y, z);
                    }
                    // East
                    if (this.world.getType(x + 1, y, z).getBlock().r() > 0) {
                        this.world.x(x + 1, y, z);
                    }
                    // Self
                    this.world.x(x, y, z);
                }
            } */
        }

    }

    public void n() {
        this.done = true;
        this.lit = true;

        if (!this.world.worldProvider.o()) {
            if (this.world.areChunksLoadedBetween(chunkPosition.a(-1, 0, -1), chunkPosition.a(16, this.world.F(), 16))) {
                label42:
                for (int i = 0; i < 16; ++i) {
                    for (int j = 0; j < 16; ++j) {
                        if (!this.e(i, j)) {
                            this.lit = false;
                            break label42;
                        }
                    }
                }

                if (this.lit) {
                    for (EnumDirection enumdirection : EnumDirection.EnumDirectionLimit.HORIZONTAL) {
                        this.world.getChunkAtWorldCoords(chunkPosition.shift(enumdirection, enumdirection.c() == EnumDirection.EnumAxisDirection.POSITIVE ? 16 : 1)).a(enumdirection.opposite());
                    }

                    this.y();
                }
            } else {
                this.lit = false;
            }
        }

    }

    private void y() {
        Arrays.fill(this.g, true);
        this.h(false);
    }

    private void a(EnumDirection enumdirection) {
        if (this.done) {
            int i;

            if (enumdirection == EnumDirection.EAST) {
                for (i = 0; i < 16; ++i) {
                    this.e(15, i);
                }
            } else if (enumdirection == EnumDirection.WEST) {
                for (i = 0; i < 16; ++i) {
                    this.e(0, i);
                }
            } else if (enumdirection == EnumDirection.SOUTH) {
                for (i = 0; i < 16; ++i) {
                    this.e(i, 15);
                }
            } else if (enumdirection == EnumDirection.NORTH) {
                for (i = 0; i < 16; ++i) {
                    this.e(i, 0);
                }
            }

        }
    }

    private boolean e(int i, int j) {
        int k = this.g();
        boolean flag = false;
        boolean flag1 = false;

        int x = chunkPosition.getX() + i, z = chunkPosition.getZ() + j;

        int y;

        for (y = k + 16 - 1; y > this.world.F() || y > 0 && !flag1; --y) {
            int i1 = getTypeAbs(x, y, z).p();

            if (i1 == 255 && y < this.world.F()) {
                flag1 = true;
            }

            if (!flag && i1 > 0) {
                flag = true;
            } else if (flag && i1 == 0 && !this.world.x(x, y, z)) {
                return false;
            }
        }

        for (; y > 0; --y) {
            if (getTypeAbs(x, y, z).r() > 0) {
                this.world.x(x, y, z);
            }
        }

        return true;
    }

    public boolean o() {
        return this.h;
    }

    public World getWorld() {
        return this.world;
    }

    public int[] q() {
        return this.heightMap;
    }

    public void a(int[] aint) {
        if (this.heightMap.length != aint.length) {
            Chunk.c.warn("Could not set level chunk heightmap, array length is {} instead of {}", aint.length, this.heightMap.length);
        } else {
            System.arraycopy(aint, 0, this.heightMap, 0, this.heightMap.length);
        }
    }

    public Map<BlockPosition, TileEntity> getTileEntities() {
        return this.tileEntities;
    }

    public List<Entity>[] getEntitySlices() {
        return this.entitySlices;
    }

    public boolean isDone() {
        return this.done;
    }

    public void d(boolean flag) {
        this.done = flag;
    }

    public boolean u() {
        return this.lit;
    }

    public void e(boolean flag) {
        this.lit = flag;
    }

    public void f(boolean flag) {
        this.q = flag;
    }

    public void g(boolean flag) {
        this.r = flag;
    }

    public void setLastSaved(long i) {
        this.lastSaved = i;
    }

    public int v() {
        return this.t;
    }

    public long w() {
        return this.u;
    }

    public void c(long i) {
        this.u = i;
    }

    public enum EnumTileEntityState {

        IMMEDIATE, QUEUED, CHECK;

        EnumTileEntityState() {
        }
    }

    // Beanes - optimized neighbour light check

    public int getLightLevel(int x, int y, int z) {
        if (AzuriteConfig.disableBlockLighting.getValue())
            return 15;


        if (y >= 256) {
            y = 255;
        }

        // Out of these chunk bounds -> use world light provider
        if (x < 0 || x > 15 || z < 0 || z > 15) {
            return world.getLightLevel(locX * 16 + x, y, locZ * 16 + z);
        }

        return this.a(x, y, z, world.I);
    }

    public Block getTypePossibleOutOfBounds(int x, int y, int z) {
        Block block = Blocks.AIR;

        if (x < 0 || x > 15 | z > 15 || z < 0) {
            return this.world.getType(locX * 16 + x, y, locZ * 16 + z, false).getBlock();
        }

        if (y >= 0 && y >> 4 < this.sections.length) {
            ChunkSection chunksection = this.sections[y >> 4];

            if (chunksection != null) {
                try {
                    block = chunksection.b(x, y & 15, z);
                } catch (Throwable throwable) {
                    CrashReport crashreport = CrashReport.a(throwable, "Getting block");

                    throw new ReportedException(crashreport);
                }
            }
        }

        return block;
    }

    public int getLightLevelWithNeighbours(int x, int y, int z) {
        if (AzuriteConfig.disableBlockLighting.getValue())
            return 15;

        if (x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000) {
            if (this.getTypePossibleOutOfBounds(x, y, z).s()) {
                int top = this.getLightLevel(x, y + 1, z);
                int east = this.getLightLevel(x + 1, y, z);
                int west = this.getLightLevel(x - 1, y, z);
                int south = this.getLightLevel(x, y, z + 1);
                int north = this.getLightLevel(x, y, z - 1);

                if (east > top) {
                    top = east;
                }

                if (west > top) {
                    top = west;
                }

                if (south > top) {
                    top = south;
                }

                if (north > top) {
                    top = north;
                }

                return top;
            } else if (y < 0) {
                return 0;
            } else {
                if (x < 0 || x > 15 || z < 0 || z > 15) {
                    return world.getLightLevel(locX * 16 + x, y, locZ * 16 + z);
                }

                return getLightLevel(x, y, z);
            }
        } else {
            return 15;
        }
    }
}
