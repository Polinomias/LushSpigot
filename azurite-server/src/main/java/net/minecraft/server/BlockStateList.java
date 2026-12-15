package net.minecraft.server;

import com.google.common.base.Function;
import com.google.common.base.Objects;
import com.google.common.collect.*;
import net.techcable.tacospigot.ImmutableArrayMap;
import net.techcable.tacospigot.ImmutableArrayTable;

import java.util.*;

public class BlockStateList {

    private static final Function<IBlockState, String> b = iblockstate -> iblockstate == null ? "<NULL>" : iblockstate.a();
    private final Block c;
    private final ImmutableList<IBlockState<?>> d;
    private final ImmutableList<IBlockData> e;

    public BlockStateList(Block block, IBlockState<?>... aiblockstate) {
        this.c = block;
        Arrays.sort(aiblockstate, new Comparator() {
            public int a(IBlockState<?> iblockstate, IBlockState<?> iblockstate1) {
                return iblockstate.a().compareTo(iblockstate1.a());
            }

            public int compare(Object object, Object object1) {
                return this.a((IBlockState<?>) object, (IBlockState<?>) object1);
            }
        });
        for (IBlockState<?> state : aiblockstate) state.tryInitId(); // TacoSpigot
        this.d = ImmutableList.copyOf(aiblockstate);
        LinkedHashMap linkedhashmap = Maps.newLinkedHashMap();
        List<BlockStateList.BlockData> arraylist = Lists.newArrayList();
        Iterable<List<Comparable>> iterable = IteratorUtils.a(this.e());

        for (List<Comparable> list : iterable) {
            Map map = MapGeneratorUtils.b(this.d, list);
            BlockData blockstatelist_blockdata = new BlockData(block, ImmutableMap.copyOf(map), null);

            linkedhashmap.put(map, blockstatelist_blockdata);
            arraylist.add(blockstatelist_blockdata);
        }

        for (BlockStateList.BlockData iblockdata : arraylist) {
            iblockdata.a(linkedhashmap);
        }

        this.e = ImmutableList.copyOf(arraylist);
    }

    public ImmutableList<IBlockData> a() {
        return this.e;
    }

    private List<Iterable<Comparable>> e() {
        ArrayList<Iterable<Comparable>> arraylist = Lists.newArrayList();

        for (int i = 0; i < this.d.size(); ++i) {
            arraylist.add(((IBlockState) this.d.get(i)).c());
        }

        return arraylist;
    }

    public IBlockData getBlockData() {
        return this.e.get(0);
    }

    public Block getBlock() {
        return this.c;
    }

    public Collection<IBlockState<?>> d() {
        return this.d;
    }

    public String toString() {
        return Objects.toStringHelper(this).add("block", Block.REGISTRY.c(this.c)).add("properties", Iterables.transform(this.d, BlockStateList.b)).toString();
    }

    static class BlockData extends BlockDataAbstract {

        private final Block a;
        // TacoSpigot start
        private final ImmutableMap<IBlockState, Comparable> b;
        private final Map<IBlockState, Comparable> bAsArrayMap;
        private Table<IBlockState, Comparable, IBlockData> c;
        // TacoSpigot end

        private BlockData(Block block, ImmutableMap<IBlockState, Comparable> immutablemap) {
            this.a = block;
            // TacoSpigot start
            this.b = immutablemap;
            this.bAsArrayMap = new ImmutableArrayMap<>(IBlockState.INDEXER, immutablemap);
        }

        public Collection<IBlockState> a() {
            return Collections.unmodifiableCollection(this.bAsArrayMap.keySet());
        }

        public <T extends Comparable<T>> T get(IBlockState<T> iblockstate) {
            // TacoSpigot start - runtime check -> assertion
            assert this.bAsArrayMap.containsKey(iblockstate) : "Cannot get property " + iblockstate + " as it does not exist in " + this.a.P();
            Object value = this.bAsArrayMap.get(iblockstate);
            assert value == b.get(iblockstate) : "Array map gave data " + value + " and regular map gave data " + b.get(iblockstate);
            assert value != null : "Null value for state " + iblockstate + " and data " + this;
            assert iblockstate.b().isInstance(value) : "Value " + value + " for state " + iblockstate + " and data " + this + " not instanceof " + iblockstate.b().getTypeName();
            return (T) value;
            // TacoSpigot end
        }

        public <T extends Comparable<T>, V extends T> IBlockData set(IBlockState<T> iblockstate, V v0) {
            // TacoSpigot start - runtime check -> assertion
            assert iblockstate != null : "Null block state";
            assert v0 != null : "Null value for block state " + iblockstate;
            assert this.bAsArrayMap.containsKey(iblockstate) : "Cannot set property " + iblockstate + " as it does not exist in " + this.a.P();
            assert iblockstate.c().contains(v0) : "Cannot set property " + iblockstate + " to " + v0 + " on block " + Block.REGISTRY.c(this.a) + ", it is not an allowed value";
            IBlockData data = this.bAsArrayMap.get(iblockstate) == v0 ? this : this.c.get(iblockstate, v0);
            assert data != null : "No block data with property " + iblockstate + " and value " + v0 + " for block data " + this;
            return data;
            // TacoSpigot end
        }

        public ImmutableMap<IBlockState, Comparable> b() {
            return this.b; // TacoSpigot
        }

        public Map<IBlockState, Comparable> asArrayMap() {
            return bAsArrayMap; // TacoSpigot
        }

        public Block getBlock() {
            return this.a;
        }

        public boolean equals(Object object) {
            return this == object;
        }

        public int hashCode() {
            return this.bAsArrayMap.hashCode();
        }

        public void a(Map<Map<IBlockState, Comparable>, BlockStateList.BlockData> map) {
            if (this.c != null) {
                throw new IllegalStateException();
            } else {
                HashBasedTable hashbasedtable = HashBasedTable.create();

                for (IBlockState iblockstate : this.bAsArrayMap.keySet()) {
                    for (Object o : iblockstate.c()) {
                        Comparable comparable = (Comparable) o;

                        if (comparable != this.get(iblockstate)) { // TacoSpigot - use this.get(iblockstate) instead of this.bAsArrayMap.get(iblockstate)
                            assert map.get(this.b(iblockstate, comparable)) != null : "Map doesn't contain block data with state " + iblockstate + " and comparable " + comparable + b(iblockstate, comparable); // TacoSpigot - assert present
                            hashbasedtable.put(iblockstate, comparable, map.get(this.b(iblockstate, comparable)));
                        }
                    }
                }

                this.c = new ImmutableArrayTable<IBlockState, Comparable, IBlockData>(
                        IBlockState.INDEXER,
                        (IBlockState state, Comparable value) -> state.getValueId(value),
                        hashbasedtable
                );
            }
        }

        private Map<IBlockState, Comparable> b(IBlockState iblockstate, Comparable comparable) {
            HashMap hashmap = Maps.newHashMap(this.bAsArrayMap);

            hashmap.put(iblockstate, comparable);
            return hashmap;
        }

        BlockData(Block block, ImmutableMap immutablemap, Object object) {
            this(block, immutablemap);
        }
    }
}
