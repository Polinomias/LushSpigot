package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.util.List;

public class PacketPlayOutMapChunkBulk implements Packet<PacketListenerPlayOut> {
    public int[] a;
    public int[] b;
    public PacketPlayOutMapChunk.ChunkMap[] c;
    public boolean d;

    public PacketPlayOutMapChunkBulk() {
    }

    public PacketPlayOutMapChunkBulk(List<Chunk> list) {
        int i = list.size();

        this.a = new int[i];
        this.b = new int[i];
        this.c = new PacketPlayOutMapChunk.ChunkMap[i];

        for (int j = 0; j < i; ++j) {
            Chunk chunk = list.get(j);
            // Vortex - less iterations
            if (j == 0) {
                d = !chunk.getWorld().worldProvider.o();
            }
            this.a[j] = chunk.locX;
            this.b[j] = chunk.locZ;
            this.c[j] = chunk.getChunkMap(true, '\uffff');
        }
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.d = packetdataserializer.readBoolean();
        int i = packetdataserializer.e();
        this.a = new int[i];
        this.b = new int[i];
        this.c = new PacketPlayOutMapChunk.ChunkMap[i];
        int j;
        for (j = 0; j < i; j++) {
            this.a[j] = packetdataserializer.readInt();
            this.b[j] = packetdataserializer.readInt();
            this.c[j] = new PacketPlayOutMapChunk.ChunkMap();
            (this.c[j]).b = packetdataserializer.readShort() & 0xFFFF;
            (this.c[j]).a = new byte[PacketPlayOutMapChunk.getChunkDataSize(Integer.bitCount((this.c[j]).b), this.d, true)];
        }
        for (j = 0; j < i; j++)
            packetdataserializer.readBytes((this.c[j]).a);
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.writeBoolean(this.d);
        packetdataserializer.b(this.c.length);

        int i;

        for (i = 0; i < this.a.length; ++i) {
            packetdataserializer.writeInt(this.a[i]);
            packetdataserializer.writeInt(this.b[i]);
            packetdataserializer.writeShort((short) (this.c[i].b & '\uffff'));
        }

        for (i = 0; i < this.a.length; ++i) {
            PacketPlayOutMapChunk.ChunkMap chunkMap = c[i];
            packetdataserializer.writeBytes(chunkMap.a);
        }
    }

    @Override
    public int getSize() {
        int size = 1 + ProtocolUtils.varIntBytes(this.c.length);

        size += (this.a.length * (4 + 4 + 2));

        for (int i = 0; i < this.a.length; ++i) {
            PacketPlayOutMapChunk.ChunkMap chunkMap = c[i];
            size += ProtocolUtils.getByteArraySize(chunkMap.a);
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x26;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }
}
