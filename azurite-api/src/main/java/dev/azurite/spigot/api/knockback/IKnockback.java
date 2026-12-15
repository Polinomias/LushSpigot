package dev.azurite.spigot.api.knockback;

import dev.azurite.spigot.api.knockback.types.IAdvancedKnockback;
import dev.azurite.spigot.api.knockback.types.IConstantKnockback;
import dev.azurite.spigot.api.knockback.types.ISimpleKnockback;

import java.util.Map;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public interface IKnockback {

    String getName();

    String getType();

    IAdvancedKnockback getAdvancedKnockback();

    ISimpleKnockback getSimpleKnockback();

    IConstantKnockback getConstantKnockback();

    boolean isActive();

    double getRodHorizontal();

    void setRodHorizontal(double amount);

    double getRodVertical();

    void setRodVertical(double amount);

    double getRodSpeed();

    void setRodSpeed(double amount);

    boolean getBowBoostDirectional();

    void setBowBoostDirectional(boolean value);

    boolean isBowBoostOnlyShooter();

    void setBowBoostOnlyShooter(boolean value);

    double getBowHorizontal();

    void setBowHorizontal(double amount);

    double getBowVertical();

    void setBowVertical(double amount);

    double getBowPunchMultiplier();

    void setBowPunchMultiplier(double amount);

    float getPotionFall();

    void setPotionFall(float amount);

    float getPotionSpeed();

    void setPotionSpeed(float amount);

    float getPotionOffset();

    void setPotionOffset(float amount);
    double getPotionYOffset();

    void setPotionYOffset(double amount);

    boolean isPotionFast();

    void setPotionFast(boolean value);

    int getCpsCapOverride();

    void setCpsCapOverride(int cps);

    int getHitDelay();

    void setHitDelay(int amount);

    int getHitDelayArrow();

    void setHitDelayArrow(int amount);

    boolean isComboMode();

    void setComboMode(boolean value);

    double getComboHeight();

    void setComboHeight(double amount);

    int getComboTicks();

    void setComboTicks(int amount);

    double getComboVelocity();

    void setComboVelocity(double amount);

    Map<String, Object> getValues();

}