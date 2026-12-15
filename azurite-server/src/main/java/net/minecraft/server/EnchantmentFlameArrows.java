package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentFlameArrows extends Enchantment {

    public EnchantmentFlameArrows(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.BOW);
        this.c("arrowFire");
    }

    public int a(int var1) {
        return 20;
    }

    public int b(int var1) {
        return 50;
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.flame.getValue();
    }
}
