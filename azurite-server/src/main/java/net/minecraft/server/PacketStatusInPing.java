package net.minecraft.server;

import java.io.IOException;

public class PacketStatusInPing implements Packet<PacketStatusInListener> {
    public long a;

    public PacketStatusInPing() {
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readLong();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeLong(this.a);
    }

    public void a(PacketStatusInListener var1) {
        var1.a(this);
    }

    public long a() {
        return this.a;
    }
}
