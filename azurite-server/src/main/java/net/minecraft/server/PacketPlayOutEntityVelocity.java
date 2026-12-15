package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutEntityVelocity implements Packet<PacketListenerPlayOut> {
    public int a;
    public int b;
    public int c;
    public int d;

    public PacketPlayOutEntityVelocity() {
    }

    public PacketPlayOutEntityVelocity(Entity var1) {
        this(var1.getId(), var1.motX, var1.motY, var1.motZ);
    }

    public PacketPlayOutEntityVelocity(int var1, double var2, double var4, double var6) {
        this.a = var1;
        double var8 = 3.9D;
        if (var2 < -var8) {
            var2 = -var8;
        }

        if (var4 < -var8) {
            var4 = -var8;
        }

        if (var6 < -var8) {
            var6 = -var8;
        }

        if (var2 > var8) {
            var2 = var8;
        }

        if (var4 > var8) {
            var4 = var8;
        }

        if (var6 > var8) {
            var6 = var8;
        }

        // Beanes - round
        this.b = (int) Math.round(var2 * 8000.0D);
        this.c = (int) Math.round(var4 * 8000.0D);
        this.d = (int) Math.round(var6 * 8000.0D);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.readShort();
        this.c = var1.readShort();
        this.d = var1.readShort();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.writeShort(this.b);
        var1.writeShort(this.c);
        var1.writeShort(this.d);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 2 + 2 + 2;
    }

    @Override
    public int getId() {
        return 0x12;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

}
