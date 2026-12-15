package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentLure extends Enchantment {

    protected EnchantmentLure(int var1, MinecraftKey var2, int var3, EnchantmentSlotType var4) {
        super(var1, var2, var3, var4);
        this.c("fishingSpeed");
    }

    public int a(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return Math.max(3, getEnchantLimit());
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.lure.getValue();
    }
}
