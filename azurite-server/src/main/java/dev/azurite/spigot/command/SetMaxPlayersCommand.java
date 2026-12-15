package dev.azurite.spigot.command;

import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.framework.commands.Command;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class SetMaxPlayersCommand extends Command {

    public SetMaxPlayersCommand() {
        super("setmaxplayers");
        this.setPermission("lushspigot.setmaxplayers");
        this.setAliases(Arrays.asList("setslots", "setmaxonline"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sendMessage(sender, LanguageConfig.setMaxPlayersUsage.getValue());
            return;
        }

        Integer amount = getInt(args[0]);

        if (amount == null) {
            sendMessage(sender, LanguageConfig.notValidType.getValue()
                    .replace("%value%", args[0])
                    .replace("%type%", Integer.class.getSimpleName())
            );
            return;
        }

        MinecraftServer.getServer().getPlayerList().maxPlayers = amount;
        sendMessage(sender, LanguageConfig.setMaxPlayers.getValue()
                .replace("%amount%", amount.toString())
        );
    }
}