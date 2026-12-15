package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutChat implements Packet<PacketListenerPlayOut> {

    public IChatBaseComponent a;
    public net.md_5.bungee.api.chat.BaseComponent[] components; // Spigot
    public byte b;
    private String serializedJson = null;

    public PacketPlayOutChat() {}

    public PacketPlayOutChat(IChatBaseComponent ichatbasecomponent) {
        this(ichatbasecomponent, (byte) 1);
    }

    public PacketPlayOutChat(IChatBaseComponent ichatbasecomponent, byte b0) {
        this.a = ichatbasecomponent;
        this.b = b0;
        this.serializeJson();
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.d();
        this.b = packetdataserializer.readByte();
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        // Spigot start
        if (components != null) {
            packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components));
        } else {
            packetdataserializer.a(this.a);
        }
        // Spigot end
        packetdataserializer.writeByte(this.b);
    }

    // Beanes - only serialize chat json once
    public void serializeJson() {
        if (components != null) {
            serializedJson = net.md_5.bungee.chat.ComponentSerializer.toString(components);
        } else {
            serializedJson = IChatBaseComponent.ChatSerializer.a(this.a);
        }
    }

    @Override
    public int getSize() {
        if (serializedJson != null) {
            return ProtocolUtils.getStringSize(serializedJson) + 1;
        }

        if (components != null) {
            return ProtocolUtils.getChatComponentSize(components) + 1;
        } else {
            return ProtocolUtils.getChatComponentSize(this.a) + 1;
        }
    }

    @Override
    public int getId() {
        return 0x02;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }

    public boolean b() {
        return this.b == 1 || this.b == 2;
    }
}
