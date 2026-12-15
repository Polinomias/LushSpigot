package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutEntityStatus implements Packet<PacketListenerPlayOut> {
    public int a;
    public byte b;

    public PacketPlayOutEntityStatus() {
    }

    public PacketPlayOutEntityStatus(Entity entity, byte status) {
        this.a = entity.getId();
        this.b = status;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readInt();
        this.b = var1.readByte();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeInt(this.a);
        var1.writeByte(this.b);
    }

    @Override
    public int getSize() {
        return 4 + 1;
    }

    @Override
    public int getId() {
        return 0x1a	;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
