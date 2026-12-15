package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutOpenSignEditor implements Packet<PacketListenerPlayOut> {
    public BlockPosition a;

    public PacketPlayOutOpenSignEditor() {
    }

    public PacketPlayOutOpenSignEditor(BlockPosition pos) {
        this.a = pos;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.c();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.a);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public int getId() {
        return 0x36;
    }
}
