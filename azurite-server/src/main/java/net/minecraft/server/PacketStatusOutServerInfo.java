package net.minecraft.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketStatusOutServerInfo implements Packet<PacketStatusOutListener> {
    private static final Gson a = (new GsonBuilder())
            .registerTypeAdapter(ServerPing.ServerData.class, new ServerPing.ServerData.ServerData$Serializer())
            .registerTypeAdapter(ServerPing.ServerPingPlayerSample.class, new ServerPing.ServerPingPlayerSample.ServerPingPlayerSample$Serializer())
            .registerTypeAdapter(ServerPing.class, new ServerPing.Serializer())
            .registerTypeHierarchyAdapter(IChatBaseComponent.class, new IChatBaseComponent.ChatSerializer())
            .registerTypeHierarchyAdapter(ChatModifier.class, new ChatModifier.ChatModifierSerializer())
            .registerTypeAdapterFactory(new ChatTypeAdapterFactory()).create();
    public ServerPing b;
    public String serializedJson;

    public PacketStatusOutServerInfo() {
    }

    public PacketStatusOutServerInfo(ServerPing var1) {
        this.b = var1;
        this.serializeJson();
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.b = a.fromJson(var1.c(32767), ServerPing.class);
    }

    public void b(PacketDataSerializer var1) throws IOException {
        if (this.serializedJson != null) {
            var1.a(this.serializedJson);
        } else {
            var1.a(a.toJson(this.b));
        }
    }

    private void serializeJson() {
        this.serializedJson = a.toJson(this.b);
    }

    @Override
    public int getSize() {
        if (this.serializedJson != null) {
            return ProtocolUtils.getStringSize(this.serializedJson);
        } else {
            return ProtocolUtils.getStringSize(a.toJson(this.b));
        }
    }

    @Override
    public int getId() {
        return 0x00;
    }

    public void a(PacketStatusOutListener var1) {
        var1.a(this);
    }
}
