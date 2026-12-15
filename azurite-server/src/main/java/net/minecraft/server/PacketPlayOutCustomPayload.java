package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutCustomPayload implements Packet<PacketListenerPlayOut> {
    public String a;
    public PacketDataSerializer b;

    public PacketPlayOutCustomPayload() {
    }

    public PacketPlayOutCustomPayload(String channel, PacketDataSerializer packetDataSerializer) {
        this.a = channel;
        this.b = packetDataSerializer;
        if (packetDataSerializer.writerIndex() > 1048576) {
            throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
        }
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.c(20);
        int var2 = var1.readableBytes();
        if (var2 >= 0 && var2 <= 1048576) {
            this.b = new PacketDataSerializer(var1.readBytes(var2));
        } else {
            throw new IOException("Payload may not be larger than 1048576 bytes");
        }
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.a);
        var1.writeBytes(this.b);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.getStringSize(this.a) + this.b.writerIndex();
    }

    @Override
    public int getId() {
        return 0x3f;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }
}
