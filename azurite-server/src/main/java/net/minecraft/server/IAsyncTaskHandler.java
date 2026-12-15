package net.minecraft.server;

import com.google.common.util.concurrent.ListenableFuture;

public interface IAsyncTaskHandler {
    ListenableFuture<Object> postToMainThread(Runnable paramRunnable);

    default void postToMainThreadRunnable(Runnable runnable) {
        postToMainThread(runnable);
    }

    boolean isMainThread();
}
