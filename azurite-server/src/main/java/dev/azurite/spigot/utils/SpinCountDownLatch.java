package dev.azurite.spigot.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class SpinCountDownLatch {
    private final AtomicInteger count;

    public SpinCountDownLatch(int count) {
        this.count = new AtomicInteger(count);
    }

    public void countDown() {
        count.decrementAndGet();
    }

    public void await() {
        while (count.get() > 0) {
            OnSpinWaitJDK8Adapter.onSpinWaitOrNothing();
        }
    }

    public int getCount() {
        return count.get();
    }
}