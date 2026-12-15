package dev.azurite.spigot.knockback;

import dev.azurite.spigot.configs.extra.ConfigSetting;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public enum KnockbackType {

    SIMPLE("Simple", "knockback-simple"),
    ADVANCED("Advanced", "knockback-advanced"),
    CONSTANT("Constant", "knockback-constant");

    private final String displayName;
    private final String path;

    KnockbackType(String displayName, String path) {
        this.displayName = displayName;
        this.path = path;
    }

    public boolean isApplicable(ConfigSetting<?> setting) {
        return setting.getPath().isEmpty() || setting.getPath().equals(path);
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPath() {
        return path;
    }
}