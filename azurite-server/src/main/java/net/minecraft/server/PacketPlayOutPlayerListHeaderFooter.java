package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutPlayerListHeaderFooter implements Packet<PacketListenerPlayOut> {

    public net.md_5.bungee.api.chat.BaseComponent[] header, footer; // Paper

    public IChatBaseComponent a;
    public IChatBaseComponent b;

    private String serializedHeader = null;
    private String serializedFooter = null;

    public PacketPlayOutPlayerListHeaderFooter() {}

    public PacketPlayOutPlayerListHeaderFooter(IChatBaseComponent ichatbasecomponent) {
        this.a = ichatbasecomponent;
        this.serialize();
    }

    // Beanes - constructor for header & footer
    public PacketPlayOutPlayerListHeaderFooter(IChatBaseComponent header, IChatBaseComponent footer) {
        this.a = header;
        this.b = footer;
        this.serialize();
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.d();
        this.b = packetdataserializer.d();
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        // Paper start
        if (this.header != null) {
            packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.header));
        } else {
            packetdataserializer.a(this.a);
        }

        if (this.footer != null) {
            packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.footer));
        } else {
            packetdataserializer.a(this.b);
        }
        // Paper end
    }

    // Beanes - only serialize once
    public void serialize() {
        if (this.header != null) {
            serializedHeader = net.md_5.bungee.chat.ComponentSerializer.toString(this.header);
        } else {
            serializedHeader = IChatBaseComponent.ChatSerializer.a(this.a);
        }

        if (this.footer != null) {
            serializedFooter = net.md_5.bungee.chat.ComponentSerializer.toString(this.footer);
        } else {
            serializedFooter = IChatBaseComponent.ChatSerializer.a(this.b);
        }
    }

    @Override
    public int getSize() {
        int size = 0;

        if (this.serializedHeader != null) {
            size += ProtocolUtils.getStringSize(this.serializedHeader);
        } else {
            if (this.header != null) {
                size += ProtocolUtils.getChatComponentSize(this.header);
            } else {
                size += ProtocolUtils.getChatComponentSize(this.a);
            }
        }

        if (this.serializedFooter != null) {
            size += ProtocolUtils.getStringSize(this.serializedFooter);
        } else {
            if (this.footer != null) {
                size += ProtocolUtils.getChatComponentSize(this.footer);
            } else {
                size += ProtocolUtils.getChatComponentSize(this.b);
            }
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x47;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }

}
