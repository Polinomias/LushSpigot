package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutTileEntityData implements Packet<PacketListenerPlayOut> {
    public BlockPosition a;
    public int b;
    public NBTTagCompound c;

    public PacketPlayOutTileEntityData() {
    }

    public PacketPlayOutTileEntityData(BlockPosition var1, int var2, NBTTagCompound var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.c();
        this.b = var1.readUnsignedByte();
        this.c = var1.h();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.a);
        var1.writeByte((byte)this.b);
        var1.a(this.c);
    }

    @Override
    public int getSize() {
        return 8 + 1 + ProtocolUtils.getNBTSize(this.c);
    }

    @Override
    public int getId() {
        return 0x35;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
