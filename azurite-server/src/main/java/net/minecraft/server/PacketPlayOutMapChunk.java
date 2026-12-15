package net.minecraft.server;

import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.FastAntiXray;
import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutMapChunk implements Packet<PacketListenerPlayOut> {
    public int a;
    public int b;
    public ChunkMap c;
    public boolean d;

    public PacketPlayOutMapChunk() {
    }

    public PacketPlayOutMapChunk(Chunk chunk, boolean groundUp, int bitmask) {
        this.a = chunk.locX;
        this.b = chunk.locZ;
        this.d = groundUp;
        this.c = chunk.getChunkMap(groundUp, bitmask);
    }

    // Azurite - create constructor for unload chunk packet
    public PacketPlayOutMapChunk(Chunk chunk) {
        this.a = chunk.locX;
        this.b = chunk.locZ;
        this.d = true;
        PacketPlayOutMapChunk.ChunkMap chunkMap = new PacketPlayOutMapChunk.ChunkMap();
        chunkMap.a = new byte[0];
        this.c = chunkMap;
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.readInt();
        this.b = packetdataserializer.readInt();
        this.d = packetdataserializer.readBoolean();
        this.c = new ChunkMap();
        this.c.b = packetdataserializer.readShort();
        this.c.a = packetdataserializer.a();
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.writeInt(this.a);
        packetdataserializer.writeInt(this.b);
        packetdataserializer.writeBoolean(this.d);
        packetdataserializer.writeShort((short) (c.b & '\uffff'));
        packetdataserializer.a(c.a);
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }

    protected static int getChunkDataSize(int sections, boolean sky, boolean groundUp) {
        return (sections * 2 * 16 * 16 * 16) + (sections * 16 * 16 * 16 / 2) + (sky ? sections * 16 * 16 * 16 / 2 : 0) + (groundUp ? 256 : 0);
    }

    @Override
    public int getSize() {
        return 4 // X
                + 4 // Z
                + 1 // groundUp
                + 2 // Bitmask
                + ProtocolUtils.getByteArraySize(c.a); // Chunk Data
    }

    @Override
    public int getId() {
        return 0x21	;
    }

    private static final ChunkSection EMPTY_SECTION_WITH_SKYLIGHT = new ChunkSection(0, true, false);

    // Beanes - full rewrite of chunk serializing
    // Azurite - added on top rewrite of antixray
    public static ChunkMap serializeToChunkMap(Chunk chunk, boolean groundUp, boolean hasSky, int primaryBitmask) {
        if (chunk.world.spigotConfig.antiXray) {
            return serializeToChunkMapWithAntiXray(chunk, groundUp, hasSky, primaryBitmask);
        }

        ChunkSection[] achunksection = chunk.getSections();
        ChunkMap map = new ChunkMap();
        ChunkSection[] sendingSections = new ChunkSection[Integer.bitCount(primaryBitmask)]; // Could be oversized but doesn't really matter as most of the time its fine

        int totalSections = 0;
        int i;
        for (i = 0; i < achunksection.length; ++i) {
            ChunkSection chunksection = achunksection[i];

            // Beanes - port over blossom patch to reduce skylight fps spikes
            if (groundUp && AzuriteConfig.sendEmptyChunkSections.getValue()) {
                // Selects either the defined section or empty section
                map.b |= 1 << i;
                sendingSections[totalSections++] = chunksection != null ? chunksection : EMPTY_SECTION_WITH_SKYLIGHT;
            } else if (chunksection != null && (!groundUp || !chunksection.a()) && (primaryBitmask & 1 << i) != 0) {
                map.b |= 1 << i;
                sendingSections[totalSections++] = chunksection;
            }
        }

        int blockWriteIndex = 0;
        int emittedLightIndex = 8192 * totalSections; // Emitted light starts at the end of section data (each section has 8192 bytes)
        int skylightIndex = emittedLightIndex + (2048 * totalSections);
        int biomeIndex = (hasSky ? (skylightIndex + 2048 * totalSections) : skylightIndex);

        map.a = new byte[biomeIndex + 256];
        for (i = 0; i < totalSections; i++) {
            ChunkSection section = sendingSections[i];

            for (char blockId : section.getIdArray()) {
                map.a[blockWriteIndex++] = (byte) (blockId & 255);
                map.a[blockWriteIndex++] = (byte) (blockId >> 8 & 255);
            }

            byte[] emittedLight = section.getEmittedLightArray().a();
            System.arraycopy(emittedLight, 0, map.a, emittedLightIndex, 2048);
            emittedLightIndex += 2048;

            if (hasSky) {
                byte[] skylight = section.getSkyLightArray().a();
                System.arraycopy(skylight, 0, map.a, skylightIndex, 2048);
                skylightIndex += 2048;
            }
        }

        if (groundUp) {
            byte[] biome = chunk.getBiomeIndex();
            System.arraycopy(biome, 0, map.a, biomeIndex, 256);
        }

        return map;
    }

    public static ChunkMap serializeToChunkMapWithAntiXray(Chunk chunk, boolean groundUp, boolean hasSky, int primaryBitmask) {
        ChunkSection[] achunksection = chunk.getSections();
        ChunkMap map = new ChunkMap();
        ChunkSection[] sendingSections = new ChunkSection[Integer.bitCount(primaryBitmask)]; // Could be oversized but doesn't really matter as most of the time its fine

        int totalSections = 0;
        int i;
        for (i = 0; i < achunksection.length; ++i) {
            ChunkSection chunksection = achunksection[i];

            // Beanes - port over blossom patch to reduce skylight fps spikes
            if (groundUp && AzuriteConfig.sendEmptyChunkSections.getValue()) {
                // Selects either the defined section or empty section
                map.b |= 1 << i;
                sendingSections[totalSections++] = chunksection != null ? chunksection : EMPTY_SECTION_WITH_SKYLIGHT;
            } else if (chunksection != null && (!groundUp || !chunksection.a()) && (primaryBitmask & 1 << i) != 0) {
                map.b |= 1 << i;
                sendingSections[totalSections++] = chunksection;
            }
        }

        World world = chunk.world;
        FastAntiXray antiXray = world.spigotConfig.antiXrayInstance;
        int randomOre = 0;

        int blockWriteIndex = 0;
        int emittedLightIndex = 8192 * totalSections; // Emitted light starts at the end of section data (each section has 8192 bytes)
        int skylightIndex = emittedLightIndex + (2048 * totalSections);
        int biomeIndex = (hasSky ? (skylightIndex + 2048 * totalSections) : skylightIndex);

        map.a = new byte[biomeIndex + 256];

        for (i = 0; i < totalSections; i++) {
            ChunkSection section = sendingSections[i];
            char[] idArray = section.getIdArray();

            for (int k = 0; k < idArray.length; k++) {
                char blockId = idArray[k];

                // Azurite - Handle AntiXray here as spigots anti xray re-loops, we do it directly to save resources
                if (antiXray.obfuscateBlocks[blockId]) {
                    switch (world.spigotConfig.engineMode) {
                        case 1:
                            blockId = antiXray.getReplacedIdEngine1(chunk, section, sendingSections, blockId, k, primaryBitmask, i, totalSections);
                            break;
                        case 2:
                            // Replace with random ore.
                            if (randomOre >= antiXray.replacementOres.length) {
                                randomOre = 0;
                            }
                            blockId = (char) (antiXray.replacementOres[randomOre] & 0xFF);
                            randomOre = randomOre + 1;
                            break;
                    }
                }

                map.a[blockWriteIndex++] = (byte) (blockId & 0xFF);
                map.a[blockWriteIndex++] = (byte) ((blockId >> 8) & 0xFF);
            }

            byte[] emittedLight = section.getEmittedLightArray().a();
            System.arraycopy(emittedLight, 0, map.a, emittedLightIndex, 2048);
            emittedLightIndex += 2048;

            if (hasSky) {
                byte[] skylight = section.getSkyLightArray().a();
                System.arraycopy(skylight, 0, map.a, skylightIndex, 2048);
                skylightIndex += 2048;
            }
        }

        if (groundUp) {
            byte[] biome = chunk.getBiomeIndex();
            System.arraycopy(biome, 0, map.a, biomeIndex, 256);
        }

        return map;
    }

    public static class ChunkMap {

        public byte[] a;
        public int b;

        public ChunkMap() {
        }
    }
}
