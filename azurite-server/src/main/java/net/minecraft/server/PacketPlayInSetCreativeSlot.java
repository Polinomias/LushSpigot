package net.minecraft.server;

import java.io.IOException;

public class PacketPlayInSetCreativeSlot implements Packet<PacketListenerPlayIn> {
    public int slot;
    public ItemStack b;

    public PacketPlayInSetCreativeSlot() {
    }

    public void a(PacketListenerPlayIn var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.slot = var1.readShort();
        this.b = var1.i();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeShort(this.slot);
        var1.a(this.b);
    }

    public int a() {
        return this.slot;
    }

    public ItemStack getItemStack() {
        return this.b;
    }
}
