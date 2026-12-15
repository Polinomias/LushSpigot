package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutTabComplete implements Packet<PacketListenerPlayOut> {
    public String[] a;

    public PacketPlayOutTabComplete() {
    }

    public PacketPlayOutTabComplete(String[] options) {
        this.a = options;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = new String[var1.e()];

        for(int var2 = 0; var2 < this.a.length; ++var2) {
            this.a[var2] = var1.c(32767);
        }

    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a.length);

        for (String option : this.a) {
            var1.a(option);
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.varIntBytes(this.a.length);

        for (String option : this.a) {
            size += ProtocolUtils.getStringSize(option);
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x3a;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
