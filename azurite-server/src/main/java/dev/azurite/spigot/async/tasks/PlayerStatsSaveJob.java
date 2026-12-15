package dev.azurite.spigot.async.tasks;

import net.minecraft.server.ServerStatisticManager;
import net.minecraft.server.Statistic;
import net.minecraft.server.StatisticWrapper;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class PlayerStatsSaveJob implements Runnable {

    private final File target;
    private final Map<Statistic, StatisticWrapper> stats;

    public PlayerStatsSaveJob(File target, Map<Statistic, StatisticWrapper> stats) {
        this.target = target;
        this.stats = stats;
    }

    @Override
    public void run() {
        try {
            FileUtils.writeStringToFile(target, ServerStatisticManager.a(stats)); // The stats map is a concurrenthashmap by default so we can serialize it asynchronously
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
