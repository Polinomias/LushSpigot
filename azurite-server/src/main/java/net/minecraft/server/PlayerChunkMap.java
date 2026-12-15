package net.minecraft.server;

import com.google.common.collect.Lists;
import dev.azurite.spigot.optimizations.ObjectMapList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;

import java.util.*;

public class PlayerChunkMap {

    private static final Logger a = LogManager.getLogger();
    private final WorldServer world;
    private final List<EntityPlayer> managedPlayers = new ObjectArrayList<>(); // NeonPaper - ArrayList -> ObjectArrayList
    private final LongHashMap<PlayerChunk> d = new LongHashMap<>(); // Azurite - Changing LongHashMap breaks WorldEdit
    private final List<PlayerChunk> e = new ArrayList<>();
    // private long h;
    private final int[][] i = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    private int g;

    public PlayerChunkMap(WorldServer worldserver, int viewDistance /* Spigot */) {
        this.world = worldserver;
        this.a(viewDistance); // Spigot
    }

    public static int getFurthestViewableBlock(int i) {
        return i * 16 - 16;
    }

    public WorldServer a() {
        return this.world;
    }

    public void flush() {
        for (PlayerChunk o : this.e) {
            o.b();
        }

        this.e.clear();
    }

    public boolean a(int i, int j) {
        return this.d.getEntry(i + 2147483647L | j + 2147483647L << 32) != null;
    }

    private PlayerChunk a(int i, int j, boolean flag) {
        long k = i + 2147483647L | j + 2147483647L << 32;
        PlayerChunk playerchunkmap_playerchunk = this.d.getEntry(k);
        if (playerchunkmap_playerchunk == null && flag) {
            playerchunkmap_playerchunk = new PlayerChunk(i, j);
            this.d.put(k, playerchunkmap_playerchunk);
        }

        return playerchunkmap_playerchunk;
    }
    // CraftBukkit end

    // CraftBukkit start - add method
    public final boolean isChunkInUse(int x, int z) {
        PlayerChunk pi = a(x, z, false);
        if (pi != null) {
            return !pi.b.isEmpty();
        }
        return false;
    }

    public void flagDirty(BlockPosition blockposition) {
        flagDirty(blockposition.getX(), blockposition.getY(), blockposition.getZ());
    }

    public void flagDirty(int x, int y, int z) {
        int i = x >> 4;
        int j = z >> 4;
        PlayerChunk playerchunkmap_playerchunk = this.a(i, j, false);
        if (playerchunkmap_playerchunk != null) {
            playerchunkmap_playerchunk.a(x & 15, y, z & 15);
        }
    }

    public void addPlayer(EntityPlayer entityplayer) {
        int i = MathHelper.floor(entityplayer.locX) >> 4;
        int j = MathHelper.floor(entityplayer.locZ) >> 4;

        entityplayer.d = entityplayer.locX;
        entityplayer.e = entityplayer.locZ;

        List<ChunkCoordIntPair> chunkList = new ArrayList<>();

        final int view = entityplayer.viewDistance;
        for (int k = i - view; k <= i + view; ++k) {
            for (int l = j - view; l <= j + view; ++l) {
                chunkList.add(new ChunkCoordIntPair(k, l));
            }
        }

        chunkList.sort(new ChunkCoordComparator(entityplayer));
        for (ChunkCoordIntPair pair : chunkList) {
            this.a(pair.x, pair.z, true).a(entityplayer);
        }
        // CraftBukkit end

        this.managedPlayers.add(entityplayer);
        this.b(entityplayer);
    }

