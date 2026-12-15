package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutCombatEvent implements Packet<PacketListenerPlayOut> {
    public EnumCombatEventType a;
    public int b;
    public int c;
    public int d;
    public String e;

    public PacketPlayOutCombatEvent() {
    }

    public PacketPlayOutCombatEvent(CombatTracker var1, EnumCombatEventType var2) {
        this.a = var2;
        EntityLiving var3 = var1.c();
        switch (var2) {
            case END_COMBAT:
                this.d = var1.f();
                this.c = var3 == null ? -1 : var3.getId();
                break;
            case ENTITY_DIED:
                this.b = var1.h().getId();
                this.c = var3 == null ? -1 : var3.getId();
                this.e = var1.b().c();
        }

    }

    public void a(PacketDataSerializer var1) throws IOException {
        this.a = (EnumCombatEventType)var1.a(EnumCombatEventType.class);
        if (this.a == PacketPlayOutCombatEvent.EnumCombatEventType.END_COMBAT) {
            this.d = var1.e();
            this.c = var1.readInt();
        } else if (this.a == PacketPlayOutCombatEvent.EnumCombatEventType.ENTITY_DIED) {
            this.b = var1.e();
            this.c = var1.readInt();
            this.e = var1.c(32767);
        }

    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.a(this.a);
        if (this.a == PacketPlayOutCombatEvent.EnumCombatEventType.END_COMBAT) {
            var1.b(this.d);
            var1.writeInt(this.c);
        } else if (this.a == PacketPlayOutCombatEvent.EnumCombatEventType.ENTITY_DIED) {
            var1.b(this.b);
            var1.writeInt(this.c);
            var1.a(this.e);
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.getEnumSize(this.a);

        if (this.a == PacketPlayOutCombatEvent.EnumCombatEventType.END_COMBAT) {
            size += ProtocolUtils.varIntBytes(this.d) + 4;
        } else if (this.a == PacketPlayOutCombatEvent.EnumCombatEventType.ENTITY_DIED) {
            size += ProtocolUtils.varIntBytes(this.b) + 4 + ProtocolUtils.getStringSize(this.e);
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x42;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public static enum EnumCombatEventType {
        ENTER_COMBAT,
        END_COMBAT,
        ENTITY_DIED;

        private EnumCombatEventType() {
        }
    }
}
