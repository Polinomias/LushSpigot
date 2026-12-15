package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutBed implements Packet<PacketListenerPlayOut> {
    // Beanes make public
    public int a;
    public BlockPosition b;

    public PacketPlayOutBed() {
    }

    public PacketPlayOutBed(EntityHuman var1, BlockPosition var2) {
        this.a = var1.getId();
        this.b = var2;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.c();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.a(this.b);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(a) + 8;
    }

    @Override
    public int getId() {
        return 0x0A;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
