package dev.azurite.spigot.menu;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.framework.menu.Menu;
import dev.azurite.spigot.framework.menu.button.Button;
import dev.azurite.spigot.menu.extra.ProfileType;
import dev.azurite.spigot.utils.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class MainAzuriteMenu extends Menu {

    public MainAzuriteMenu(Player player) {
        super(
                player,
                "&6LushSpigot Configurations",
                45,
                false
        );
        this.fillEnabled = true;
        this.filler = new ItemBuilder(Material.STAINED_GLASS_PANE).setName("&7").data(7).toItemStack();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> map = new HashMap<>();
        Azurite instance = Azurite.getInstance();

        map.put(11, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);
                new ProfileListMenu(player, ProfileType.KNOCKBACK).open();
                playClick();
            }

            @Override
            public ItemStack getItemStack() {
                return new ItemBuilder(Material.DIAMOND_SWORD)
                        .setName("&4Knockback Profiles")
                        .setLore("&eClick to edit knockback profiles.")
                        .hideAttributes()
                        .toItemStack();
            }
        });

        map.put(12, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);
                new ConfigEditMenu(player, instance.getPearlConfig()).open();
                playClick();
            }

            @Override
            public ItemStack getItemStack() {
                return new ItemBuilder(Material.ENDER_PEARL)
                        .setName("&5Enderpearl Config")
                        .setLore("&eClick to edit enderpearl config.")
                        .toItemStack();
            }
        });

        map.put(14, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);
                new ConfigEditMenu(player, instance.getAzuriteConfig()).open();
                playClick();
            }

            @Override
            public ItemStack getItemStack() {
                return new ItemBuilder(Material.BOOK)
                        .setName("&6Main LushSpigot Config")
                        .setLore("&eClick to edit the main LushSpigot config.")
                        .toItemStack();
            }
        });

        map.put(16, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);
                new ConfigEditMenu(player, instance.getEnchantConfig()).open();
                playClick();
            }

            @Override
            public ItemStack getItemStack() {
                return new ItemBuilder(Material.ENCHANTMENT_TABLE)
                        .setName("&bEnchant Limit Config")
                        .setLore("&eClick to edit the enchants limit config.")
                        .toItemStack();
            }
        });

        map.put(17, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);
                new ProfileListMenu(player, ProfileType.GENERATOR).open();
                playClick();
            }

            @Override
            public ItemStack getItemStack() {
                return new ItemBuilder(Material.GRASS)
                        .setName("&aWorld Generator Profiles")
                        .setLore("&eClick to edit world generator profiles.")
                        .toItemStack();
            }
        });

        map.put(32, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);
                player.closeInventory();
                playClick();
            }

            @Override
            public ItemStack getItemStack() {
                return new ItemBuilder(Material.BED)
                        .setName("&cClose")
                        .toItemStack();
            }
        });

        return map;
    }
}