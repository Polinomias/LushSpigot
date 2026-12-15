package dev.azurite.spigot.command;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.knockback.IKnockback;
import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.framework.commands.Command;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackManager;
import dev.azurite.spigot.knockback.KnockbackType;
import dev.azurite.spigot.knockback.extra.KnockbackEdit;
import dev.azurite.spigot.menu.ConfigEditMenu;
import dev.azurite.spigot.utils.fanciful.FancyMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class KnockbackCommand extends Command {

    public KnockbackCommand() {
        super("knockback");
        this.setPermission("lushspigot.knockback");
        this.setAliases(Arrays.asList("kb", "kbprofiles"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return;
        }

        KnockbackManager manager = Azurite.getInstance().getKnockbackManager();

        switch (args[0].toLowerCase()) {
            case "create":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.createUsage.getValue());
                    return;
                }

                String create = args[1];

                if (manager.getByName(create) != null) {
                    sendMessage(sender, LanguageConfig.createExists.getValue()
                            .replace("%name%", create)
                    );
                    return;
                }

                IKnockback knockback = manager.createProfile(create);
                sendMessage(sender, LanguageConfig.createProfile.getValue()
                        .replace("%name%", knockback.getName())
                );
                return;

            case "delete":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.deleteUsage.getValue());
                    return;
                }

                String delete = args[1];

                if (manager.getByName(delete) == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", delete)
                    );
                    return;
                }

                if (manager.getActiveProfile().getName().equalsIgnoreCase(delete)) {
                    sendMessage(sender, LanguageConfig.deleteActive.getValue()
                            .replace("%name%", delete)
                    );
                    return;
                }

                manager.deleteProfile(delete);
                sendMessage(sender, LanguageConfig.deleteProfile.getValue()
                        .replace("%name%", delete)
                );
                return;

            case "list":
                for (String s : LanguageConfig.listMessage.getValue()) {
                    if (!s.equalsIgnoreCase("%profiles%")) {
                        sendMessage(sender, s);
                        continue;
                    }

                    for (IKnockback profile : manager.getProfiles()) {
                        String name = (profile.isActive() ? LanguageConfig.listNameActive.getValue() : LanguageConfig.listName.getValue());
                        new FancyMessage(name.replace("%name%", profile.getName()).replace("%type%", profile.getType()))
                                .tooltip(LanguageConfig.listNameHover.getValue().replace("%name%", profile.getName()))
                                .command("/knockback view " + profile.getName())
                                .send(sender);
                    }
                }
                return;

            case "settype":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.setTypeUsage.getValue());
                    return;
                }

                Knockback changingType = (Knockback) manager.getByName(args[1]);
                KnockbackType type;

                if (changingType == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", args[1])
                    );
                    return;
                }

                if (args.length == 2) {
                    new FancyMessage(LanguageConfig.setTypePrefix.getValue())
                            .then(LanguageConfig.setTypeSimple.getValue())
                            .tooltip(LanguageConfig.setTypeSimpleHover.getValue())
                            .command("/knockback settype " + changingType.getName() + " SIMPLE")
                            .then(" ")
                            .then(LanguageConfig.setTypeAdvanced.getValue())
                            .tooltip(LanguageConfig.setTypeAdvancedHover.getValue())
                            .command("/knockback settype " + changingType.getName() + " ADVANCED")
                            .send(sender);
                    return;
                }

                try {

                    type = KnockbackType.valueOf(args[2]);

                } catch (IllegalArgumentException e) {
                    sendMessage(sender, LanguageConfig.setTypeNotFound.getValue());
                    return;
                }

                if (changingType.getKnockbackType() == type) {
                    sendMessage(sender, LanguageConfig.setTypeAlready.getValue()
                            .replace("%name%", changingType.getName())
                            .replace("%type%", type.getDisplayName())
                    );
                    return;
                }

                changingType.knockbackType.set(type.name(), true);
                sendMessage(sender, LanguageConfig.setType.getValue()
                        .replace("%name%", changingType.getName())
                        .replace("%type%", type.getDisplayName())
                );
                return;

            case "setactive":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.setActiveUsage.getValue());
                    return;
                }

                IKnockback active = manager.getByName(args[1]);

                if (active == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", args[1])
                    );
                    return;
                }

                if (manager.getActiveProfile().getName().equalsIgnoreCase(active.getName())) {
                    sendMessage(sender, LanguageConfig.setActiveAlready.getValue()
                            .replace("%name%", active.getName())
                    );
                    return;
                }

                manager.setActiveProfile(active);
                sendMessage(sender, LanguageConfig.setActive.getValue()
                        .replace("%name%", active.getName())
                );
                return;

            case "view":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.viewUsage.getValue());
                    return;
                }

                IKnockback view = manager.getByName(args[1]);

                if (view == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", args[1])
                    );
                    return;
                }

                for (String s : LanguageConfig.viewMessage.getValue()) {
                    if (s.equalsIgnoreCase("%values%")) {
                        for (ConfigSetting<?> setting : ((Knockback) view).getActiveSettings()) {
                            UnaryOperator<String> replacer = string -> string
                                    .replace("%setting%", setting.getName())
                                    .replace("%type%", view.getType())
                                    .replace("%value%", setting.getValue().toString());

                            new FancyMessage(replacer.apply(LanguageConfig.viewSetting.getValue()))
                                    .tooltip(replacer.apply(LanguageConfig.viewSettingHover.getValue()))
                                    .command("/knockback edit " + view.getName() + " " + setting.getName())
                                    .send(sender);
                        }
                        continue;
                    }

                    if (s.equalsIgnoreCase("%clickables%")) {
                        UnaryOperator<String> replacer = string -> string.replace("%name%", view.getName());
                        new FancyMessage(LanguageConfig.viewSetActiveClick.getValue())
                                .tooltip(replacer.apply(LanguageConfig.viewSetActiveClickHover.getValue()))
                                .command("/knockback setactive " + view.getName())
                                .then(" ")
                                .then(LanguageConfig.viewDeleteClick.getValue())
                                .tooltip(replacer.apply(LanguageConfig.viewDeleteClickHover.getValue()))
                                .command("/knockback delete " + view.getName())
                                .then(" ")
                                .then(LanguageConfig.viewEditClick.getValue())
                                .tooltip(replacer.apply(LanguageConfig.viewEditHover.getValue()))
                                .command("/knockback editmenu " + view.getName())
                                .send(sender);
                        continue;
                    }

                    if (s.equalsIgnoreCase("%settype%")) {
                        UnaryOperator<String> replacer = string -> string.replace("%name%", view.getName());
                        new FancyMessage(LanguageConfig.viewSetTypeClick.getValue())
                                .tooltip(replacer.apply(LanguageConfig.viewSetTypeHover.getValue()))
                                .command("/knockback settype " + view.getName())
                                .send(sender);
                        continue;
                    }

                    sendMessage(sender, s
                            .replace("%name%", view.getName())
                            .replace("%type%", view.getType())
                    );
                }
                return;

            case "edit":
                if (args.length < 3) {
                    sendMessage(sender, LanguageConfig.editUsage.getValue());
                    return;
                }

                Knockback editing = (Knockback) manager.getByName(args[1]);

                if (editing == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", args[1])
                    );
                    return;
                }

                ConfigSetting<?> configSetting = editing.getActiveSetting(args[2]);

                if (configSetting == null) {
                    sendMessage(sender, LanguageConfig.editSettingNotFound.getValue()
                            .replace("%setting%", args[2])
                    );
                    return;
                }

                if (args.length == 4) {
                    Object value = configSetting.parseValue(args[3]);

                    if (value == null) {
                        sendMessage(sender, LanguageConfig.notValidType.getValue()
                                .replace("%value%", args[3])
                                .replace("%type%", configSetting.getValue().getClass().getSimpleName())
                        );
                        return;
                    }

                    configSetting.set(value, true);
                    sendMessage(sender, LanguageConfig.editSettingValue.getValue()
                            .replace("%setting%", configSetting.getName())
                            .replace("%value%", args[3])
                            .replace("%profile%", editing.getName())
                    );
                    return;
                }

                if (!(sender instanceof Player)) {
                    sendMessage(sender, LanguageConfig.onlyPlayer.getValue());
                    return;
                }

                Player player = (Player) sender;
                manager.getEditing().put(player.getUniqueId(), new KnockbackEdit(editing.getName(), configSetting));
                sendMessage(sender, LanguageConfig.editTypeNewValue.getValue()
                        .replace("%setting%", configSetting.getName())
                        .replace("%current%", configSetting.getValue().toString())
                        .replace("%profile%", editing.getName())
                );
                return;

            case "editmenu":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.editMenuUsage.getValue());
                    return;
                }

                if (!(sender instanceof Player)) {
                    sendMessage(sender, LanguageConfig.onlyPlayer.getValue());
                    return;
                }

                Player opening = (Player) sender;
                Knockback editMenu = (Knockback) manager.getByName(args[1]);

                if (editMenu == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", args[1])
                    );
                    return;
                }

                new ConfigEditMenu(opening, editMenu, null, editMenu.getActiveSettings()).open();
                return;

            case "set":
                if (args.length < 3) {
                    sendMessage(sender, LanguageConfig.setUsage.getValue());
                    return;
                }

                IKnockback setting = manager.getByName(args[1]);
                Player settingPlayer = Bukkit.getPlayer(args[2]);

                if (setting == null) {
                    sendMessage(sender, LanguageConfig.profileNotFound.getValue()
                            .replace("%name%", args[1])
                    );
                    return;
                }

                if (settingPlayer == null) {
                    sendMessage(sender, LanguageConfig.playerNotFound.getValue()
                            .replace("%player%", args[2])
                    );
                    return;
                }

                settingPlayer.setKnockbackProfile(setting);
                sendMessage(sender, LanguageConfig.setProfile.getValue()
                        .replace("%profile%", setting.getName())
                        .replace("%player%", settingPlayer.getName())
                );
                return;

            case "clear":
                if (args.length < 2) {
                    sendMessage(sender, LanguageConfig.clearUsage.getValue());
                    return;
                }

                Player clearingPlayer = Bukkit.getPlayer(args[1]);

                if (clearingPlayer == null) {
                    sendMessage(sender, LanguageConfig.playerNotFound.getValue()
                            .replace("%player%", args[1])
                    );
                    return;
                }

                clearingPlayer.setKnockbackProfile(null);
                sendMessage(sender, LanguageConfig.clearProfile.getValue()
                        .replace("%player%", clearingPlayer.getName())
                );
                return;
        }

        sendUsage(sender);
    }

    private void sendUsage(CommandSender sender) {
        for (String s : LanguageConfig.knockbackUsage.getValue()) {
            if (!s.equalsIgnoreCase("%commands%")) {
                sendMessage(sender, s);
                continue;
            }

            Arrays.asList(
                    new FancyMessage(LanguageConfig.createUsage.getValue())
                            .tooltip(LanguageConfig.createHover.getValue())
                            .suggest("/knockback create "),

                    new FancyMessage(LanguageConfig.deleteUsage.getValue())
                            .tooltip(LanguageConfig.deleteHover.getValue())
                            .suggest("/knockback delete "),

                    new FancyMessage(LanguageConfig.viewUsage.getValue())
                            .tooltip(LanguageConfig.viewHover.getValue())
                            .suggest("/knockback view "),

                    new FancyMessage(LanguageConfig.editUsage.getValue())
                            .tooltip(LanguageConfig.editHover.getValue())
                            .suggest("/knockback edit "),

                    new FancyMessage(LanguageConfig.editMenuUsage.getValue())
                            .tooltip(LanguageConfig.editMenuHover.getValue())
                            .suggest("/knockback editmenu "),

                    new FancyMessage(LanguageConfig.setUsage.getValue())
                            .tooltip(LanguageConfig.setHover.getValue())
                            .suggest("/knockback set "),

                    new FancyMessage(LanguageConfig.clearUsage.getValue())
                            .tooltip(LanguageConfig.clearHover.getValue())
                            .suggest("/knockback clear "),

                    new FancyMessage(LanguageConfig.setTypeUsage.getValue())
                            .tooltip(LanguageConfig.setTypeHover.getValue())
                            .suggest("/knockback settype "),

                    new FancyMessage(LanguageConfig.setActiveUsage.getValue())
                            .tooltip(LanguageConfig.setActiveHover.getValue())
                            .suggest("/knockback setactive "),

                    new FancyMessage(LanguageConfig.listUsage.getValue())
                            .tooltip(LanguageConfig.listHover.getValue())
                            .command("/knockback list")

            ).forEach(message -> message.send(sender));
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args[0].equalsIgnoreCase("create")) {
            return null;
        }

        if (args[0].equalsIgnoreCase("clear")) {
            return super.tabComplete(sender, args); // Return player list
        }

        if (args[0].equalsIgnoreCase("settype") && args.length == 3) {
            String string = args[args.length - 1];
            return Arrays.stream(KnockbackType.values())
                    .map(KnockbackType::name)
                    .filter(s -> s.regionMatches(true, 0, string, 0, string.length()))
                    .collect(Collectors.toList());
        }

        if (args[0].equalsIgnoreCase("edit") && args.length == 3) {
            IKnockback knockback = Azurite.getInstance().getKnockbackManager().getByName(args[1]);

            if (knockback != null) {
                String string = args[args.length - 1];
                return knockback.getValues().keySet().stream()
                        .filter(s -> s.regionMatches(true, 0, string, 0, string.length()))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 1) {
            String string = args[args.length - 1];
            return Stream.of("delete", "create", "setactive", "list", "edit", "editmenu", "set", "view", "clear")
                    .filter(s -> s.regionMatches(true, 0, string, 0, string.length()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String string = args[args.length - 1];
            return Azurite.getInstance().getKnockbackManager().getProfiles().stream()
                    .map(IKnockback::getName)
                    .filter(s -> s.regionMatches(true, 0, string, 0, string.length()))
                    .collect(Collectors.toList());
        }

        return super.tabComplete(sender, args);
    }
}