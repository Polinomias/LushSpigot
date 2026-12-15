package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutUpdateTime implements Packet<PacketListenerPlayOut> {
    public long a;
    public long b;

    public PacketPlayOutUpdateTime() {
    }

    public PacketPlayOutUpdateTime(long totalWorldTime, long worldTime, boolean doDayLightCycle) {
        this.a = totalWorldTime;
        this.b = worldTime;
        if (!doDayLightCycle) {
            this.b = -this.b;
            if (this.b == 0L) {
                this.b = -1L;
            }
        }

    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readLong();
        this.b = var1.readLong();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeLong(this.a);
        var1.writeLong(this.b);
    }

    @Override
    public int getSize() {
        return 8 + 8;
    }

    @Override
    public int getId() {
        return 0x03;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
