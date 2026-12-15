package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutSetCompression implements Packet<PacketListenerPlayOut> {
    public int a;

    public PacketPlayOutSetCompression() {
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
        return 0x46;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
