package net.minecraft.server;

import dev.azurite.spigot.api.chunk.ChunkSectionSnapshot;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.SectionTickList;

public class ChunkSection {

    boolean isDirty; // PaperSpigot
    private int yPos;
    private int nonEmptyBlockCount;
    private int tickingBlockCount;
    private char[] blockIds;
    private int[] blockDurabilities;
    private NibbleArray emittedLight;
    private NibbleArray skyLight;
    private final SectionTickList tickList; // Beanes - optimized random ticking

    public ChunkSection(int i, boolean flag) {
        this(i, flag, true);
    }

    public ChunkSection(int i, boolean flag, boolean hasRandomTicking) {
        this.yPos = i;
        this.blockIds = new char[4096];
        if (AzuriteConfig.explosionDestroyer.getValue())
            this.blockDurabilities = new int[4096];
        this.emittedLight = new NibbleArray();
        if (flag) {
            this.skyLight = new NibbleArray();
        }

        if (hasRandomTicking) {
            this.tickList = new SectionTickList();
        } else {
            this.tickList = null;
        }
    }

    public ChunkSection(int y, boolean flag, char[] blockIds) {
        this(y, flag, blockIds, true);
    }

    // CraftBukkit start
    public ChunkSection(int y, boolean flag, char[] blockIds, boolean hasRandomTicking) {
        this.yPos = y;
        this.blockIds = blockIds;
        if (AzuriteConfig.explosionDestroyer.getValue())
            this.blockDurabilities = new int[4096];
        this.emittedLight = new NibbleArray();
        if (flag) {
            this.skyLight = new NibbleArray();
        }

        if (hasRandomTicking) {
            this.tickList = new SectionTickList();
        } else {
            this.tickList = null;
        }
        recalcBlockCounts();
    }
    // CraftBukkit end

    // Azurite - fetch block id
    public char getBlockId(int id) {
        return blockIds[id];
    }

    public IBlockData getType(int x, int y, int z) {
        IBlockData iblockdata = Block.d.a(blockIds[y << 8 | z << 4 | x]);
        return iblockdata != null ? iblockdata : Blocks.AIR.getBlockData();
    }

    public IBlockData getType(int id) {
        IBlockData iblockdata = Block.d.a(blockIds[id]);
        return iblockdata != null ? iblockdata : Blocks.AIR.getBlockData();
    }

    public void setType(int x, int y, int z, IBlockData iblockdata) {
        IBlockData iblockdata1 = getType(x, y, z);
        Block block = iblockdata1.getBlock();
        Block block1 = iblockdata.getBlock();
        int id = y << 8 | z << 4 | x;

        if (block != Blocks.AIR) {
            --nonEmptyBlockCount;
            if (block.isTicking()) {
                --tickingBlockCount;
                if (tickList != null) {
                    tickList.remove((short) id);
                }
            }
            if (block.explosionDurability > 0) {
                blockDurabilities[id] = 0;
            }
        }

        if (block1 != Blocks.AIR) {
            ++nonEmptyBlockCount;
            if (block1.isTicking()) {
                ++tickingBlockCount;
                if (tickList != null) {
                    tickList.add((short) id);
                }
            }
            if (block1.explosionDurability > 0) {
                blockDurabilities[id] = block1.explosionDurability;
            }
        }

        blockIds[id] = (char) Block.d.b(iblockdata);
        isDirty = true; // PaperSpigot
    }

    public void setBlockDurability(int i, int j, int k, int durability) {
        blockDurabilities[j << 8 | k << 4 | i] = durability;
    }

    public int getBlockDurability(int i, int j, int k) {
        int id = j << 8 | k << 4 | i;
        int durability = blockDurabilities[id];
        if (durability == 0) {
            int explosionDurability = getType(i, j, k).getBlock().explosionDurability;
            if (explosionDurability > 0) {
                blockDurabilities[id] = explosionDurability;
                return explosionDurability;
            } else {
                return -1;
            }
        }
        return durability;
    }

    public Block b(int i, int j, int k) {
        return this.getType(i, j, k).getBlock();
    }

    public int c(int i, int j, int k) {
        IBlockData iblockdata = this.getType(i, j, k);

        return iblockdata.getBlock().toLegacyData(iblockdata);
    }

    public boolean a() {
        return this.nonEmptyBlockCount == 0;
    }

    public boolean shouldTick() {
        return this.tickingBlockCount > 0;
    }

    public int getTickingBlockCount() {
        return this.tickingBlockCount;
    }

    public int getYPosition() {
        return this.yPos;
    }

    public void a(int i, int j, int k, int l) {
        this.skyLight.a(i, j, k, l);
        isDirty = true; // PaperSpigot
    }

    public int d(int i, int j, int k) {
        return this.skyLight.a(i, j, k);
    }

    public void b(int i, int j, int k, int l) {
        this.emittedLight.a(i, j, k, l);
        isDirty = true; // PaperSpigot
    }

    public int e(int i, int j, int k) {
        return this.emittedLight.a(i, j, k);
    }

    public void recalcBlockCounts() {
        this.nonEmptyBlockCount = 0;
        this.tickingBlockCount = 0;
        if (tickList != null) {
            tickList.clear();
        }

        for (int i = 0; i < 16; ++i) {
            for (int j = 0; j < 16; ++j) {
                for (int k = 0; k < 16; ++k) {
                    int loc = j << 8 | k << 4 | i;
                    Block block = getType(loc).getBlock();

                    if (block != Blocks.AIR) {
                        ++nonEmptyBlockCount;
                        if (block.isTicking()) {
                            ++tickingBlockCount;
                            if (tickList != null) {
                                tickList.add((short) loc);
                            }
                        }
                        if (block.explosionDurability > 0) {
                            blockDurabilities[loc] = block.explosionDurability;
                        }
                    }
                }
            }
        }
    }

    public char[] getIdArray() {
        return this.blockIds;
    }

    public void a(char[] achar) {
        this.blockIds = achar;
    }

    public NibbleArray getEmittedLightArray() {
        return this.emittedLight;
    }

    public NibbleArray getSkyLightArray() {
        return this.skyLight;
    }

    public void a(NibbleArray nibblearray) {
        this.emittedLight = nibblearray;
    }

    public void b(NibbleArray nibblearray) {
        this.skyLight = nibblearray;
    }

    private char[] clone(char[] chars) {
        if (chars != null)
            return chars.clone();
        return null;
    }

    private NibbleArray clone(NibbleArray array) {
        if (array != null)
            return array.clone();
        return null;
    }

    public ChunkSectionSnapshot createSnapshot() {
        return new ChunkSectionSnapshot(
                yPos,
                nonEmptyBlockCount,
                tickingBlockCount,
                clone(blockIds),
                clone(emittedLight),
                clone(skyLight),
                isDirty);
    }

    public void restoreSnapshot(ChunkSectionSnapshot snap) {
        yPos = snap.getYPos();
        nonEmptyBlockCount = snap.getNonEmptyBlockCount();
        tickingBlockCount = snap.getTickingBlockCount();
        blockIds = clone(snap.getBlockIds());
        emittedLight = clone(snap.getEmittedLight());
        skyLight = clone(snap.getSkyLight());
        isDirty = snap.isDirty();
    }

    public SectionTickList getTickList() {
        return tickList;
    }
}
