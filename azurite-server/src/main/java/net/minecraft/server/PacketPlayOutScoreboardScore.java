package net.minecraft.server;

import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;

public class PacketPlayOutScoreboardScore implements Packet<PacketListenerPlayOut> {
    public String a = "";
    public String b = "";
    public int c;
    public EnumScoreboardAction d;

    public PacketPlayOutScoreboardScore(ScoreboardScore score) {
        this.a = score.getPlayerName();
        this.b = score.getObjective().getName();
        this.c = score.getScore();
        this.d = EnumScoreboardAction.CHANGE;
    }

    public PacketPlayOutScoreboardScore(String player) {
        this.a = player;
        this.c = 0;
        this.d = EnumScoreboardAction.REMOVE;
    }

    public PacketPlayOutScoreboardScore(String player, ScoreboardObjective objective) {
        this.a = player;
        this.b = objective.getName();
        this.c = 0;
        this.d = EnumScoreboardAction.REMOVE;
    }

    public PacketPlayOutScoreboardScore() {}

    // Beanes - add constructor
    public PacketPlayOutScoreboardScore(String objective, String scoreName, EnumScoreboardAction action, int scoreValue) {
        this.a = scoreName;
        this.b = objective;
        this.c = scoreValue;
        this.d = action;
    }

    // Beanes - add constructor
    public PacketPlayOutScoreboardScore(String objective, String scoreName, EnumScoreboardAction action) {
        this.a = scoreName;
        this.b = objective;
        this.d = action;
    }

    public void a(PacketDataSerializer serializer) throws IOException {
        this.a = serializer.c(40);
        this.d = serializer.<EnumScoreboardAction>a(EnumScoreboardAction.class);
        this.b = serializer.c(16);
        if (this.d != EnumScoreboardAction.REMOVE)
            this.c = serializer.e();
    }

    public void b(PacketDataSerializer serializer) throws IOException {
        serializer.a(this.a);
        serializer.a(this.d);
        serializer.a(this.b);
        if (this.d != EnumScoreboardAction.REMOVE)
            serializer.b(this.c);
    }

    @Override
    public int getSize() {
        return ProtocolUtils.getStringSize(this.a) + ProtocolUtils.getEnumSize(this.d) + ProtocolUtils.getStringSize(this.b) +  ((this.d != EnumScoreboardAction.REMOVE) ? ProtocolUtils.varIntBytes(this.c) : 0);
    }

    @Override
    public int getId() {
        return 0x3c;
    }

    public void a(PacketListenerPlayOut listener) {
        listener.a(this);
    }

    public enum EnumScoreboardAction {
        CHANGE, REMOVE
    }
}
