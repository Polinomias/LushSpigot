package net.minecraft.server;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import com.eatthepath.uuid.FastUUID;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.autosave.AutoSave;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.optimizations.ModernHopperOptimizations;
import dev.azurite.spigot.tickloop.AzuriteTickloop;
import dev.azurite.spigot.utils.CachedSizeConcurrentLinkedQueue;
import joptsimple.OptionSet;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;
import org.bukkit.event.server.ServerShutdownEvent;

import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
// CraftBukkit end

public abstract class MinecraftServer implements ICommandListener, IAsyncTaskHandler {

    public static boolean HAS_PROTOCOL_SUPPORT = false;
    public final MethodProfiler methodProfiler = new MethodProfiler();
    public static final Logger LOGGER = LogManager.getLogger();
    public static final File a = new File("usercache.json");
    private static MinecraftServer l;
    protected final ICommandHandler b;
    protected final Random s = new Random();
    protected final Proxy e;
    // beanes - make tasks no longer use FutureTask, if a plugin is dependent on it we can write it in another queue
    public final Queue<Runnable> tasks = new ConcurrentLinkedQueue<>(); // Spigot, PAIL: Rename
    public final Queue<Runnable> loginTasks = new ConcurrentLinkedQueue<>(); // Spigot, PAIL: Rename
    private final List<IUpdatePlayerListBox> p = Lists.newArrayList();
    private final ServerConnection q; // Spigot
    public final ServerPing r = new ServerPing();
    private final YggdrasilAuthenticationService V;
    private final MinecraftSessionService W;
    private final GameProfileRepository Y;
    private final UserCache Z;
    private final Object stopLock = new Object();
    public final Queue<Runnable> processQueue = new ConcurrentLinkedQueue<Runnable>() {
        @Override
        public boolean add(Runnable runnable) {
            postToMainThreadRunnable(runnable);
            return true;
        }
    };
    public Convertable convertable;
    public File universe;
    public WorldServer[] worldServer;
    public String f;
    public int g;
    public long[][] i;
    // CraftBukkit start
    public List<WorldServer> worlds = new ArrayList<>();
    public org.bukkit.craftbukkit.CraftServer server;
    public OptionSet options;
    public org.bukkit.command.ConsoleCommandSender console;
    public org.bukkit.command.RemoteConsoleCommandSender remoteConsole;
    public int autosavePeriod;
    public double[] recentTps = new double[3]; // PaperSpigot - Fine have your darn compat with bad plugins
    private String serverIp;
    private int u = -1;
    private PlayerList v;
    private boolean isRunning = true;
    public boolean isStopped;
    private int ticks;
    private boolean spawnAnimals = true;
    private boolean spawnNPCs;
    private boolean pvpMode;
    // CraftBukkit end
    private boolean allowFlight;
    private String motd;
    private int G = 0;
    private KeyPair H;
    // CraftBukkit end
    private String I;
    private String J;
    private boolean demoMode;
    private boolean N;
    private String O = "";
    private String P = "";
    private boolean U;
    public Thread primaryThread;
    public Thread serverThread;
    public long ab = az();
    // CraftBukkit start
    private boolean hasStopped = false;
    private final AutoSave autoSaveManager;

    public MinecraftServer(OptionSet options, Proxy proxy, File file1) {
        q = new ServerConnection(this);
        io.netty.util.ResourceLeakDetector.setEnabled(false); // Spigot - disable
        this.e = proxy;
        MinecraftServer.l = this;

        this.Z = new UserCache(this, file1);
        this.autoSaveManager = new AutoSave();
        // Azurite - async chunk cache
        this.Z.saveUserCache(AzuriteConfig.asyncUserCacheSave.getValue());
        this.b = this.h();
        // this.convertable = new WorldLoaderServer(file); // CraftBukkit - moved to DedicatedServer.init
        this.V = new YggdrasilAuthenticationService(proxy, FastUUID.toString(UUID.randomUUID()));
        this.W = this.V.createMinecraftSessionService();
        this.Y = this.V.createProfileRepository();

        // CraftBukkit start
        this.options = options;

        Runtime.getRuntime().addShutdownHook(new org.bukkit.craftbukkit.util.ServerShutdownThread(this));
        primaryThread = serverThread = new Thread(new AzuriteTickloop(this), "Server thread");
        primaryThread.setPriority(Thread.MAX_PRIORITY);
        primaryThread.start();
    }

