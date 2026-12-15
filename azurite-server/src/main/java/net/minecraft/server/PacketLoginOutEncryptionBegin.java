package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.security.PublicKey;

public class PacketLoginOutEncryptionBegin implements Packet<PacketLoginOutListener> {
    public String a;
    public PublicKey b;
    public byte[] c;

    public PacketLoginOutEncryptionBegin() {
    }

    public PacketLoginOutEncryptionBegin(String var1, PublicKey var2, byte[] var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.c(20);
        this.b = MinecraftEncryption.a(var1.a());
        this.c = var1.a();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.a);
        var1.a(this.b.getEncoded());
        var1.a(this.c);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.getStringSize(this.a) + ProtocolUtils.getByteArraySize(this.b.getEncoded()) + ProtocolUtils.getByteArraySize(this.c);
    }

    @Override
    public int getId() {
        return 0x01;
    }

    public void a(PacketLoginOutListener var1) {
        var1.a(this);
    }
}
