package dev.azurite.spigot;

import dev.azurite.spigot.api.pearls.PearlHandler;
import dev.azurite.spigot.api.protocol.MovementHandler;
import dev.azurite.spigot.api.protocol.PacketHandler;
import dev.azurite.spigot.async.ThreadingManager;
import dev.azurite.spigot.betterslowdown.BetterSlowdown;
import dev.azurite.spigot.command.*;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.configs.EnchantConfig;
import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.configs.PearlConfig;
import dev.azurite.spigot.configs.extra.Config;
import dev.azurite.spigot.configs.extra.ConfigEdit;
import dev.azurite.spigot.framework.commands.Command;
import dev.azurite.spigot.framework.menu.MenuManager;
import dev.azurite.spigot.framework.plugin.AzuriteFakePlugin;
import dev.azurite.spigot.generator.GeneratorManager;
import dev.azurite.spigot.knockback.KnockbackManager;
import dev.azurite.spigot.listeners.ChatListener;
import dev.azurite.spigot.listeners.MenuListener;
import dev.azurite.spigot.listeners.PearlListener;
import dev.azurite.spigot.optimizations.ObjectMapList;
import dev.azurite.spigot.redstone.EigencraftRedstoneWire;
import dev.azurite.spigot.redstone.PandaRedstoneWire;
import dev.azurite.spigot.utils.NettyWatchdog;
import dev.azurite.spigot.utils.Utils;
import net.minecraft.server.BlockRedstoneWire;
import net.minecraft.server.GameRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.WorldServer;
import org.bukkit.Bukkit;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.plugin.PluginManager;