    public void b(EntityPlayer entityplayer) {
        Set<ChunkCoordIntPair> set = new HashSet<>(entityplayer.chunkCoordIntPairQueue);
        int i = 0;
        int j = entityplayer.viewDistance; // PaperSpigot - Player view distance API
        final int k = MathHelper.floor(entityplayer.locX) >> 4;
        final int l = MathHelper.floor(entityplayer.locZ) >> 4;

        int i1 = 0;
        int j1 = 0;
        ChunkCoordIntPair chunkcoordintpair = this.a(k, l, true).location;

        entityplayer.chunkCoordIntPairQueue.clear();
        if (set.contains(chunkcoordintpair)) {
            entityplayer.chunkCoordIntPairQueue.add(chunkcoordintpair);
        }

        int k1;

        for (k1 = 1; k1 <= j * 2; ++k1) {
            for (int l1 = 0; l1 < 2; ++l1) {
                int[] aint = this.i[i++ % 4];

                for (int i2 = 0; i2 < k1; ++i2) {
                    i1 += aint[0];
                    j1 += aint[1];
                    chunkcoordintpair = this.a(k + i1, l + j1, true).location;
                    if (set.contains(chunkcoordintpair)) {
                        entityplayer.chunkCoordIntPairQueue.add(chunkcoordintpair);
                    }
                }
            }
        }

        i %= 4;

        for (k1 = 0; k1 < j * 2; ++k1) {
            i1 += this.i[i][0];
            j1 += this.i[i][1];
            chunkcoordintpair = this.a(k + i1, l + j1, true).location;
            if (set.contains(chunkcoordintpair)) {
                entityplayer.chunkCoordIntPairQueue.add(chunkcoordintpair);
            }
        }

    }

    public void removePlayer(EntityPlayer entityplayer) {
        final int i = MathHelper.floor(entityplayer.d) >> 4;
        final int j = MathHelper.floor(entityplayer.e) >> 4;
        final int view = entityplayer.viewDistance;
        for (int k = i - view; k <= i + view; ++k) {
            for (int l = j - view; l <= j + view; ++l) {
                PlayerChunk playerchunkmap_playerchunk = this.a(k, l, false);

                if (playerchunkmap_playerchunk != null) {
                    playerchunkmap_playerchunk.b(entityplayer);
                }
            }
        }

        this.managedPlayers.remove(entityplayer);
    }

    private boolean a(int i, int j, int k, int l, int i1) {
        int j1 = i - k;
        int k1 = j - l;
        return j1 >= -i1 && j1 <= i1 && k1 >= -i1 && k1 <= i1;
    }

    public void movePlayer(EntityPlayer entityplayer) {
        int i = MathHelper.floor(entityplayer.locX) >> 4;
        int j = MathHelper.floor(entityplayer.locZ) >> 4;
        double d0 = entityplayer.d - entityplayer.locX;
        double d1 = entityplayer.e - entityplayer.locZ;

        if ((d0 * d0 + d1 * d1) >= 64.0D) {
            int k = MathHelper.floor(entityplayer.d) >> 4;
            int l = MathHelper.floor(entityplayer.e) >> 4;
            int i1 = entityplayer.viewDistance; // PaperSpigot - Player view distance API
            int j1 = i - k;
            int k1 = j - l;
            List<ChunkCoordIntPair> chunksToLoad = new ArrayList<>(); // CraftBukkit

            if (j1 != 0 || k1 != 0) {
                for (int l1 = i - i1; l1 <= i + i1; ++l1) {
                    for (int i2 = j - i1; i2 <= j + i1; ++i2) {
                        if (!this.a(l1, i2, k, l, i1)) {
                            chunksToLoad.add(new ChunkCoordIntPair(l1, i2)); // CraftBukkit
                        }

                        if (!this.a(l1 - j1, i2 - k1, i, j, i1)) {
                            PlayerChunk playerchunkmap_playerchunk = this.a(l1 - j1, i2 - k1, false);

                            if (playerchunkmap_playerchunk != null) {
                                playerchunkmap_playerchunk.b(entityplayer);
                            }
                        }
                    }
                }

                this.b(entityplayer);
                entityplayer.d = entityplayer.locX;
                entityplayer.e = entityplayer.locZ;

                // CraftBukkit start - send nearest chunks first
                chunksToLoad.sort(new ChunkCoordComparator(entityplayer));
                for (ChunkCoordIntPair pair : chunksToLoad) {
                    this.a(pair.x, pair.z, true).a(entityplayer);
                }

                if (j1 > 1 || j1 < -1 || k1 > 1 || k1 < -1) {
                    entityplayer.chunkCoordIntPairQueue.sort(new ChunkCoordComparator(entityplayer));
                }
                // CraftBukkit end
            }
        }
    }

