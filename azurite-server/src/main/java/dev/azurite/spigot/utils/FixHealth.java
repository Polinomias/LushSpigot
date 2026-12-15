package dev.azurite.spigot.utils;

import dev.azurite.spigot.configs.AzuriteConfig;

public class FixHealth {
    // Beanes - round health (minecraft ceils health for rendering, this means 1.0001F becomes a full heart (pain))
    public static float roundHealth(float hp) {
        if (AzuriteConfig.patchHealthRendering.getValue()) {
            boolean originalDead = hp <= 0.0F;
            float roundedHP = Math.round(hp);
            boolean newDead = roundedHP <= 0.0F;

            if (newDead && !originalDead) {
                roundedHP = 1.0F; // Set to half a heart to prevent player from dying due to rounding
            }

            return roundedHP;
        }

        return hp;
    }
}
