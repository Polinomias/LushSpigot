package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutTransaction implements Packet<PacketListenerPlayOut> {
    public int a;
    public short b;
    public boolean c;

    public PacketPlayOutTransaction() {
    }

    public PacketPlayOutTransaction(int var1, short var2, boolean var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readUnsignedByte();
        this.b = var1.readShort();
        this.c = var1.readBoolean();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeByte(this.a);
        var1.writeShort(this.b);
        var1.writeBoolean(this.c);
    }

    @Override
    public int getSize() {
        return 1 + 2 + 1;
    }

    @Override
    public int getId() {
        return 0x32;
    }
}
