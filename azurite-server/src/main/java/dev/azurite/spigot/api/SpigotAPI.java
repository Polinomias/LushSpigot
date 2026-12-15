package dev.azurite.spigot.api;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.IAzurite;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class SpigotAPI {

    public static IAzurite getInstance() {
        return Azurite.getInstance();
    }
}