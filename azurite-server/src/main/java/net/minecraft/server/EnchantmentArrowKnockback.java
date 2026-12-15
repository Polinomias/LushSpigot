package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentArrowKnockback extends Enchantment {

    public EnchantmentArrowKnockback(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.BOW);
        this.c("arrowKnockback");
    }

    public int a(int var1) {
        return 12 + (var1 - 1) * 20;
    }

    public int b(int var1) {
        return this.a(var1) + 25;
    }

    @Override
    public int getMaxLevel() {
        return Math.max(2, getEnchantLimit());
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.punch.getValue();
    }
}
