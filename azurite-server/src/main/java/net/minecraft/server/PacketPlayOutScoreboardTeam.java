package net.minecraft.server;

import com.google.common.collect.Lists;
import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

public class PacketPlayOutScoreboardTeam implements Packet<PacketListenerPlayOut> {
    public String a = "";
    public String b = "";
    public String c = "";
    public String d = "";
    public String e = ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS.e;
    public int f = -1;
    public Collection<String> g = Lists.newArrayList();
    public int h;
    public int i;

    public PacketPlayOutScoreboardTeam(ScoreboardTeam team, int action) {
        this.a = team.getName();
        this.h = action;
        if (action == 0 || action == 2) {
            this.b = team.getDisplayName();
            this.c = team.getPrefix();
            this.d = team.getSuffix();
            this.i = team.packOptionData();
            this.e = (team.getNameTagVisibility()).e;
            this.f = team.l().b();
        }
        if (action == 0)
            this.g.addAll(team.getPlayerNameSet());
    }

    public PacketPlayOutScoreboardTeam(ScoreboardTeam team, Collection<String> players, int action) {
        if (action != 3 && action != 4)
            throw new IllegalArgumentException("Method must be join or leave for player constructor");
        if (players == null || players.isEmpty())
            throw new IllegalArgumentException("Players cannot be null/empty");
        this.h = action;
        this.a = team.getName();
        this.g.addAll(players);
    }

    public void a(PacketDataSerializer serializer) throws IOException {
        this.a = serializer.c(16);
        this.h = serializer.readByte();
        if (this.h == 0 || this.h == 2) {
            this.b = serializer.c(32);
            this.c = serializer.c(16);
            this.d = serializer.c(16);
            this.i = serializer.readByte();
            this.e = serializer.c(32);
            this.f = serializer.readByte();
        }
        if (this.h == 0 || this.h == 3 || this.h == 4) {
            int j = serializer.e();
            for (byte b1 = 0; b1 < j; b1 = (byte)(b1 + 1))
                this.g.add(serializer.c(40));
        }
    }

    public void b(PacketDataSerializer serializer) throws IOException {
        serializer.a(this.a);
        serializer.writeByte(this.h);
        if (this.h == 0 || this.h == 2) {
            serializer.a(this.b);
            serializer.a(this.c);
            serializer.a(this.d);
            serializer.writeByte(this.i);
            serializer.a(this.e);
            serializer.writeByte(this.f);
        }
        if (this.h == 0 || this.h == 3 || this.h == 4) {
            serializer.b(this.g.size());
            for (String str : this.g)
                serializer.a(str);
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.getStringSize(this.a) + 1;

        if (this.h == 0 || this.h == 2) {
            size += ProtocolUtils.getStringSize(this.b) + ProtocolUtils.getStringSize(this.c) + ProtocolUtils.getStringSize(this.d) + 1 + ProtocolUtils.getStringSize(this.e) + 1;
        }
        if (this.h == 0 || this.h == 3 || this.h == 4) {
            size += ProtocolUtils.varIntBytes(this.g.size());

            for (String str : this.g) {
                size += ProtocolUtils.getStringSize(str);
            }
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x3e;
    }

    // Beanes - add constructor without needing a scoreboard team, used for scoreboards
    public PacketPlayOutScoreboardTeam(String teamName, String prefix, String suffix, String memberName) {
        this.e = ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS.e;
        this.f = -1;
        this.g = new ArrayList<>();
        this.a = teamName;
        this.h = 0;

        this.b = "";
        this.c = prefix;
        this.d = suffix;

        this.g.add(memberName);
    }

    // Beanes - add constructor without needing a team, used for scoreboards
    public PacketPlayOutScoreboardTeam(String teamName, String prefix, String suffix) {
        this.e = ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS.e;
        this.f = -1;
        this.g = new ArrayList<>();
        this.a = teamName;
        this.h = 2;

        this.b = "";
        this.c = prefix;
        this.d = suffix;
    }

    // Beanes - add constructor without needing a team, used for scoreboards
    public PacketPlayOutScoreboardTeam(String teamName) {
        this.a = teamName;
        this.h = 1;
    }

    public void a(PacketListenerPlayOut listener) {
        listener.a(this);
    }

    public PacketPlayOutScoreboardTeam() {}
}
