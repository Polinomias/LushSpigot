package dev.azurite.spigot.command;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.framework.commands.Command;
import dev.azurite.spigot.menu.MainAzuriteMenu;
import net.minecraft.server.PlayerConnection;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class AzuriteSpigotCommand extends Command {

    public AzuriteSpigotCommand() {
        super("lushspigot");
        this.setPermission("lushspigot.config");
        this.setAliases(Arrays.asList("lushspigotconfig", "config"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 2 && args[0].equals("teleportqueue")) {
            Player player = Bukkit.getPlayer(args[1]);

            if (player != null) {
                PlayerConnection playerConnection = ((CraftPlayer) player).getHandle().playerConnection;
                sender.sendMessage(player.getName() + " has " + (playerConnection.getTeleportQueueSize()) + " teleports queued!");
                sender.sendMessage("Check movement: " + playerConnection.isCheckMovement());
            } else {
                sender.sendMessage("Could not find that player");
            }
            return;
        }

        if (args.length == 0 || !args[0].equalsIgnoreCase("reload")) {
            if (!(sender instanceof Player)) {
                sendMessage(sender, LanguageConfig.onlyPlayer.getValue());
                return;
            }

            Player player = (Player) sender;
            new MainAzuriteMenu(player).open();
            return;
        }

        long now = System.currentTimeMillis();
        Azurite.getInstance().reload();
        long after = System.currentTimeMillis() - now;

        sendMessage(sender, LanguageConfig.configReloaded.getValue()
                .replace("%ms%", String.valueOf(after))
        );
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            String string = args[args.length - 1];
            return Stream.of("reload")
                    .filter(s -> s.regionMatches(true, 0, string, 0, string.length()))
                    .collect(Collectors.toList());
        }

        return super.tabComplete(sender, args);
    }
}