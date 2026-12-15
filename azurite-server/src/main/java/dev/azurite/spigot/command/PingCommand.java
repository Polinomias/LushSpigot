package dev.azurite.spigot.command;

import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.framework.commands.Command;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Arrays;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class PingCommand extends Command {

    public PingCommand() {
        super("ping");
        this.setAliases(Arrays.asList("latency", "myping"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sendMessage(sender, LanguageConfig.onlyPlayer.getValue());
                return;
            }

            Player player = (Player) sender;
            sendMessage(sender, LanguageConfig.playerPing.getValue()
                    .replace("%ping%", String.valueOf(((CraftPlayer) player).getHandle().getPing()))
            );
            return;
        }

        Player target = Bukkit.getPlayer(args[0]);

        if (target == null) {
            sendMessage(sender, LanguageConfig.playerNotFound.getValue()
                    .replace("%player%", args[0])
            );
            return;
        }

        sendMessage(sender, LanguageConfig.otherPlayerPing.getValue()
                .replace("%player%", target.getName())
                .replace("%ping%", String.valueOf(((CraftPlayer) target).getHandle().getPing()))
        );
    }
}