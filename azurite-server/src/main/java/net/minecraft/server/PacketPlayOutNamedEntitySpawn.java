package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class PacketPlayOutNamedEntitySpawn implements Packet<PacketListenerPlayOut> {
    public int a;
    public UUID b;
    public int c;
    public int d;
    public int e;
    public byte f;
    public byte g;
    public int h;
    public DataWatcher i;
    public List<DataWatcher.WatchableObject> j;

    public PacketPlayOutNamedEntitySpawn() {
    }

    public PacketPlayOutNamedEntitySpawn(EntityHuman human) {
        // Beanes - use new constructor
        this(human,
                (int) Math.round(human.locX * 32.0D),
                (int) Math.round(human.locY * 32.0D),
                (int) Math.round(human.locZ * 32.0D),
                ((int) (human.yaw * 256.0F / 360.0F)),
                ((int) (human.pitch * 256.0F / 360.0F))
        );
    }

    // Beanes - constructor that allows overriding spawn loc
    public PacketPlayOutNamedEntitySpawn(EntityHuman human, int x, int y, int z, int yaw, int pitch) {
        this.a = human.getId();
        this.b = human.getProfile().getId();
        // Beanes - more accurate positions (round instead of floor)
        this.c = x;
        this.d = y;
        this.e = z;
        this.f = (byte) yaw;
        this.g = (byte) pitch;
        ItemStack itemStack = human.inventory.getItemInHand();
        this.h = itemStack == null ? 0 : Item.getId(itemStack.getItem());
        this.i = human.getDataWatcher();
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.e();
        this.b = packetdataserializer.g();
        this.c = packetdataserializer.readInt();
        this.d = packetdataserializer.readInt();
        this.e = packetdataserializer.readInt();
        this.f = packetdataserializer.readByte();
        this.g = packetdataserializer.readByte();
        this.h = packetdataserializer.readShort();
        this.j = DataWatcher.b(packetdataserializer);
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.b(this.a);
        packetdataserializer.a(this.b);
        packetdataserializer.writeInt(this.c);
        packetdataserializer.writeInt(this.d);
        packetdataserializer.writeInt(this.e);
        packetdataserializer.writeByte(this.f);
        packetdataserializer.writeByte(this.g);
        packetdataserializer.writeShort(this.h);
        this.i.a(packetdataserializer);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 8 + 8 + 4 + 4 + 4 + 1 + 1 + 2 + ProtocolUtils.getDataWatcherSize(this.i);
    }

    @Override
    public int getId() {
        return 0x0C;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
