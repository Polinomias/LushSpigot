package dev.azurite.spigot.framework.menu;

import net.minecraft.server.MinecraftServer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class MenuManager {

    private final Map<UUID, Menu> menus;

    public MenuManager() {
        this.menus = new HashMap<>();
    }

    public Map<UUID, Menu> getMenus() {
        return menus;
    }

    public void tick() {
        if (menus.isEmpty()) return;

        try {
            if (MinecraftServer.currentTick % 500 == 0) {
                for (Menu menu : menus.values()) {
                    if (menu.update) menu.update();
                }
            }
        } catch (Exception e) {
            MinecraftServer.LOGGER.info("Error updating LushSpigot menus {}", e.getMessage());
        }
    }
}