    public static void main(final OptionSet options) { // CraftBukkit - replaces main(String[] astring)
        DispenserRegistry.c();

        try {
            DedicatedServer dedicatedserver = new DedicatedServer(options);

            if (options.has("port")) {
                int port = (Integer) options.valueOf("port");
                if (port > 0) {
                    dedicatedserver.setPort(port);
                }
            }

            if (options.has("universe")) {
                dedicatedserver.universe = (File) options.valueOf("universe");
            }

            if (options.has("world")) {
                dedicatedserver.setWorld((String) options.valueOf("world"));
            }

            // CraftBukkit end
        } catch (Exception exception) {
            MinecraftServer.LOGGER.fatal("Failed to start the minecraft server", exception);
        }
    }

    public static MinecraftServer getServer() {
        return MinecraftServer.l;
    }

    public static long az() {
        return System.currentTimeMillis();
    }

    public abstract PropertyManager getPropertyManager();

    protected CommandDispatcher h() {
        return new CommandDispatcher();
    }
    // CraftBukkit end

    public abstract boolean init() throws IOException;

    protected void a(String s) {
        if (this.getConvertable().isConvertable(s)) {
            MinecraftServer.LOGGER.info("Converting map!");
            this.getConvertable().convert(s, new IProgressUpdate() {
                private long b = System.currentTimeMillis();

                public void a(String s) {
                }

                public void a(int i) {
                    if (System.currentTimeMillis() - this.b >= 1000L) {
                        this.b = System.currentTimeMillis();
                        MinecraftServer.LOGGER.info("Converting... " + i + "%");
                    }

                }

                public void c(String s) {
                }
            });
        }

    }

    protected synchronized void b(String s) {
    }

    protected void a(String s, String s1, long i, WorldType worldtype, String s2) {
        // SWM start
        WorldServer[] defaultWorlds = (WorldServer[]) com.grinderwolf.swm.clsm.ClassModifier.getDefaultWorlds();
        if (defaultWorlds != null) {
            System.out.println("Overriding default worlds");
            this.a(s);
            this.worldServer = new WorldServer[3];

            for (int index = 0; index < 3; index++) {
                if (index == 1 && !getAllowNether()) {
                    continue;
                }

                if (index == 2 && !server.getAllowEnd()) {
                    continue;
                }

                WorldServer world = defaultWorlds[index];
                int dimension = (index == 1 ? -1 : (index == 2 ? 1 : 0));

                WorldSettings worldSettings = new WorldSettings(i, this.getGamemode(), this.getGenerateStructures(), this.isHardcore(), worldtype);
                java.lang.String worldTypeString = org.bukkit.World.Environment.getEnvironment(dimension).toString().toLowerCase();
                java.lang.String name;

                if (dimension == 0) {
                    name = s;
                } else {
                    name = s + "_" + worldTypeString;
                }

                if (world == null) {
                    worldSettings.setGeneratorSettings(s2);
                }

                if (index == 0) {
                    if (world == null) {
                        IDataManager nbtStorage = new ServerNBTManager(server.getWorldContainer(), s1, true);
                        WorldData worldData = nbtStorage.getWorldData();

                        if (worldData == null) {
                            worldData = new WorldData(worldSettings, s1);
                        }

                        worldData.checkName(s1);
                        world = (WorldServer) new WorldServer(this, nbtStorage, worldData, dimension, null, org.bukkit.World.Environment.getEnvironment(dimension), this.server.getGenerator(name), true).b();
                        world.a(worldSettings);
                    } else {
                        org.spigotmc.SpigotConfig.disableStatSaving = true;
                    }

                    this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, world.getScoreboard());
                } else if (world == null) {
                    IDataManager nbtStorage = new ServerNBTManager(server.getWorldContainer(), name, true);
                    WorldData worldData = nbtStorage.getWorldData();

                    if (worldData == null) {
                        worldData = new WorldData(worldSettings, name);
                    }

                    worldData.checkName(name);
                    world = (WorldServer) new SecondaryWorldServer(this, nbtStorage, dimension, this.worlds.get(0), null, worldData, org.bukkit.World.Environment.getEnvironment(dimension), this.server.getGenerator(name)).b();
                }

                this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(world.getWorld()));

                if (defaultWorlds[index] == null) {
                    world.addIWorldAccess(new WorldManager(this, world));
                }

                if (!this.T()) {
                    world.getWorldData().setGameType(this.getGamemode());
                }

                this.worlds.add(world);
                this.getPlayerList().setPlayerFileData(this.worlds.toArray(new WorldServer[this.worlds.size()]));
            }

            this.a(this.getDifficulty());
            this.k();