    public boolean a(EntityPlayer entityplayer, int i, int j) {
        PlayerChunk playerchunkmap_playerchunk = this.a(i, j, false);

        return playerchunkmap_playerchunk != null && playerchunkmap_playerchunk.b.contains(entityplayer) && !entityplayer.chunkCoordIntPairQueue.contains(playerchunkmap_playerchunk.location);
    }

    public void a(int i) {
        i = MathHelper.clamp(i, 3, 32);
        if (i != this.g) {
            int j = i - this.g;
            ArrayList<EntityPlayer> arraylist = Lists.newArrayList(this.managedPlayers);

            for (EntityPlayer entityplayer : arraylist) {
                int k = (int) entityplayer.locX >> 4;
                int l = (int) entityplayer.locZ >> 4;
                int i1;
                int j1;

                if (j > 0) {
                    for (i1 = k - i; i1 <= k + i; ++i1) {
                        for (j1 = l - i; j1 <= l + i; ++j1) {
                            PlayerChunk playerchunkmap_playerchunk = this.a(i1, j1, true);

                            if (!playerchunkmap_playerchunk.b.contains(entityplayer)) {
                                playerchunkmap_playerchunk.a(entityplayer);
                            }
                        }
                    }
                } else {
                    for (i1 = k - this.g; i1 <= k + this.g; ++i1) {
                        for (j1 = l - this.g; j1 <= l + this.g; ++j1) {
                            if (!this.a(i1, j1, k, l, i)) {
                                this.a(i1, j1, true).b(entityplayer);
                            }
                        }
                    }
                }
            }

            this.g = i;
        }
    }
    // PaperSpigot end

    // PaperSpigot start - Player view distance API
    public void updateViewDistance(EntityPlayer player, int viewDistance) {
        viewDistance = MathHelper.clamp(viewDistance, 3, 32);
        if (viewDistance != player.viewDistance) {
            int cx = (int) player.locX >> 4;
            int cz = (int) player.locZ >> 4;

            if (viewDistance - player.viewDistance > 0) {
                for (int x = cx - viewDistance; x <= cx + viewDistance; ++x) {
                    for (int z = cz - viewDistance; z <= cz + viewDistance; ++z) {
                        PlayerChunk playerchunkmap_playerchunk = this.a(x, z, true);

                        if (!playerchunkmap_playerchunk.b.contains(player)) {
                            playerchunkmap_playerchunk.a(player);
                        }
                    }
                }
            } else {
                for (int x = cx - player.viewDistance; x <= cx + player.viewDistance; ++x) {
                    for (int z = cz - player.viewDistance; z <= cz + player.viewDistance; ++z) {
                        if (!this.a(x, z, cx, cz, viewDistance)) {
                            this.a(x, z, true).b(player);
                        }
                    }
                }
            }

            player.viewDistance = viewDistance;
        }
    }

    // CraftBukkit start - Sorter to load nearby chunks first
    private static class ChunkCoordComparator implements java.util.Comparator<ChunkCoordIntPair> {
        private final int x;
        private final int z;

        public ChunkCoordComparator(EntityPlayer entityplayer) {
            x = MathHelper.floor(entityplayer.locX) >> 4;
            z = MathHelper.floor(entityplayer.locZ) >> 4;
        }

        public int compare(ChunkCoordIntPair a, ChunkCoordIntPair b) {
            if (a.equals(b)) {
                return 0;
            }

            // Subtract current position to set center point
            int ax = a.x - this.x;
            int az = a.z - this.z;
            int bx = b.x - this.x;
            int bz = b.z - this.z;

            int result = ((ax - bx) * (ax + bx)) + ((az - bz) * (az + bz));
            if (result != 0) {
                return result;
            }

            if (ax < 0) {
                if (bx < 0) {
                    return bz - az;
                } else {
                    return -1;
                }
            } else {
                if (bx < 0) {
                    return 1;
                } else {
                    return az - bz;
                }
            }
        }
    }

