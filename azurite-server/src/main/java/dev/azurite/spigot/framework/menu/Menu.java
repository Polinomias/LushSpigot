package dev.azurite.spigot.framework.menu;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.framework.menu.button.Button;
import dev.azurite.spigot.utils.CC;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public abstract class Menu {

    protected Map<Integer, Button> buttons;
    protected Player player;
    protected Inventory inventory;
    protected String title;
    protected int size;
    protected boolean update;

    protected ItemStack filler;
    protected boolean fillEnabled;
    protected boolean allowInteract;

    public Menu(Player player, String title, int size, boolean update) {
        this.player = player;
        this.title = CC.t(title);
        this.size = size;
        this.inventory = Bukkit.createInventory(null, size, this.title);
        this.update = update;
        this.fillEnabled = false;
        this.allowInteract = false;
    }

    public Map<Integer, Button> getButtons() {
        return buttons;
    }

    public void playClick() {
        player.playSound(Sound.CLICK, 1.0F, 1.0F);
    }

    public void open() {
        this.buttons = getButtons(player);

        // Set the first items
        for (Map.Entry<Integer, Button> entry : buttons.entrySet()) {
            inventory.setItem(entry.getKey() - 1, entry.getValue().getItemStack());
        }

        // Fill null/air spots with our filler
        if (fillEnabled) {
            for (int i = 0; i < inventory.getSize(); i++) {
                ItemStack item = inventory.getItem(i);

                if (item == null || item.getType() == Material.AIR) {
                    inventory.setItem(i, filler);
                }
            }
        }

        // Open and add to map
        player.openInventory(inventory);
        Azurite.getInstance().getMenuManager().getMenus().put(player.getUniqueId(), this);
    }

    public void update() {
        if (!player.isOnline()) {
            destroy(); // They aren't online so just destroy it.
            return;
        }

        // "Re-Fetch" the buttons and cache them again
        Map<Integer, Button> buttons = (this.buttons = getButtons(player));

        // Update the items in our inventory
        for (Map.Entry<Integer, Button> entry : buttons.entrySet()) {
            inventory.setItem(entry.getKey() - 1, entry.getValue().getItemStack());
        }

        // Update filler
        if (fillEnabled) {
            for (int i = 0; i < inventory.getSize(); i++) {
                ItemStack item = inventory.getItem(i);

                if (item == null || item.getType() == Material.AIR) {
                    inventory.setItem(i, filler);
                }
            }
        }
    }

    public void destroy() {
        // Lower ram usage
        buttons.clear();
        inventory.clear();

        // Remove from map
        Azurite.getInstance().getMenuManager().getMenus().remove(player.getUniqueId());

        // Cancel updater
        update = false;
    }

    public void onClick(InventoryClickEvent e) {
        if (!allowInteract) {
            e.setCancelled(true);
        }
    }

    public void onClickOwn(InventoryClickEvent e) {
    }

    public void onClose() {
    }

    public boolean isAllowInteract() {
        return allowInteract;
    }

    public abstract Map<Integer, Button> getButtons(Player player);
}