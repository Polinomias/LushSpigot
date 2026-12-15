package dev.azurite.spigot.utils;

public final class NonWakeupNettyRunnable implements Runnable {
    private final Runnable delegate;

    public NonWakeupNettyRunnable(final Runnable delegate) {
        this.delegate = delegate;
    }

    @Override
    public void run() {
        this.delegate.run();
    }
}