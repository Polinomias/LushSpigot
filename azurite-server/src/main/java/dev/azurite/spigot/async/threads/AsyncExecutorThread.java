package dev.azurite.spigot.async.threads;

import dev.azurite.spigot.async.worker.TaskQueueWorker;
import dev.azurite.spigot.async.factory.NamePriorityThreadFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class AsyncExecutorThread {

    private final ExecutorService asyncExecutor;
    private final TaskQueueWorker files;
    private final TaskQueueWorker heads;
    private final TaskQueueWorker chat;

    public AsyncExecutorThread() {
        int priority = Thread.currentThread().getPriority() - 1;
        this.asyncExecutor = Executors.newCachedThreadPool(new NamePriorityThreadFactory(priority, "Spigot_Async-Executor").setDaemon(true));
        this.files = new TaskQueueWorker(asyncExecutor);
        this.heads = new TaskQueueWorker(asyncExecutor);
        this.chat = new TaskQueueWorker(asyncExecutor);
    }

    public void queueFileTask(Runnable runnable) {
        files.queueTask(runnable);
    }

    public void queueHeadLoading(Runnable runnable) {
        heads.queueTask(runnable);
    }

    public void queueChat(Runnable runnable) {
        chat.queueTask(runnable);
    }

    public TaskQueueWorker getFilesWorker() {
        return files;
    }

    public void execute(Runnable runnable) {
        asyncExecutor.execute(runnable);
    }

    public Future<?> submit(Runnable runnable) {
        return asyncExecutor.submit(runnable);
    }

    public ExecutorService getExecutor() {
        return asyncExecutor;
    }
}