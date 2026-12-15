//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutKickDisconnect implements Packet<PacketListenerPlayOut> {
    public IChatBaseComponent a;
    private String serializedJson = null;

    public PacketPlayOutKickDisconnect() {
    }

    public PacketPlayOutKickDisconnect(IChatBaseComponent var1) {
        this.a = var1;
        this.serializeJson();
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.d();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        if (serializedJson != null) {
            var1.a(this.serializedJson);
        } else {
            var1.a(this.a);
        }
    }

    // Beanes - only serialize json once
    private void serializeJson() {
        this.serializedJson = IChatBaseComponent.ChatSerializer.a(a);
    }

    @Override
    public int getSize() {
        return serializedJson != null ? ProtocolUtils.getStringSize(this.serializedJson) : ProtocolUtils.getChatComponentSize(this.a);
    }

    @Override
    public int getId() {
        return 0x40;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
