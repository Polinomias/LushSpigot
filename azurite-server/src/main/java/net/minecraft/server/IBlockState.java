package net.minecraft.server;

import net.techcable.tacospigot.Indexer;

import java.util.Collection;

// TacoSpigot start
// TacoSpigot end

public interface IBlockState<T extends Comparable<T>> {

    String a();

    Collection<T> c();

    Class<T> b();

    String a(T t0);

    // TacoSpigot start
    @SuppressWarnings("Convert2Lambda")
    // We have to use anon for performance reasons :/
    Indexer<IBlockState> INDEXER = IBlockState::getId;

    default void tryInitId() {
    }

    int getId();

    int getValueId(T value);

    T getByValueId(int id);
    // TacoSpigot end
}
