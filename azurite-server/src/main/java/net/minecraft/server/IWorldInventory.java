package net.minecraft.server;

public interface IWorldInventory extends IInventory {
    int[] getSlotsForFace(EnumDirection var1);
    int[] getSlotsForDownFace(); // Beanes - optimized hoppers

    boolean canPlaceItemThroughFace(int var1, ItemStack var2, EnumDirection var3);

    boolean canTakeItemThroughFace(int var1, ItemStack var2, EnumDirection var3);
}
