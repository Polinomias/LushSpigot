package dev.azurite.spigot.optimizations;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

// https://github.com/Tuinity/Moonrise/blob/89e9cd52e4c7818b595b686a1d8798ccb1287f69/src/main/java/ca/spottedleaf/moonrise/common/util/SimpleRandom.java#L8
// https://github.com/Tuinity/Moonrise/blob/89e9cd52e4c7818b595b686a1d8798ccb1287f69/LICENSE.md
public final class SimpleRandom extends Random {

    private static final long MULTIPLIER = 25214903917L;
    private static final long ADDEND = 11L;
    private static final int BITS = 48;
    private static final long MASK = (1L << BITS) - 1;

    private long value;

    public SimpleRandom() {
        this(System.currentTimeMillis());
    }

    public SimpleRandom(final long seed) {
        super(0L);
        this.value = seed;
    }

    @Override
    public void setSeed(final long seed) {
        this.value = (seed ^ MULTIPLIER) & MASK;
    }

    private long advanceSeed() {
        return this.value = ((this.value * MULTIPLIER) + ADDEND) & MASK;
    }

    @Override
    public int next(final int bits) {
        return (int)(this.advanceSeed() >>> (BITS - bits));
    }

    @Override
    public int nextInt() {
        final long seed = this.advanceSeed();
        return (int)(seed >>> (BITS - Integer.SIZE));
    }


    @Override
    public int nextInt(final int bound) {
        // https://lemire.me/blog/2016/06/27/a-fast-alternative-to-the-modulo-reduction/
        final long value = this.advanceSeed() >>> (BITS - Integer.SIZE);
        return (int)((value * (long)bound) >>> Integer.SIZE);
    }
}