package dev.azurite.spigot.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import dev.azurite.spigot.configs.AzuriteConfig;
import io.netty.util.concurrent.EventExecutor;
import org.bukkit.Bukkit;

import java.lang.management.LockInfo;
import java.lang.management.ManagementFactory;
import java.lang.management.MonitorInfo;
import java.lang.management.ThreadInfo;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

// Credits to JT for this class
public class NettyWatchdog {
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(new ThreadFactoryBuilder().setNameFormat("Netty Watchdog Thread").build());
    private final Map<Long, NettyThread> nettyThreads = new HashMap<>();
    private long firstConnection = -1; // Fi

    public NettyWatchdog() {
        this.executor.scheduleAtFixedRate(() -> {
            if (AzuriteConfig.nettyWatchdog.getValue()) { // Is this config option check threadsafe :P?
                for (Entry<Long, NettyThread> entry : this.nettyThreads.entrySet()) {
                    NettyThread nettyThread = entry.getValue();
                    long now = System.currentTimeMillis();
                    long delay = now - nettyThread.lastResponseTime;
                    long lastReport = now - nettyThread.lastReportTime; // don't spam the console

                    if (delay > 1000L && lastReport > 10000L && firstConnection != -1 && System.currentTimeMillis() - firstConnection > 10_000L) {
                        Logger log = Bukkit.getServer().getLogger();
                        ThreadInfo threadInfo = ManagementFactory.getThreadMXBean().getThreadInfo( entry.getKey(), Integer.MAX_VALUE );

                        log.log(Level.SEVERE, "Netty thread has stopped responding!");
                        log.log(Level.SEVERE, "\tName: " + threadInfo.getThreadName() + " | PID: " + threadInfo.getThreadId() + " | Suspended: "
                                + threadInfo.isSuspended() + " | Native: " + threadInfo.isInNative() + " | State: " + threadInfo.getThreadState());
                        log.log(Level.SEVERE, "------------------------------");
                        log.log(Level.SEVERE, "Thread Information");
                        this.dumpThread(threadInfo, log);
                        log.log(Level.SEVERE, "------------------------------");

                        nettyThread.lastReportTime = now;
                    } else if (delay <= 1000L) {
                        nettyThread.lastReportTime = 0L;
                    }
                }
            }
        }, 1000L, 1000L, TimeUnit.MILLISECONDS);
    }

    public void newConnection() {
        if (firstConnection != -1) {
            firstConnection = System.currentTimeMillis();
        }
    }

    public void watchEventLoop(EventExecutor eventLoop) {
        eventLoop.submit(() -> {
            this.watchNettyThread(() -> {
                eventLoop.scheduleAtFixedRate(this::updateNettyThread, 250L, 250L, TimeUnit.MILLISECONDS);
            });
        });
    }

    public void watchNettyThread(Runnable callback) {
        String name = Thread.currentThread().getName();
        long id = Thread.currentThread().getId();

        this.executor.execute(() -> {
            NettyThread nettyThread = this.nettyThreads.get(id);

            if (nettyThread == null) {
                nettyThread = new NettyThread(name);
                nettyThread.lastResponseTime = System.currentTimeMillis();
                this.nettyThreads.put(id, nettyThread);
                callback.run();
            }
        });
    }

    public void updateNettyThread() {
        long id = Thread.currentThread().getId();

        this.executor.execute(() -> {
            NettyThread nettyThread = this.nettyThreads.get(id);
            if (nettyThread != null) {
                nettyThread.lastResponseTime = System.currentTimeMillis();
            }
        });
    }

    private void dumpThread(ThreadInfo thread, Logger log) {
        if (thread.getLockedMonitors().length != 0) {
            log.log(Level.SEVERE, "\tThread is waiting on monitor(s):");
            for (MonitorInfo monitor : thread.getLockedMonitors()) {
                log.log(Level.SEVERE, "\t\tLocked on: " + monitor.getLockedStackFrame());
            }
        }

        if (thread.getLockedSynchronizers().length != 0) {
            log.log(Level.SEVERE, "\tThread is waiting on lock(s):");
            for (LockInfo lock : thread.getLockedSynchronizers()) {
                log.log(Level.SEVERE, "\t\tLocked on: " + lock.toString());
            }
        }

        log.log(Level.SEVERE, "\tStack:");
        for (StackTraceElement element : thread.getStackTrace()) {
            log.log(Level.SEVERE, "\t\t" + element);
        }
    }

    public static class NettyThread {
        public long lastResponseTime, lastReportTime;
        public final String name;

        public NettyThread(String s) {
            this.name = s;
        }
    }
}
