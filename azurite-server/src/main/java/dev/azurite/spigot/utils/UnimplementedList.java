package dev.azurite.spigot.utils;

import org.jetbrains.annotations.NotNull;

import java.util.*;

public class UnimplementedList<T> implements List<T> {
    @Override
    public int size() {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean isEmpty() {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean contains(Object o) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public @NotNull Iterator<T> iterator() {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public @NotNull Object[] toArray() {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public @NotNull <T1> T1[] toArray(@NotNull T1[] a) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean add(T t) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean containsAll(@NotNull Collection<?> c) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean addAll(@NotNull Collection<? extends T> c) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean addAll(int index, @NotNull Collection<? extends T> c) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean removeAll(@NotNull Collection<?> c) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public boolean retainAll(@NotNull Collection<?> c) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public T get(int index) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public T set(int index, T element) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public void add(int index, T element) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public T remove(int index) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public int indexOf(Object o) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public int lastIndexOf(Object o) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public @NotNull ListIterator<T> listIterator() {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public @NotNull ListIterator<T> listIterator(int index) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }

    @Override
    public @NotNull List<T> subList(int fromIndex, int toIndex) {
        throw new UnsupportedOperationException("LushSpigot uses an internal array for last itemstacks");
    }
}
