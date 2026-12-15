package net.minecraft.server;

import java.io.IOException;

import dev.azurite.spigot.optimizations.ProtocolUtils;
import net.minecraft.server.WorldSettings.EnumGamemode;

public class PacketPlayOutLogin implements Packet<PacketListenerPlayOut> {
    public int a;
    public boolean b;
    public WorldSettings.EnumGamemode c;
    public int d;
    public EnumDifficulty e;
    public int f;
    public WorldType g;
    public boolean h;

    public PacketPlayOutLogin() {
    }

    public PacketPlayOutLogin(int entityId, WorldSettings.EnumGamemode gameMode, boolean hardcore, int dim, EnumDifficulty difficulty, int maxPlayers, WorldType worldType, boolean reducedDebugInfo) {
        this.a = entityId;
        this.d = dim;
        this.e = difficulty;
        this.c = gameMode;
        this.f = maxPlayers;
        this.b = hardcore;
        this.g = worldType;
        this.h = reducedDebugInfo;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readInt();
        int var2 = var1.readUnsignedByte();
        this.b = (var2 & 8) == 8;
        var2 &= -9;
        this.c = EnumGamemode.getById(var2);
        this.d = var1.readByte();
        this.e = EnumDifficulty.getById(var1.readUnsignedByte());
        this.f = var1.readUnsignedByte();
        this.g = WorldType.getType(var1.c(16));
        if (this.g == null) {
            this.g = WorldType.NORMAL;
        }

        this.h = var1.readBoolean();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeInt(this.a);
        int var2 = this.c.getId();
        if (this.b) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.d);
        var1.writeByte(this.e.a());
        var1.writeByte(this.f);
        var1.a(this.g.name());
        var1.writeBoolean(this.h);
    }

    @Override
    public int getSize() {
        return 4 + 1 + 1 + 1 + 1 + ProtocolUtils.getStringSize(this.g.name()) + 1;
    }

    @Override
    public int getId() {
        return 0x01;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
