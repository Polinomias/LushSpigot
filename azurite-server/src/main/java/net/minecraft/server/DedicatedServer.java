package net.minecraft.server;

import com.google.common.collect.Lists;
import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.console.AzuriteConsole;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.craftbukkit.util.Waitable;
import org.bukkit.event.server.RemoteServerCommandEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.PluginLoadOrder;
import org.github.paperspigot.PaperSpigotConfig;
import org.spigotmc.SpigotConfig;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
// CraftBukkit end

public class DedicatedServer extends MinecraftServer implements IMinecraftServer {

    public static final Logger LOGGER = LogManager.getLogger();
    public PropertyManager propertyManager;
    private final List<ServerCommand> l = Collections.synchronizedList(Lists.newArrayList()); // CraftBukkit - fix decompile error
    public RemoteStatusListener m;
    public RemoteControlListener n;
    public boolean generateStructures;
    public WorldSettings.EnumGamemode r;
    public boolean s;

    // CraftBukkit start - Signature changed
    public DedicatedServer(joptsimple.OptionSet options) {
        super(options, Proxy.NO_PROXY, a);
        // CraftBukkit end
        new Thread("Server Infinisleeper") {
            {
                setDaemon(true);
                start();
            }

            public void run() {
                while (true) {
                    try {
                        Thread.sleep(2147483647L);
                    } catch (InterruptedException ignored) {
                    }
                }
            }
        };
    }

    public boolean init() throws IOException {
        Thread thread = new Thread("Server console handler") {
            public void run() {
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.Main.useConsole) {
                    return;
                }
                // CraftBukkit end

                new AzuriteConsole(DedicatedServer.this).start();
            }
        };

        // CraftBukkit start - TODO: handle command-line logging arguments
        java.util.logging.Logger global = java.util.logging.Logger.getLogger("");
        global.setUseParentHandlers(false);
        for (java.util.logging.Handler handler : global.getHandlers()) {
            global.removeHandler(handler);
        }
        global.addHandler(new org.bukkit.craftbukkit.util.ForwardLogHandler());
        final org.apache.logging.log4j.Logger logger = LogManager.getRootLogger();

        System.setOut(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(Level.INFO).buildPrintStream());
        System.setErr(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(Level.WARN).buildPrintStream());

        thread.setDaemon(true);
        thread.start();

        DedicatedServer.LOGGER.info("Starting minecraft server version 1.8.8");
        if (Runtime.getRuntime().maxMemory() / 1024 / 1024 < 128) {
            DedicatedServer.LOGGER.warn("To start the server with more ram, launch it as 'java -Xmx1024M -Xms1024M -jar minecraft_server.jar'");
        }
        propertyManager = new PropertyManager(options);
        generateStructures = propertyManager.getBoolean("generate-structures", true);
        c(propertyManager.getString("server-ip", ""));
        setSpawnAnimals(propertyManager.getBoolean("spawn-animals", true));
        setSpawnNPCs(propertyManager.getBoolean("spawn-npcs", true));
        setPVP(propertyManager.getBoolean("pvp", true));
        setAllowFlight(propertyManager.getBoolean("allow-flight", false));
        setResourcePack(propertyManager.getString("resource-pack", ""), propertyManager.getString("resource-pack-hash", ""));
        setMotd(propertyManager.getString("motd", "A Minecraft Server"));
        setForceGamemode(propertyManager.getBoolean("force-gamemode", false));
        setIdleTimeout(propertyManager.getInt("player-idle-timeout", 0));

        if (propertyManager.getInt("difficulty", 1) < 0) {
            propertyManager.setProperty("difficulty", 0);
        } else if (propertyManager.getInt("difficulty", 1) > 3) {
            propertyManager.setProperty("difficulty", 3);
        }

        int i = propertyManager.getInt("gamemode", WorldSettings.EnumGamemode.SURVIVAL.getId());
        r = WorldSettings.a(i);
        InetAddress inetaddress = null;

        if (!getServerIp().isEmpty()) {
            inetaddress = InetAddress.getByName(getServerIp());
        }
        if (R() < 0) {
            setPort(propertyManager.getInt("server-port", 25565));
        }