    class PlayerChunk {

        private final List<EntityPlayer> b = new ObjectMapList<>(EntityPlayer.class); // Azurite - faster contains and removes
        private final ChunkCoordIntPair location;
        // CraftBukkit start - add fields
        private final Map<Integer, Runnable> players = new Int2ObjectOpenHashMap<>(); // Azurite
        private final short[] dirtyBlocks = new short[64];
        private int dirtyCount;
        private int f;
        private long g;
        private boolean loaded = false;
        private final Runnable loadedRunnable = () -> loaded = true;
        // CraftBukkit end

        public void resend() {
            if (this.dirtyCount == 0)
                (PlayerChunkMap.this.a().getPlayerChunkMap()).e.add(this);
            this.dirtyCount = 64;
            this.f = 65535;
        }

        public PlayerChunk(int i, int j) {
            this.location = new ChunkCoordIntPair(i, j);
            PlayerChunkMap.this.a().chunkProviderServer.getChunkAt(i, j, loadedRunnable); // CraftBukkit
        }

        public void a(final EntityPlayer entityplayer) { // CraftBukkit - added final to argument
            if (this.b.contains(entityplayer)) {
                PlayerChunkMap.a.debug("Failed to add player. {} already is in chunk {}, {}", entityplayer, this.location.x, this.location.z);
            } else {
                if (this.b.isEmpty()) {
                    this.g = PlayerChunkMap.this.world.getTime();
                }

                this.b.add(entityplayer);
                // CraftBukkit start - use async chunk io
                Runnable playerRunnable = null;
                if (this.loaded) {
                    entityplayer.chunkCoordIntPairQueue.add(this.location);
                } else {
                    playerRunnable = () -> entityplayer.chunkCoordIntPairQueue.add(location);
                    PlayerChunkMap.this.a().chunkProviderServer.getChunkAt(this.location.x, this.location.z, playerRunnable);
                }

                this.players.put(entityplayer.getId(), playerRunnable);
                // CraftBukkit end
            }
        }

        public void b(EntityPlayer entityplayer) {
            if (this.b.contains(entityplayer)) {
                // CraftBukkit start - If we haven't loaded yet don't load the chunk just so we can clean it up
                if (!this.loaded) {
                    ChunkIOExecutor.dropQueuedChunkLoad(PlayerChunkMap.this.a(), this.location.x, this.location.z, this.players.get(entityplayer.getId()));
                    this.b.remove(entityplayer);
                    this.players.remove(entityplayer.getId());

                    if (this.b.isEmpty()) {
                        ChunkIOExecutor.dropQueuedChunkLoad(PlayerChunkMap.this.a(), this.location.x, this.location.z, this.loadedRunnable);
                        PlayerChunkMap.this.d.remove(this.location.x + 2147483647L | this.location.z + 2147483647L << 32);
                        // PlayerChunkMap.this.f.remove(this);
                    }

                    return;
                }
                // CraftBukkit end
                Chunk chunk = world.getChunkAt(this.location.x, this.location.z);

                if (chunk.isReady() && !entityplayer.playerConnection.processedDisconnect) { // Azurite - no need to send unload packets when the player is disconnecting
                    entityplayer.playerConnection.sendPacket(new PacketPlayOutMapChunk(chunk)); // Azurite - custom constructor for chunk unload packet
                }

                this.players.remove(entityplayer.getId()); // CraftBukkit
                this.b.remove(entityplayer);
                entityplayer.chunkCoordIntPairQueue.remove(this.location);
                if (this.b.isEmpty()) {

                    this.a(chunk);
                    PlayerChunkMap.this.d.remove(location.x + 2147483647L | this.location.z + 2147483647L << 32);
                    // PlayerChunkMap.this.f.remove(this);
                    if (this.dirtyCount > 0) {
                        e.remove(this);
                    }

                    PlayerChunkMap.this.a().chunkProviderServer.queueUnload(this.location.x, this.location.z);
                }

            }
        }

        public void a() {
            this.a(world.getChunkAt(this.location.x, this.location.z));
        }

