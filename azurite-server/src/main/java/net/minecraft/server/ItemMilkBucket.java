package net.minecraft.server;

import dev.azurite.spigot.configs.AzuriteConfig;
import org.github.paperspigot.PaperSpigotConfig;

public class ItemMilkBucket extends Item {

    public ItemMilkBucket() {
        this.c(1);
        this.a(CreativeModeTab.f);
    }

    public ItemStack b(ItemStack itemstack, World world, EntityHuman entityhuman) {
        if (!entityhuman.abilities.canInstantlyBuild) {
            --itemstack.count;
        }

        // Beanes - make an option for milk to only remove bad effects
        if (AzuriteConfig.milkOnlyRemovesBadEffects.getValue()) {
            entityhuman.removeBadEffects();
        } else {
            entityhuman.removeAllEffects();
        }

        entityhuman.b(StatisticList.USE_ITEM_COUNT[Item.getId(this)]);
        // PaperSpigot start - Stackable Buckets
        if (PaperSpigotConfig.stackableMilkBuckets) {
            if (itemstack.count <= 0) {
                return new ItemStack(Items.BUCKET);
            } else if (!entityhuman.inventory.pickup(new ItemStack(Items.BUCKET))) {
                entityhuman.drop(new ItemStack(Items.BUCKET), false);
            }
        }
        // PaperSpigot end
        return itemstack.count <= 0 ? new ItemStack(Items.BUCKET) : itemstack;
    }

    public int d(ItemStack itemstack) {
        return 32;
    }

    public EnumAnimation e(ItemStack itemstack) {
        return EnumAnimation.DRINK;
    }

    public ItemStack a(ItemStack itemstack, World world, EntityHuman entityhuman) {
        if (entityhuman instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityhuman;

            // Beanes - compensation ticks for drinking potions, we remove the compensated ticks from the ticks needed to drink
            if (AzuriteConfig.compensatedEating.getValue()) {
                int ticksNeeded = d(itemstack) - player.getEatCompensationTicks();
                entityhuman.a(itemstack, ticksNeeded);
                return itemstack;
            }
        }

        entityhuman.a(itemstack, this.d(itemstack));
        return itemstack;
    }
}
