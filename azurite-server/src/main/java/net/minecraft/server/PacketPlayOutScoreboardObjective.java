package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutScoreboardObjective implements Packet<PacketListenerPlayOut> {

    public String a;
    public String b;
    public IScoreboardCriteria.EnumScoreboardHealthDisplay c;
    public int d;

    public PacketPlayOutScoreboardObjective() {}

    public PacketPlayOutScoreboardObjective(ScoreboardObjective scoreboardobjective, int i) {
        this.a = scoreboardobjective.getName();
        this.b = scoreboardobjective.getDisplayName();
        this.c = scoreboardobjective.getCriteria().c();
        this.d = i;
    }

    // Beanes - add constructor without needing a scoreboard objective
    public PacketPlayOutScoreboardObjective(String objective, String objectiveDisplay, IScoreboardCriteria.EnumScoreboardHealthDisplay type, int mode) {
        this.a = objective;
        this.b = objectiveDisplay;
        this.c = type;
        this.d = mode;
    }

    public void a(PacketDataSerializer packetdataserializer) throws IOException {
        this.a = packetdataserializer.c(16);
        this.d = packetdataserializer.readByte();
        if (this.d == 0 || this.d == 2) {
            this.b = packetdataserializer.c(32);
            this.c = IScoreboardCriteria.EnumScoreboardHealthDisplay.a(packetdataserializer.c(16));
        }

    }

    public void b(PacketDataSerializer packetdataserializer) throws IOException {
        packetdataserializer.a(this.a);
        packetdataserializer.writeByte(this.d);
        if (this.d == 0 || this.d == 2) {
            packetdataserializer.a(this.b);
            packetdataserializer.a(this.c.a());
        }
    }

    @Override
    public int getSize() {
        return ProtocolUtils.getStringSize(this.a) + 1 + ((this.d == 0 || this.d == 2) ? (ProtocolUtils.getStringSize(this.b) + ProtocolUtils.getStringSize(this.c.a())) : 0);
    }

    @Override
    public int getId() {
        return 0x3b;
    }

    public void a(PacketListenerPlayOut packetlistenerplayout) {
        packetlistenerplayout.a(this);
    }
}