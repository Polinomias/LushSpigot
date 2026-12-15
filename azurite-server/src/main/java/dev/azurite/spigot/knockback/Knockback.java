package dev.azurite.spigot.knockback;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.knockback.IKnockback;
import dev.azurite.spigot.api.knockback.types.IAdvancedKnockback;
import dev.azurite.spigot.api.knockback.types.IConstantKnockback;
import dev.azurite.spigot.api.knockback.types.ISimpleKnockback;
import dev.azurite.spigot.configs.extra.Config;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.knockback.extra.KnockbackParent;
import dev.azurite.spigot.knockback.types.AdvancedKnockback;
import dev.azurite.spigot.knockback.types.ConstantKnockback;
import dev.azurite.spigot.knockback.types.SimpleKnockback;
import dev.azurite.spigot.utils.CC;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class Knockback extends Config implements IKnockback {

    public final String name;

    // Knockback Types
    public List<KnockbackParent> knockbackTypes;
    public SimpleKnockback simpleKnockback; // We save both simple and advanced in case the user switches between them
    public AdvancedKnockback advancedKnockback;
    public ConstantKnockback constantKnockback;

    // Knockback Config
    public final ConfigSetting<String> knockbackType = new ConfigSetting<>("SIMPLE", "type", "");

    // Rod
    public final ConfigSetting<Double> rodHorizontal = new ConfigSetting<>(1.1, "", "Horizontal fishing rod knockback");
    public final ConfigSetting<Double> rodVertical = new ConfigSetting<>(1.0, "", "Vertical fishing rod knockback");
    public final ConfigSetting<Double> rodSpeed = new ConfigSetting<>(1.0, "", "Multiplies the number given with the rod's vector magnitude");

    // Bow
    public final ConfigSetting<Boolean> bowBoostDirectional = new ConfigSetting<>(false, "", "Should bow boosting be enabled using the direction player is facing");
    public final ConfigSetting<Boolean> bowBoostKbOnlyShooter = new ConfigSetting<>(false, "", "Should bow boosting direction only be enabled for shooter");
    public final ConfigSetting<Double> bowHorizontal = new ConfigSetting<>(0.9, "", "Horizontal bow knockback");
    public final ConfigSetting<Double> bowVertical = new ConfigSetting<>(0.9, "", "Vertical bow knockback");
    public final ConfigSetting<Double> bowBoostHorizontal = new ConfigSetting<>(1.1, "", "Horizontal bow boost knockback");
    public final ConfigSetting<Double> bowBoostVertical = new ConfigSetting<>(0.35, "", "Horizontal bow boost knockback");
    public final ConfigSetting<Double> bowPunchMultiplier = new ConfigSetting<>(1.1, "", "Punch enchantment modifier: horizontal *= (punchLevel + 1) * bowPunchMultiplier");

    // Potions
    public final ConfigSetting<Float> potionFall = new ConfigSetting<>(0.05F, "", "Fall speed value");
    public final ConfigSetting<Float> potionSpeed = new ConfigSetting<>(0.5F, "", "Throwing multiplier value");
    public final ConfigSetting<Float> potionVerticalOffset = new ConfigSetting<>(-20.0F, "", "Vertical throwing angle offset value");
    public final ConfigSetting<Double> potionYOffset = new ConfigSetting<>(0.0D, "", "Y offset value");
    public final ConfigSetting<Boolean> potionFast = new ConfigSetting<>(true, "", "Make heal potions throwing smoother");
    public final ConfigSetting<Boolean> potionBetterVisual = new ConfigSetting<>(true, "", "Make heal potions splash visually better when it hits the entity");

    // Misc
    public final ConfigSetting<Integer> cpsCapOverride = new ConfigSetting<>(-1, "", "Should the default CPS Cap be overridden (use -1 to disable)");
    public final ConfigSetting<Integer> hitDelay = new ConfigSetting<>(20, "", "Delay between victim can get hit");
    public final ConfigSetting<Integer> hitDelayArrow = new ConfigSetting<>(20, "", "Delay between victim can get hit by an arrow (Patches arrow bounce bug)");

    // Combo
    public final ConfigSetting<Boolean> comboMode = new ConfigSetting<>(false, "", "Enable combo mode");
    public final ConfigSetting<Double> comboHeight = new ConfigSetting<>(2.3, "", "Maximum height of combo");
    public final ConfigSetting<Integer> comboTicks = new ConfigSetting<>(10, "", "Maximum combo ticks");
    public final ConfigSetting<Double> comboVelocity = new ConfigSetting<>(-0.05, "", "Vertical deduction on hit");

    public Knockback(Azurite instance, String name, File parent) {
        super(instance, parent.getName() + File.separator + name, CC.getConfigHeader(name + " (Knockback)"));
        this.name = name.replace(".yml", "");
        this.knockbackTypes = new ArrayList<>();
        this.simpleKnockback = new SimpleKnockback(this);
        this.advancedKnockback = new AdvancedKnockback(this);
        this.constantKnockback = new ConstantKnockback(this);
    }

    public List<ConfigSetting<?>> getKnockbackSettings() {
        List<ConfigSetting<?>> knockbackSettings = new ArrayList<>();

        try {
            for (KnockbackParent parent : knockbackTypes) {
                for (Field field : parent.getClass().getDeclaredFields()) {
                    if (field.getType() != ConfigSetting.class) continue;
                    ConfigSetting<?> configSetting = (ConfigSetting<?>) field.get(parent);
                    configSetting.setConfig(this);
                    configSetting.setName(field.getName());
                    configSetting.setPath(parent.getType().getPath());
                    knockbackSettings.add(configSetting);
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        return knockbackSettings;
    }

    public KnockbackType getKnockbackType() {
        return KnockbackType.valueOf(knockbackType.getValue());
    }

    public ConfigSetting<?> getActiveSetting(String name) {
        for (ConfigSetting<?> activeSetting : getActiveSettings()) {
            if (activeSetting.getName().equalsIgnoreCase(name)) {
                return activeSetting;
            }
        }
        return null;
    }

    public List<ConfigSetting<?>> getActiveSettings() {
        return getSettings().stream().filter(setting -> getKnockbackType().isApplicable(setting)).collect(Collectors.toList());
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getType() {
        return getKnockbackType().getDisplayName();
    }

    @Override
    public IAdvancedKnockback getAdvancedKnockback() {
        return advancedKnockback;
    }

    @Override
    public ISimpleKnockback getSimpleKnockback() {
        return simpleKnockback;
    }

    @Override
    public IConstantKnockback getConstantKnockback() {
        return constantKnockback;
    }

    @Override
    public boolean isActive() {
        return Azurite.getInstance().getKnockbackManager().getActiveProfile().getName().equals(name);
    }

    @Override
    public double getRodHorizontal() {
        return rodHorizontal.getValue();
    }

    @Override
    public void setRodHorizontal(double amount) {
        rodHorizontal.set(amount, true);
    }

    @Override
    public double getRodVertical() {
        return rodVertical.getValue();
    }

    @Override
    public void setRodVertical(double amount) {
        rodVertical.set(amount, true);
    }

    @Override
    public double getRodSpeed() {
        return rodSpeed.getValue();
    }

    @Override
    public void setRodSpeed(double amount) {
        rodSpeed.set(amount, true);
    }

    @Override
    public boolean getBowBoostDirectional() {
        return bowBoostDirectional.getValue();
    }

    @Override
    public void setBowBoostDirectional(boolean value) {
        bowBoostDirectional.set(value, true);
    }

    @Override
    public boolean isBowBoostOnlyShooter() {
        return bowBoostKbOnlyShooter.getValue();
    }

    @Override
    public void setBowBoostOnlyShooter(boolean value) {
        bowBoostKbOnlyShooter.set(value, true);
    }

    @Override
    public double getBowHorizontal() {
        return bowHorizontal.getValue();
    }

    @Override
    public void setBowHorizontal(double amount) {
        bowHorizontal.set(amount, true);
    }

    @Override
    public double getBowVertical() {
        return bowVertical.getValue();
    }

    @Override
    public void setBowVertical(double amount) {
        bowVertical.set(amount, true);
    }

    @Override
    public double getBowPunchMultiplier() {
        return bowPunchMultiplier.getValue();
    }

    @Override
    public void setBowPunchMultiplier(double amount) {
        bowPunchMultiplier.set(amount, true);
    }

    @Override
    public float getPotionFall() {
        return potionFall.getValue();
    }

    @Override
    public void setPotionFall(float amount) {
        potionFall.set(amount, true);
    }

    @Override
    public float getPotionSpeed() {
        return potionSpeed.getValue();
    }

    @Override
    public void setPotionSpeed(float amount) {
        potionSpeed.set(amount, true);
    }

    @Override
    public float getPotionOffset() {
        return potionVerticalOffset.getValue();
    }

    @Override
    public void setPotionOffset(float amount) {
        potionVerticalOffset.set(amount, true);
    }

    @Override
    public double getPotionYOffset() {
        return potionYOffset.getValue();
    }

    @Override
    public void setPotionYOffset(double amount) {
        potionYOffset.set(amount, true);
    }

    @Override
    public boolean isPotionFast() {
        return potionFast.getValue();
    }

    @Override
    public void setPotionFast(boolean value) {
        potionFast.set(value, true);
    }

    @Override
    public int getCpsCapOverride() {
        return cpsCapOverride.getValue();
    }

    @Override
    public void setCpsCapOverride(int cps) {
        cpsCapOverride.set(cps, true);
    }

    @Override
    public int getHitDelay() {
        return hitDelay.getValue();
    }

    @Override
    public void setHitDelay(int amount) {
        hitDelay.set(amount, true);
    }

    @Override
    public int getHitDelayArrow() {
        return hitDelayArrow.getValue();
    }

    @Override
    public void setHitDelayArrow(int amount) {
        hitDelayArrow.set(amount, true);
    }

    @Override
    public boolean isComboMode() {
        return comboMode.getValue();
    }

    @Override
    public void setComboMode(boolean value) {
        comboMode.set(value, true);
    }

    @Override
    public double getComboHeight() {
        return comboHeight.getValue();
    }

    @Override
    public void setComboHeight(double amount) {
        comboHeight.set(amount, true);
    }

    @Override
    public int getComboTicks() {
        return comboTicks.getValue();
    }

    @Override
    public void setComboTicks(int amount) {
        comboTicks.set(amount, true);
    }

    @Override
    public double getComboVelocity() {
        return comboVelocity.getValue();
    }

    @Override
    public void setComboVelocity(double amount) {
        comboVelocity.set(amount, true);
    }

    @Override
    public Map<String, Object> getValues() {
        Map<String, Object> map = new LinkedHashMap<>();

        for (ConfigSetting<?> setting : getActiveSettings()) {
            map.put(setting.getName(), setting.getValue());
        }

        return map;
    }
}