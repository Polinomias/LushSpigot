package dev.azurite.spigot.menu;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.configs.extra.Config;
import dev.azurite.spigot.configs.extra.ConfigEdit;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.framework.menu.Menu;
import dev.azurite.spigot.framework.menu.button.Button;
import dev.azurite.spigot.framework.menu.paginated.PaginatedMenu;
import dev.azurite.spigot.utils.CC;
import dev.azurite.spigot.utils.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class ConfigEditMenu extends PaginatedMenu {

    private final Config config;
    private final List<ConfigSetting<?>> settings;

    public ConfigEditMenu(Player player, Config config, Menu previousMenu, List<ConfigSetting<?>> settings) {
        super(
                player,
                "&eEditing: &6" + config.getName(),
                previousMenu,
                45,
                true,
                true
        );
        this.config = config;
        this.surroundGlass = true;
        this.settings = settings;

        // If we are editing the menu directly (no back button, add close button)
        if (previousMenu == null) {
            defaultButtons.put(size - 4, new Button() {
                @Override
                public void onClick(InventoryClickEvent e) {
                    e.setCancelled(true);
                    player.closeInventory();
                }

                @Override
                public ItemStack getItemStack() {
                    return new ItemBuilder(Material.BED)
                            .setName("&cClose")
                            .toItemStack();
                }
            });
        }
    }

    public ConfigEditMenu(Player player, Config config) {
        this(player, config, new MainAzuriteMenu(player), config.getSettings());
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> map = new HashMap<>();
        int i = 1;

        for (ConfigSetting<?> setting : settings) {
            if (!setting.isEditable()) continue;

            Object value = setting.getValue();

            map.put(i++, new Button() {
                @Override
                public void onClick(InventoryClickEvent e) {
                    e.setCancelled(true);
                    playClick();

                    if (value instanceof Boolean) {
                        setting.set(!(Boolean) value, true, false);
                        Azurite.getInstance().reload();
                        update();

                    } else if (value instanceof Number) {
                        ConfigEdit configEdit = new ConfigEdit(setting, new ConfigEditMenu(player, config, previousMenu, settings));
                        Azurite.getInstance().getConfigEdits().put(player.getUniqueId(), configEdit);
                        player.closeInventory();
                        player.sendMessage(CC.t(LanguageConfig.configEditNewValue.getValue())
                                .replace("%setting%", setting.getName())
                                .replace("%current%", setting.getValue().toString())
                        );
                    }
                }

                @Override
                public ItemStack getItemStack() {
                    Material material = Material.BOOK;
                    String name = "&6" + setting.getName();
                    String loreLine = "";
                    int data = 0;

                    if (value instanceof Boolean) {
                        Boolean toggle = (Boolean) value;
                        material = (toggle ? Material.EMERALD_BLOCK : Material.REDSTONE_BLOCK);
                        name = name + " &6(Status: " + (toggle ? "&aEnabled" : "&cDisabled") + "&6)";
                        loreLine = "&eClick to &6toggle &ethis feature.";
                        //loreLine = "&eClick to " + (toggle ? "&cdisable" : "&aenable") + " &ethis feature.";

                    } else if (value instanceof Number) {
                        name = name + " &6(Count: &b" + value + "&6)";
                        loreLine = "&eClick to &6edit &ethis feature.";
                    }

                    List<String> lore = new ArrayList<>();
                    lore.add("&7&o(" + setting.getFullPath() + ")");
                    lore.add("");
                    lore.add(loreLine);

                    return new ItemBuilder(material)
                            .setName(name)
                            .data(data)
                            .setLore(lore)
                            .toItemStack();
                }
            });
        }

        return map;
    }
}