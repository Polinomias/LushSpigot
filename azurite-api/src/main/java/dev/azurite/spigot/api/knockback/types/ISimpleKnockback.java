package dev.azurite.spigot.api.knockback.types;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface ISimpleKnockback {

    void setFriction(double amount);

    double getFriction();

    void setHorizontal(double amount);

    double getHorizontal();

    void setVertical(double amount);

    double getVertical();

    void setVerticalLimit(double amount);

    double getVerticalLimit();

    void setExtraHorizontal(double amount);

    double getExtraHorizontal();

    void setExtraVertical(double amount);

    double getExtraVertical();

    void setSlowdown(double amount);

    double getSlowdown();

    void setOnePointSevenEnabled(boolean value);

    boolean isOnePointSevenEnabled();

    void setOnePointSevenMultiplier(double amount);

    double getOnePointSevenMultiplier();

}