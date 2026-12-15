package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutTitle implements Packet<PacketListenerPlayOut> {

    public EnumTitleAction a;
    public IChatBaseComponent b;
    public int c;
    public int d;
    public int e;
    public net.md_5.bungee.api.chat.BaseComponent[] components;
    public String serializedJson = null;

    public PacketPlayOutTitle(EnumTitleAction action, net.md_5.bungee.api.chat.BaseComponent[] components, int fadeIn, int stay, int fadeOut) {
        this.a = action;
        this.components = components;
        this.c = fadeIn;
        this.d = stay;
        this.e = fadeOut;
    }

    public PacketPlayOutTitle() {}

    public PacketPlayOutTitle(EnumTitleAction packetplayouttitle_enumtitleaction, IChatBaseComponent ichatbasecomponent) {
        this(packetplayouttitle_enumtitleaction, ichatbasecomponent, -1, -1, -1);
    }

    public PacketPlayOutTitle(int i, int j, int k) {
        this(EnumTitleAction.TIMES, (IChatBaseComponent) null, i, j, k);
    }

    public PacketPlayOutTitle(EnumTitleAction packetplayouttitle_enumtitleaction, IChatBaseComponent ichatbasecomponent, int i, int j, int k) {
        this.a = packetplayouttitle_enumtitleaction;
        this.b = ichatbasecomponent;
        this.c = i;
        this.d = j;
        this.e = k;

        this.serializeJson();
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.a(EnumTitleAction.class);
        if (this.a == EnumTitleAction.TITLE || this.a == EnumTitleAction.SUBTITLE) {
            this.b = packetdataserializer.d();
        }

        if (this.a == EnumTitleAction.TIMES) {
            this.c = packetdataserializer.readInt();
            this.d = packetdataserializer.readInt();
            this.e = packetdataserializer.readInt();
        }

    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.a(this.a);
        if (this.a == EnumTitleAction.TITLE || this.a == EnumTitleAction.SUBTITLE) {
            if (this.serializedJson != null) {
                packetdataserializer.a(this.serializedJson);
            } else {
                // Paper start
                if (this.components != null) {
                    packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components));
                } else {
                    packetdataserializer.a(this.b);
                }
                // Paper end
            }
        }

        if (this.a == EnumTitleAction.TIMES) {
            packetdataserializer.writeInt(this.c);
            packetdataserializer.writeInt(this.d);
            packetdataserializer.writeInt(this.e);
        }
    }

    // Beanes - only serialize once
    public void serializeJson() {
        if (this.components != null) {
            this.serializedJson = net.md_5.bungee.chat.ComponentSerializer.toString(components);
        } else {
            this.serializedJson = IChatBaseComponent.ChatSerializer.a(this.b);
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.getEnumSize(this.a);

        if (this.a == EnumTitleAction.TITLE || this.a == EnumTitleAction.SUBTITLE) {
            if (this.serializedJson != null) {
                size += ProtocolUtils.getStringSize(this.serializedJson);
            } else {
                // Paper start
                if (this.components != null) {
                    size += ProtocolUtils.getChatComponentSize(components);
                } else {
                    size += ProtocolUtils.getChatComponentSize(this.b);
                }
                // Paper end
            }
        }

        if (this.a == EnumTitleAction.TIMES) {
            size += 4 + 4 + 4;
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x45;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }

    public enum EnumTitleAction {

        TITLE, SUBTITLE, TIMES, CLEAR, RESET;

        EnumTitleAction() {}

        public static EnumTitleAction a(String s) {
            for (EnumTitleAction packetplayouttitle_enumtitleaction : values()) {
                if (packetplayouttitle_enumtitleaction.name().equalsIgnoreCase(s)) {
                    return packetplayouttitle_enumtitleaction;
                }
            }

            return EnumTitleAction.TITLE;
        }

        public static String[] a() {
            String[] astring = new String[values().length];
            int i = 0;

            for (EnumTitleAction packetplayouttitle_enumtitleaction : values()) {
                astring[i++] = packetplayouttitle_enumtitleaction.name().toLowerCase();
            }

            return astring;
        }
    }
}
