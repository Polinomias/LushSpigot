package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketLoginOutDisconnect implements Packet<PacketLoginOutListener> {
    public IChatBaseComponent a;
    private String serializedJson;

    public PacketLoginOutDisconnect() {
    }

    public PacketLoginOutDisconnect(IChatBaseComponent var1) {
        this.a = var1;
        this.serializeJson();
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.d();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        if (serializedJson != null) {
            var1.a(serializedJson);
        } else {
            var1.a(this.a);
        }
    }

    public void serializeJson() {
        this.serializedJson = IChatBaseComponent.ChatSerializer.a(this.a);
    }

    @Override
    public int getSize() {
        if (serializedJson != null) {
            return ProtocolUtils.getStringSize(this.serializedJson);
        } else {
            return ProtocolUtils.getChatComponentSize(this.a);
        }
    }

    @Override
    public int getId() {
        return 0x00;
    }

    public void a(PacketLoginOutListener var1) {
        var1.a(this);
    }
}
