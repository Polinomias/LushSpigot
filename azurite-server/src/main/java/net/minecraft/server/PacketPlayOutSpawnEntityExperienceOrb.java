package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutSpawnEntityExperienceOrb implements Packet<PacketListenerPlayOut> {
    public int a;
    public int b;
    public int c;
    public int d;
    public int e;

    public PacketPlayOutSpawnEntityExperienceOrb() {
    }

    public PacketPlayOutSpawnEntityExperienceOrb(EntityExperienceOrb orb) {
        this(orb,
                (int) Math.round(orb.locX * 32.0),
                (int) Math.round(orb.locY * 32.0),
                (int) Math.round(orb.locZ * 32.0)
        );
    }

    // Beanes - constructor that allows overriding spawn loc
    public PacketPlayOutSpawnEntityExperienceOrb(EntityExperienceOrb orb, int x, int y, int z) {
        this.a = orb.getId();
        this.b = x;
        this.c = y;
        this.d = z;
        this.e = orb.j();
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.e();
        this.b = packetdataserializer.readInt();
        this.c = packetdataserializer.readInt();
        this.d = packetdataserializer.readInt();
        this.e = packetdataserializer.readShort();
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.b(this.a);
        packetdataserializer.writeInt(this.b);
        packetdataserializer.writeInt(this.c);
        packetdataserializer.writeInt(this.d);
        packetdataserializer.writeShort(this.e);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(a) + 4 + 4 + 4 + 2;
    }

    @Override
    public int getId() {
        return 0x11;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
