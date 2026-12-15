package dev.azurite.spigot.api.pearls;

import org.bukkit.entity.Player;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface PearlHandler {

    default boolean hasCooldown(Player player) {
        return false;
    }
}