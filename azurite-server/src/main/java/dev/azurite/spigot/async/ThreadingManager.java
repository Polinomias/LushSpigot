package dev.azurite.spigot.async;

import dev.azurite.spigot.async.threads.AsyncExecutorThread;
import dev.azurite.spigot.async.threads.TrackerExecutorThread;
import dev.azurite.spigot.async.worker.TaskQueueWorker;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.pathsearch.PathSearchThrottlerThread;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class ThreadingManager {

    private final AsyncExecutorThread asyncExecutorThread;
    private final TrackerExecutorThread trackerExecutorThread;
    private final PathSearchThrottlerThread pathSearchExecutorThread;

    public ThreadingManager() {
        this.asyncExecutorThread = new AsyncExecutorThread();
        this.trackerExecutorThread = new TrackerExecutorThread();
        this.pathSearchExecutorThread = new PathSearchThrottlerThread(AzuriteConfig.pathSearchThreads.getValue());
    }

    public void shutdown() {
        pathSearchExecutorThread.shutdown();
        TaskQueueWorker files = asyncExecutorThread.getFilesWorker();
        ExecutorService service = asyncExecutorThread.getExecutor();
        while (files.isActive() && !service.isTerminated()) {
            try {
                service.awaitTermination(10, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }
        }
        if (!service.isTerminated()) {
            service.shutdownNow();
            try {
                service.awaitTermination(10L, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public AsyncExecutorThread getAsyncExecutor() {
        return asyncExecutorThread;
    }

    public TrackerExecutorThread getTrackerExecutor() {
        return trackerExecutorThread;
    }

    public PathSearchThrottlerThread getPathSearchExecutor() {
        return pathSearchExecutorThread;
    }
}