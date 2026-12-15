package net.minecraft.server;

import java.io.IOException;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import net.minecraft.server.WorldSettings.EnumGamemode;

public class PacketPlayOutRespawn implements Packet<PacketListenerPlayOut> {
    public int a;
    public EnumDifficulty b;
    public WorldSettings.EnumGamemode c;
    public WorldType d;

    public PacketPlayOutRespawn() {
    }

    public PacketPlayOutRespawn(int var1, EnumDifficulty var2, WorldType var3, WorldSettings.EnumGamemode var4) {
        this.a = var1;
        this.b = var2;
        this.c = var4;
        this.d = var3;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readInt();
        this.b = EnumDifficulty.getById(var1.readUnsignedByte());
        this.c = EnumGamemode.getById(var1.readUnsignedByte());
        this.d = WorldType.getType(var1.c(16));
        if (this.d == null) {
            this.d = WorldType.NORMAL;
        }

    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeInt(this.a);
        var1.writeByte(this.b.a());
        var1.writeByte(this.c.getId());
        var1.a(this.d.name());
    }

    @Override
    public int getSize() {
        return 4 + 1 + 1 + ProtocolUtils.getStringSize(this.d.name());
    }

    @Override
    public int getId() {
        return 0x07;
    }
}
