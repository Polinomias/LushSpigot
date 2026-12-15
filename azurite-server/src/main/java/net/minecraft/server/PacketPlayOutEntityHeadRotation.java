package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutEntityHeadRotation implements Packet<PacketListenerPlayOut> {
    public int a;
    public byte b;

    public PacketPlayOutEntityHeadRotation() {
    }

    public PacketPlayOutEntityHeadRotation(Entity entity, byte look) {
        this.a = entity.getId();
        this.b = look;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.readByte();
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
        return 0x19;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
