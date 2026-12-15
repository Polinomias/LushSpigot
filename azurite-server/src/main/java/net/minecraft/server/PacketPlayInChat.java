package net.minecraft.server;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;

import java.io.IOException;

public class PacketPlayInChat implements Packet<PacketListenerPlayIn> {

    public String a;

    public PacketPlayInChat() {
    }

    public PacketPlayInChat(String s) {
        if (s.length() > 100) {
            s = s.substring(0, 100);
        }

        this.a = s;
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.c(AzuriteConfig.maxChatLength.getValue());
    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.a(this.a);
    }

    public void a(final PacketListenerPlayIn packetlistenerplayin) {
        if (!a.startsWith("/")) {
            Azurite.getInstance().getThreadingManager().getAsyncExecutor().queueChat(() -> packetlistenerplayin.a(PacketPlayInChat.this));
            return;
        }
        // Spigot End
        packetlistenerplayin.a(this);
    }

    public String a() {
        return this.a;
    }
}
