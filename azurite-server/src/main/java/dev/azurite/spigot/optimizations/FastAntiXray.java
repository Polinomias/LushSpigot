package dev.azurite.spigot.optimizations;

import it.unimi.dsi.fastutil.bytes.ByteOpenHashSet;
import it.unimi.dsi.fastutil.bytes.ByteSet;
import net.minecraft.server.*;
import org.spigotmc.SpigotWorldConfig;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.minecraft.server.Blocks.*;
// TacoSpigot end

public class FastAntiXray {

    // Used to keep track of which blocks to obfuscate
    public final boolean[] obfuscateBlocks = new boolean[Short.MAX_VALUE];
    public final boolean[] occludingBlocks = new boolean[Short.MAX_VALUE];
    // Used to select a random replacement ore
    public final byte[] replacementOres;
    // PaperSpigot start
    public boolean queueUpdates = true;
    public final List<BlockPosition> pendingUpdates = new ArrayList<>();
    // PaperSpigot end

    public FastAntiXray(SpigotWorldConfig config) {
        // Set all listed blocks as true to be obfuscated
        Set<Block> configuratedBlocks = new HashSet<>();

        for (int id : (config.engineMode == 1) ? config.hiddenBlocks : config.replaceBlocks) {
            configuratedBlocks.add(Block.getById(id));
        }

        // Beanes - convert obfuscate blocks to their corresponding block states (also 7806 is the magic value of max block states)
        IBlockData[] registry = ((ConstantRegistryID) Block.d).getAllStates();

        for (int i = 0; i < registry.length; i++) {
            IBlockData blockData = registry[i];

            if (blockData != null) {
                Block block = blockData.getBlock();
                occludingBlocks[i] = isSolidBlock(block);

                if (configuratedBlocks.contains(block)) {
                    obfuscateBlocks[i] = true;
                }
            }
        }

        // For every block
        ByteSet blocks = new ByteOpenHashSet();
        for (Integer i : config.hiddenBlocks) {
            Block block = Block.getById(i);
            // Check it exists and is not a tile entity
            if (block != null && !block.isTileEntity()) {
                // Add it to the set of replacement blocks
                blocks.add((byte) (int) i);
            }
        }
        // Bake it to a flat array of replacements
        replacementOres = blocks.toByteArray();
    }

    // Beanes - occluding api
    public boolean isOccluding(char block) {
        return occludingBlocks[block];
    }

    /**
     * PaperSpigot - Flush queued block updates for world.
     */
    public void flushUpdates(World world) {
        if (world.spigotConfig.antiXray && !pendingUpdates.isEmpty()) {
            queueUpdates = false;

            for (BlockPosition position : pendingUpdates) {
                updateNearbyBlocks(world, position);
            }

            pendingUpdates.clear();
            queueUpdates = true;
        }
    }

    /**
     * Starts the timings handler, then updates all blocks within the set radius
     * of the given coordinate, revealing them if they are hidden ores.
     */
    public void updateNearbyBlocks(World world, BlockPosition position) {
        if (world.spigotConfig.antiXray) {
            // PaperSpigot start
            if (queueUpdates) {
                pendingUpdates.add(position);
                return;
            }
            // PaperSpigot end
            updateNearbyBlocks(world, position.getX(), position.getY(), position.getZ()); // 2 is the radius, we shouldn't change it as that would make it exponentially slower
        }
    }

    private void updateNearbyBlocks(World world, int x, int y, int z) {
        int startX = x - 2;
        int endX = x + 2;
        int startY = Math.max(0, y - 2);
        int endY = Math.min(255, y + 2);
        int startZ = z - 2;
        int endZ = z + 2;
        Chunk chunk = null; // Azurite - cache chunk
        for (int x1 = startX; x1 <= endX; x1++) {
            for (int y1 = startY; y1 <= endY; y1++) {
                for (int z1 = startZ; z1 <= endZ; z1++) {
                    if (x1 == x & y1 == y & z1 == z)
                        continue;

                    Chunk updating;
                    int chunkX = x1 >> 4;
                    int chunkZ = z1 >> 4;

                    // Most of the time we'll be updating in the same chunk
                    if (chunk != null && chunk.locX == chunkX && chunk.locZ == chunkZ) {
                        updating = chunk;

                    } else {
                        // If we went outside the chunk fetch and cache
                        updating = world.getChunkIfLoaded(chunkX, chunkZ);
                        chunk = updating;
                    }

                    updateBlock(updating, world, x1, y1, z1);
                }
            }
        }
    }

    private void updateBlock(Chunk chunk, World world, int x, int y, int z) {
        // Beanes - make this use block state
        if (chunk == null) return;
        int sectionId = y >> 4;
        if (sectionId < 0 || sectionId > 15) return;
        ChunkSection section = chunk.getSections()[sectionId];
        if (section == null) return;

        int index = ((y & 0xF) << 8) | ((z & 0xF) << 4) | (x & 0xF);

        if (obfuscateBlocks[section.getIdArray()[index]]) {
            world.notify(x, y, z);
        }
    }

    private static boolean isSolidBlock(Block block) {
        // Mob spawners are treated as solid blocks as far as the
        // game is concerned for lighting and other tasks but for
        // rendering they can be seen through therefor we special
        // case them so that the antixray doesn't show the fake
        // blocks around them.
        return block.isOccluding() && block != Blocks.MOB_SPAWNER && block != Blocks.BARRIER;
    }

