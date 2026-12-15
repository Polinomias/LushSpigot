package dev.azurite.spigot.knockback.types;

import dev.azurite.spigot.api.knockback.types.ISimpleKnockback;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackType;
import dev.azurite.spigot.knockback.extra.KnockbackParent;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class SimpleKnockback extends KnockbackParent implements ISimpleKnockback {

    public final ConfigSetting<Double> friction = new ConfigSetting<>(2.5, "", "Friction knockback: friction = value");
    public final ConfigSetting<Double> horizontal = new ConfigSetting<>(0.425, "", "Horizontal knockback: horizontal = value");
    public final ConfigSetting<Double> vertical = new ConfigSetting<>(0.5, "", "Vertical knockback: vertical = value");
    public final ConfigSetting<Double> verticalLimit = new ConfigSetting<>(0.38, "", "Limit of vertical knockback");
    public final ConfigSetting<Double> extraHorizontal = new ConfigSetting<>(0.25, "", "Extra horizontal knockback");
    public final ConfigSetting<Double> extraVertical = new ConfigSetting<>(0.01, "", "Extra vertical knockback");

    public final ConfigSetting<Double> slowdown = new ConfigSetting<>(0.6, "", "Slowdown player on hit");
    public final ConfigSetting<Boolean> enableOnePointSeven = new ConfigSetting<>(true, "", "Help players with victim chasing");
    public final ConfigSetting<Double> onePointSevenMultiplier = new ConfigSetting<>(0.4, "", "Horizontal knockback multiplier for 1.7");

    public SimpleKnockback(Knockback knockback) {
        super(knockback, KnockbackType.SIMPLE);
    }

    @Override
    public void setFriction(double amount) {
        friction.set(amount, true);
    }

    @Override
    public double getFriction() {
        return friction.getValue();
    }

    @Override
    public void setHorizontal(double amount) {
        horizontal.set(amount, true);
    }

    @Override
    public double getHorizontal() {
        return horizontal.getValue();
    }

    @Override
    public void setVertical(double amount) {
        vertical.set(amount, true);
    }

    @Override
    public double getVertical() {
        return vertical.getValue();
    }

    @Override
    public void setVerticalLimit(double amount) {
        verticalLimit.set(amount, true);
    }

    @Override
    public double getVerticalLimit() {
        return verticalLimit.getValue();
    }

    @Override
    public void setExtraHorizontal(double amount) {
        extraHorizontal.set(amount, true);
    }

    @Override
    public double getExtraHorizontal() {
        return extraHorizontal.getValue();
    }

    @Override
    public void setExtraVertical(double amount) {
        extraVertical.set(amount, true);
    }

    @Override
    public double getExtraVertical() {
        return extraVertical.getValue();
    }

    @Override
    public void setSlowdown(double amount) {
        slowdown.set(amount, true);
    }

    @Override
    public double getSlowdown() {
        return slowdown.getValue();
    }

    @Override
    public void setOnePointSevenEnabled(boolean value) {
        enableOnePointSeven.set(value, true);
    }

    @Override
    public boolean isOnePointSevenEnabled() {
        return enableOnePointSeven.getValue();
    }

    @Override
    public void setOnePointSevenMultiplier(double amount) {
        onePointSevenMultiplier.set(amount, true);
    }

    @Override
    public double getOnePointSevenMultiplier() {
        return onePointSevenMultiplier.getValue();
    }
}