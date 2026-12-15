package dev.azurite.spigot.api.knockback.types;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface IAdvancedKnockback {

    double getHorizontal();

    void setHorizontal(double amount);

    double getHorizontalOnGround();

    void setHorizontalOnGround(double amount);

    double getHorizontalSprinting();

    void setHorizontalSprinting(double amount);

    boolean isHorizontalInherit();

    void setHorizontalInherit(boolean value);

    double getHorizontalFriction();

    void setHorizontalFriction(double amount);

    double getHorizontalKnockbackDeduction();

    void setHorizontalKnockbackDeduction(double amount);

    double getVertical();

    void setVertical(double amount);

    double getVerticalOnGround();

    void setVerticalOnGround(double amount);

    double getVerticalInAir();

    void setVerticalInAir(double amount);

    double getVerticalSprinting();

    void setVerticalSprinting(double amount);

    boolean isVerticalInherit();

    void setVerticalInherit(boolean value);

    double getVerticalFriction();

    void setVerticalFriction(double amount);

    boolean isOnePointSevenEnabled();

    void setOnePointSevenEnabled(boolean value);

    double getOnePointSevenHorizontal();

    void setOnePointSevenHorizontal(double amount);

    boolean isEnabledVerticalLimit();

    void setEnableVerticalLimit(boolean value);

    double getVerticalLimit();

    void setVerticalLimit(double amount);

    double getSlowdown();

    void setSlowdown(double amount);

    boolean isCancelSprint();

    void setCancelSprint(boolean value);

}