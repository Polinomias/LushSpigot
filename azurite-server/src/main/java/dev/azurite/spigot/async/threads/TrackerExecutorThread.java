package dev.azurite.spigot.async.threads;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.ObjectMapList;
import dev.azurite.spigot.utils.SpinCountDownLatch;
import net.minecraft.server.EntityPlayer;
import net.minecraft.server.EntityTrackerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PacketPlayOutEntityDestroy;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class TrackerExecutorThread {

    private final int trackerThreads;
    private final ExecutorService trackerExecutor;

    public TrackerExecutorThread() {
        ThreadFactory trackerFactory = new ThreadFactoryBuilder().setNameFormat("entity-tracker-%d").build();
        this.trackerThreads = 4;
        this.trackerExecutor = Executors.newFixedThreadPool(trackerThreads - 1, trackerFactory);
    }

    public void updatePlayers(ObjectMapList<EntityTrackerEntry> c) {
        boolean parallelizeUpdate = false;

        if (AzuriteConfig.dynamicParalellisedTracking.getValue()) {
            for (int index = 0; index < c.count; index++) {
                EntityTrackerEntry entry = c.elements[index];

                if (entry.trackedPlayers.size() >= AzuriteConfig.playersNeededParalellisedTracking.getValue()) {
                    parallelizeUpdate = true;
                    break;
                }
            }
        }

        if (!parallelizeUpdate) {
            for (int index = 0; index < c.count; index++) {
                EntityTrackerEntry entry = c.elements[index];

                entry.update(3);
            }
        } else {
            int offset = 0;
            final SpinCountDownLatch latch = new SpinCountDownLatch(trackerThreads);

            for (int i = 1; i <= trackerThreads; i++) {
                final int localOffset = offset++;
                int finalTrackerThread = i;
                Runnable runnable = () -> {
                    for (int i1 = localOffset; i1 < c.size(); i1 += trackerThreads) {
                        c.get(i1).update(finalTrackerThread - 1);
                    }
                    latch.countDown();
                };

                if (i < trackerThreads) {
                    trackerExecutor.execute(runnable);

                } else runnable.run();
            }
            try {
                latch.await();
            } catch (Exception e) {
                MinecraftServer.LOGGER.error(e);
            }
        }
    }
}