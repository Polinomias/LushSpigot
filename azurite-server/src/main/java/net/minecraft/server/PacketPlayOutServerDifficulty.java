package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutServerDifficulty implements Packet<PacketListenerPlayOut> {
    public EnumDifficulty a;
    public boolean b;

    public PacketPlayOutServerDifficulty() {
    }

    public PacketPlayOutServerDifficulty(EnumDifficulty var1, boolean var2) {
        this.a = var1;
        this.b = var2;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = EnumDifficulty.getById(var1.readUnsignedByte());
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeByte(this.a.a());
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public int getId() {
        return 0x41;
    }
}
