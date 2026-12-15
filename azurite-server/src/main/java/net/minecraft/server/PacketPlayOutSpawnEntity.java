package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutSpawnEntity implements Packet<PacketListenerPlayOut> {
    private static final double MOT_LIMIT = 3.9D;
    public int a;
    public int b;
    public int c;
    public int d;
    public int e;
    public int f;
    public int g;
    public int h;
    public int i;
    public int j;
    public int k;

    public PacketPlayOutSpawnEntity() {
    }

    public PacketPlayOutSpawnEntity(Entity entity, int type) {
        this(entity, type, 0);
    }

    public PacketPlayOutSpawnEntity(Entity entity, int type, int extraData) {
        // Beanes - use new constructor
        this(entity,
                type,
                extraData,
                (int) Math.round(entity.locX * 32.0D),
                (int) Math.round(entity.locY * 32.0D),
                (int) Math.round(entity.locZ * 32.0D),
                Math.round(entity.pitch * 256.0F / 360.0F),
                Math.round(entity.yaw * 256.0F / 360.0F)
        );
    }


    // Beanes - constructor that allows overriding spawn loc
    public PacketPlayOutSpawnEntity(Entity entity, int type, int extraData, int x, int y, int z, int yaw, int pitch) {
        this.a = entity.getId();
        // Beanes - more accurate positions (round instead of floor)
        this.b = x;
        this.c = y;
        this.d = z;
        this.h = yaw;
        this.i = pitch;
        this.j = type;
        this.k = extraData;
        if (extraData > 0) {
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
            this.e = (int) Math.round(motX * 8000.0D);
            this.f = (int) Math.round(motY * 8000.0D);
            this.g = (int) Math.round(motZ * 8000.0D);
        }
    }


    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.j = var1.readByte();
        this.b = var1.readInt();
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.h = var1.readByte();
        this.i = var1.readByte();
        this.k = var1.readInt();
        if (this.k > 0) {
            this.e = var1.readShort();
            this.f = var1.readShort();
            this.g = var1.readShort();
        }
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.writeByte(this.j);
        var1.writeInt(this.b);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeByte(this.h);
        var1.writeByte(this.i);
        var1.writeInt(this.k);
        if (this.k > 0) {
            var1.writeShort(this.e);
            var1.writeShort(this.f);
            var1.writeShort(this.g);
        }
    }

    @Override
    public int getSize() {
        return ProtocolUtils.varIntBytes(this.a) + 1 + 4 + 4 + 4 + 1 + 1 + 4 + (this.k > 0 ? 2 + 2 + 2 : 0);
    }

    @Override
    public int getId() {
        return 0x0E;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(int var1) {
        this.b = var1;
    }

    public void b(int var1) {
        this.c = var1;
    }

    public void c(int var1) {
        this.d = var1;
    }

    public void d(int var1) {
        this.e = var1;
    }

    public void e(int var1) {
        this.f = var1;
    }

    public void f(int var1) {
        this.g = var1;
    }

    public void setType(int type) {
        this.j = type;
    }
}
