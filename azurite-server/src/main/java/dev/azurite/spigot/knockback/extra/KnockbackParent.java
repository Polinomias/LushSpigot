package dev.azurite.spigot.knockback.extra;

import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackType;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class KnockbackParent {

    private final Knockback knockback;
    private final KnockbackType type;

    public KnockbackParent(Knockback knockback, KnockbackType type) {
        this.knockback = knockback;
        this.type = type;
        knockback.knockbackTypes.add(this);
    }

    public Knockback getKnockback() {
        return knockback;
    }

    public KnockbackType getType() {
        return type;
    }
}