        a(new DedicatedPlayerList(this));
        SpigotConfig.init((File) options.valueOf("spigot-settings"));
        SpigotConfig.registerCommands();
        PaperSpigotConfig.init((File) options.valueOf("paper-settings"));
        Azurite.getInstance().registerCommands(false);

        if (getOnlineMode()) {
            a(MinecraftEncryption.b());
        }

        DedicatedServer.LOGGER.info("Starting Minecraft server on {}:{}", getServerIp().isEmpty() ? '*' : getServerIp(), R());

        if (!SpigotConfig.lateBind) {
            try {

                aq().a(inetaddress, R());

            } catch (IOException e) {
                DedicatedServer.LOGGER.warn("**** FAILED TO BIND TO PORT!");
                DedicatedServer.LOGGER.warn("The exception was: {}", e.toString());
                DedicatedServer.LOGGER.warn("Perhaps a server is already running on that port?");
                z();
            }
        }
        if (!server.getOnlineMode()) {
            DedicatedServer.LOGGER.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            DedicatedServer.LOGGER.warn("The server will make no attempt to authenticate usernames. Beware.");
            if (SpigotConfig.bungee) {
                DedicatedServer.LOGGER.warn("Whilst this makes it possible to use BungeeCord, unless access to your server is properly restricted, it also opens up the ability for hackers to connect with any username they choose.");
                DedicatedServer.LOGGER.warn("Please see http://www.spigotmc.org/wiki/firewall-guide/ for further information.");
            } else {
                DedicatedServer.LOGGER.warn("While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.");
            }
            DedicatedServer.LOGGER.warn("To change this, set 'online-mode' to 'true' in the server.properties file.");
        }
        if (aR()) {
            getUserCache().c();
        }
        server.loadPlugins();
        server.enablePlugins(PluginLoadOrder.STARTUP);
        Azurite.getInstance().registerListeners();
        DedicatedServer.HAS_PROTOCOL_SUPPORT = server.getPluginManager().isPluginEnabled("ProtocolSupport");

