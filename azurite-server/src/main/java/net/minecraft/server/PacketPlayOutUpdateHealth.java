//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import dev.azurite.spigot.utils.FixHealth;

import java.io.IOException;

public class PacketPlayOutUpdateHealth implements Packet<PacketListenerPlayOut> {
    public float a;
    public int b;
    public float c;

    public PacketPlayOutUpdateHealth() {
    }

    public PacketPlayOutUpdateHealth(float health, int food, float saturation) {
        this.a = FixHealth.roundHealth(health); // Beanes - correctly scale health
        this.b = food;
        this.c = saturation;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readFloat();
        this.b = var1.e();
        this.c = var1.readFloat();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeFloat(this.a);
        var1.b(this.b);
        var1.writeFloat(this.c);
    }

    @Override
    public int getSize() {
        return 4 + ProtocolUtils.varIntBytes(this.b) + 4;
    }

    @Override
    public int getId() {
        return 0x06;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
