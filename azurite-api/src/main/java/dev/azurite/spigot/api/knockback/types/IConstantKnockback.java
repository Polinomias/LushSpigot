package dev.azurite.spigot.api.knockback.types;

public interface IConstantKnockback {
    void setHorizontal(double amount);

    double getHorizontal();

    void setVertical(double amount);

    double getVertical();

    void setVerticalLongAir(double amount);

    double getVerticalLongAir();

    void setHorizontalSprintReset(double amount);

    double getHorizontalSprintReset();

    void setYawModifier(double amount);

    double getYawModifier();
}
