package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentSilkTouch extends Enchantment {

    protected EnchantmentSilkTouch(int var1, MinecraftKey var2, int var3) {
        super(var1, var2, var3, EnchantmentSlotType.DIGGER);
        this.c("untouching");
    }

    public int a(int var1) {
        return 15;
    }

    public int b(int var1) {
        return super.a(var1) + 50;
    }

    public boolean a(Enchantment var1) {
        return super.a(var1) && var1.id != LOOT_BONUS_BLOCKS.id;
    }

    public boolean canEnchant(ItemStack var1) {
        return var1.getItem() == Items.SHEARS || super.canEnchant(var1);
    }

    @Override
    public int getEnchantLimit() {
        return EnchantConfig.silkTouch.getValue();
    }
}