        private void a(Chunk chunk) {
            chunk.c(chunk.w() + world.getTime() - this.g);
            this.g = world.getTime();
        }

        public void a(int x, int y, int z) {
            if (this.dirtyCount == 0) {
                e.add(this);
            }

            this.f |= 1 << (y >> 4);
            if (this.dirtyCount < 64) {
                short encodedPos = (short) (x << 12 | z << 8 | y);

                for (int l = 0; l < this.dirtyCount; ++l) {
                    if (this.dirtyBlocks[l] == encodedPos) {
                        return;
                    }
                }

                this.dirtyBlocks[this.dirtyCount++] = encodedPos;
            }

        }

        public void a(Packet<?> packet) {
            for (EntityPlayer entityplayer : b) {
                if (!entityplayer.chunkCoordIntPairQueue.contains(location)) {
                    entityplayer.playerConnection.sendPacket(packet);
                }
            }
        }

        public void b() {
            if (this.dirtyCount != 0) {
                if (this.dirtyCount == 1) {
                    short dirtyBlock = dirtyBlocks[0];

                    int i = (dirtyBlock >> 12 & 0xF) + this.location.x * 16;
                    int j = dirtyBlock & 0xFF;
                    int k = (dirtyBlock >> 8 & 0xF) + this.location.z * 16;
                    BlockPosition pos = new BlockPosition(i, j, k);

                    // Vortex - Once block getting instead of 3
                    Chunk chunk = world.getChunkAtWorldCoords(i, k);
                    IBlockData iblockdata = world.getType(chunk, i, j, k, true);
                    Block block = iblockdata.getBlock();

                    a(new PacketPlayOutBlockChange(pos, iblockdata));

                    if (block.isTileEntity()) {
                        a(world.getTileEntity(chunk, pos, block));
                    }
                } else {

                    if (this.dirtyCount == 64) {
                        int i = this.location.x * 16;
                        int j = this.location.z * 16;

                        // Azurite - only send chunk if it has to be sent
                        PacketPlayOutMapChunk packet = null;
                        for (EntityPlayer entityplayer : b) {
                            if (!entityplayer.chunkCoordIntPairQueue.contains(location)) {
                                if (packet == null) {
                                    packet = new PacketPlayOutMapChunk(world.getChunkAt(this.location.x, this.location.z), false, this.f);
                                }

                                entityplayer.sendPacket(packet);
                            }
                        }

                        for (int k = 0; k < 16; ++k) {
                            if ((this.f & 1 << k) != 0) {
                                int l = k << 4;
                                List<TileEntity> list = world.getTileEntities(i, l, j, i + 16, l + 16, j + 16);

                                for (TileEntity tileEntity : list) {
                                    this.a(tileEntity);
                                }
                            }
                        }
                    } else {
                        this.a(new PacketPlayOutMultiBlockChange(this.dirtyCount, this.dirtyBlocks, PlayerChunkMap.this.world.getChunkAt(this.location.x, this.location.z)));

                        for (int i = 0; i < this.dirtyCount; ++i) {
                            short dirtyBlock = dirtyBlocks[i];

                            int j = (dirtyBlock >> 12 & 0xF) + location.x * 16;
                            int k = dirtyBlock & 0xFF;
                            int l = (dirtyBlock >> 8 & 0xF) + location.z * 16;

                            Chunk chunk = world.getChunkAtWorldCoords(j, l);
                            Block block = world.getType(chunk, j, k, l, true).getBlock();
                            if (block.isTileEntity()) {
                                a(world.getTileEntity(chunk, new BlockPosition(j, k, l), block));
                            }
                        }
                    }
                }

                this.dirtyCount = 0;
                this.f = 0;
            }
        }

        private void a(TileEntity tileentity) {
            if (tileentity != null) {
                Packet<?> packet = tileentity.getUpdatePacket();
                if (packet != null) {
                    this.a(packet);
                }
            }
        }
    }

    public void resend(int x, int z) {
        PlayerChunk chunk = a(x, z, false);
        if (chunk != null)
            chunk.resend();
    }
    // CraftBukkit end
}
