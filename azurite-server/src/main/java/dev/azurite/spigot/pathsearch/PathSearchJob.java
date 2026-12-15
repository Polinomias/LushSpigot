package dev.azurite.spigot.pathsearch;

import java.util.concurrent.Callable;

import dev.azurite.spigot.utils.WeakChunkCache;
import net.minecraft.server.NavigationAbstract;
import net.minecraft.server.PathEntity;

public abstract class PathSearchJob implements Callable<PathSearchJob> {

    public NavigationAbstract navigation;
    protected WeakChunkCache chunkCache;
    protected boolean issued;
    private final int hashCode;
    protected PathEntity pathEntity;

    public PathSearchJob(NavigationAbstract navigation) {
        this.navigation = navigation;
        this.hashCode = this.navigation.hashCode();
        this.issued = false;
        this.chunkCache = this.navigation.createChunkCache(this.isEntitySearch());
    }

    protected boolean isEntitySearch() {
        return false;
    }

    public void cleanup() {
        this.navigation = null;
        this.chunkCache = null;
        this.pathEntity = null;
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }

    public final int getSearchHash() {
        return this.hashCode;
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof PathSearchJob)) {
            return false;
        }
        return this.hashCode() == o.hashCode();
    }
}
