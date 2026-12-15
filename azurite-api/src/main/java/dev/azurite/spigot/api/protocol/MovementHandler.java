package dev.azurite.spigot.api.protocol;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface MovementHandler {

    void handleUpdateLocation(Player player, Location to, Location from, Object packet);

    void handleBlockUpdateLocation(Player player, Location from, Location to);

    void handleUpdateRotation(Player player, Location to, Location from, Object packet);

}