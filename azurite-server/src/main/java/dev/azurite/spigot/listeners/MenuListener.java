package dev.azurite.spigot.listeners;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.framework.menu.Menu;
import dev.azurite.spigot.framework.menu.button.Button;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class MenuListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();

        Menu menu = Azurite.getInstance().getMenuManager().getMenus().get(player.getUniqueId());

        if (menu != null) {
            menu.onClose();
            menu.destroy();
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        if (e.getClickedInventory() == null) return;

        Player player = (Player) e.getWhoClicked();
        Menu menu = Azurite.getInstance().getMenuManager().getMenus().get(player.getUniqueId());

        if (menu != null) {
            if (!menu.isAllowInteract()) e.setCancelled(true);
            menu.onClick(e);

            if (e.getClickedInventory() != player.getInventory()) {
                Button button = menu.getButtons().get(e.getSlot() + 1);
                if (button != null) button.onClick(e);
            }

            if (e.getClickedInventory() == player.getInventory()) {
                menu.onClickOwn(e);
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        Player player = (Player) e.getPlayer();
        Menu menu = Azurite.getInstance().getMenuManager().getMenus().remove(player.getUniqueId());

        if (menu != null) {
            menu.onClose();
            menu.destroy();
        }
    }
}