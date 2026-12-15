package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentDepthStrider extends Enchantment {

    public EnchantmentDepthStrider(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.ARMOR_FEET);
        this.c("waterWalker");
    }

    public int a(int var1) {
        return var1 * 10;
    }

    public int b(int var1) {
        return this.a(var1) + 15;
    }

    @Override
    public int getMaxLevel() {
        return Math.max(3, getEnchantLimit());
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.depthStrider.getValue();
    }
}
