package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutEntityDestroy implements Packet<PacketListenerPlayOut> {
    public int[] a;

    public PacketPlayOutEntityDestroy() {
    }

    public PacketPlayOutEntityDestroy(int... entities) {
        this.a = entities;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = new int[var1.e()];

        for(int var2 = 0; var2 < this.a.length; ++var2) {
            this.a[var2] = var1.e();
        }
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a.length);

        for (int i : this.a) {
            var1.b(i);
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.varIntBytes(this.a.length);

        for (int entityId : this.a) {
            size += ProtocolUtils.varIntBytes(entityId);
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x13;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
