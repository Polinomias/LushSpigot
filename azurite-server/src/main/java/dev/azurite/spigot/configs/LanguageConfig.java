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
public class LanguageConfig extends Config {

    // Global
    public static final ConfigSetting<String> insufficientPerm = new ConfigSetting<>("&6LushSpigot &7┃ &cYou do not have access to this command.", "messages");
    public static final ConfigSetting<String> onlyPlayer = new ConfigSetting<>("&6This command can only be used by players.", "messages");
    public static final ConfigSetting<String> playerNotFound = new ConfigSetting<>("&ePlayer &6%player% &ecould not be found.", "messages");
    public static final ConfigSetting<String> notValidType = new ConfigSetting<>("&eValue &6%value% &eis not type &a%type%&e.", "messages");

    // Player
    public static final ConfigSetting<String> disconnectSpam = new ConfigSetting<>("disconnect.spam", "messages.player");
    public static final ConfigSetting<String> loggedInAnotherLocation = new ConfigSetting<>("You logged in from another location", "messages.player");
    public static final ConfigSetting<String> factionsDurabilityChecker = new ConfigSetting<>("&eDurability: &6%durability%", "messages.player");

    // Commands
    public static final ConfigSetting<String> playerPing = new ConfigSetting<>("&6[Ping] &eYour Ping: &6%ping%ms", "messages.command.ping-command");
    public static final ConfigSetting<String> otherPlayerPing = new ConfigSetting<>("&6[Ping] &e%player%'s Ping: &6%ping%ms", "messages.command.ping-command");
    public static final ConfigSetting<String> configReloaded = new ConfigSetting<>("&eConfigs have been reloaded in &6%ms%ms&e.", "messages.command.config-command");
    public static final ConfigSetting<String> clearedLag = new ConfigSetting<>("&eYou have cleared &6%entities% &eentities.", "messages.command.clear-lag-command");
    public static final ConfigSetting<String> setMaxPlayersUsage = new ConfigSetting<>("&cUsage: /setmaxplayers <amount>", "messages.command.set-max-players-command");
    public static final ConfigSetting<String> setMaxPlayers = new ConfigSetting<>("&eSet max players to &6%amount% &eplayers.", "messages.command.set-max-players-command");
    public static final ConfigSetting<String> unloadedChunks = new ConfigSetting<>("&eYou have unloaded &6%amount% &echunks.", "messages.command.unload-chunks-command");

    public static final ConfigSetting<List<String>> versionMessage = new ConfigSetting<>(Collections.singletonList(
            "&fThis server is running &6LushSpigot &fversion 1.8.8-R0.1-SNAPSHOT."
    ), "messages.command.version-command");

    public static final ConfigSetting<List<String>> tpsMessage = new ConfigSetting<>(Arrays.asList(
            "&7&m-------------------------",
            "&6[Server TPS]",
            "&f(TPS from 1s, 5s, 15s: %server_tps%&f)",
            "&f(Memory: &e%free_memory%&7/&e%max_memory% MB&f) &7- &f(Uptime: &6%uptime%&f)",
            "&f(Threads: &b%threads%&f) &7- &f(Alive: &a%alive%&f, Interrupted: &c%interrupted%&f, Daemon: &9%daemon%&f)",
            "&f(Chunks: &2%chunks%&f) &7- &f(Players: &c%players%&7/&c%max_players%&f)",
            "&f(Entities: &3%entities%&f) &7- &f(Tile Entities: &e%tiles%&f)",
            "&7&m-------------------------"
    ), "messages.command.tps-command");

    // No track
    public static final ConfigSetting<String> noTrackUsage = new ConfigSetting<>("&cUsage: /notrack <range>", "messages.no-track");
    public static final ConfigSetting<String> noTrackSet = new ConfigSetting<>("&eUpdated no track range to &6%range%&e.", "messages.no-track");

    // Knockback
    public static final ConfigSetting<List<String>> knockbackUsage = new ConfigSetting<>(Arrays.asList(
            "&7&m-------------------------",
            "&6[Knockback Usage]",
            "%commands%",
            "&7&m-------------------------"
    ), "messages.knockback");
    public static final ConfigSetting<String> profileNotFound = new ConfigSetting<>("&eProfile &6%name% &ecould not be found.", "messages.knockback");

