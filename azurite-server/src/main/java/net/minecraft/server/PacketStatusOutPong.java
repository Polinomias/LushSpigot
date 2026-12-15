package net.minecraft.server;

import java.io.IOException;

public class PacketStatusOutPong implements Packet<PacketStatusOutListener> {
    public long a;

    public PacketStatusOutPong() {
    }

    public PacketStatusOutPong(long var1) {
        this.a = var1;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readLong();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeLong(this.a);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public int getId() {
        return 0x01;
    }

    public void a(PacketStatusOutListener var1) {
        var1.a(this);
    }
}
