// Decompiled with: CFR 0.152
// Class Version: 8
package net.minecraft.server;

import com.google.common.collect.ImmutableSet;

import java.util.Collection;

public class BlockStateBoolean
        extends BlockState<Boolean> {
    private final ImmutableSet<Boolean> a;

    protected BlockStateBoolean(String s) {
        super(s, Boolean.class);
        this.a = ImmutableSet.of(Boolean.TRUE, Boolean.FALSE);
    }

    @Override
    public int getValueId(Boolean value) {
        return value ? 1 : 0;
    }

    @Override
    public Boolean getByValueId(int id) {
        switch (id) {
            case 0: {
                return false;
            }
            case 1: {
                return true;
            }
        }
        throw new IllegalArgumentException("Invalid id: " + id);
    }

    @Override
    public Collection<Boolean> c() {
        return this.a;
    }

    public static BlockStateBoolean of(String s) {
        return new BlockStateBoolean(s);
    }

    @Override
    public String a(Boolean obool) {
        return obool.toString();
    }
}
