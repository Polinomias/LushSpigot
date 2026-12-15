package dev.azurite.spigot.async.factory;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class NamePriorityThreadFactory implements ThreadFactory {

    private String name = "Spigot_Async-Thread";
    private final int priority;
    private int idCounter;
    private boolean isDaemon;

    public NamePriorityThreadFactory(int priority) {
        this.priority = Math.min(Math.max(priority, Thread.MIN_PRIORITY), Thread.MAX_PRIORITY);
    }

    public NamePriorityThreadFactory(int priority, String name) {
        this(priority);
        this.name = name;
    }

    public NamePriorityThreadFactory setDaemon(boolean daemon) {
        this.isDaemon = daemon;
        return this;
    }

    @Override
    public Thread newThread(@NotNull Runnable runnable) {
        Thread thread = Executors.defaultThreadFactory().newThread(runnable);
        thread.setPriority(priority);
        thread.setName(name + "-" + idCounter++);
        thread.setDaemon(isDaemon);
        return thread;
    }
}