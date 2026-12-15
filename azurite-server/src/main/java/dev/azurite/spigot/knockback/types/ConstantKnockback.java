package dev.azurite.spigot.knockback.types;

import dev.azurite.spigot.api.knockback.types.IConstantKnockback;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.knockback.KnockbackType;
import dev.azurite.spigot.knockback.extra.KnockbackParent;

public class ConstantKnockback extends KnockbackParent implements IConstantKnockback {
    public final ConfigSetting<Double> horizontal = new ConfigSetting<>(0.527375, "", "Horizontal knockback");
    public final ConfigSetting<Double> vertical = new ConfigSetting<>(0.361375, "", "Vertical knockback");
    public final ConfigSetting<Double> verticalLongAir = new ConfigSetting<>(0.1, "", "Vertical knockback when player is for 20 client ticks in the air");
    public final ConfigSetting<Double> horizontalSprintReset = new ConfigSetting<>(0.8545, "", "Horizontal knockback after sprint reset");
    public final ConfigSetting<Double> yawModifier = new ConfigSetting<>(0.0D, "", "How much extra knockback should be given based on the yaw");

    public ConstantKnockback(Knockback knockback) {
        super(knockback, KnockbackType.CONSTANT);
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
    public void setVerticalLongAir(double amount) {
        verticalLongAir.set(amount, true);
    }

    @Override
    public double getVerticalLongAir() {
        return verticalLongAir.getValue();
    }

    @Override
    public void setHorizontalSprintReset(double amount) {
        horizontalSprintReset.set(amount, true);
    }

    @Override
    public double getHorizontalSprintReset() {
        return horizontalSprintReset.getValue();
    }

    @Override
    public void setYawModifier(double amount) {
        yawModifier.set(amount, true);
    }

    @Override
    public double getYawModifier() {
        return yawModifier.getValue();
    }
}
