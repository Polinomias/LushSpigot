package dev.azurite.spigot.command;

import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.framework.commands.Command;
import net.minecraft.server.*;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class ClearLagCommand extends Command {

    public ClearLagCommand() {
        super("clearlag");
        this.setPermission("lushspigot.clearlag");
        this.setAliases(Arrays.asList("killentities", "clearentities"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        int entities = 0;

        for (World world : MinecraftServer.getServer().worlds) {
            for (Entity entity : world.entityList) {
                if (entity instanceof EntityItemFrame) continue; // Azurite
                if (entity instanceof EntityPlayer || entity.dead || entity.hasCustomName()) continue;
                entity.dead = true;
                entities++;
            }
        }

        sendMessage(sender, LanguageConfig.clearedLag.getValue()
                .replace("%entities%", String.valueOf(entities))
        );
    }
}