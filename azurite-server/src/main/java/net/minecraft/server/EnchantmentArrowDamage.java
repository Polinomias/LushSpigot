package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentArrowDamage extends Enchantment {

    public EnchantmentArrowDamage(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.BOW);
        this.c("arrowDamage");
    }

    public int a(int var1) {
        return 1 + (var1 - 1) * 10;
    }

    public int b(int var1) {
        return this.a(var1) + 15;
    }

    @Override
    public int getMaxLevel() {
        return Math.max(5, getEnchantLimit());
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.power.getValue();
    }
}
