package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutUpdateEntityNBT implements Packet<PacketListenerPlayOut> {
    public int a;
    public NBTTagCompound b;

    public PacketPlayOutUpdateEntityNBT() {
    }

    public PacketPlayOutUpdateEntityNBT(int var1, NBTTagCompound var2) {
        this.a = var1;
        this.b = var2;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.h();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.a(this.b);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + ProtocolUtils.getNBTSize(this.b);
    }

    @Override
    public int getId() {
        return 0x49;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
