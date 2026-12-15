package net.minecraft.server;

import java.io.IOException;

public class PacketPlayInKeepAlive implements Packet<PacketListenerPlayIn> {
    public int a;

    public PacketPlayInKeepAlive() {
    }

    public void a(PacketListenerPlayIn var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
    }

    public int a() {
        return this.a;
    }
}