            return;
        }
        // SWM end

        this.a(s);
        this.worldServer = new WorldServer[3];

        int worldCount = 3;

        for (int j = 0; j < worldCount; ++j) {
            WorldServer world;
            byte dimension = 0;

            if (j == 1) {
                if (getAllowNether()) {
                    dimension = -1;
                } else {
                    continue;
                }
            }

            if (j == 2) {
                if (server.getAllowEnd()) {
                    dimension = 1;
                } else {
                    continue;
                }
            }

            String worldType = org.bukkit.World.Environment.getEnvironment(dimension).toString().toLowerCase();
            String name = (dimension == 0) ? s : s + "_" + worldType;

            org.bukkit.generator.ChunkGenerator gen = this.server.getGenerator(name);
            WorldSettings worldsettings = new WorldSettings(i, this.getGamemode(), this.getGenerateStructures(),
                    this.isHardcore(), worldtype);
            worldsettings.setGeneratorSettings(s2);

            if (j == 0) {
                IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), s1, true);
                WorldData worlddata = idatamanager.getWorldData();
                if (worlddata == null) {
                    worlddata = new WorldData(worldsettings, s1);
                }
                worlddata.checkName(s1); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to
                // take the last loaded world as respawn (in this case the end)
                world = (WorldServer) (new WorldServer(this, idatamanager, worlddata, dimension, getServer().methodProfiler,
                        org.bukkit.World.Environment.getEnvironment(dimension), gen, true)).b();
                world.a(worldsettings);
                this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this,
                        world.getScoreboard());
            } else {
                String dim = "DIM" + dimension;

                File newWorld = new File(new File(name), dim);
                File oldWorld = new File(new File(s), dim);

                if ((!newWorld.isDirectory()) && (oldWorld.isDirectory())) {
                    MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder required ----");
                    MinecraftServer.LOGGER.info(
                            "Unfortunately due to the way that Minecraft implemented multiworld support in 1.6, Bukkit requires that you move your "
                                    + worldType + " folder to a new location in order to operate correctly.");
                    MinecraftServer.LOGGER.info(
                            "We will move this folder for you, but it will mean that you need to move it back should you wish to stop using Bukkit in the future.");
                    MinecraftServer.LOGGER.info("Attempting to move " + oldWorld + " to " + newWorld + "...");

                    if (newWorld.exists()) {
                        MinecraftServer.LOGGER.warn("A file or folder already exists at " + newWorld + "!");
                        MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder failed ----");
                    } else if (newWorld.getParentFile().mkdirs()) {
                        if (oldWorld.renameTo(newWorld)) {
                            MinecraftServer.LOGGER.info("Success! To restore " + worldType
                                    + " in the future, simply move " + newWorld + " to " + oldWorld);
                            // Migrate world data too.
                            try {
                                com.google.common.io.Files.copy(new File(new File(s), "level.dat"),
                                        new File(new File(name), "level.dat"));
                            } catch (IOException exception) {
                                MinecraftServer.LOGGER.warn("Unable to migrate world data.");
                            }
                            MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder complete ----");
                        } else {
                            MinecraftServer.LOGGER.warn("Could not move folder " + oldWorld + " to " + newWorld + "!");
                            MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder failed ----");
                        }
                    } else {
                        MinecraftServer.LOGGER.warn("Could not create path for " + newWorld + "!");
                        MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder failed ----");
                    }
                }

                IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), name, true);
                // world =, b0 to dimension, s1 to name, added Environment and gen
                WorldData worlddata = idatamanager.getWorldData();
                if (worlddata == null) {
                    worlddata = new WorldData(worldsettings, name);
                }
                worlddata.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to
                // take the last loaded world as respawn (in this case the end)
                world = (WorldServer) new SecondaryWorldServer(this, idatamanager, dimension, this.worlds.get(0),
                        null, worlddata, org.bukkit.World.Environment.getEnvironment(dimension), gen)
                        .b();
            }

            this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(world.getWorld()));

            world.addIWorldAccess(new WorldManager(this, world));
            world.getWorldData().setGameType(this.getGamemode());

            worlds.add(world);
            getPlayerList().setPlayerFileData(worlds.toArray(new WorldServer[0]));
        }

        // CraftBukkit end
        this.a(this.getDifficulty());
        this.k();
    }

    protected void k() {
        // CraftBukkit start - fire WorldLoadEvent and handle whether or not to keep the
        // spawn in memory
        int i;

        for (WorldServer worldserver : worlds) {
            if (!worldserver.getWorld().getKeepSpawnInMemory()) {
                continue;
            }

            ModernHopperOptimizations.skipHopperEvents = org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0;

            BlockPosition blockposition = worldserver.getSpawn();
            long j = az();
            i = 0;

            for (int k = -192; k <= 192 && isRunning(); k += 16) {
                for (int l = -192; l <= 192 && isRunning(); l += 16) {
                    long i1 = az();

                    if (i1 - j > 1000L) {
                        this.a_("Preparing spawn area", i * 100 / 625);
                        j = i1;
                    }

                    ++i;
                    worldserver.chunkProviderServer.getChunkAt(blockposition.getX() + k >> 4, blockposition.getZ() + l >> 4, () -> {
                    });
                }
            }
        }

        for (WorldServer world : this.worlds) {
            this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldLoadEvent(world.getWorld()));
        }
        // CraftBukkit end
        this.s();
    }

    protected void a(String s, IDataManager idatamanager) {
        File file = new File(idatamanager.getDirectory(), "resources.zip");

        if (file.isFile()) {
            this.setResourcePack("level://" + s + "/" + file.getName(), "");
        }

    }

    public abstract boolean getGenerateStructures();

    public abstract WorldSettings.EnumGamemode getGamemode();

    public void setGamemode(WorldSettings.EnumGamemode worldsettings_enumgamemode) {
        // CraftBukkit start
        for (int i = 0; i < this.worlds.size(); ++i) {
            getServer().worlds.get(i).getWorldData().setGameType(worldsettings_enumgamemode);
        }

    }

    public abstract EnumDifficulty getDifficulty();

    public abstract boolean isHardcore();

    public abstract int p();

    public abstract boolean q();

    public abstract boolean r();
    // PaperSpigot End

    protected void a_(String s, int i) {
        this.f = s;
        this.g = i;
        MinecraftServer.LOGGER.info("{}: {}%", s, i);
    }

    protected void s() {
        this.f = null;
        this.g = 0;

        this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD); // CraftBukkit
    }

    protected void saveChunks(boolean flag) throws ExceptionWorldConflict { // CraftBukkit - added throws
        if (!this.N) {

            // CraftBukkit start
            for (WorldServer worldserver : worlds) {
                // CraftBukkit end

                if (worldserver != null) {
                    if (!flag) {
                        MinecraftServer.LOGGER.info("Saving chunks for level '{}'/{}", worldserver.getWorldData().getName(), worldserver.worldProvider.getName());
                    }

                    try {
                        worldserver.save(true, null);
                        worldserver.saveLevel(); // CraftBukkit
                    } catch (ExceptionWorldConflict exceptionworldconflict) {
                        MinecraftServer.LOGGER.warn(exceptionworldconflict.getMessage());
                    }
                }
            }
        }
    }

    public void stop() throws ExceptionWorldConflict { // CraftBukkit - added throws
        // CraftBukkit start - prevent double stopping on multiple threads
        synchronized (stopLock) {
            if (hasStopped) return;
            hasStopped = true;
        }
        // CraftBukkit end
        if (!this.N) {
            this.server.getPluginManager().callEvent(new ServerShutdownEvent(this.server));
            MinecraftServer.LOGGER.info("Stopping server");

            // CraftBukkit start
            if (this.server != null) {
                this.server.disablePlugins();
            }
            // CraftBukkit end
            if (this.aq() != null) {
                this.aq().b();
            }

            Azurite.getInstance().shutdown(); // Shutdown before saves so files queued are ran sync

            if (v != null) {
                MinecraftServer.LOGGER.info("Saving players");
                v.savePlayers();
                v.u();
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ignored) {
                } // CraftBukkit - SPIGOT-625 - give server at least a chance to send packets
            }

            if (this.worldServer != null) {
                MinecraftServer.LOGGER.info("Saving worlds");
                saveChunks(false);
            }

            // Spigot start
            if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                LOGGER.info("Saving usercache.json");
                this.Z.c();
            }
            //Spigot end
        }
    }

    public String getServerIp() {
        return this.serverIp;
    }

    public void c(String s) {
        this.serverIp = s;
    }

    public boolean isRunning() {
        return this.isRunning;
    }

    public void safeShutdown() {
        this.isRunning = false;
    }

    public File y() {
        return new File(".");
    }

    // PaperSpigot start - Further improve tick loop
    public static long currentTickLong = 0L; // Paper
    public static int currentTick = 0;
    private static final int SAMPLE_INTERVAL = 20; // Paper
    private static final java.math.BigDecimal TPS_BASE = new java.math.BigDecimal("1E9").multiply(new java.math.BigDecimal(SAMPLE_INTERVAL));
    public static final int TPS = 20;
    private static final long SEC_IN_NANO = 1000000000;
    public static final int TICK_TIME = 1000000000 / 20;
    public long lastTick = 0;
    public final RollingAverage tps1 = new RollingAverage(1);
    public final RollingAverage tps5 = new RollingAverage(60 * 5);
    public final RollingAverage tps15 = new RollingAverage(60 * 15);
    public long tickSection;

    public void subTick() {
        // Process all incoming packets (+ some main thread tasks)
        if (AzuriteConfig.processPacketsInBetweenTicks.getValue()) {
            this.processTasks();
        }

        // Flush world changes in between ticks
        if (AzuriteConfig.flushWorldChangesInBetweenTicks.getValue()) {
            for (WorldServer worldserver : worlds) {
                worldserver.flushWorldChanges();
            }
        }
    }

    public void processTasks() {
        // Process all tasks
        Runnable runnable;
        while ((runnable = tasks.poll()) != null)
            runnable.run();
    }

    public void processLoginTasks() {
        // Process all tasks
        Runnable loginRunnable;
        while ((loginRunnable = loginTasks.poll()) != null)
            loginRunnable.run();
    }

    public void startTick() {
        new ServerTickStartEvent(ticks + 1).callEvent();
        ++this.ticks;
    }

    public void endTick() {
        long endTime = System.nanoTime();
        long remaining = (TICK_TIME - (endTime - lastTick));
        new ServerTickEndEvent(ticks, ((double) (endTime - lastTick) / 1000000D), remaining).callEvent();
    }

    public void crash(Throwable throwable) {
        MinecraftServer.LOGGER.error("Encountered an unexpected exception", throwable);
        // Spigot Start
        if (throwable.getCause() != null) {
            MinecraftServer.LOGGER.error("\tCause of unexpected exception was", throwable.getCause());
        }
        // Spigot End
        CrashReport crashreport;

        if (throwable instanceof ReportedException) {
            crashreport = this.b(((ReportedException) throwable).a());
        } else {
            crashreport = this.b(new CrashReport("Exception in server tick loop", throwable));
        }

        File file = new File(new File(this.y(), "crash-reports"), "crash-" + (new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss")).format(new Date()) + "-server.txt");

        if (crashreport.a(file)) {
            MinecraftServer.LOGGER.error("This crash report has been saved to: {}", file.getAbsolutePath());
        } else {
            MinecraftServer.LOGGER.error("We were unable to save this crash report to disk.");
        }

        this.a(crashreport);
    }

    public void a(CrashReport crashreport) {
    }

    public void z() {
    }

    public void A() throws ExceptionWorldConflict { // CraftBukkit - added throws
        long curTime = System.nanoTime();
        this.lastTick = curTime;

        ++MinecraftServer.currentTickLong; // Paper
        if (++MinecraftServer.currentTick % MinecraftServer.SAMPLE_INTERVAL == 0) {
            final long diff = curTime - tickSection;
            java.math.BigDecimal currentTps = TPS_BASE.divide(new java.math.BigDecimal(diff), 30, java.math.RoundingMode.HALF_UP);
            tps1.add(currentTps, diff);
            tps5.add(currentTps, diff);
            tps15.add(currentTps, diff);
            // Backwards compat with bad plugins
            this.recentTps[0] = tps1.getAverage();
            this.recentTps[1] = tps5.getAverage();
            this.recentTps[2] = tps15.getAverage();
            // Paper end
            tickSection = curTime;
        }

        B();

        if (AzuriteConfig.autoSaveInIncrements.getValue()) {
            if (this.autoSaveManager.isActive()) {
                server.playerCommandState = true;
                this.autoSaveManager.execute();
                server.playerCommandState = false;

            } else if ((this.autosavePeriod > 0) && ((this.ticks % this.autosavePeriod) == 0)) { // CraftBukkit
                this.autoSaveManager.reset();
                for (WorldServer worldserver : worlds) {
                    this.autoSaveManager.queueWorld(worldserver);
                }
                this.autoSaveManager.start();
            }
        } else {
            if (autosavePeriod > 0 && ticks % autosavePeriod == 0) { // CraftBukkit
                v.savePlayers();
                // Spigot Start
                // We replace this with saving each individual world as this.saveChunks(...) is
                // broken,
                // and causes the main thread to sleep for random amounts of time depending on
                // chunk activity
                // Also pass flag to only save modified chunks
                server.playerCommandState = true;
                for (World world : worlds) {
                    world.getWorld().save(false);
                }
                server.playerCommandState = false;
                // this.saveChunks(true);
                // Spigot End
            }
        }

        org.spigotmc.WatchdogThread.tick(); // Spigot
    }

    public void B() {
        aq().c();
        server.getScheduler().mainThreadHeartbeat(ticks);
        ChunkIOExecutor.tick();
        Azurite.getInstance().getMenuManager().tick(); // Azurite - Updating menus

        // PandaSpigot start - optimize time updates
        for (final WorldServer world : this.worlds) {
            final boolean doDaylight = world.getGameRules().getBoolean("doDaylightCycle");
            final long dayTime = world.getDayTime();
            long worldTime = world.getTime();
            final PacketPlayOutUpdateTime worldPacket = new PacketPlayOutUpdateTime(worldTime, dayTime, doDaylight);
            for (EntityHuman entityhuman : world.players) {
                if (!(entityhuman instanceof EntityPlayer) || (this.ticks + entityhuman.getId()) % 20 != 0) {
                    continue;
                }
                EntityPlayer entityplayer = (EntityPlayer) entityhuman;
                long playerTime = entityplayer.getPlayerTime();

                // Beanes - don't send time updates if day light cycle is off and it's the same time as last time (haha funny word joke!)
                if (entityplayer.lastSentPlayerTime == playerTime && !doDaylight) {
                    continue;
                }

                PacketPlayOutUpdateTime packet = (playerTime == dayTime) ? worldPacket : new PacketPlayOutUpdateTime(worldTime, playerTime, doDaylight);
                entityplayer.playerConnection.sendPacket(packet); // Add support for per player time
                entityplayer.lastSentPlayerTime = playerTime;
            }
        }
        // PandaSpigot end

        for (WorldServer worldserver : worlds) {
            // Azurite - check world session every 5 seconds
            if (MinecraftServer.currentTick % (20 * 5) == 0) {
                try {
                    worldserver.checkSession();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }

            CrashReport crashreport;

            try {
                worldserver.doTick();
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    crashreport = CrashReport.a(e, "Exception ticking world");
                } catch (Throwable t) {
                    throw new RuntimeException("Error generating crash report", t);
                }
                worldserver.a(crashreport);
                throw new ReportedException(crashreport);
            }

            try {
                worldserver.tickEntities();
            } catch (Throwable throwable1) {
                try {
                    crashreport = CrashReport.a(throwable1,
                            "Exception ticking world entities [World Name: " + worldserver.getWorld().getName()
                                    + ", IWorldAccess Size: " + worldserver.u.size() + ", Entities: "
                                    + worldserver.entityList.size() + "]");
                } catch (Throwable t) {
                    throw new RuntimeException("Error generating crash report", t);
                }
                worldserver.a(crashreport);
                throw new ReportedException(crashreport);
            }

            if (this.getPlayerList().getPlayerCount() != 0) { // Tuinity
                worldserver.tracker.updatePlayers();

                for (EntityHuman human : worldserver.players) {
                    if (human instanceof EntityPlayer) {
                        EntityPlayer player = (EntityPlayer) human;
                        player.playerConnection.networkManager.flushAndWriteCurrentQueue();
                    }
                }
            }

            worldserver.explosionDensityCache.clear();
            worldserver.movementCache.clear();
        }

        if (AzuriteConfig.tickPlayerLatency.getValue()) {
            v.tick();
        }

        for (int i = 0; i < this.p.size(); ++i) {
            p.get(i).c();
        }
    }

    public boolean getAllowNether() {
        return true;
    }

    public void a(IUpdatePlayerListBox iupdateplayerlistbox) {
        this.p.add(iupdateplayerlistbox);
    }

    public void C() {
    }

    public File d(String s) {
        return new File(this.y(), s);
    }

    public void info(String s) {
        MinecraftServer.LOGGER.info(s);
    }

    public void warning(String s) {
        MinecraftServer.LOGGER.warn(s);
    }

    public WorldServer getWorldServer(int i) {
        // CraftBukkit start
        for (WorldServer world : worlds) {
            if (world.dimension == i) {
                return world;
            }
        }
        return worlds.get(0);
        // CraftBukkit end
    }

    public String E() {
        return this.serverIp;
    }

    public int F() {
        return this.u;
    }

    public String G() {
        return this.motd;
    }

    public String getVersion() {
        return "1.8.8";
    }

    public int I() {
        return this.v.getPlayerCount();
    }

    public int J() {
        return this.v.getMaxPlayers();
    }

    public String[] getPlayers() {
        return this.v.f();
    }

    public GameProfile[] L() {
        return this.v.g();
    }

    public boolean isDebugging() {
        return this.getPropertyManager().getBoolean("debug", false); // CraftBukkit - don't hardcode
    }

    public void g(String s) {
        MinecraftServer.LOGGER.error(s);
    }

    public void h(String s) {
        if (this.isDebugging()) {
            MinecraftServer.LOGGER.info(s);
        }

    }

    public String getServerModName() {
        return AzuriteConfig.serverBranding.getValue(); // PaperSpigot - PaperSpigot > // Spigot - Spigot > // CraftBukkit - cb > vanilla!
    }

    public CrashReport b(CrashReport crashreport) {
        if (this.v != null) {
            crashreport.g().a("Player Count", new Callable<Object>() {
                public String a() {
                    return MinecraftServer.this.v.getPlayerCount() + " / " + MinecraftServer.this.v.getMaxPlayers() + "; " + MinecraftServer.this.v.v();
                }

                public Object call() {
                    return this.a();
                }
            });
        }

        return crashreport;
    }

    public List<String> tabCompleteCommand(ICommandListener icommandlistener, String s, BlockPosition blockposition) {
        return server.tabComplete(icommandlistener, s, blockposition);
    }

    public boolean O() {
        return true; // CraftBukkit
    }

    public String getName() {
        return "Server";
    }

    public void sendMessage(IChatBaseComponent ichatbasecomponent) {
        MinecraftServer.LOGGER.info(org.bukkit.craftbukkit.util.CraftChatMessage.fromComponent(ichatbasecomponent, net.minecraft.server.EnumChatFormat.WHITE));
    }

    public boolean a(int i, String s) {
        return true;
    }

    public ICommandHandler getCommandHandler() {
        return this.b;
    }

    public KeyPair Q() {
        return this.H;
    }

    public void au() {
    }

    public int R() {
        return this.u;
    }

    public void setPort(int i) {
        this.u = i;
    }

    public String S() {
        return this.I;
    }

    public void i(String s) {
        this.I = s;
    }

    public boolean T() {
        return this.I != null;
    }

    public String U() {
        return this.J;
    }

    public void a(KeyPair keypair) {
        this.H = keypair;
    }

    public void a(EnumDifficulty enumdifficulty) {
        // CraftBukkit start
        for (WorldServer worldserver : this.worlds) {
            // CraftBukkit end

            if (worldserver != null) {
                if (worldserver.getWorldData().isHardcore()) {
                    worldserver.getWorldData().setDifficulty(EnumDifficulty.HARD);
                    worldserver.setSpawnFlags(true, true);
                } else {
                    worldserver.getWorldData().setDifficulty(enumdifficulty);
                    worldserver.setSpawnFlags(this.getSpawnMonsters(), this.spawnAnimals);
                }
            }
        }
    }

    protected boolean getSpawnMonsters() {
        return true;
    }

    public boolean X() {
        return this.demoMode;
    }

    public void b(boolean flag) {
        this.demoMode = flag;
    }

    public void c(boolean flag) {
    }

    public Convertable getConvertable() {
        return this.convertable;
    }

    public void aa() {
        this.N = true;
        this.getConvertable().d();

        // CraftBukkit start
        for (WorldServer worldserver : this.worlds) {
            // CraftBukkit end

            if (worldserver != null) {
                worldserver.saveLevel();
            }
        }

        this.getConvertable().e(this.worlds.get(0).getDataManager().g()); // CraftBukkit
        this.safeShutdown();
    }

    public String getResourcePack() {
        return this.O;
    }

    public String getResourcePackHash() {
        return this.P;
    }

    public void setResourcePack(String s, String s1) {
        this.O = s;
        this.P = s1;
    }

    public void a(MojangStatisticsGenerator mojangstatisticsgenerator) {
    }

    public void b(MojangStatisticsGenerator mojangstatisticsgenerator) {
    }

    public boolean getSnooperEnabled() {
        return false;
    }

    public abstract boolean ae();

    public boolean getOnlineMode() {
        return server.getOnlineMode(); // CraftBukkit
    }

    public void setOnlineMode(boolean flag) {

    }

    public boolean getSpawnAnimals() {
        return this.spawnAnimals;
    }

    public void setSpawnAnimals(boolean flag) {
        this.spawnAnimals = flag;
    }

    public boolean getSpawnNPCs() {
        return this.spawnNPCs;
    }

    public void setSpawnNPCs(boolean flag) {
        this.spawnNPCs = flag;
    }

    public abstract boolean ai();

    public boolean getPVP() {
        return this.pvpMode;
    }

    public void setPVP(boolean flag) {
        this.pvpMode = flag;
    }

    public boolean getAllowFlight() {
        return this.allowFlight;
    }

    public void setAllowFlight(boolean flag) {
        this.allowFlight = flag;
    }

    public abstract boolean getEnableCommandBlock();

    public String getMotd() {
        return this.motd;
    }

    public void setMotd(String s) {
        this.motd = s;
    }

    public int getMaxBuildHeight() {
        return 16;
    }

    public void c(int i) {
    }

    public boolean isStopped() {
        return this.isStopped;
    }

    public PlayerList getPlayerList() {
        return this.v;
    }

    public void a(PlayerList playerlist) {
        this.v = playerlist;
    }

    // Spigot Start
    public ServerConnection getServerConnection() {
        return this.q;
    }

    // Spigot End
    public ServerConnection aq() {
        return q; // Spigot
    }

    public boolean as() {
        return false;
    }

    public abstract String a(WorldSettings.EnumGamemode worldsettings_enumgamemode, boolean flag);

    public int at() {
        return this.ticks;
    }

    public BlockPosition getChunkCoordinates() {
        return BlockPosition.ZERO;
    }

    public Vec3D d() {
        return new Vec3D(0.0D, 0.0D, 0.0D);
    }

    public World getWorld() {
        return this.worlds.get(0); // CraftBukkit
    }

    public void setWorld(String s) {
        this.J = s;
    }

    public Entity f() {
        return null;
    }

    public int getSpawnProtection() {
        return 16;
    }

    public boolean a(World world, BlockPosition blockposition, EntityHuman entityhuman) {
        return false;
    }

    public boolean getForceGamemode() {
        return this.U;
    }

    public void setForceGamemode(boolean flag) {
        this.U = flag;
    }

    public Proxy ay() {
        return this.e;
    }

    public int getIdleTimeout() {
        return this.G;
    }

    public void setIdleTimeout(int i) {
        this.G = i;
    }

    public IChatBaseComponent getScoreboardDisplayName() {
        return new ChatComponentText(this.getName());
    }

    public boolean aB() {
        return true;
    }

    public MinecraftSessionService aD() {
        return this.W;
    }

    public GameProfileRepository getGameProfileRepository() {
        return this.Y;
    }

    public UserCache getUserCache() {
        return this.Z;
    }

    public ServerPing aG() {
        return this.r;
    }

    public Entity a(UUID uuid) {
        // CraftBukkit start
        for (WorldServer worldserver : worlds) {
            // CraftBukkit end

            if (worldserver != null) {
                Entity entity = worldserver.getEntity(uuid);

                if (entity != null) {
                    return entity;
                }
            }
        }

        return null;
    }

    public boolean getSendCommandFeedback() {
        return getServer().worlds.get(0).getGameRules().getBoolean("sendCommandFeedback");
    }

    public void a(CommandObjectiveExecutor.EnumCommandResult commandobjectiveexecutor_enumcommandresult, int i) {
    }

    public int aI() {
        return 29999984;
    }

    public <V> ListenableFuture<V> a(Callable<V> callable) {
        Validate.notNull(callable);
        if (!isMainThread()) {
            ListenableFutureTask<V> listenablefuturetask = ListenableFutureTask.create(callable);
            tasks.add(() -> SystemUtils.a(listenablefuturetask, LOGGER));
            return listenablefuturetask;
        } else {
            try {
                return Futures.immediateFuture(callable.call());
            } catch (Exception exception) {
                return Futures.immediateFailedCheckedFuture(exception);
            }
        }
    }

    public void postToMainThreadRunnable(Runnable runnable) {
        Validate.notNull(runnable);
        if (!isMainThread()) {
            this.postToTasks(runnable);
        } else {
            runnable.run();
        }
    }

    public ListenableFuture<Object> postToMainThread(Runnable runnable) {
        Validate.notNull(runnable);
        return a(Executors.callable(runnable));
    }

    public void postToLoginTasks(Runnable runnable) {
        Validate.notNull(runnable);
        if (!isMainThread()) {
            this.postToTasks(runnable);
        } else {
            runnable.run();
        }
    }

    public void postToTasks(Runnable runnable) {
        tasks.add(runnable);
    }

    public boolean isMainThread() {
        return Thread.currentThread() == this.serverThread;
    }

    public int aK() {
        return 256;
    }

    public long aL() {
        return this.ab;
    }

    public Thread aM() {
        return this.serverThread;
    }

    public static class RollingAverage {
        private final int size;
        private long time;
        private java.math.BigDecimal total;
        private int index = 0;
        private final java.math.BigDecimal[] samples;
        private final long[] times;

        RollingAverage(int size) {
            this.size = size;
            this.time = size * SEC_IN_NANO;
            this.total = dec(TPS).multiply(dec(SEC_IN_NANO)).multiply(dec(size));
            this.samples = new java.math.BigDecimal[size];
            this.times = new long[size];
            for (int i = 0; i < size; i++) {
                this.samples[i] = dec(TPS);
                this.times[i] = SEC_IN_NANO;
            }
        }

        private static java.math.BigDecimal dec(long t) {
            return new java.math.BigDecimal(t);
        }

        public void add(java.math.BigDecimal x, long t) {
            time -= times[index];
            total = total.subtract(samples[index].multiply(dec(times[index])));
            samples[index] = x;
            times[index] = t;
            time += t;
            total = total.add(x.multiply(dec(t)));
            if (++index == size) {
                index = 0;
            }
        }

        public double getAverage() {
            return total.divide(dec(time), 30, java.math.RoundingMode.HALF_UP).doubleValue();
        }
    }
}
