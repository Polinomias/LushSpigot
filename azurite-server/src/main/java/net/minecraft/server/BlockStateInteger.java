package net.minecraft.server;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;

import java.util.Collection;
import java.util.HashSet;

public class BlockStateInteger extends BlockState<Integer> {
    private final ImmutableSet<Integer> a;
    private final int min;
    private final int max;
    private final int range;

    @Override
    public int getValueId(Integer value) {
        if (value < this.min) {
            throw new IllegalArgumentException("Too small: " + value);
        }
        if (value > this.max) {
            throw new IllegalArgumentException("Too large: " + value);
        }
        return value - this.min;
    }

    @Override
    public Integer getByValueId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Negative id: " + id);
        }
        if (id > this.range) {
            throw new IllegalArgumentException("Id is out of range: " + id);
        }
        return id;
    }

    protected BlockStateInteger(String s, int i, int j) {
        super(s, Integer.class);
        this.min = i;
        this.max = j;
        this.range = this.max - this.min;
        if (i < 0) {
            throw new IllegalArgumentException("Min value of " + s + " must be 0 or greater");
        }
        if (j <= i) {
            throw new IllegalArgumentException("Max value of " + s + " must be greater than min (" + i + ")");
        }
        HashSet<Integer> hashset = Sets.newHashSet();
        int k = i;
        while (k <= j) {
            hashset.add(k);
            ++k;
        }
        this.a = ImmutableSet.copyOf(hashset);
    }

    @Override
    public Collection<Integer> c() {
        return this.a;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object != null && this.getClass() == object.getClass()) {
            if (!super.equals(object)) {
                return false;
            }
            BlockStateInteger blockstateinteger = (BlockStateInteger) object;
            return this.a.equals(blockstateinteger.a);
        }
        return false;
    }

    @Override
    public int hashCode() {
        int i = super.hashCode();
        i = 31 * i + this.a.hashCode();
        return i;
    }

    public static BlockStateInteger of(String s, int i, int j) {
        return new BlockStateInteger(s, i, j);
    }

    @Override
    public String a(Integer integer) {
        return integer.toString();
    }
}
