package dev.azurite.spigot.configs;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.extra.Config;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.utils.CC;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class AzuriteConfig extends Config {

    // License
    public static final String SERVER_BRANDING = "LushSpigot";
    public static final ConfigSetting<String> serverBranding = new ConfigSetting<>(SERVER_BRANDING, "", "Used for commands and server ping data", false);

    // Worlds ticking
    public static final ConfigSetting<Boolean> disableBlockLighting = new ConfigSetting<>(false, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickBlocks = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickTileEntities = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickBeacons = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickBrewingStands = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickHoppers = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickVillages = new ConfigSetting<>(false, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickFurnaces = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickChunks = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickBiomeCache = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> tickWeather = new ConfigSetting<>(true, "worlds.ticking");
    public static final ConfigSetting<Boolean> processPacketsInBetweenTicks = new ConfigSetting<>(true, "worlds.ticking", "Should we process packets between ticks, it is heavily recommended to keep this option toggled on");
    public static final ConfigSetting<Boolean> flushWorldChangesInBetweenTicks = new ConfigSetting<>(true, "worlds.ticking", "Should we flush world changes in between ticks");

    // Async Data Saving
    public static final ConfigSetting<Boolean> asyncWorldDataSave = new ConfigSetting<>(true, "worlds.async-saving");
    public static final ConfigSetting<Boolean> asyncNBTFileSave = new ConfigSetting<>(true, "worlds.async-saving");
    public static final ConfigSetting<Boolean> asyncUserCacheSave = new ConfigSetting<>(true, "worlds.async-saving");
    public static final ConfigSetting<Boolean> asyncPlayerDataSave = new ConfigSetting<>(true, "worlds.async-saving");
    public static final ConfigSetting<Boolean> asyncPlayerStatsSave = new ConfigSetting<>(true, "worlds.async-saving");

    // Auto Save
    public static final ConfigSetting<Boolean> autoSaveMessages = new ConfigSetting<>(true, "worlds.autosave");
    public static final ConfigSetting<Boolean> autoSaveInIncrements = new ConfigSetting<>(true, "worlds.autosave");
    public static final ConfigSetting<Integer> autoSaveChunksPerTick = new ConfigSetting<>(200, "worlds.autosave");
    public static final ConfigSetting<Boolean> autoSaveFireWorldSaveEvent = new ConfigSetting<>(false, "worlds.autosave");
    public static final ConfigSetting<Boolean> autoSaveClearRegionFileCache = new ConfigSetting<>(false, "worlds.autosave");

    // Commands
    public static final ConfigSetting<Boolean> enableSpigotConfigCommand = new ConfigSetting<>(true, "worlds.commands");
    public static final ConfigSetting<Boolean> enablePingCommand = new ConfigSetting<>(true, "worlds.commands");
    public static final ConfigSetting<Boolean> enableTPSCommand = new ConfigSetting<>(true, "worlds.commands");
    public static final ConfigSetting<Boolean> enableChunkUnloadCommand = new ConfigSetting<>(true, "worlds.commands");
    public static final ConfigSetting<Boolean> enableClearLagCommand = new ConfigSetting<>(true, "worlds.commands");
    public static final ConfigSetting<Boolean> enableSetMaxPlayersCommand = new ConfigSetting<>(true, "worlds.commands");
    public static final ConfigSetting<Boolean> enableNoTrackCommand = new ConfigSetting<>(true, "worlds.commands");

    // Chunks
    public static final ConfigSetting<Boolean> cacheChunkMaps = new ConfigSetting<>(true, "worlds.chunks", "IMPORTANT! This patch is from paper and we highly suggest using. However if you get chunk corruption bugs turn this off. We have fixed a major issue with it.");
    public static final ConfigSetting<Boolean> nullifyEmptySections = new ConfigSetting<>(false, "worlds.chunks", "This optimizes memory usage by making chunk sections null if they don't have any blocks at startup. This might break light levels and other things. This option is experimental, use at your own risk.");
    public static final ConfigSetting<Integer> chunkLoadingThreads = new ConfigSetting<>(3, "worlds.chunks", false);
    public static final ConfigSetting<Integer> playersPerThread = new ConfigSetting<>(100, "worlds.chunks");
    public static final ConfigSetting<Boolean> chunkUnloading = new ConfigSetting<>(true, "worlds.chunks");
    public static final ConfigSetting<Integer> unloadPerTick = new ConfigSetting<>(300, "worlds.chunks");
    public static final ConfigSetting<Boolean> sendEmptyChunkSections = new ConfigSetting<>(false, "worlds.chunks", "Blossom patch which sends empty chunk sections to reduce skylight lag spike");
    public static final ConfigSetting<Boolean> preloadChunksOnDimensionChange = new ConfigSetting<>(true, "worlds.chunks", "This option will make dimension changes take a bit longer to use as it will preload chunks asynchronously");
    public static final ConfigSetting<Boolean> forceVoidChunks = new ConfigSetting<>(false, "worlds.chunks", "Generates all new chunks as void");

    // Patchsearch
    public static final ConfigSetting<Boolean> enableAsyncPathSearch = new ConfigSetting<>(true, "worlds.async-pathsearch");
    public static final ConfigSetting<Integer> pathSearchThreads = new ConfigSetting<>(3, "worlds.async-pathsearch", false);
    public static final ConfigSetting<Double> minimumDistanceToTarget = new ConfigSetting<>(0.0D, "worlds.async-pathsearch", false);
    public static final ConfigSetting<List<String>> entitiesPathSearchOffload = new ConfigSetting<>(Arrays.asList("BAT", "BLAZE", "CHICKEN", "COW", "CREEPER", "ENDERMAN", "HORSE", "IRON_GOLEM", "MAGMA_CUBE", "MUSHROOM_COW", "PIG", "PIG_ZOMBIE", "RABBIT", "SHEEP", "SKELETON", "SILVERFISH", "SLIME", "SNOWMAN", "SQUID", "WITCH", "ZOMBIE"), "worlds.async-pathsearch", false);

    // Projectiles
    public static final ConfigSetting<Boolean> arrowCriticalDamage = new ConfigSetting<>(true, "worlds.projectiles", "Should critical arrow damage be enabled");
    public static final ConfigSetting<Boolean> arrowCriticalDamageMedian = new ConfigSetting<>(true, "worlds.projectiles", "If arrowCriticalDamage is turned off, should we use the median for critical damage");
    public static final ConfigSetting<Integer> minimumPotionTicksForSelfSplash = new ConfigSetting<>(5, "worlds.projectiles", "Defines the minimum amount of ticks the potion should have existed before it can collide with the shooter");
    public static final ConfigSetting<Boolean> rodTrackedToCenterOfHooked = new ConfigSetting<>(true, "worlds.projectiles", "Should rod be constantly tracked to the center of the hooked entity");
    public static final ConfigSetting<Boolean> checkStartOfRay = new ConfigSetting<>(true, "worlds.projectiles", "Should projectiles check the hitbox at start of ray, this fixes some of the projectiles going through players issues");
    public static final ConfigSetting<Boolean> disableStuckArrows = new ConfigSetting<>(false, "worlds.projectiles", "Should stuck arrows in players be disabled");
    public static final ConfigSetting<Float> arrowTrajectoryRandomness = new ConfigSetting<>(0.0F, "worlds.projectiles");
    public static final ConfigSetting<Float> rodTrajectoryRandomness = new ConfigSetting<>(1.0F, "worlds.projectiles");
    public static final ConfigSetting<Float> snowballTrajectoryRandomness = new ConfigSetting<>(1.0F, "worlds.projectiles");
    public static final ConfigSetting<Float> eggTrajectoryRandomness = new ConfigSetting<>(1.0F, "worlds.projectiles");
    public static final ConfigSetting<Float> pearlTrajectoryRandomness = new ConfigSetting<>(1.0F, "worlds.projectiles");
    public static final ConfigSetting<Float> potionTrajectoryRandomness = new ConfigSetting<>(1.0F, "worlds.projectiles");

    // Sounds
    public static final ConfigSetting<Boolean> itemFizzSounds = new ConfigSetting<>(true, "worlds.sounds");
    public static final ConfigSetting<Boolean> fluidFizzSounds = new ConfigSetting<>(true, "worlds.sounds");
    public static final ConfigSetting<Boolean> mobRandomSounds = new ConfigSetting<>(true, "worlds.sounds");
    public static final ConfigSetting<Boolean> explosionSounds = new ConfigSetting<>(true, "worlds.sounds");
    public static final ConfigSetting<Boolean> footstepSounds = new ConfigSetting<>(false, "worlds.sounds");

    // Particles
    public static final ConfigSetting<Boolean> dispenserEffects = new ConfigSetting<>(true, "worlds.particles");
    public static final ConfigSetting<Boolean> spawnerParticles = new ConfigSetting<>(true, "worlds.particles");
    public static final ConfigSetting<Boolean> explosionParticles = new ConfigSetting<>(true, "worlds.particles");
    public static final ConfigSetting<Boolean> tntParticles = new ConfigSetting<>(true, "worlds.particles");
    public static final ConfigSetting<Boolean> footstepParticles = new ConfigSetting<>(false, "worlds.particles");
    public static final ConfigSetting<Boolean> selfPotionParticles = new ConfigSetting<>(true, "worlds.particles", "Should the player see his own potion particles");
    public static final ConfigSetting<Boolean> drinkablePotionsNoParticles = new ConfigSetting<>(false, "worlds.particles", "Should drinkable potions not show particles");

    // Modifiers
    public static final ConfigSetting<Double> furnaceModifier = new ConfigSetting<>(1.0, "worlds.modifiers");
    public static final ConfigSetting<Double> brewingModifier = new ConfigSetting<>(1.0, "worlds.modifiers");
    public static final ConfigSetting<Double> fallDamageModifier = new ConfigSetting<>(1.0, "worlds.modifiers");
    public static final ConfigSetting<Double> critDamageModifier = new ConfigSetting<>(1.5, "worlds.modifiers");

    // Events
    public static final ConfigSetting<Boolean> firePlayerMoveEvent = new ConfigSetting<>(true, "worlds.events");
    public static final ConfigSetting<Boolean> fireBlockPhysicsEvent = new ConfigSetting<>(true, "worlds.events");
    public static final ConfigSetting<Boolean> fireHopperMoveItemEvent = new ConfigSetting<>(true, "worlds.events");
    public static final ConfigSetting<Boolean> fireSandBlockChangeEvent = new ConfigSetting<>(true, "worlds.events");
    public static final ConfigSetting<Boolean> fireSandPhysicsEvent = new ConfigSetting<>(true, "worlds.events");
    public static final ConfigSetting<Boolean> fireRedstonePhysicsEvent = new ConfigSetting<>(true, "worlds.events");
    public static final ConfigSetting<Boolean> fireTNTDispenseEvent = new ConfigSetting<>(true, "worlds.events");

    // Blocks
    public static final ConfigSetting<String> redstoneOptimization = new ConfigSetting<>("EIGENCRAFT", "worlds.blocks", "Redstone implementation. Choose EIGENCRAFT/PANDAWIRE/DEFAULT", false);
    public static final ConfigSetting<Double> tntYVelocityMultiplier = new ConfigSetting<>(1.0D, "worlds.blocks");
    public static final ConfigSetting<Boolean> optimizeHoppers = new ConfigSetting<>(true, "worlds.blocks", "Use an experimental system to optimize hoppers");
    public static final ConfigSetting<Boolean> gravelFall = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> grassSpread = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> grassSpreadLight = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> leafDecaying = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> dropFloatingPlants = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> dropExplosionBlocks = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> dispenserRandomness = new ConfigSetting<>(true, "worlds.blocks", "Optimizes cannons");
    public static final ConfigSetting<Boolean> pistonPushEntities = new ConfigSetting<>(true, "worlds.blocks", "Push entities with piston");
    public static final ConfigSetting<Integer> pistonMaxBlockPush = new ConfigSetting<>(12, "worlds.blocks", "Maximum blocks pushed by pistons");
    public static final ConfigSetting<Boolean> infiniteWaterSources = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> waterDestroyRedstone = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> waterDestroysWeb = new ConfigSetting<>(true, "worlds.blocks");
    public static final ConfigSetting<Boolean> oldEnchantingSystem = new ConfigSetting<>(false, "worlds.blocks", "Toggle for 1.7 enchanting system");
    public static final ConfigSetting<Boolean> oldAnvilSystem = new ConfigSetting<>(false, "worlds.blocks", "Toggle for 1.7 anvil system");
    public static final ConfigSetting<Boolean> removeAnvilUses = new ConfigSetting<>(false, "worlds.blocks", "Should we disable the increasing anvil cost (every time you use an anvil the XP requirement goes up)");
    public static final ConfigSetting<Boolean> structureBookNerf = new ConfigSetting<>(false, "worlds.blocks", "Remove infinity and flame books from structure loot");
    public static final ConfigSetting<Boolean> cobbleGenerating = new ConfigSetting<>(true, "worlds.blocks.generating", "Cobble generation from lava and water");
    public static final ConfigSetting<Boolean> stoneGenerating = new ConfigSetting<>(true, "worlds.blocks.generating", "Stone generation from lava and water");
    public static final ConfigSetting<Boolean> obsidianGenerating = new ConfigSetting<>(true, "worlds.blocks.generating", "Obsidian generation from lava and water");
    public static final ConfigSetting<Integer> spongeRadius = new ConfigSetting<>(4, "worlds.blocks.sponges", "Sponge activation radius, 0 to disable");
    public static final ConfigSetting<Boolean> spongePreventWaterFlow = new ConfigSetting<>(false, "worlds.blocks.sponges");
    public static final ConfigSetting<Boolean> spongeInstantBreak = new ConfigSetting<>(false, "worlds.blocks.sponges", false);

    // Spawners
    public static final ConfigSetting<Integer> chunkMobLimit = new ConfigSetting<>(0, "worlds.spawners", "Number of mobs in a chunk to prevent spawning. 0 - to disable requirement");
    public static final ConfigSetting<Integer> minimumSpawnDelay = new ConfigSetting<>(200, "worlds.spawners");
    public static final ConfigSetting<Integer> maximumSpawnDelay = new ConfigSetting<>(800, "worlds.spawners");
    public static final ConfigSetting<Integer> spawnCount = new ConfigSetting<>(4, "worlds.spawners");
    public static final ConfigSetting<Double> spawnRange = new ConfigSetting<>(4.0, "worlds.spawners", "Spawn range for entities around the spawner");
    public static final ConfigSetting<Double> playerSpawnRange = new ConfigSetting<>(16.0, "worlds.spawners", "Radius for players around to spawn");
    public static final ConfigSetting<Integer> maximumNearbyEntities = new ConfigSetting<>(0, "worlds.spawners", "Amount of entities around the spawner to prevent spawning. 0 - to disable requirement");
    public static final ConfigSetting<Boolean> lightLevelCheck = new ConfigSetting<>(true, "worlds.spawners");

    // Players
    public static final ConfigSetting<Boolean> trackPlayerStatistics = new ConfigSetting<>(true, "worlds.players");
    public static final ConfigSetting<Boolean> prePlayerInfos = new ConfigSetting<>(true, "worlds.players", "Should player infos be send before join event, this fixes entity tracker desyncs if you get teleported on join");
    public static final ConfigSetting<Boolean> horseHealthUpdates = new ConfigSetting<>(false, "worlds.players", "Should players receive health updates for horses, use this when you don't want horse health / healing to desync.");
    public static final ConfigSetting<Boolean> savePlayerData = new ConfigSetting<>(true, "worlds.players", "Should player data be saved");
    public static final ConfigSetting<Boolean> allowOnFireOnDeadBush = new ConfigSetting<>(true, "worlds.players", "Allows fire on dead bush");
    public static final ConfigSetting<Boolean> oldExpLeveling = new ConfigSetting<>(false, "worlds.players", "Enable 1.7 leveling system");
    public static final ConfigSetting<Boolean> oldBoats = new ConfigSetting<>(false, "worlds.players", "Enable 1.7 boat system");
    public static final ConfigSetting<Boolean> alternativeRepair = new ConfigSetting<>(false, "worlds.blocks", "Directly combine durability when repairing items");
    public static final ConfigSetting<Boolean> kohiVelocityPatch = new ConfigSetting<>(true, "worlds.players", "When velocity is set through bukkit for players it'll be applied instantly, this means the velocity won't go through friction but will be send immediately.");
    public static final ConfigSetting<Boolean> serverSideHitDetection = new ConfigSetting<>(false, "worlds.players", "Toggle off if you have an anticheat. This will make hit detection better but could allow more cheats.");
    public static final ConfigSetting<Boolean> useSystemTimeForNoDamageTicks = new ConfigSetting<>(false, "worlds.players", "Uses system time for no damage ticks, this makes hit delay more accurate in combination with processPacketsInBetweenTicks");
    public static final ConfigSetting<Boolean> playerTeleportTracker = new ConfigSetting<>(true, "worlds.players", "Queues teleports to have more accuracy reducing ghost blocks by tracking player onGround properly");
    public static final ConfigSetting<Boolean> playerBorderDamage = new ConfigSetting<>(false, "worlds.players");
    public static final ConfigSetting<Boolean> playerMovedTooQuicklyCheck = new ConfigSetting<>(true, "worlds.players", "Toggle spigots moved too quickly check.");
    public static final ConfigSetting<Boolean> checkPlayerSleep = new ConfigSetting<>(true, "worlds.players");
    public static final ConfigSetting<Boolean> playerIdleTimer = new ConfigSetting<>(false, "worlds.players");
    public static final ConfigSetting<Boolean> playerPingInterpolation = new ConfigSetting<>(true, "worlds.players", "Should the player's ping be 'interpolated' (this is default mc and prevents spikes from showing up heavily)");
    public static final ConfigSetting<Double> playerPhaseLeniency = new ConfigSetting<>(1E-7D, "worlds.players", "Defines the length a player can go inside a block, if you experience issues with server setting back due to phase, we recommend setting it to 0.0625");
    public static final ConfigSetting<Integer> invulnerableTicks = new ConfigSetting<>(60, "worlds.players", "How many ticks should the player be invulnerable when they join");
    public static final ConfigSetting<Integer> trackerTicks = new ConfigSetting<>(2, "worlds.players", "How often (in ticks) should the player position be updated");
    public static final ConfigSetting<Boolean> playerPhaseChestsAndAnvils = new ConfigSetting<>(false, "worlds.players", "Toggles chests & anvil bounding boxes, it is only recommended enabling this if you want to have protection against people glitching through chests & anvils");
    public static final ConfigSetting<Integer> trackerDeltaAccuracy = new ConfigSetting<>(4, "worlds.players", "How much movement should a player have until his delta is broadcasted. Choose between 1 and 4. (1 = 0.03125, 4 is default spigot)");
    public static final ConfigSetting<Boolean> dynamicParalellisedTracking = new ConfigSetting<>(true, "worlds.players", "Async player tracking. Server will decide when it should be used");
    public static final ConfigSetting<Integer> playersNeededParalellisedTracking = new ConfigSetting<>(100, "worlds.players", "How many players should be tracked for us to run paralellised");
    public static final ConfigSetting<Boolean> hideEntitiesThrownHidden = new ConfigSetting<>(false, "worlds.players", "Toggle hiding entities thrown by hidden players");
    public static final ConfigSetting<Boolean> itemBreakSoundSelf = new ConfigSetting<>(true, "worlds.players", "Should players hear their own item break sound");
    public static final ConfigSetting<Boolean> randomizeItemPickup = new ConfigSetting<>(false, "worlds.players", "Should item pickup be more randomized (this delays the pickup by a single tick to select a random player)");
    public static final ConfigSetting<Boolean> protRandomness = new ConfigSetting<>(true, "worlds.players", "Toggle protection randomness (HCF server toggle off and check below)");
    public static final ConfigSetting<Boolean> protRandomnessIfDisabledUseMedian = new ConfigSetting<>(false, "worlds.players", "Uses the median if prot randomness is disabled");
    public static final ConfigSetting<Double> protectionModifier = new ConfigSetting<>(25.0, "worlds.players", "Protection damage modifier. If prot randomness is disabled make sure to change this to 20-23. Lower for more damage and higher for less damage");
    public static final ConfigSetting<Double> armorDamageDivision = new ConfigSetting<>(4.0, "worlds.players", "Armor damage modifier (HCF should be 12)");
    public static final ConfigSetting<Float> armorDurabilityRandomness = new ConfigSetting<>(0.6F, "worlds.players", "Armor durability random modifier (lower is less chance item takes damage)");
    public static final ConfigSetting<Boolean> optimizePlayerPrinter = new ConfigSetting<>(false, "worlds.players", "Remove block place delay");
    public static final ConfigSetting<Boolean> autoRespawnPlayer = new ConfigSetting<>(false, "worlds.players");
    public static final ConfigSetting<Boolean> autoRemovePotionAfterDrink = new ConfigSetting<>(false, "worlds.players", "Should the potion bottle automatically remove itself after a player drank it");
    public static final ConfigSetting<Boolean> milkOnlyRemovesBadEffects = new ConfigSetting<>(false, "worlds.players", "Toggle this to make milk only remove bad effects from the player (this is useful for custom encahnts HCF maps)");
    public static final ConfigSetting<Double> expandArrowBoundingBox = new ConfigSetting<>(0.0D, "worlds.players", "Suggested: 0.1-0.5. Expands the bounding box of an arrow (only for hitting players) to make it more likely to hit. HCF Plugins can apply a 'noBoxExpand' metadata value (type: UUID of entity collection) to prevent the expanded arrow box size to work on teammates.");
    public static final ConfigSetting<Integer> maxChatLength = new ConfigSetting<>(100, "worlds.players", "What should the max chat message length, increase this together with LunarClient Apollo to allow players to have longer chat messages on LunarClient");
    public static final ConfigSetting<List<String>> potionLaunchOnClick = new ConfigSetting<>(Arrays.asList("HOPPER", "CHEST", "ENDER_CHEST"), "worlds.players");

    // Compensation ticks
    public static final ConfigSetting<Boolean> compensatedEating = new ConfigSetting<>(true, "worlds.players.compensated-ticks", "Should the server simulate ticks to compensate food, milk and potions for latency.");
    public static final ConfigSetting<Boolean> compensatedPotions = new ConfigSetting<>(false, "worlds.players.compensated-ticks", "Should the server allow splashing potions on the shooter faster to compensate for latency.");

    // Projectile Interpolation
    public static final ConfigSetting<Boolean> arrowInterpolationRegistration = new ConfigSetting<>(true, "worlds.interpolation", "Should arrow hit registration be improved by accounting for interpolation");
    public static final ConfigSetting<Boolean> arrowInterpolationRegistrationOnly = new ConfigSetting<>(false, "worlds.interpolation", "Only use the interpolation box for arrow hit registration");
    public static final ConfigSetting<Boolean> rodInterpolationRegistration = new ConfigSetting<>(true, "worlds.interpolation", "Should rod hit registration be improved by accounting for interpolation");
    public static final ConfigSetting<Boolean> rodInterpolationRegistrationOnly = new ConfigSetting<>(false, "worlds.interpolation", "Only use the interpolation box for rod hit registration");
    public static final ConfigSetting<Boolean> projectileInterpolationRegistration = new ConfigSetting<>(true, "worlds.interpolation", "Should generic projectiles hit registration be improved by accounting for interpolation");
    public static final ConfigSetting<Boolean> projectileInterpolationRegistrationOnly = new ConfigSetting<>(false, "worlds.interpolation", "Only use the interpolation box for generic projectiles hit registration");

    // Networking
    public static final ConfigSetting<Boolean> ipConsoleLog = new ConfigSetting<>(false, "worlds.players.networking");
    public static final ConfigSetting<Boolean> ioUring = new ConfigSetting<>(false, "worlds.players.networking", "Use IO Uring if available (compression won't be enabled when this option is turned on)");
    public static final ConfigSetting<Boolean> adaptiveAllocator = new ConfigSetting<>(false, "worlds.players.networking", "Use adaptive allocator");
    public static final ConfigSetting<Boolean> networkBlockingJoin = new ConfigSetting<>(true, "worlds.players.networking", "PaperSpigot patch for preventing blocking while ticking. Toggle off if you have issues with your anticheat on join.", false);
    public static final ConfigSetting<Boolean> tickPlayerLatency = new ConfigSetting<>(true, "worlds.players.networking", "Tick player latency on tablist");
    public static final ConfigSetting<Integer> parentNettyThreads = new ConfigSetting<>(1, "worlds.players.networking", "1 Is sufficient as it is just responsible for accepting connections and offloading to child group", false);
    public static final ConfigSetting<Integer> childNettyThreads = new ConfigSetting<>(0, "worlds.players.networking", "Default is 4, 0 is recommended which uses all processors available but will increase cpu usage.", false);
    public static final ConfigSetting<Boolean> fastKeepAlive = new ConfigSetting<>(false, "worlds.players.networking", "Should we sent out a keepalive on player join and after they ticked once");
    public static final ConfigSetting<Long> keepAliveUpdateFrequency = new ConfigSetting<>(40L, "worlds.players.networking", "How often (in ticks) should we send keepalive packets");
    public static final ConfigSetting<Boolean> calculatePacketSize = new ConfigSetting<>(false, "worlds.players.networking", "Should we calculate the packet size before allocating the buffer the packet will be written to, this reduces direct memory by using more CPU to calculate expected bytes written.");
    public static final ConfigSetting<Boolean> nettyWatchdog = new ConfigSetting<>(false, "worlds.players.networking", "Should we check for netty thread lagouts, this allows you to find potential crash exploits that people are abusing, or a plugin which is extremely slow");

    // Better Slowdown
    public static final ConfigSetting<Boolean> betterSlowdownEnabled = new ConfigSetting<>(true, "worlds.players.betterslowdown", "Should we run the Spigot implementation of BetterSlowdown https://github.com/Beaness/BetterSlowdown, this has better anticheat compatibility");
    public static final ConfigSetting<String> betterSlowdownFallbackMode = new ConfigSetting<>("CLIENT", "worlds.players.betterslowdown", "What fallback mode should we use (read github for config for info)");
    public static final ConfigSetting<Boolean> betterSlowdownAlwaysAddSprint = new ConfigSetting<>(true, "worlds.players.betterslowdown", "Should BetterSlowdown always add sprint when a player's speed is modified, this is definitely recommended for HCF servers so Bard speed effect doesn't break");

    // Cps cap
    public static final ConfigSetting<Boolean> cpsCapEnabled = new ConfigSetting<>(false, "worlds.players.cps-cap", "Should the cps penalty cap be enabled");
    public static final ConfigSetting<Boolean> cpsCapSwordOnly = new ConfigSetting<>(false, "worlds.players.cps-cap", "Should only the cps of swinging your sword be counted");
    public static final ConfigSetting<Integer> cpsCap = new ConfigSetting<>(15, "worlds.players.cps-cap", "What is the maximum cps the player can achieve (inclusive)");
    public static final ConfigSetting<Integer> cpsCapPenaltyTicks = new ConfigSetting<>(30, "worlds.players.cps-cap", "How long should the player not be able to hit while being penalized (20 ticks = 1 second)");
    public static final ConfigSetting<Boolean> cpsCapSendMessage = new ConfigSetting<>(true, "worlds.players.cps-cap");
    public static final ConfigSetting<String> cpsCapMessage = new ConfigSetting<>("&cYou are clicking over %cps% CPS. Click below this to make sure your hits dont cancel.", "worlds.players.cps-cap", false);

    // Knockback
    public static final ConfigSetting<String> globalActiveKnockback = new ConfigSetting<>("Default", "worlds.players.knockback", "Which profile should we use as the default", false);
    public static final ConfigSetting<Boolean> overrideDefaultKnockback = new ConfigSetting<>(true, "worlds.players.knockback", "Should we use our custom knockback");
    public static final ConfigSetting<Boolean> nonPlayerEntitiesOverrideDefaultKnockback = new ConfigSetting<>(false, "worlds.players.knockback", "Should non player entities use the custom kb system");
    public static final ConfigSetting<Boolean> overrideRodKnockback = new ConfigSetting<>(true, "worlds.players.knockback", "Should we use our custom knockback for rod knockback");
    public static final ConfigSetting<Boolean> overrideArrowKnockback = new ConfigSetting<>(true, "worlds.players.knockback", "Should we use our custom knockback for arrow knockback");
    public static final ConfigSetting<Boolean> overrideOnlyHealthPotion = new ConfigSetting<>(true, "worlds.players.knockback", "Should we use our custom knockback for only health potions");

    // Player patches
    public static final ConfigSetting<Boolean> patchArrowBounceBug = new ConfigSetting<>(true, "worlds.players.patches", "Toggles the arrow hit delay in knockback profiles.");
    public static final ConfigSetting<Boolean> patchDoubleHitBug = new ConfigSetting<>(false, "worlds.players.patches", "Toggles the double hit bug fix");
    public static final ConfigSetting<Boolean> patchDropEatRunBug = new ConfigSetting<>(false, "worlds.players.patches", "Prevents the player from exploiting a drop bug to run after dropping food while eating, not compatible with the other patches");
    public static final ConfigSetting<Boolean> patchDropEatBug = new ConfigSetting<>(true, "worlds.players.patches", "Releases player's item if they drop & eat at the same time");
    public static final ConfigSetting<Boolean> patchRunEatBug = new ConfigSetting<>(true, "worlds.players.patches", "Prevents the player from running & eating in all situations");
    public static final ConfigSetting<Boolean> patchItemDesyncBug = new ConfigSetting<>(true, "worlds.players.patches", "Minecraft client can sometimes desync the use of an item due to set slot updates to items, by enabling this patch it will reduce this desync because it will no longer send durability updates to the holding item. Other causes like plugins updating the inventory can still desync it.");
    public static final ConfigSetting<Boolean> patchHealthRendering = new ConfigSetting<>(true, "worlds.players.patches", "The minecraft client ceils the health value sent by the server which means 19.001 health becomes full HP, this patch fixes this issue by rounding the health before sending it to the client");
    public static final ConfigSetting<Boolean> patchGhostBuckets = new ConfigSetting<>(true, "worlds.players.patches", "This makes sure the server uses the correct location for placing liquids by waiting for the client tick packet");
    public static final ConfigSetting<Boolean> patchProjectileMisdirection = new ConfigSetting<>(true, "worlds.players.patches", "This makes the server use the correct yaw & pitch for projectiles (does not include bows)");
    public static final ConfigSetting<Boolean> patchBowMisdirection = new ConfigSetting<>(true, "worlds.players.patches", "This makes the server use the correct yaw & pitch for bows");
    public static final ConfigSetting<Boolean> patchProjectileOffset = new ConfigSetting<>(false, "worlds.players.patches", "This removes the projectile offset (to the right)");
    public static final ConfigSetting<Boolean> patchHCFRegenBug = new ConfigSetting<>(true, "worlds.players.patches", "This makes regeneration weaker as players in teamfights are often invincible with regular regen.");
    public static final ConfigSetting<Boolean> obfuscateEntityEquipment = new ConfigSetting<>(true, "worlds.players.patches", "Obfuscates equipment to deny a few cheats");

    // Menus
    public static final ConfigSetting<Boolean> fillerEnabled = new ConfigSetting<>(true, "worlds.players.menus", false);
    public static final ConfigSetting<String> fillerType = new ConfigSetting<>("STAINED_GLASS_PANE", "worlds.players.menus", false);
    public static final ConfigSetting<Integer> fillerData = new ConfigSetting<>(7, "worlds.players.menus", false);
    public static final ConfigSetting<String> pageType = new ConfigSetting<>("CARPET", "worlds.players.menus", false);
    public static final ConfigSetting<Integer> pageData = new ConfigSetting<>(2, "worlds.players.menus", false);
    public static final ConfigSetting<String> pageBackDisplay = new ConfigSetting<>("&6Previous Page", "worlds.players.menus", false);
    public static final ConfigSetting<List<String>> pageBackLore = new ConfigSetting<>(Collections.singletonList("&e(Current Page: &2%page%/%max-pages%&e)"), "worlds.players.menus", false);
    public static final ConfigSetting<String> pageForwardDisplay = new ConfigSetting<>("&6Next Page", "worlds.players.menus", false);
    public static final ConfigSetting<List<String>> pageForwardLore = new ConfigSetting<>(Collections.singletonList("&e(Current Page: &2%page%/%max-pages%&e)"), "worlds.players.menus", false);
    public static final ConfigSetting<String> backButtonType = new ConfigSetting<>("BED", "worlds.players.menus", false);
    public static final ConfigSetting<Integer> backButtonData = new ConfigSetting<>(0, "worlds.players.menus", false);
    public static final ConfigSetting<String> backButtonDisplay = new ConfigSetting<>("&cBack", "worlds.players.menus", false);

    // Mobs
    public static final ConfigSetting<Boolean> mobAI = new ConfigSetting<>(true, "worlds.mobs", "Toggle this option to disable mobAI");
    public static final ConfigSetting<Boolean> mobAISpawners = new ConfigSetting<>(true, "worlds.mobs", "Toggle this option to so mob AI works for entities that spawn from spawners (overrides mobAI)");
    public static final ConfigSetting<Boolean> mobAIHorses = new ConfigSetting<>(true, "worlds.mobs", "Toggle this option to make it so mob AI works for horses (overrides mobAI)");
    public static final ConfigSetting<Boolean> naturalMobSpawn = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> ironGolemFallDamage = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> snowGolemFallDamage = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> babyZombieSpawning = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> zombieOnChickenSpawning = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> villagerZombieSpawning = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> skeletonOnSpiderSpawning = new ConfigSetting<>(true, "worlds.mobs");
    public static final ConfigSetting<Boolean> entityCollisions = new ConfigSetting<>(true, "worlds.mobs", "Toggle this off if you want the best performance");
    public static final ConfigSetting<Boolean> playerCollisions = new ConfigSetting<>(false, "worlds.mobs", "Should collision be ran on player entities, this affects their kb when you are close to someone. Enable this for vanilla behaivour.");
    public static final ConfigSetting<Integer> entityCollisionsDelay = new ConfigSetting<>(1, "worlds.mobs", "A delay of 4 is recommended");

    // Factions
    public static final ConfigSetting<Boolean> fixFreecamCegging = new ConfigSetting<>(false, "factions", "Only enable if it is an issue! May cause performance issues");
    public static final ConfigSetting<Boolean> sandMerging = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> tntMerging = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> hidePistonAnimations = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> hideTntEntity = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> hideSandEntity = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> fixSandChunkUnloading = new ConfigSetting<>(true, "factions");
    public static final ConfigSetting<Boolean> optimizeTNTMovement = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> optimizeSandMovement = new ConfigSetting<>(false, "factions");
    public static final ConfigSetting<Boolean> fixEastWestCannon = new ConfigSetting<>(true, "factions");

    // Durability checker
    public static final ConfigSetting<Boolean> explosionDestroyer = new ConfigSetting<>(false, "factions.durability");
    public static final ConfigSetting<Double> explosionBlockPower = new ConfigSetting<>(1.12D, "factions.durability", "Adjust explosion block power");
    public static final ConfigSetting<Double> explosionEntityPower = new ConfigSetting<>(2.0D, "factions.durability", "Adjust explosion entity power");
    public static final ConfigSetting<String> durabilityItemChecker = new ConfigSetting<>("potato", "factions.durability", false);
    public static final ConfigSetting<Boolean> damageOnlyByTNT = new ConfigSetting<>(false, "factions.durability");
    public static final ConfigSetting<List<String>> blockDurabilities = new ConfigSetting<>(Arrays.asList("obsidian:3", "bedrock:5", "end_stone:5"), "factions.durability", false);
    public static final ConfigSetting<List<String>> blockResistances = new ConfigSetting<>(Arrays.asList("obsidian:35.0", "bedrock:60.0", "end_stone:45.0", "anvil:2000.0"), "factions.durability", false);

    public AzuriteConfig(Azurite instance) {
        super(instance, "lushspigot", CC.getConfigHeader("LushSpigot configuration", "You will find all the main mechanics here"));
    }
}
