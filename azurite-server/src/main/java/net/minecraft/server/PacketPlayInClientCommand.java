package net.minecraft.server;

import java.io.IOException;

public class PacketPlayInClientCommand implements Packet<PacketListenerPlayIn> {
    public EnumClientCommand a;

    public PacketPlayInClientCommand() {
    }

    public PacketPlayInClientCommand(EnumClientCommand var1) {
        this.a = var1;
    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = (EnumClientCommand)var1.a(EnumClientCommand.class);
    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.a);
    }

    public void a(PacketListenerPlayIn var1) {
        var1.a(this);
    }

    public EnumClientCommand a() {
        return this.a;
    }

    public static enum EnumClientCommand {
        PERFORM_RESPAWN,
        REQUEST_STATS,
        OPEN_INVENTORY_ACHIEVEMENT;

        private EnumClientCommand() {
        }
    }
}
