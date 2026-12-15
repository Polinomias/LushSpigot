package dev.azurite.spigot.api.knockback;

import java.util.List;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface IKnockbackManager {

    List<IKnockback> getProfiles();

    IKnockback createProfile(String name);

    IKnockback deleteProfile(String name);

    IKnockback getByName(String name);

    IKnockback getActiveProfile();

    void setActiveProfile(IKnockback knockback);

    void save(boolean async);

}