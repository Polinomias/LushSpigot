package dev.azurite.spigot.configs.extra;

import dev.azurite.spigot.framework.menu.Menu;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class ConfigEdit {

    private final ConfigSetting<?> setting;
    private final Menu menu;

    public ConfigEdit(ConfigSetting<?> setting, Menu menu) {
        this.setting = setting;
        this.menu = menu;
    }

    public ConfigSetting<?> getSetting() {
        return setting;
    }

    public Menu getMenu() {
        return menu;
    }
}