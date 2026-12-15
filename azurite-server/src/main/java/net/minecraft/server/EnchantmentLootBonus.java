package net.minecraft.server;

import dev.azurite.spigot.configs.EnchantConfig;

public class EnchantmentLootBonus extends Enchantment {

    protected EnchantmentLootBonus(int var1, MinecraftKey var2, int var3, EnchantmentSlotType var4) {
        super(var1, var2, var3, var4);
        if (var4 == EnchantmentSlotType.DIGGER) {
            this.c("lootBonusDigger");
        } else if (var4 == EnchantmentSlotType.FISHING_ROD) {
            this.c("lootBonusFishing");
        } else {
            this.c("lootBonus");
        }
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
        switch (name) {
            case "lootBonusDigger":
                return EnchantConfig.fortune.getValue();
            case "lootBonusFishing":
                return EnchantConfig.luckOfTheSea.getValue();
            case "lootBonus":
                return EnchantConfig.looting.getValue();
        }

        return -1;
    }

    public boolean a(Enchantment var1) {
        return super.a(var1) && var1.id != SILK_TOUCH.id;
    }
}
