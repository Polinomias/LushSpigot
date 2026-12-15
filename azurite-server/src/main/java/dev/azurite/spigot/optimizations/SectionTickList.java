package dev.azurite.spigot.optimizations;

import it.unimi.dsi.fastutil.shorts.Short2IntOpenHashMap;

import java.util.Arrays;

// Based on Moonrise (SpottedLeaf) IntList but with short instead of int
public final class SectionTickList {

    private final Short2IntOpenHashMap map = new Short2IntOpenHashMap(0);
    {
        this.map.defaultReturnValue(Integer.MIN_VALUE);
    }

    private static final short[] EMPTY_LIST = new short[0];

    private short[] byIndex = EMPTY_LIST;
    private int count;

    public int size() {
        return this.count;
    }

    public short getRaw(final int index) {
        return this.byIndex[index];
    }

    public boolean add(final short value) {
        final int count = this.count;
        final int currIndex = this.map.putIfAbsent(value, count);

        if (currIndex != Integer.MIN_VALUE) {
            return false; // already in this list
        }

        short[] list = this.byIndex;

        if (list.length == count) {
            // resize required
            list = this.byIndex = Arrays.copyOf(list, (int)Math.max(4L, count * 2L)); // overflow results in negative
        }

        list[count] = value;
        this.count = count + 1;

        return true;
    }

    public boolean remove(final short value) {
        final int index = this.map.remove(value);
        if (index == Integer.MIN_VALUE) {
            return false;
        }

        // move the entry at the end to this index
        final int endIndex = --this.count;
        final short end = this.byIndex[endIndex];
        if (index != endIndex) {
            // not empty after this call
            this.map.put(end, index);
        }
        this.byIndex[index] = end;
        this.byIndex[endIndex] = 0;

        return true;
    }

    public void clear() {
        this.count = 0;
        this.map.clear();
    }
}