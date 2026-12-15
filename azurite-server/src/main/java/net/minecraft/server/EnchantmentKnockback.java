package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentKnockback extends Enchantment {

    protected EnchantmentKnockback(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.WEAPON);
        this.c("knockback");
    }

    public int a(int var1) {
        return 5 + 20 * (var1 - 1);
    }

    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return Math.max(2, getEnchantLimit());
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.knockback.getValue();
    }
}
