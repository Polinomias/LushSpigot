package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutExperience implements Packet<PacketListenerPlayOut> {
    public float a;
    public int b;
    public int c;

    public PacketPlayOutExperience() {
    }

    public PacketPlayOutExperience(float experience, int experienceTotal, int experienceLevel) {
        this.a = experience;
        this.b = experienceTotal;
        this.c = experienceLevel;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readFloat();
        this.c = var1.e();
        this.b = var1.e();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeFloat(this.a);
        var1.b(this.c);
        var1.b(this.b);
    }

    @Override
    public int getSize() {
        return 4 + ProtocolUtils.varIntBytes(this.c) + ProtocolUtils.varIntBytes(this.b);
    }

    @Override
    public int getId() {
        return 0x1f;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
