package net.minecraft.server;

import java.io.IOException;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import net.minecraft.server.EntityPainting.EnumArt;

public class PacketPlayOutSpawnEntityPainting implements Packet<PacketListenerPlayOut> {
    public int a;
    public BlockPosition b;
    public EnumDirection c;
    public String d;

    public PacketPlayOutSpawnEntityPainting() {
    }

    public PacketPlayOutSpawnEntityPainting(EntityPainting painting) {
        this.a = painting.getId();
        this.b = painting.getBlockPosition();
        this.c = painting.direction;
        this.d = painting.art.B;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.d = var1.c(EnumArt.A);
        this.b = var1.c();
        this.c = EnumDirection.fromType2(var1.readUnsignedByte());
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.a(this.d);
        var1.a(this.b);
        var1.writeByte(this.c.b());
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + ProtocolUtils.getStringSize(this.d) + 8 + 1;
    }

    @Override
    public int getId() {
        return 0x10;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
