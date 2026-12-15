package net.minecraft.server;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongListIterator;

import java.io.IOException;

public class PacketPlayOutExplosion implements Packet<PacketListenerPlayOut> {
    public double a;
    public double b;
    public double c;
    public float d;
    public LongArrayList e; // Azurite
    public float f;
    public float g;
    public float h;

    public PacketPlayOutExplosion() {
    }

    public PacketPlayOutExplosion(double var1, double var3, double var5, float var7, LongArrayList var8, Vec3D var9) { // Azurite
        this.a = var1;
        this.b = var3;
        this.c = var5;
        this.d = var7;
        this.e = var8.clone(); // Azurite
        if (var9 != null) {
            this.f = (float) var9.a;
            this.g = (float) var9.b;
            this.h = (float) var9.c;
        }

    }

    public void a(PacketDataSerializer var1) throws IOException {
        // Azurite - Client code
        /*
        this.a = var1.readFloat();
        this.b = var1.readFloat();
        this.c = var1.readFloat();
        this.d = var1.readFloat();
        int var2 = var1.readInt();
        this.e = Lists.newArrayListWithCapacity(var2);
        int var3 = (int) this.a;
        int var4 = (int) this.b;
        int var5 = (int) this.c;

        for (int var6 = 0; var6 < var2; ++var6) {
            int var7 = var1.readByte() + var3;
            int var8 = var1.readByte() + var4;
            int var9 = var1.readByte() + var5;
            this.e.add(new BlockPosition(var7, var8, var9));
        }

        this.f = var1.readFloat();
        this.g = var1.readFloat();
        this.h = var1.readFloat();
         */
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeFloat((float) this.a);
        var1.writeFloat((float) this.b);
        var1.writeFloat((float) this.c);
        var1.writeFloat(this.d);
        var1.writeInt(this.e.size());
        int var2 = (int) this.a;
        int var3 = (int) this.b;
        int var4 = (int) this.c;

        // Azurite start
        LongListIterator iterator = e.iterator();
        while (iterator.hasNext()) {
            long pos = iterator.nextLong();
            int x = BlockPosition.getXFromLong(pos);
            int y = BlockPosition.getYFromLong(pos);
            int z = BlockPosition.getZFromLong(pos);
            int var7 = x - var2;
            int var8 = y - var3;
            int var9 = z - var4;
            var1.writeByte(var7);
            var1.writeByte(var8);
            var1.writeByte(var9);
        }
        // Azurite end

        var1.writeFloat(this.f);
        var1.writeFloat(this.g);
        var1.writeFloat(this.h);
    }

    @Override
    public int getSize() {
        return 4 + 4 + 4 + 4 + 4 + (e.size() * (2 + 2 + 2)) + 4 + 4 + 4;
    }

    @Override
    public int getId() {
        return 0x27;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

}
