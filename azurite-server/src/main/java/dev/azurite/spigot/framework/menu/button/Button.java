package dev.azurite.spigot.framework.menu.button;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public abstract class Button {

    public abstract void onClick(InventoryClickEvent e);

    public abstract ItemStack getItemStack();

}