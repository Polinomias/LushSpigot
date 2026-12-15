package net.minecraft.server;

import com.google.common.collect.Maps;
import dev.azurite.spigot.optimizations.ProtocolUtils;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;

public class PacketPlayOutStatistic implements Packet<PacketListenerPlayOut> {
    public Map<Statistic, Integer> a;

    public PacketPlayOutStatistic() {
    }

    public PacketPlayOutStatistic(Map<Statistic, Integer> var1) {
        this.a = var1;
    }

    public void a(PacketListenerPlayOut var1) {
        var1.a(this);
    }

    public void a(PacketDataSerializer var1) throws IOException {
        int var2 = var1.e();
        this.a = Maps.newHashMap();

        for(int var3 = 0; var3 < var2; ++var3) {
            Statistic var4 = StatisticList.getStatistic(var1.c(32767));
            int var5 = var1.e();
            if (var4 != null) {
                this.a.put(var4, var5);
            }
        }

    }

    public void b(PacketDataSerializer var1) throws IOException {
        var1.b(this.a.size());

        for (Map.Entry<Statistic, Integer> statisticIntegerEntry : this.a.entrySet()) {
            var1.a(statisticIntegerEntry.getKey().name);
            var1.b(statisticIntegerEntry.getValue());
        }
    }

    @Override
    public int getSize() {
        int size = ProtocolUtils.varIntBytes(this.a.size());

        for (Map.Entry<Statistic, Integer> statisticIntegerEntry : this.a.entrySet()) {

            size += ProtocolUtils.getStringSize(statisticIntegerEntry.getKey().name);
            size += ProtocolUtils.varIntBytes(statisticIntegerEntry.getValue());
        }

        return size;
    }

    @Override
    public int getId() {
        return 0x37;
    }
}