import java.util.*;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class Azurite implements IAzurite {

    private static Azurite instance;
    private static AzuriteFakePlugin pluginInstance;

    private final Map<UUID, ConfigEdit> configEdits;

    private final List<Config> configs;
    private final List<Command> commands;

    private final ObjectMapList<PacketHandler> packetHandlers;
    private final ObjectMapList<MovementHandler> movementHandlers;
    private final ObjectMapList<PearlHandler> pearlHandlers;

    private final AzuriteConfig azuriteConfig;
    private final LanguageConfig languageConfig;
    private final PearlConfig pearlConfig;
    private final EnchantConfig enchantConfig;

    private final ThreadingManager threadingManager;
    private final KnockbackManager knockbackManager;
    private final GeneratorManager generatorManager;
    private final MenuManager menuManager;

    private final NettyWatchdog nettyWatchdog;
    private final BetterSlowdown betterSlowdown;

    private int noTrackRange;

    public Azurite() {
        instance = this;
        pluginInstance = new AzuriteFakePlugin();

        this.configEdits = new HashMap<>();
        this.configs = new ArrayList<>();
        this.commands = new ArrayList<>();
        this.packetHandlers = new ObjectMapList<>(PacketHandler.class, 0);
        this.movementHandlers = new ObjectMapList<>(MovementHandler.class, 0);
        this.pearlHandlers = new ObjectMapList<>(PearlHandler.class, 0);

        this.azuriteConfig = new AzuriteConfig(this);
        this.languageConfig = new LanguageConfig(this);
        this.pearlConfig = new PearlConfig(this);
        this.enchantConfig = new EnchantConfig(this);
        this.configs.forEach(Config::load);
        if (!AzuriteConfig.SERVER_BRANDING.equals(AzuriteConfig.serverBranding.getValue())) {
            AzuriteConfig.serverBranding.set(AzuriteConfig.SERVER_BRANDING, true);
        }

        this.threadingManager = new ThreadingManager();
        this.knockbackManager = new KnockbackManager();
        this.generatorManager = new GeneratorManager();
        this.menuManager = new MenuManager();

        this.nettyWatchdog = new NettyWatchdog();

        this.noTrackRange = 0;

        this.betterSlowdown = new BetterSlowdown();
    }

    public void shutdown() {
        threadingManager.shutdown();
        knockbackManager.save(false);
        generatorManager.save(false);
    }

    public void registerListeners() {
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new PearlListener(), pluginInstance);
        pluginManager.registerEvents(new ChatListener(), pluginInstance);
        pluginManager.registerEvents(new MenuListener(), pluginInstance);
    }

    public void registerCommands(boolean reload) {
        if (AzuriteConfig.enableSpigotConfigCommand.getValue()) commands.add(new AzuriteSpigotCommand());
        if (AzuriteConfig.enablePingCommand.getValue()) commands.add(new PingCommand());
        if (AzuriteConfig.enableTPSCommand.getValue()) commands.add(new TPSCommand());
        if (AzuriteConfig.enableClearLagCommand.getValue()) commands.add(new ClearLagCommand());
        if (AzuriteConfig.enableSetMaxPlayersCommand.getValue()) commands.add(new SetMaxPlayersCommand());
        if (AzuriteConfig.enableChunkUnloadCommand.getValue()) commands.add(new UnloadChunksCommand());
        if (AzuriteConfig.enableNoTrackCommand.getValue()) commands.add(new NoTrackCommand());
        commands.add(new KnockbackCommand());
        commands.add(new VersionCommand());

        for (Command command : commands) {
            BukkitCommand bukkitCommand = command.asBukkitCommand();
            String name = bukkitCommand.getName();
            if (name.equals("tps")) Utils.register("lushspigot", bukkitCommand, reload);
            if (name.equals("version")) Utils.register("minecraft", bukkitCommand, reload);
            Utils.register(AzuriteConfig.serverBranding.getValue().toLowerCase(), bukkitCommand, reload);
        }
    }

    public void reload() {
        for (Config config : configs) {
            config.reload();
        }

        for (Command command : commands) {
            command.unregister();
        }

        for (WorldServer world : MinecraftServer.getServer().worlds) {
            GameRules gameRules = world.worldData.x();
            gameRules.set("doMobSpawning", AzuriteConfig.naturalMobSpawn.getValue().toString());
        }

        this.commands.clear();
        this.registerCommands(true);
    }

    public BlockRedstoneWire getRedstoneOptimization() {
        switch (AzuriteConfig.redstoneOptimization.getValue().toUpperCase()) {
            case "EIGENCRAFT":
                return new EigencraftRedstoneWire();

            case "PANDAWIRE":
                return new PandaRedstoneWire();

            default:
                return new BlockRedstoneWire();
        }
    }

    public static Azurite getInstance() {
        return instance;
    }

    public static AzuriteFakePlugin getPluginInstance() {
        return pluginInstance;
    }

    public Map<UUID, ConfigEdit> getConfigEdits() {
        return configEdits;
    }

    public List<Config> getConfigs() {
        return configs;
    }

    public List<Command> getCommands() {
        return commands;
    }

    public ThreadingManager getThreadingManager() {
        return threadingManager;
    }

    public GeneratorManager getGeneratorManager() {
        return generatorManager;
    }

    public MenuManager getMenuManager() {
        return menuManager;
    }

    public AzuriteConfig getAzuriteConfig() {
        return azuriteConfig;
    }

    public LanguageConfig getLanguageConfig() {
        return languageConfig;
    }

    public PearlConfig getPearlConfig() {
        return pearlConfig;
    }

    public EnchantConfig getEnchantConfig() {
        return enchantConfig;
    }

    public NettyWatchdog getNettyWatchdog() {
        return nettyWatchdog;
    }

    public int getNoTrackRange() {
        return noTrackRange;
    }

    public void setNoTrackRange(int noTrackRange) {
        this.noTrackRange = noTrackRange;
    }

    public BetterSlowdown getBetterSlowdown() {
        return betterSlowdown;
    }

    @Override
    public void addMovementHandler(MovementHandler movementHandler) {
        movementHandlers.add(movementHandler);
    }

    @Override
    public void addPacketHandler(PacketHandler packetHandler) {
        packetHandlers.add(packetHandler);
    }

    @Override
    public void addPearlHandler(PearlHandler pearlHandler) {
        pearlHandlers.add(pearlHandler);
    }

    @Override
    public ObjectMapList<PacketHandler> getPacketHandlers() {
        return packetHandlers;
    }

    @Override
    public ObjectMapList<MovementHandler> getMovementHandlers() {
        return movementHandlers;
    }

    @Override
    public ObjectMapList<PearlHandler> getPearlHandlers() {
        return pearlHandlers;
    }

    @Override
    public KnockbackManager getKnockbackManager() {
        return knockbackManager;
    }
}