    private static final char STONE_STATE = (char) Block.d.b(STONE.getBlockData());
    private static final char NETHER_RACK_STATE = (char) Block.d.b(NETHERRACK.getBlockData());
    private static final char END_STONE_STATE = (char) Block.d.b(END_STONE.getBlockData());

    public char getReplaceId(org.bukkit.World.Environment environment) {
        switch (environment) {
            case NETHER:
                return NETHER_RACK_STATE;
            case THE_END:
                return END_STONE_STATE;
        }

        return STONE_STATE;
    }

    public char getReplacedIdEngine1(Chunk chunk, ChunkSection section, ChunkSection[] sending, char blockId, int k, int bitmask, int i, int totalSections) {
        World world = chunk.world;
        int x = k & 15;
        int y = k >> 8 & 15;
        int z = k >> 4 & 15;

        int posX = x + 1;
        int negX = x - 1;
        int posY = y + 1;
        int negY = y - 1;
        int posZ = z + 1;
        int negZ = z - 1;

        // Checks Y visibility
        if (posY > 15 && i + 1 < totalSections) {
            ChunkSection upperSection = sending[i + 1];

            if (bitmask != '\uffff' || upperSection == null) {
                return blockId;
            }

            int newIndex = (k & 0b000011111111); // Make Y 0 and keep X and Z

            if (!isOccluding(upperSection.getBlockId(newIndex))) {
                return blockId;
            }
        } else if (posY <= 15) {
            int newIndex = (k & 0b000011111111) | (posY << 8);
            if (!isOccluding(section.getBlockId(newIndex))) {
                return blockId;
            }
        }

        if (negY < 0 && i - 1 >= 0) {
            ChunkSection upperSection = sending[i - 1];

            if (bitmask != '\uffff' || upperSection == null) {
                return blockId;
            }

            int newIndex = (k & 0b000011111111 | 0b111100000000); // Keep X and Z and make Y 15
            if (!isOccluding(upperSection.getBlockId(newIndex))) {
                return blockId;
            }
        } else if (negY >= 0) {
            int newIndex = (k & 0b000011111111) | (negY << 8);
            if (!isOccluding(section.getBlockId(newIndex))) {
                return blockId;
            }
        }

        // Checks X visibility
        if (posX > 15) {
            Chunk neighbourChunk = world.getChunkIfLoaded(chunk.locX + 1, chunk.locZ);

            if (neighbourChunk == null) {
                return blockId;
            }

            ChunkSection neighbourSection = neighbourChunk.getSection(section.getYPosition());

            if (neighbourSection == null) {
                return blockId;
            }

            int newIndex = (k & 0b111111110000); // Make X 0 and keep Y and Z
            if (!isOccluding(neighbourSection.getBlockId(newIndex))) {
                return blockId;
            }
        } else {
            int newIndex = (k & 0b111111110000) | posX;
            if (!isOccluding(section.getBlockId(newIndex))) {
                return blockId;
            }
        }

        if (negX < 0) {
            Chunk neighbourChunk = world.getChunkIfLoaded(chunk.locX - 1, chunk.locZ);

            if (neighbourChunk == null) {
                return blockId;
            }

            ChunkSection neighbourSection = neighbourChunk.getSection(section.getYPosition());

            if (neighbourSection == null) {
                return blockId;
            }

            int newIndex = (k & 0b111111110000 | 0b000000001111); // Keep Y and Z and make X 15
            if (!isOccluding(neighbourSection.getBlockId(newIndex))) {
                return blockId;
            }
        } else {
            int newIndex = (k & 0b111111110000) | negX;
            if (!isOccluding(section.getBlockId(newIndex))) {
                return blockId;
            }
        }

        // Checks Z visibility
        if (posZ > 15) {
            Chunk neighbourChunk = world.getChunkIfLoaded(chunk.locX, chunk.locZ + 1);

            if (neighbourChunk == null) {
                return blockId;
            }

            ChunkSection neighbourSection = neighbourChunk.getSection(section.getYPosition());

            if (neighbourSection == null) {
                return blockId;
            }

            int newIndex = (k & 0b111100001111); // Make Z 0 and keep X and Y
            if (!isOccluding(neighbourSection.getBlockId(newIndex))) {
                return blockId;
            }
        } else {
            int newIndex = (k & 0b111100001111) | (posZ << 4);
            if (!isOccluding(section.getBlockId(newIndex))) {
                return blockId;
            }
        }

        if (negZ < 0) {
            Chunk neighbourChunk = world.getChunkIfLoaded(chunk.locX, chunk.locZ - 1);

            if (neighbourChunk == null) {
                return blockId;
            }

            ChunkSection neighbourSection = neighbourChunk.getSection(section.getYPosition());

            if (neighbourSection == null) {
                return blockId;
            }

            int newIndex = (k & 0b111100001111 | 0b000011110000); // Keep Y and X and make X 15
            if (!isOccluding(neighbourSection.getBlockId(newIndex))) {
                return blockId;
            }
        } else {
            int newIndex = (k & 0b111100001111) | (negZ << 4);
            if (!isOccluding(section.getBlockId(newIndex))) {
                return blockId;
            }
        }

        return getReplaceId(world.getWorld().getEnvironment());
    }
}