    // Create
    public static final ConfigSetting<String> createUsage = new ConfigSetting<>("&6- &f/knockback create <name>", "messages.knockback.knockback-create");
    public static final ConfigSetting<String> createHover = new ConfigSetting<>("&eClick to create a new profile.", "messages.knockback.knockback-create");
    public static final ConfigSetting<String> createExists = new ConfigSetting<>("&eProfile &6%name% &ealready exists.", "messages.knockback.knockback-create");
    public static final ConfigSetting<String> createProfile = new ConfigSetting<>("&eProfile &6%name% &ehas been created.", "messages.knockback.knockback-create");

    // Delete
    public static final ConfigSetting<String> deleteUsage = new ConfigSetting<>("&6- &f/knockback delete <name>", "messages.knockback.knockback-delete");
    public static final ConfigSetting<String> deleteHover = new ConfigSetting<>("&eClick to delete a profile.", "messages.knockback.knockback-delete");
    public static final ConfigSetting<String> deleteActive = new ConfigSetting<>("&eYou cannot delete &6%name% &eas it is a active profile.", "messages.knockback.knockback-delete");
    public static final ConfigSetting<String> deleteProfile = new ConfigSetting<>("&eProfile &6%name% &ehas been deleted.", "messages.knockback.knockback-delete");

    // List
    public static final ConfigSetting<String> listUsage = new ConfigSetting<>("&6- &f/knockback list", "messages.knockback.knockback-list");
    public static final ConfigSetting<String> listHover = new ConfigSetting<>("&eClick to list profiles.", "messages.knockback.knockback-list");
    public static final ConfigSetting<String> listName = new ConfigSetting<>("&6- &f%name%", "messages.knockback.knockback-list");
    public static final ConfigSetting<String> listNameActive = new ConfigSetting<>("&6- &2%name% &7(Active)", "messages.knockback.knockback-list");
    public static final ConfigSetting<String> listNameHover = new ConfigSetting<>("&eClick to view &6%name%''s &evalues.", "messages.knockback.knockback-list");
    public static final ConfigSetting<List<String>> listMessage = new ConfigSetting<>(Arrays.asList(
            "&7&m-------------------------",
            "&6[Knockback Profiles]",
            "%profiles%",
            "&7&m-------------------------"
    ), "messages.knockback.knockback-list");

