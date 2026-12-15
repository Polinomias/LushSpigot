package net.minecraft.server;

import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.configs.EnchantConfig;

import java.util.Random;

public class EnchantmentDurability extends Enchantment {

    protected EnchantmentDurability(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.BREAKABLE);
        this.c("durability");
    }

    public int a(int var1) {
        return 5 + (var1 - 1) * 8;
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
        return EnchantConfig.unbreaking.getValue();
    }

    public boolean canEnchant(ItemStack var1) {
        return var1.e() || super.canEnchant(var1);
    }

    public static boolean a(ItemStack var0, int var1, Random var2) {
        if (var0.getItem() instanceof ItemArmor && var2.nextFloat() < AzuriteConfig.armorDurabilityRandomness.getValue()) {
            return false;
        } else {
            return var2.nextInt(var1 + 1) > 0;
        }
    }
}
