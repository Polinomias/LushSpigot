package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutEntityEffect implements Packet<PacketListenerPlayOut> {
    public int a;
    public byte b;
    public byte c;
    public int d;
    public byte e;

    public PacketPlayOutEntityEffect() {
    }

    public PacketPlayOutEntityEffect(int entityId, MobEffect effect) {
        this.a = entityId;
        this.b = (byte)(effect.getEffectId() & 255);
        this.c = (byte)(effect.getAmplifier() & 255);
        if (effect.getDuration() > 32767) {
            this.d = 32767;
        } else {
            this.d = effect.getDuration();
        }

        this.e = (byte)(effect.isShowParticles() ? 1 : 0);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.readByte();
        this.c = var1.readByte();
        this.d = var1.e();
        this.e = var1.readByte();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.writeByte(this.b);
        var1.writeByte(this.c);
        var1.b(this.d);
        var1.writeByte(this.e);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 1 + 1 + ProtocolUtils.varIntBytes(this.d) + 1;
    }

    @Override
    public int getId() {
        return 0x1d;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
