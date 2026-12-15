package dev.azurite.spigot.knockback.extra;

import dev.azurite.spigot.configs.extra.ConfigSetting;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class KnockbackEdit {

    private final String profile;
    private final ConfigSetting<?> setting;

    public KnockbackEdit(String profile, ConfigSetting<?> setting) {
        this.profile = profile;
        this.setting = setting;
    }

    public ConfigSetting<?> getSetting() {
        return setting;
    }

    public String getProfile() {
        return profile;
    }
}