        if (NameReferencingFileConverter.a(propertyManager)) {
            convertable = new WorldLoaderServer(server.getWorldContainer()); // CraftBukkit - moved from MinecraftServer constructor
            long j = System.nanoTime();

            if (U() == null) {
                setWorld(propertyManager.getString("level-name", "world"));
            }

            String s = propertyManager.getString("level-seed", "");
            String s1 = propertyManager.getString("level-type", "DEFAULT");
            String s2 = propertyManager.getString("generator-settings", "");
            long k = super.s.nextLong();

            if (!s.isEmpty()) {
                try {
                    long l = Long.parseLong(s);

                    if (l != 0L) {
                        k = l;
                    }
                } catch (NumberFormatException numberformatexception) {
                    k = s.hashCode();
                }
            }

            WorldType worldtype = WorldType.getType(s1);

            if (worldtype == null) {
                worldtype = WorldType.NORMAL;
            }

            aB();
            getEnableCommandBlock();
            p();
            aK();

            LOGGER.info("Preparing level \"{}\"", U());
            a(U(), U(), k, worldtype, s2);

            LOGGER.info("Done ({})! For help, type \"help\" or \"?\"", String.format("%.3fs", (System.nanoTime() - j) / 1.0E9D));

            if (propertyManager.getBoolean("enable-query", false)) {
                m = new RemoteStatusListener(this);
                m.a();
            }

            if (propertyManager.getBoolean("enable-rcon", false)) {
                n = new RemoteControlListener(this);
                n.a();
                remoteConsole = new org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender(); // CraftBukkit
            }

            // CraftBukkit start
            if (server.getBukkitSpawnRadius() > -1) {
                propertyManager.properties.remove("spawn-protection");
                propertyManager.getInt("spawn-protection", server.getBukkitSpawnRadius());
                server.removeBukkitSpawnRadius();
                propertyManager.savePropertiesFile();
            }
            // CraftBukkit end

            if (org.spigotmc.SpigotConfig.lateBind) {
                try {
                    this.aq().a(inetaddress, this.R());
                } catch (IOException ioexception) {
                    DedicatedServer.LOGGER.warn("**** FAILED TO BIND TO PORT! ");
                    DedicatedServer.LOGGER.warn(" The exception was: {}", ioexception.toString());
                    DedicatedServer.LOGGER.warn(" Perhaps a server is already running on that port?");
                    return false;
                }
            }

            System.gc(); // Vortex
            return true;

        } else {
            return false;
        }
    }

    // CraftBukkit start
    public PropertyManager getPropertyManager() {
        return propertyManager;
    }
    // CraftBukkit end

    public boolean getGenerateStructures() {
        return generateStructures;
    }

    public WorldSettings.EnumGamemode getGamemode() {
        return r;
    }

    public void setGamemode(WorldSettings.EnumGamemode worldsettings_enumgamemode) {
        super.setGamemode(worldsettings_enumgamemode);
        r = worldsettings_enumgamemode;
    }

    public EnumDifficulty getDifficulty() {
        return EnumDifficulty.getById(propertyManager.getInt("difficulty", EnumDifficulty.NORMAL.a()));
    }

    public boolean isHardcore() {
        return propertyManager.getBoolean("hardcore", false);
    }

    public CrashReport b(CrashReport crashreport) {
        crashreport = super.b(crashreport);
        crashreport.g().a("Is Modded", () -> {
            String s = getServerModName();
            return !s.equals("vanilla") ? "Definitely; Server brand changed to '" + s + "'" : "Unknown (can't tell)";
        });
        crashreport.g().a("Type", () -> "Dedicated Server (map_server.txt)");
        return crashreport;
    }

    public void z() {
        System.exit(0);
    }

    public void B() { // CraftBukkit - fix decompile error
        super.B();
        aO();
    }

    public boolean getAllowNether() {
        return propertyManager.getBoolean("allow-nether", true);
    }

    public boolean getSpawnMonsters() {
        return propertyManager.getBoolean("spawn-monsters", true);
    }

    public boolean getSnooperEnabled() {
        return propertyManager.getBoolean("snooper-enabled", true);
    }

    public void issueCommand(String s, ICommandListener icommandlistener) {
        l.add(new ServerCommand(s, icommandlistener));
    }

    public void aO() {
        while (!l.isEmpty()) {
            ServerCommand servercommand = l.remove(0);
            // CraftBukkit start - ServerCommand for preprocessing
            ServerCommandEvent event = new ServerCommandEvent(console, servercommand.command);
            server.getPluginManager().callEvent(event);
            if (event.isCancelled()) continue;
            servercommand = new ServerCommand(event.getCommand(), servercommand.source);
            server.dispatchServerCommand(console, servercommand);
            // CraftBukkit end
        }
    }

    public boolean ae() {
        return true;
    }

    public boolean ai() {
        return propertyManager.getBoolean("use-native-transport", true);
    }

    public DedicatedPlayerList aP() {
        return (DedicatedPlayerList) super.getPlayerList();
    }

    public int a(String s, int i) {
        return propertyManager.getInt(s, i);
    }

    public String a(String s, String s1) {
        return propertyManager.getString(s, s1);
    }

    public boolean a(String s, boolean flag) {
        return propertyManager.getBoolean(s, flag);
    }

    public void a(String s, Object object) {
        propertyManager.setProperty(s, object);
    }

    public void a() {
        propertyManager.savePropertiesFile();
    }

    public String b() {
        File file = propertyManager.c();

        return file != null ? file.getAbsolutePath() : "No settings file";
    }

    public void aQ() {
        ServerGUI.a(this);
        s = true;
    }

    public boolean as() {
        return s;
    }

    public String a(WorldSettings.EnumGamemode worldsettings_enumgamemode, boolean flag) {
        return "";
    }

    public boolean getEnableCommandBlock() {
        return propertyManager.getBoolean("enable-command-block", false);
    }

    public int getSpawnProtection() {
        return propertyManager.getInt("spawn-protection", super.getSpawnProtection());
    }

    public boolean a(World world, BlockPosition blockposition, EntityHuman entityhuman) {
        if (world.worldProvider.getDimension() != 0) {
            return false;
        } else if (aP().getOPs().isEmpty()) {
            return false;
        } else if (aP().isOp(entityhuman.getProfile())) {
            return false;
        } else if (getSpawnProtection() <= 0) {
            return false;
        } else {
            BlockPosition blockposition1 = world.getSpawn();
            int i = MathHelper.a(blockposition.getX() - blockposition1.getX());
            int j = MathHelper.a(blockposition.getZ() - blockposition1.getZ());
            int k = Math.max(i, j);

            return k <= getSpawnProtection();
        }
    }

    public long aS() {
        return TimeUnit.MINUTES.toMillis(1L);
    }

    public int p() {
        return propertyManager.getInt("op-permission-level", 4);
    }

    public void setIdleTimeout(int i) {
        super.setIdleTimeout(i);
        propertyManager.setProperty("player-idle-timeout", i);
        a();
    }

    public boolean q() {
        return propertyManager.getBoolean("broadcast-rcon-to-ops", true);
    }

    public boolean r() {
        return propertyManager.getBoolean("broadcast-console-to-ops", true);
    }

    public boolean aB() {
        return propertyManager.getBoolean("announce-player-achievements", true);
    }

    public int aI() {
        int i = propertyManager.getInt("max-world-size", super.aI());

        if (i < 1) {
            i = 1;
        } else if (i > super.aI()) {
            i = super.aI();
        }

        return i;
    }

    public int aK() {
        return propertyManager.getInt("network-compression-threshold", super.aK());
    }

    public boolean aR() {
        boolean flag = false;

        int i;

        for (i = 0; !flag && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                aU();
            }

            flag = NameReferencingFileConverter.a(this);
        }

        boolean flag1 = false;

        for (i = 0; !flag1 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                aU();
            }

            flag1 = NameReferencingFileConverter.b(this);
        }

        boolean flag2 = false;

        for (i = 0; !flag2 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                aU();
            }

            flag2 = NameReferencingFileConverter.c(this);
        }

        boolean flag3 = false;

        for (i = 0; !flag3 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                aU();
            }

            flag3 = NameReferencingFileConverter.d(this);
        }

        boolean flag4 = false;

        for (i = 0; !flag4 && i <= 2; ++i) {
            if (i > 0) {
                LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                aU();
            }

            flag4 = NameReferencingFileConverter.a(this, propertyManager);
        }

        return flag || flag1 || flag2 || flag3 || flag4;
    }

    private void aU() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException ignored) {
        }
    }

    public String getPlugins() {
        // CraftBukkit start - Whole method
        StringBuilder result = new StringBuilder();
        org.bukkit.plugin.Plugin[] plugins = server.getPluginManager().getPlugins();

        result.append(server.getName());
        result.append(" on Bukkit ");
        result.append(server.getBukkitVersion());

        if (plugins.length > 0 && server.getQueryPlugins()) {
            result.append(": ");

            for (int i = 0; i < plugins.length; i++) {
                if (i > 0) {
                    result.append("; ");
                }

                result.append(plugins[i].getDescription().getName());
                result.append(" ");
                result.append(plugins[i].getDescription().getVersion().replaceAll(";", ","));
            }
        }

        return result.toString();
        // CraftBukkit end
    }

    // CraftBukkit start - fire RemoteServerCommandEvent
    public String executeRemoteCommand(final String s) {
        Waitable<String> waitable = new Waitable<String>() {
            @Override
            protected String evaluate() {
                RemoteControlCommandListener.getInstance().i();
                // Event changes start
                RemoteServerCommandEvent event = new RemoteServerCommandEvent(remoteConsole, s);
                server.getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return "";
                }
                // Event change end
                ServerCommand serverCommand = new ServerCommand(event.getCommand(),
                        RemoteControlCommandListener.getInstance());
                server.dispatchServerCommand(remoteConsole, serverCommand);
                return RemoteControlCommandListener.getInstance().j();
            }
        };
        postToMainThreadRunnable(waitable);
        try {
            return waitable.get();
        } catch (java.util.concurrent.ExecutionException e) {
            throw new RuntimeException("Exception processing rcon command " + s, e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Maintain interrupted state
            throw new RuntimeException("Interrupted processing rcon command " + s, e);
        }
        // CraftBukkit end
    }

    public PlayerList getPlayerList() {
        return aP();
    }
}
