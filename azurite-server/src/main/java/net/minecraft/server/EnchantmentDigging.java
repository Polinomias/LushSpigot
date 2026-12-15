package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentDigging extends Enchantment {

    protected EnchantmentDigging(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.DIGGER);
        this.c("digging");
    }

    public int a(int var1) {
        return 1 + 10 * (var1 - 1);
    }

    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return Math.max(5, getEnchantLimit());
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.efficiency.getValue();
    }

    public boolean canEnchant(ItemStack var1) {
        return var1.getItem() == Items.SHEARS || super.canEnchant(var1);
    }
}
