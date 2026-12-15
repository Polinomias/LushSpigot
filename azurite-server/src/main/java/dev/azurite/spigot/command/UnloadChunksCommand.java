package dev.azurite.spigot.command;

import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.framework.commands.Command;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.event.world.ChunkUnloadEvent;

import java.util.Arrays;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class UnloadChunksCommand extends Command {

    public UnloadChunksCommand() {
        super("unloadchunks");
        this.setPermission("lushspigot.unloadchunks");
        this.setAliases(Arrays.asList("chunkunload", "chunksunload"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        int chunks = 0;

        for (World world : Bukkit.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                if (world.isChunkInUse(chunk.getX(), chunk.getZ())) continue;

                if (chunk.unload(true)) {
                    ChunkUnloadEvent event = new ChunkUnloadEvent(chunk); // Azurite - Call chunk unload if the chunk was unloaded.
                    Bukkit.getPluginManager().callEvent(event);
                    chunks++;
                }
            }
        }

        sendMessage(sender, LanguageConfig.unloadedChunks.getValue()
                .replace("%amount%", String.valueOf(chunks))
        );
    }
}