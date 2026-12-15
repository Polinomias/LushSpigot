package dev.azurite.spigot.pathsearch;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.pathsearch.cache.SearchCacheEntry;
import dev.azurite.spigot.pathsearch.cache.SearchCacheEntryEntity;
import dev.azurite.spigot.pathsearch.cache.SearchCacheEntryPosition;
import net.minecraft.server.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

public class AzuriteNavigation extends Navigation {

    private final Map<UUID, SearchCacheEntry> searchCache;
    private final Map<PositionPathSearchType, SearchCacheEntryPosition> positionSearchCache;
    private final Object jobLock = new Object();

    private int cleanUpDelay = 0;
    private PathSearchJob lastQueuedJob;

    public AzuriteNavigation(EntityInsentient entityinsentient, World world) {
        super(entityinsentient, world);
        this.searchCache = new HashMap<>();
        this.positionSearchCache = new HashMap<>();
    }

    private double getMinimumDistanceForOffloadingSquared() {
        return AzuriteConfig.minimumDistanceToTarget.getValue();
    }

    private boolean hasAsyncSearchIssued() {
        synchronized (this.jobLock) {
            return this.lastQueuedJob != null;
        }
    }

    private void queueSearch(PathSearchJob job) {
        synchronized (this.jobLock) {
            if (Azurite.getInstance().getThreadingManager().getPathSearchExecutor().queuePathSearch(job)) {
                this.lastQueuedJob = job;
            }
        }
    }

    private void issueSearch(Entity target) {
        this.queueSearch(new PathSearchJobEntity(this, target));
    }

    private void issueSearch(BlockPosition blockposition, PositionPathSearchType type) {
        this.queueSearch(new PathSearchJobPosition(this, blockposition, type));
    }

    @Override
    public void setSearchResult(PathSearchJobEntity pathSearch) {
        synchronized (this.jobLock) {
            if (this.lastQueuedJob == pathSearch) {
                this.lastQueuedJob = null;
            }
        }
        SearchCacheEntry entry = pathSearch.getCacheEntryValue();
        if (entry != null && entry.didSearchSucceed()) {
            synchronized (this.searchCache) {
                UUID key = pathSearch.getCacheEntryKey();
                this.searchCache.remove(key);
                this.searchCache.put(key, entry);
            }
        }
    }

    @Override
    public void setSearchResult(PathSearchJobPosition pathSearch) {
        synchronized (this.jobLock) {
            if (this.lastQueuedJob == pathSearch) {
                this.lastQueuedJob = null;
            }
        }
        SearchCacheEntryPosition entry = pathSearch.getCacheEntryValue();
        if (entry != null && entry.didSearchSucceed()) {
            synchronized (this.positionSearchCache) {
                PositionPathSearchType key = pathSearch.getCacheEntryKey();
                this.positionSearchCache.remove(key);
                this.positionSearchCache.put(key, entry);
            }
        }
    }

    @Override
    public PathEntity a(Entity entity) {
        if (!this.offloadSearches() || this.b.h(entity) < getMinimumDistanceForOffloadingSquared()) {
            return super.a(entity);
        }
        if (!this.b()) {
            return null;
        }
        SearchCacheEntry entry = null;
        UUID id = entity.getUniqueID();
        synchronized (this.searchCache) {
            if (this.searchCache.containsKey(id)) {
                entry = this.searchCache.get(id);
            }
        }
        PathEntity resultPath = null;
        if (entry != null) {
            resultPath = entry.getAdjustedPathEntity();
            if (!entry.isStillValid()) {
                this.issueSearch(entity);
            }
        }
        if (entry == null && !this.hasAsyncSearchIssued()) {
            resultPath = super.a(entity);
            if (resultPath != null) {
                entry = new SearchCacheEntryEntity(this.b, entity, resultPath);
                synchronized (this.searchCache) {
                    SearchCacheEntry oldEntry = this.searchCache.put(id, entry);
                    if (oldEntry != null) {
                        oldEntry.cleanup();
                    }
                }
            }
        }
        return resultPath;
    }

    @Override
    public PathEntity a(BlockPosition blockposition) {
        return this.a(blockposition, PositionPathSearchType.ANOTHER);
    }

    public PathEntity a(BlockPosition blockposition, PositionPathSearchType type) {
        if (!this.offloadSearches() || this.b.c(blockposition) < getMinimumDistanceForOffloadingSquared()) {
            return super.a(blockposition);
        }
        if (!this.b()) {
            return null;
        }

        SearchCacheEntryPosition entry = null;
        synchronized (this.positionSearchCache) {
            if (this.positionSearchCache.containsKey(type)) {
                entry = this.positionSearchCache.get(type);
            }
        }

        PathEntity resultPath = null;
        if (entry != null) {
            resultPath = entry.getAdjustedPathEntity();
            if (!entry.isStillValid()) {
                this.issueSearch(blockposition, type);
            }
        }
        if (entry == null && !this.hasAsyncSearchIssued()) {
            resultPath = super.a(blockposition);
            if (resultPath != null) {
                entry = new SearchCacheEntryPosition(this.b, blockposition, resultPath);
                synchronized (this.positionSearchCache) {
                    SearchCacheEntry oldEntry = this.positionSearchCache.put(type, entry);
                    if (oldEntry != null) {
                        oldEntry.cleanup();
                    }
                }
            }
        }
        return resultPath;
    }

    @Override
    public PathEntity a(double d0, double d1, double d2, PositionPathSearchType type) {
        return this.a(new BlockPosition(MathHelper.floor(d0), (int) d1, MathHelper.floor(d2)), type);
    }

    @Override
    public boolean a(double d0, double d1, double d2, double d3, PositionPathSearchType type) {
        PathEntity pathentity = this.a(MathHelper.floor(d0), (int) d1, MathHelper.floor(d2), type);
        return this.a(pathentity, d3);
    }

    public void cleanUpExpiredSearches() {
        this.cleanUpDelay++;
        if (this.cleanUpDelay > 100) {
            this.cleanUpDelay = 0;
            synchronized (this.searchCache) {
                Iterator<Entry<UUID, SearchCacheEntry>> iterator = this.searchCache.entrySet().iterator();
                while (iterator.hasNext()) {
                    SearchCacheEntry entry = iterator.next().getValue();
                    if (entry.hasExpired()) {
                        iterator.remove();
                        entry.cleanup();
                    } else {
                        break;
                    }
                }
            }
            synchronized (this.positionSearchCache) {
                Iterator<Entry<PositionPathSearchType, SearchCacheEntryPosition>> iterator = this.positionSearchCache.entrySet().iterator();
                while (iterator.hasNext()) {
                    SearchCacheEntryPosition entry = iterator.next().getValue();
                    if (entry.hasExpired()) {
                        iterator.remove();
                        entry.cleanup();
                    } else {
                        break;
                    }
                }
            }
        }
    }

    private boolean offloadSearches() {
        return Azurite.getInstance().getThreadingManager().getPathSearchExecutor().isPathSearchOffloadedFor(this.b);
    }
}
