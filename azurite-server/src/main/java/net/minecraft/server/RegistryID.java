package net.minecraft.server;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import org.jetbrains.annotations.NotNull;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

public class RegistryID<T> implements Registry<T> {
    private final IdentityHashMap<T, Integer> a = new IdentityHashMap<>(0);
    private final List<T> b = Lists.newArrayList();

    public RegistryID() {
    }

    public void a(T var1, int var2) {
        this.a.put(var1, var2);

        while(this.b.size() <= var2) {
            this.b.add(null);
        }

        this.b.set(var2, var1);
    }

    public int b(T var1) {
        Integer var2 = this.a.get(var1);
        return var2 == null ? -1 : var2;
    }

    public T a(int var1) {
        return var1 >= 0 && var1 < this.b.size() ? this.b.get(var1) : null;
    }

    public @NotNull Iterator<T> iterator() {
        return Iterators.filter(this.b.iterator(), Predicates.notNull());
    }
}
