package net.minecraft.server;

import com.google.common.collect.Iterators;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public final class ArraySet<E> implements Set<E> {

    private final ArrayList<E> list = new ArrayList<>();

    public ArraySet() {}

    public ArraySet(Iterable<? extends E> elements) {
        Iterators.addAll(list, elements.iterator());
    }

    @Override
    public boolean add(E e) {
        return list.add(e);
    }

    public void add(int index, E e) {
        list.add(index, e);
    }

    @Override
    public boolean remove(Object o) {
        return list.remove(o);
    }

    public E remove(int o) {
        return list.remove(o);
    }

    @Override
    public boolean containsAll(@NotNull Collection<?> c) {
        return list.containsAll(c);
    }

    @Override
    public void clear() {
        list.clear();
    }

    public E get(int index) {
        return list.get(index);
    }

    @Override
    public boolean removeAll(@NotNull Collection<?> c) {
        return list.removeAll(c);
    }

    @Override
    public boolean retainAll(@NotNull Collection<?> c) {
        return list.retainAll(c);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c)
            if (add(e))
                modified = true;
        return modified;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return list.contains(o);
    }

    @Override
    public @NotNull Iterator<E> iterator() {
        return list.iterator();
    }

    @Override
    public Object @NotNull [] toArray() {
        return list.toArray();
    }

    @Override
    public <T> T @NotNull [] toArray(T @NotNull [] a) {
        return list.toArray(a);
    }

    public int indexOf(E o) {
        return list.indexOf(o);
    }
}