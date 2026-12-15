package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutCamera implements Packet<PacketListenerPlayOut> {
    public int a;

    public PacketPlayOutCamera() {
    }

    public PacketPlayOutCamera(Entity var1) {
        this.a = var1.getId();
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a);
    }

    @Override
    public int getId() {
        return 0x43;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
