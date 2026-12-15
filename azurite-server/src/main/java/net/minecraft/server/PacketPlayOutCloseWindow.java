//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package net.minecraft.server;

import java.io.IOException;

public class PacketPlayOutCloseWindow implements Packet<PacketListenerPlayOut> {
    public int a;

    public PacketPlayOutCloseWindow() {
    }

    public PacketPlayOutCloseWindow(int windowId) {
        this.a = windowId;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.readUnsignedByte();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.writeByte(this.a);
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public int getId() {
        return 0x2e;
    }
}
