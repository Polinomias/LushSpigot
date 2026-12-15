package net.minecraft.server;

import java.io.IOException;

public class PacketPlayInEntityAction implements Packet<PacketListenerPlayIn> {
    public int a;
    public EnumPlayerAction animation;
    public int c;

    public PacketPlayInEntityAction() {
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = var1.e();
        this.animation = (EnumPlayerAction)var1.a(EnumPlayerAction.class);
        this.c = var1.e();
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a);
        var1.a(this.animation);
        var1.b(this.c);
    }

    public void a(PacketListenerPlayIn var1) {
        var1.a(this);
    }

    public EnumPlayerAction b() {
        return this.animation;
    }

    public int c() {
        return this.c;
    }

    public static enum EnumPlayerAction {
        START_SNEAKING,
        STOP_SNEAKING,
        STOP_SLEEPING,
        START_SPRINTING,
        STOP_SPRINTING,
        RIDING_JUMP,
        OPEN_INVENTORY;

        private EnumPlayerAction() {
        }
    }
}
