package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutSpawnPosition implements Packet<PacketListenerPlayOut> {
    public BlockPosition position;

    public PacketPlayOutSpawnPosition() {
    }

    public PacketPlayOutSpawnPosition(BlockPosition var1) {
        this.position = var1;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.position = var1.c();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.position);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Override
    public int getId() {
        return 0x05;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
