package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutOpenWindow implements Packet<PacketListenerPlayOut> {
    public int a;
    public String b;
    public IChatBaseComponent c;
    public int d;
    public int e;

    private String serializedTitle = null;

    public PacketPlayOutOpenWindow() {}

    public PacketPlayOutOpenWindow(int i, String s, IChatBaseComponent ichatbasecomponent) {
        this(i, s, ichatbasecomponent, 0);
    }

    public PacketPlayOutOpenWindow(int i, String s, IChatBaseComponent ichatbasecomponent, int j) {
        this.a = i;
        this.b = s;
        this.c = ichatbasecomponent;
        this.d = j;

        this.serializeTitle();
    }

    public PacketPlayOutOpenWindow(int i, String s, IChatBaseComponent ichatbasecomponent, int j, int k) {
        this(i, s, ichatbasecomponent, j);
        this.e = k;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.readUnsignedByte();
        this.b = packetdataserializer.c(32);
        this.c = packetdataserializer.d();
        this.d = packetdataserializer.readUnsignedByte();
        if (this.b.equals("EntityHorse")) {
            this.e = packetdataserializer.readInt();
        }

    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.writeByte(this.a);
        packetdataserializer.a(this.b);

        if (this.serializedTitle != null) {
            packetdataserializer.a(this.serializedTitle);
        } else {
            packetdataserializer.a(this.c);
        }

        packetdataserializer.writeByte(this.d);
        if (this.b.equals("EntityHorse")) {
            packetdataserializer.writeInt(this.e);
        }
    }

    // Beanes - only serialize once
    private void serializeTitle() {
        this.serializedTitle = IChatBaseComponent.ChatSerializer.a(this.c);
    }

    @Override
    public int getSize() {
        return 1 + ProtocolUtils.getStringSize(this.b) + (this.serializedTitle != null ? ProtocolUtils.getStringSize(this.serializedTitle) : ProtocolUtils.getChatComponentSize(this.c)) + 1 + (this.b.equals("EntityHorse") ? 4 : 0);
    }

    @Override
    public int getId() {
        return 0x2d;
    }

    // Beanes - OBFHelper
    public int getWindowId() {
        return a;
    }
}
