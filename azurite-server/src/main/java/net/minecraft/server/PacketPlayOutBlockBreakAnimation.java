package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutBlockBreakAnimation implements Packet<PacketListenerPlayOut> {
    public int a;
    public BlockPosition b;
    public int c;

    public PacketPlayOutBlockBreakAnimation() {
    }

    public PacketPlayOutBlockBreakAnimation(int var1, BlockPosition var2, int var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.c();
        this.c = var1.readUnsignedByte();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.a(this.b);
        var1.writeByte(this.c);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 8 + 1;
    }

    @Override
    public int getId() {
        return 0x25;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
