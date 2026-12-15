package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutUpdateSign implements Packet<PacketListenerPlayOut> {
    public World a;
    public BlockPosition b;
    public IChatBaseComponent[] c;
    public String[] serializedJson = null;

    public PacketPlayOutUpdateSign() {
    }

    public PacketPlayOutUpdateSign(World var1, BlockPosition var2, IChatBaseComponent[] var3) {
        this.a = var1;
        this.b = var2;
        this.c = new IChatBaseComponent[]{var3[0], var3[1], var3[2], var3[3]};

        this.serializeJson();
    }

    // Beanes - only serialize update sign json once
    public void serializeJson() {
        serializedJson = new String[4];

        for(int i = 0; i < 4; ++i) {
            serializedJson[i] = IChatBaseComponent.ChatSerializer.a(this.c[i]);
        }
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.b = var1.c();
        this.c = new IChatBaseComponent[4];

        for(int var2 = 0; var2 < 4; ++var2) {
            this.c[var2] = var1.d();
        }
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.b);

        if (serializedJson != null) {
            for(int i = 0; i < 4; ++i) {
                var1.a(this.serializedJson[i]);
            }
        } else {
            for(int i = 0; i < 4; ++i) {
                var1.a(this.c[i]);
            }
        }
    }

    @Override
    public int getSize() {
        int size = 8;

        if (serializedJson != null) {
            for(int i = 0; i < 4; ++i) {
                size += ProtocolUtils.getStringSize(serializedJson[i]);
            }
        } else {
            for(int i = 0; i < 4; ++i) {
                size += ProtocolUtils.getChatComponentSize(this.c[i]);
            }
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x33;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