    // Set Type
    public static final ConfigSetting<String> setTypeUsage = new ConfigSetting<>("&6- &f/knockback settype <name> <ADVANCED|SIMPLE|CONSTANT>", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeHover = new ConfigSetting<>("&eClick to change a profiles type.", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeAlready = new ConfigSetting<>("&eProfile &6%name% &eis already type &c%type%&e.", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeNotFound = new ConfigSetting<>("&eProfile type needs to be: &6Simple/Advanced", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypePrefix = new ConfigSetting<>("&eClick new type: ", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeSimple = new ConfigSetting<>("&b[Simple]", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeAdvanced = new ConfigSetting<>("&4[Advanced]", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeSimpleHover = new ConfigSetting<>("&eClick to change profile to &6Simple&e.", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setTypeAdvancedHover = new ConfigSetting<>("&eClick to change profile to &6Advanced&e.", "messages.knockback.knockback-settype");
    public static final ConfigSetting<String> setType = new ConfigSetting<>("&eProfile &6%name% &eis now type &c%type%&e.", "messages.knockback.knockback-settype");

    // Set Active
    public static final ConfigSetting<String> setActiveUsage = new ConfigSetting<>("&6- &f/knockback setactive <name>", "messages.knockback.knockback-setactive");
    public static final ConfigSetting<String> setActiveHover = new ConfigSetting<>("&eClick to set an active profile.", "messages.knockback.knockback-setactive");
    public static final ConfigSetting<String> setActiveAlready = new ConfigSetting<>("&eProfile &6%name% &eis already active.", "messages.knockback.knockback-setactive");
    public static final ConfigSetting<String> setActive = new ConfigSetting<>("&eProfile &6%name% &eis now globally active.", "messages.knockback.knockback-setactive");

    // View
    public static final ConfigSetting<String> viewUsage = new ConfigSetting<>("&6- &f/knockback view <name>", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewHover = new ConfigSetting<>("&eClick to view a profile.", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewSetting = new ConfigSetting<>("&6- &f%setting%&7: &6%value%", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewSettingHover = new ConfigSetting<>("&eClick to set a new value for &6%setting%&e.", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewSetActiveClick = new ConfigSetting<>("&a[Set Active]", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewSetActiveClickHover = new ConfigSetting<>("&eClick to set profile &6%name% &eactive.", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewDeleteClick = new ConfigSetting<>("&c[Delete]", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewDeleteClickHover = new ConfigSetting<>("&eClick to delete &6%name%&e.", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewEditClick = new ConfigSetting<>("&6[Edit]", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewEditHover = new ConfigSetting<>("&eClick to edit &6%name%&e.", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewSetTypeClick = new ConfigSetting<>("&6[Change Knockback Type]", "messages.knockback.knockback-view");
    public static final ConfigSetting<String> viewSetTypeHover = new ConfigSetting<>("&eClick to change knockback type for &6%name%&e.", "messages.knockback.knockback-view");
    public static final ConfigSetting<List<String>> viewMessage = new ConfigSetting<>(Arrays.asList(
            "&7&m-------------------------",
            "&6[%name%] &7(%type%)",
            "%values%",
            "%clickables%",
            "%settype%",
            "&7&m-------------------------"
    ), "messages.knockback.knockback-view");

    // Edit
    public static final ConfigSetting<String> editUsage = new ConfigSetting<>("&6- &f/knockback edit <name> <setting> <value>", "messages.knockback.knockback-edit");
    public static final ConfigSetting<String> editHover = new ConfigSetting<>("&eClick to edit a profiles values.", "messages.knockback.knockback-edit");
    public static final ConfigSetting<String> editSettingNotFound = new ConfigSetting<>("&eSetting &6%setting% &ecould not be found.", "messages.knockback.knockback-edit");
    public static final ConfigSetting<String> editTypeNewValue = new ConfigSetting<>("&eType a value for &6%setting% &e(Current: &2%current%&e) &eType &ccancel &eto cancel.", "messages.knockback.knockback-edit");
    public static final ConfigSetting<String> editCancelled = new ConfigSetting<>("&eEditing for value &6%setting% &ehas been cancelled.", "messages.knockback.knockback-edit");
    public static final ConfigSetting<String> editSettingValue = new ConfigSetting<>("&eSet the value of &6%setting% &eto &2%value% &efor profile &c%profile%&e.", "messages.knockback.knockback-edit");

    // Edit menu
    public static final ConfigSetting<String> editMenuUsage = new ConfigSetting<>("&6- &f/knockback editmenu <name>", "messages.knockback.knockback-editmenu");
    public static final ConfigSetting<String> editMenuHover = new ConfigSetting<>("&eClick to edit a profile.", "messages.knockback.knockback-editmenu");

    // Set
    public static final ConfigSetting<String> setUsage = new ConfigSetting<>("&6- &f/knockback set <name> <player>", "messages.knockback.knockback-set");
    public static final ConfigSetting<String> setHover = new ConfigSetting<>("&eClick to set a players profile.", "messages.knockback.knockback-set");
    public static final ConfigSetting<String> setProfile = new ConfigSetting<>("&eSet profile &6%profile% &eto player &2%player%&e.", "messages.knockback.knockback-set");

    // Clear
    public static final ConfigSetting<String> clearUsage = new ConfigSetting<>("&6- &f/knockback clear <player>", "messages.knockback.knockback-clear");
    public static final ConfigSetting<String> clearHover = new ConfigSetting<>("&eClick to clear a players profile.", "messages.knockback.knockback-clear");
    public static final ConfigSetting<String> clearProfile = new ConfigSetting<>("&eReset &6%player%&e''s active profile.", "messages.knockback.knockback-clear");

    // Config edits
    public static final ConfigSetting<String> configEditNewValue = new ConfigSetting<>("&eType a value for &6%setting% &e(Current: &2%current%&e) &eType &ccancel &eto cancel.", "messages.config-editing");
    public static final ConfigSetting<String> configEditCancelled = new ConfigSetting<>("&eEditing for value &6%setting% &ehas been cancelled.", "messages.config-editing");
    public static final ConfigSetting<String> configEditSetValue = new ConfigSetting<>("&eSet the value of &6%setting% &eto &2%value%&e.", "messages.config-editing");

    public LanguageConfig(Azurite azurite) {
        super(azurite, "language", CC.getConfigHeader("Messages configuration", "You will find all the language here"));
    }
}