package dev.azurite.spigot.async.tasks;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.UserCache;

import java.util.List;

public class UserCacheSaveJob implements Runnable {

    private final List<UserCache.UserCacheEntry> entries;

    public UserCacheSaveJob(List<UserCache.UserCacheEntry> entries) {
        this.entries = entries;
    }

    @Override
    public void run() {
        MinecraftServer.getServer().getUserCache().saveEntries(this.entries);
    }
}
