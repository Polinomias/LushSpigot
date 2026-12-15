package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutRemoveEntityEffect implements Packet<PacketListenerPlayOut> {
    public int a;
    public int b;

    public PacketPlayOutRemoveEntityEffect() {
    }

    public PacketPlayOutRemoveEntityEffect(int entityId, MobEffect effect) {
        this.a = entityId;
        this.b = effect.getEffectId();
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.readUnsignedByte();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.writeByte(this.b);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 1;
    }

    @Override
    public int getId() {
        return 0x1e;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
