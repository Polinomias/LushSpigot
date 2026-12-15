package org.bukkit.craftbukkit.util;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

public class HashTreeSet<V extends Comparable<?>> {

    private final Set<V> hash = new ObjectOpenHashSet<>(); // Paper - Replace java.util.HashSet with ObjectOpenHashSet
    private final TreeSet<V> tree = new TreeSet<>();

    public HashTreeSet() {
    }

    public int size() {
        return hash.size();
    }

    public boolean isEmpty() {
        return hash.isEmpty();
    }

    public boolean contains(V o) {
        return hash.contains(o);
    }

    public Iterator<V> iterator() {
        return new Iterator<V>() {

            private final Iterator<V> it = tree.iterator();
            private V last;

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public V next() {
                return last = it.next();
            }

            @Override
            public void remove() {
                if (last == null) {
                    throw new IllegalStateException();
                }
                it.remove();
                hash.remove(last);
                last = null;
            }
        };
    }

    public Object[] toArray() {
        return hash.toArray();
    }

    public Object[] toArray(Object[] a) {
        return hash.toArray(a);
    }

    public boolean add(V e) {
        hash.add(e);
        return tree.add(e);
    }

    public boolean remove(V o) {
        hash.remove(o);
        return tree.remove(o);
    }

    public boolean addAll(Collection<V> c) {
        tree.addAll(c);
        return hash.addAll(c);
    }

    public void clear() {
        hash.clear();
        tree.clear();
    }

    public V first() {
        return tree.first();
    }
}