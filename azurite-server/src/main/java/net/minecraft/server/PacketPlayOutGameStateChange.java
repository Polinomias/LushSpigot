package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutGameStateChange implements Packet<PacketListenerPlayOut> {
    public int b;
    public float c;

    public PacketPlayOutGameStateChange() {
    }

    public PacketPlayOutGameStateChange(int var1, float var2) {
        this.b = var1;
        this.c = var2;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.b = var1.readUnsignedByte();
        this.c = var1.readFloat();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeByte(this.b);
        var1.writeFloat(this.c);
    }

    @Override
    public int getSize() {
        return 1 + 4;
    }

    @Override
    public int getId() {
        return 0x2b;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
