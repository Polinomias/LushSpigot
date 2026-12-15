package dev.azurite.spigot.tickloop;

import dev.azurite.spigot.configs.AzuriteConfig;
import net.minecraft.server.CrashReport;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPing;
import net.minecrell.terminalconsole.TerminalConsoleAppender;

import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class AzuriteTickloop implements Runnable {

    // Azurite - custom tick loop
    private static final long TICK_TIME_IN_NANO = 50_000_000L; // 50 ms in nanos
    private static final long TIME_SLEEP = 100000L; // 0.1ms in nanos
    private static final long SLEEP_DRIFT = 500000L; // Increasing this number should increase cpu but help with tick drifting, we check 0.5 ms before
    private static final long SLEEP_MINIMUM_TIME = TIME_SLEEP + SLEEP_DRIFT;  // Instead of sleeping we use more cpu just to keep checking within the minimum time
    private static final long MAX_CATCHUP_TIME = 20_000_000_000L; // Make sure if server lagged for a prolonging time that we don't suddenly processes more than 20 seconds within a very short time frame

    private final MinecraftServer server;

    public AzuriteTickloop(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public void run() {
        try {
            if (server.init()) {
                server.ab = MinecraftServer.az();
                server.r.setServerInfo(new ServerPing.ServerData("1.8.8", 47));

                Arrays.fill(server.recentTps, MinecraftServer.TPS);
                long nextTickTime = System.nanoTime();
                server.tickSection = nextTickTime;
                server.lastTick = nextTickTime - MinecraftServer.TICK_TIME; // Paper

                while (server.isRunning()) {
                    long currentTime = System.nanoTime();
                    long timeLeftForTick = nextTickTime - currentTime;

                    // Make sure process packets is called after the tick has started for accurate tick durations
                    if (timeLeftForTick <= 0) {
                        nextTickTime += TICK_TIME_IN_NANO;
                        nextTickTime = Math.max(nextTickTime, currentTime - MAX_CATCHUP_TIME);
                        server.startTick();
                        server.processTasks();
                        server.processLoginTasks();
                        server.A(); // tick server
                        server.endTick();
                        timeLeftForTick = nextTickTime - System.nanoTime(); // Recalculate time left for the next tick (this is needed if the tick took over 50 ms)

                    } else server.subTick(); // If we are not ticking just process packets + flush world changes (if enabled)


                    boolean maySleep = server.tasks.isEmpty() || !AzuriteConfig.processPacketsInBetweenTicks.getValue();

                    if (timeLeftForTick > SLEEP_MINIMUM_TIME && maySleep) {
                        // Only sleep if we don't have to do another tick within the sleep time & there are no new tasks
                        Thread.yield();
                        LockSupport.parkNanos(TIME_SLEEP);
                    }
                }
            } else {
                server.a((CrashReport) null);
            }
        } catch (Throwable throwable) {
            server.crash(throwable);

        } finally {
            try {
                org.spigotmc.WatchdogThread.doStop();
                server.isStopped = true;
                server.stop();
            } catch (Throwable throwable1) {
                MinecraftServer.LOGGER.error("Exception stopping the server", throwable1);
            } finally {
                // CraftBukkit start - Restore terminal to original settings
                try {
                    TerminalConsoleAppender.close();
                } catch (Exception ignored) {
                }
                // CraftBukkit end
                server.z();
            }
        }
    }
}
