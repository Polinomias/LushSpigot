package dev.azurite.spigot.knockback;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.knockback.IKnockback;
import dev.azurite.spigot.api.knockback.IKnockbackManager;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.configs.extra.ConfigFolder;
import dev.azurite.spigot.knockback.extra.KnockbackEdit;

import java.io.File;
import java.util.*;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class KnockbackManager implements IKnockbackManager {

    private final Map<String, Knockback> profiles;
    private final Map<UUID, KnockbackEdit> editing;
    private final ConfigFolder parent;
    private Knockback activeProfile;

    public KnockbackManager() {
        this.profiles = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        this.editing = new HashMap<>();
        this.parent = new ConfigFolder("knockback");
        this.activeProfile = null;
        this.load();
    }

    private void load() {
        File[] files = parent.listFiles();

        if (files != null) {
            for (File file : files) {
                Knockback knockback = (Knockback) createProfile(file.getName());

                if (AzuriteConfig.globalActiveKnockback.getValue().equals(knockback.getName())) {
                    this.activeProfile = knockback;
                }
            }
        }

        if (activeProfile == null) {
            AzuriteConfig.globalActiveKnockback.set("Default", true);
            IKnockback defaultKnockback = getByName("Default");
            this.activeProfile = (defaultKnockback != null ? (Knockback) defaultKnockback : (Knockback) createProfile("Default"));
        }
    }

    public Map<UUID, KnockbackEdit> getEditing() {
        return editing;
    }

    @Override
    public List<IKnockback> getProfiles() {
        return new ArrayList<>(profiles.values());
    }

    @Override
    public IKnockback createProfile(String name) {
        Knockback knockback = new Knockback(Azurite.getInstance(), name, parent);
        knockback.load();
        knockback.save(true);
        profiles.put(knockback.getName(), knockback);
        return knockback;
    }

    @Override
    public IKnockback deleteProfile(String name) {
        Knockback knockback = profiles.get(name);

        if (knockback != null && !knockback.getName().equals(activeProfile.getName())) {
            knockback.delete();
            profiles.remove(name);
        }

        return knockback;
    }

    @Override
    public IKnockback getByName(String name) {
        return profiles.get(name);
    }

    @Override
    public IKnockback getActiveProfile() {
        return activeProfile;
    }

    @Override
    public void setActiveProfile(IKnockback knockback) {
        this.activeProfile = (Knockback) knockback;
        AzuriteConfig.globalActiveKnockback.set(activeProfile.getName(), true);
    }

    @Override
    public void save(boolean async) {
        for (Knockback profile : profiles.values()) {
            profile.save(async);
        }
    }
}