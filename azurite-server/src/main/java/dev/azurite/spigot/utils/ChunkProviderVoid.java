package dev.azurite.spigot.utils;

import net.minecraft.server.BiomeBase;
import net.minecraft.server.BlockPosition;
import net.minecraft.server.Blocks;
import net.minecraft.server.Chunk;
import net.minecraft.server.ChunkSnapshot;
import net.minecraft.server.EnumCreatureType;
import net.minecraft.server.EnumDirection;
import net.minecraft.server.IBlockData;
import net.minecraft.server.IChunkProvider;
import net.minecraft.server.IProgressUpdate;
import net.minecraft.server.World;

import java.util.Arrays;
import java.util.List;

public class ChunkProviderVoid implements IChunkProvider {

    private final World world;
    private final IBlockData air;

    public ChunkProviderVoid(World world) {
        air = Blocks.AIR.getBlockData();
        (this.world = world).b(0);
    }

    public Chunk getOrCreateChunk(int i, int j) {
        ChunkSnapshot chunksnapshot = new ChunkSnapshot();
        for (int y = 0; y < 256; ++y) {
            for (int x = 0; x < 16; ++x)
                for (int z = 0; z < 16; ++z)
                    chunksnapshot.a(x, y, z, air);
        }
        Chunk chunk = new Chunk(this.world, chunksnapshot, i, j);
        byte[] biomes = chunk.getBiomeIndex();
        Arrays.fill(biomes, (byte) BiomeBase.MUSHROOM_ISLAND.id);
        chunk.initLighting();
        return chunk;
    }

    public boolean isChunkLoaded(int i, int j) {
        return true;
    }

    public void getChunkAt(IChunkProvider ichunkprovider, int i, int j) {
        if (i == 0 && j == 0) {
            this.world.setTypeUpdate(this.world.getSpawn().shift(EnumDirection.DOWN), Blocks.BEDROCK.getBlockData());
        }
    }

    public boolean a(IChunkProvider ichunkprovider, Chunk chunk, int i, int j) {
        return false;
    }

    public boolean saveChunks(boolean flag, IProgressUpdate iprogressupdate) {
        return true;
    }

    public void c() {
    }

    public boolean unloadChunks() {
        return false;
    }

    public boolean canSave() {
        return true;
    }

    public String getName() {
        return "VoidLevelSource";
    }

    public List<BiomeBase.BiomeMeta> getMobsFor(EnumCreatureType enumcreaturetype, BlockPosition blockposition) {
        return BiomeBase.MUSHROOM_ISLAND.getMobs(enumcreaturetype);
    }

    public BlockPosition findNearestMapFeature(World world, String s, BlockPosition blockposition) {
        return null;
    }

    public int getLoadedChunks() {
        return 0;
    }

    public void recreateStructures(Chunk chunk, int i, int j) {

    }

    public Chunk getChunkAt(BlockPosition blockposition) {
        return this.getOrCreateChunk(blockposition.getX() >> 4, blockposition.getZ() >> 4);
    }
}
