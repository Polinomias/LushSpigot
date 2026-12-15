package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutSpawnEntityWeather implements Packet<PacketListenerPlayOut> {
    public int a;
    public int b;
    public int c;
    public int d;
    public int e;

    public PacketPlayOutSpawnEntityWeather() {}

    public PacketPlayOutSpawnEntityWeather(Entity entity) {
        this.a = entity.getId();
        // Beanes - more accurate positions
        this.b = (int) Math.round(entity.locX * 32.0D);
        this.c = (int) Math.round(entity.locY * 32.0D);
        this.d = (int) Math.round(entity.locZ * 32.0D);
        if (entity instanceof EntityLightning) {
            this.e = 1;
        }

    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.e();
        this.e = packetdataserializer.readByte();
        this.b = packetdataserializer.readInt();
        this.c = packetdataserializer.readInt();
        this.d = packetdataserializer.readInt();
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.b(this.a);
        packetdataserializer.writeByte(this.e);
        packetdataserializer.writeInt(this.b);
        packetdataserializer.writeInt(this.c);
        packetdataserializer.writeInt(this.d);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 1 + 4 + 4 + 4;
    }

    @Override
    public int getId() {
        return 0x2c;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }

}