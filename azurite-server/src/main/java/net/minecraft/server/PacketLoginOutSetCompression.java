package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketLoginOutSetCompression implements Packet<PacketLoginOutListener> {
    public int a;

    public PacketLoginOutSetCompression() {
    }

    public PacketLoginOutSetCompression(int var1) {
        this.a = var1;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a);
    }

    @Override
    public int getId() {
        return 0x03;
    }

    public void a(PacketLoginOutListener var1) {
        var1.a(this);
    }
}
