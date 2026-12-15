package dev.azurite.spigot.knockback.types;

import dev.azurite.spigot.api.knockback.types.IAdvancedKnockback;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackType;
import dev.azurite.spigot.knockback.extra.KnockbackParent;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class AdvancedKnockback extends KnockbackParent implements IAdvancedKnockback {

    public final ConfigSetting<Double> horizontal = new ConfigSetting<>(0.45, "", "Horizontal knockback: horizontal = value");
    public final ConfigSetting<Double> horizontalOnGround = new ConfigSetting<>(1.1, "", "On ground horizontal kb modifier: horizontal *= multiplier");
    public final ConfigSetting<Double> horizontalSprinting = new ConfigSetting<>(0.95, "", "Sprinting horizontal kb modifier: horizontal *= multiplier");
    public final ConfigSetting<Boolean> horizontalInherit = new ConfigSetting<>(true, "", "Inherit victim motion");
    public final ConfigSetting<Double> horizontalFriction = new ConfigSetting<>(0.35, "", "Horizontal friction: horizontal = (motion * frictionHorizontal) + victimYaw");
    public final ConfigSetting<Double> horizontalKnockbackDeduction = new ConfigSetting<>(0.8, "", "Knockback enchantment modifier: horizontal *= ((enchLevel + 1) - kbDeductionValue)");

    public final ConfigSetting<Double> vertical = new ConfigSetting<>(0.35, "", "Vertical knockback. vertical = value");
    public final ConfigSetting<Double> verticalOnGround = new ConfigSetting<>(1.1, "", "On ground vertical kb modifier: vertical *= multiplier");
    public final ConfigSetting<Double> verticalInAir = new ConfigSetting<>(0.85, "", "In air vertical kb modifier: vertical *= multiplier");
    public final ConfigSetting<Double> verticalSprinting = new ConfigSetting<>(1.0, "", "Sprinting vertical kb modifier: vertical *= multiplier");
    public final ConfigSetting<Boolean> verticalInherit = new ConfigSetting<>(false, "", "Inherit victim vertical motion");
    public final ConfigSetting<Double> verticalFriction = new ConfigSetting<>(0.35, "", "Vertical friction: vertical += (motion * frictionHorizontal)");

    public final ConfigSetting<Boolean> enableOnePointSeven = new ConfigSetting<>(true, "", "Help players with victim chasing");
    public final ConfigSetting<Double> onePointSevenHorizontal = new ConfigSetting<>(0.37, "", "Horizontal knockback on back-hit: horizontal = value");
    public final ConfigSetting<Boolean> enableVerticalLimit = new ConfigSetting<>(false, "", "Limit vertical if it exceeds yLimit");
    public final ConfigSetting<Double> verticalLimit = new ConfigSetting<>(1.2, "", "Vertical limit: vertical = 0");
    public final ConfigSetting<Double> slowdown = new ConfigSetting<>(0.6, "", "Slowdown player on hit");
    public final ConfigSetting<Boolean> cancelSprint = new ConfigSetting<>(true, "", "Cancel sprint for player on hit");

    public AdvancedKnockback(Knockback knockback) {
        super(knockback, KnockbackType.ADVANCED);
    }

    @Override
    public double getHorizontal() {
        return horizontal.getValue();
    }

    @Override
    public void setHorizontal(double amount) {
        horizontal.set(amount, true);
    }

    @Override
    public double getHorizontalOnGround() {
        return horizontalOnGround.getValue();
    }

    @Override
    public void setHorizontalOnGround(double amount) {
        horizontalOnGround.set(amount, true);
    }

    @Override
    public double getHorizontalSprinting() {
        return horizontalSprinting.getValue();
    }

    @Override
    public void setHorizontalSprinting(double amount) {
        horizontalSprinting.set(amount, true);
    }

    @Override
    public boolean isHorizontalInherit() {
        return horizontalInherit.getValue();
    }

    @Override
    public void setHorizontalInherit(boolean value) {
        horizontalInherit.set(value, true);
    }

    @Override
    public double getHorizontalFriction() {
        return horizontalFriction.getValue();
    }

    @Override
    public void setHorizontalFriction(double amount) {
        horizontalFriction.set(amount, true);
    }

    @Override
    public double getHorizontalKnockbackDeduction() {
        return horizontalKnockbackDeduction.getValue();
    }

    @Override
    public void setHorizontalKnockbackDeduction(double amount) {
        horizontalKnockbackDeduction.set(amount, true);
    }

    @Override
    public double getVertical() {
        return vertical.getValue();
    }

    @Override
    public void setVertical(double amount) {
        vertical.set(amount, true);
    }

    @Override
    public double getVerticalOnGround() {
        return verticalOnGround.getValue();
    }

    @Override
    public void setVerticalOnGround(double amount) {
        verticalOnGround.set(amount, true);
    }

    @Override
    public double getVerticalInAir() {
        return verticalInAir.getValue();
    }

    @Override
    public void setVerticalInAir(double amount) {
        verticalInAir.set(amount, true);
    }

    @Override
    public double getVerticalSprinting() {
        return verticalSprinting.getValue();
    }

    @Override
    public void setVerticalSprinting(double amount) {
        verticalSprinting.set(amount, true);
    }

    @Override
    public boolean isVerticalInherit() {
        return verticalInherit.getValue();
    }

    @Override
    public void setVerticalInherit(boolean value) {
        verticalInherit.set(value, true);
    }

    @Override
    public double getVerticalFriction() {
        return verticalFriction.getValue();
    }

    @Override
    public void setVerticalFriction(double amount) {
        verticalFriction.set(amount, true);
    }

    @Override
    public boolean isOnePointSevenEnabled() {
        return enableOnePointSeven.getValue();
    }

    @Override
    public void setOnePointSevenEnabled(boolean value) {
        enableOnePointSeven.set(value, true);
    }

    @Override
    public double getOnePointSevenHorizontal() {
        return onePointSevenHorizontal.getValue();
    }

    @Override
    public void setOnePointSevenHorizontal(double amount) {
        onePointSevenHorizontal.set(amount, true);
    }

    @Override
    public boolean isEnabledVerticalLimit() {
        return enableVerticalLimit.getValue();
    }

    @Override
    public void setEnableVerticalLimit(boolean value) {
        enableVerticalLimit.set(value, true);
    }

    @Override
    public double getVerticalLimit() {
        return verticalLimit.getValue();
    }

    @Override
    public void setVerticalLimit(double amount) {
        verticalLimit.set(amount, true);
    }

    @Override
    public double getSlowdown() {
        return slowdown.getValue();
    }

    @Override
    public void setSlowdown(double amount) {
        slowdown.set(amount, true);
    }

    @Override
    public boolean isCancelSprint() {
        return cancelSprint.getValue();
    }

    @Override
    public void setCancelSprint(boolean value) {
        cancelSprint.set(value, true);
    }
}