package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentInfiniteArrows extends Enchantment {

    public EnchantmentInfiniteArrows(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.BOW);
        this.c("arrowInfinite");
    }

    public int a(int var1) {
        return 20;
    }

    public int b(int var1) {
        return 50;
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.infinity.getValue();
    }
}
