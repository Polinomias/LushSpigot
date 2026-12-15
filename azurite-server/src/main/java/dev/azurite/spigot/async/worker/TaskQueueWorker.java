package dev.azurite.spigot.async.worker;

import org.apache.logging.log4j.LogManager;

import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ExecutorService;

public class TaskQueueWorker implements Runnable {

    private final ConcurrentLinkedDeque<Runnable> taskQueue = new ConcurrentLinkedDeque<>();
    private final ExecutorService service;
    private volatile boolean isActive = false;

    public TaskQueueWorker(ExecutorService service) {
        this.service = service;
    }

    @Override
    public void run() {
        Runnable task;
        while (isActive = (task = taskQueue.pollFirst()) != null) {
            try {
                task.run();
            } catch (Exception e) {
                LogManager.getLogger().error("Thread {} encountered an exception: {}", Thread.currentThread().getName(), e.getMessage(), e);
            }
        }
    }

    public void queueTask(Runnable runnable) {
        // Azurite - run sync if service is terminated
        if (service.isTerminated()) {
            runnable.run();

        } else {
            taskQueue.addLast(runnable);
            if (!isActive) {
                isActive = true;
                service.execute(this);
            }
        }
    }

    public boolean isActive() {
        if (!isActive && !taskQueue.isEmpty()) {
            isActive = true;
            service.execute(this);
        }
        return isActive;
    }
}