package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutHeldItemSlot implements Packet<PacketListenerPlayOut> {
    public int a;

    public PacketPlayOutHeldItemSlot() {
    }

    public PacketPlayOutHeldItemSlot(int slot) {
        this.a = slot;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readByte();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeByte(this.a);
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public int getId() {
        return 0x09;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
