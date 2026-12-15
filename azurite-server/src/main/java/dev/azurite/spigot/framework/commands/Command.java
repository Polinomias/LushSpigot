package dev.azurite.spigot.framework.commands;

import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.utils.CC;
import dev.azurite.spigot.utils.Utils;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public abstract class Command {

    protected final String name;
    protected String permission;
    protected List<String> aliases;
    protected BukkitCommand bukkitCommand;

    public Command(String name) {
        this.name = name;
        this.permission = null;
        this.aliases = new ArrayList<>();
    }

    public abstract void execute(CommandSender sender, String[] args);

    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    public BukkitCommand asBukkitCommand() {
        if (bukkitCommand != null) {
            return bukkitCommand;
        }

        BukkitCommand command = new BukkitCommand(name) {
            @Override
            public boolean execute(CommandSender sender, String commandLabel, String[] args) {
                if (permission != null && !sender.hasPermission(permission)) {
                    sendMessage(sender, LanguageConfig.insufficientPerm.getValue());
                    return true;
                }

                Command.this.execute(sender, args);
                return true;
            }

            @Override
            public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
                if (permission != null && !sender.hasPermission(permission)) {
                    return super.tabComplete(sender, alias, args);
                }

                List<String> tabComplete = Command.this.tabComplete(sender, args);
                return (tabComplete.isEmpty() ? super.tabComplete(sender, alias, args) : tabComplete);
            }
        };

        if (!aliases.isEmpty()) {
            command.setAliases(aliases);
        }

        this.bukkitCommand = command;
        return command;
    }

    public void unregister() {
        if (bukkitCommand != null) {
            Utils.unregister(bukkitCommand);
        }
    }

    public void sendMessage(CommandSender sender, String... strings) {
        for (String string : strings) {
            sender.sendMessage(CC.t(string));
        }
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }

    public Integer getInt(String string) {
        try {

            return Integer.parseInt(string);

        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Double getDouble(String string) {
        try {

            return Double.parseDouble(string);

        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Float getFloat(String string) {
        try {

            return Float.parseFloat(string);

        } catch (NumberFormatException e) {
            return null;
        }
    }
}