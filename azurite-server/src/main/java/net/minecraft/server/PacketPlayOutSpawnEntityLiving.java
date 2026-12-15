package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.util.List;

public class PacketPlayOutSpawnEntityLiving implements Packet<PacketListenerPlayOut> {
    private static final double MOT_LIMIT = 3.9D;
    public int a;
    public int b;
    public int c;
    public int d;
    public int e;
    public int f;
    public int g;
    public int h;
    public byte i;
    public byte j;
    public byte k;
    public DataWatcher l;
    public List<DataWatcher.WatchableObject> m;

    public PacketPlayOutSpawnEntityLiving() {
    }

    public PacketPlayOutSpawnEntityLiving(EntityLiving entity) {
        this(entity,
                (int) Math.round(entity.locX * 32.0D),
                (int) Math.round(entity.locY * 32.0D),
                (int) Math.round(entity.locZ * 32.0D),
                Math.round(entity.yaw * 256.0F / 360.0F),
                Math.round(entity.pitch * 256.0F / 360.0F),
                Math.round(entity.aK * 256.0F / 360.0F)
        );
    }

    // Beanes - constructor that allows overriding spawn loc
    public PacketPlayOutSpawnEntityLiving(EntityLiving entity, int x, int y, int z, int yaw, int pitch, int yawHead) {
        this.a = entity.getId();
        this.b = (byte) EntityTypes.a(entity);
        // Azurite - more accurate positions (round instead of floor)
        this.c = x;
        this.d = y;
        this.e = z;
        this.i = (byte) yaw;
        this.j = (byte) pitch;
        this.k = (byte) yawHead;
        double motX = entity.motX;
        double motY = entity.motY;
        double motZ = entity.motZ;
        if (motX < -MOT_LIMIT)
            motX = -MOT_LIMIT;
        if (motY < -MOT_LIMIT)
            motY = -MOT_LIMIT;
        if (motZ < -MOT_LIMIT)
            motZ = -MOT_LIMIT;
        if (motX > MOT_LIMIT)
            motX = MOT_LIMIT;
        if (motY > MOT_LIMIT)
            motY = MOT_LIMIT;
        if (motZ > MOT_LIMIT)
            motZ = MOT_LIMIT;
        // Beanes - round
        this.f = (int) Math.round(motX * 8000.0D);
        this.g = (int) Math.round(motY * 8000.0D);
        this.h = (int) Math.round(motZ * 8000.0D);
        this.l = entity.getDataWatcher();
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.b = var1.readByte() & 0xFF;
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readInt();
        this.i = var1.readByte();
        this.j = var1.readByte();
        this.k = var1.readByte();
        this.f = var1.readShort();
        this.g = var1.readShort();
        this.h = var1.readShort();
        this.m = DataWatcher.b(var1);
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.writeByte(this.b & 0xFF);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeInt(this.e);
        var1.writeByte(this.i);
        var1.writeByte(this.j);
        var1.writeByte(this.k);
        var1.writeShort(this.f);
        var1.writeShort(this.g);
        var1.writeShort(this.h);
        this.l.a(var1);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 1 + 4 + 4 + 4 + 1 + 1 + 1 + 2 + 2 + 2 + ProtocolUtils.getDataWatcherSize(this.l);
    }

    @Override
    public int getId() {
        return 0x0F;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public DataWatcher getDataWatcher() {
        return this.l;
    }
}
