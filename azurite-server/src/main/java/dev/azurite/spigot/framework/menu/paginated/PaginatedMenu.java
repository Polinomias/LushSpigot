package dev.azurite.spigot.framework.menu.paginated;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.framework.menu.Menu;
import dev.azurite.spigot.framework.menu.button.Button;
import dev.azurite.spigot.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class PaginatedMenu extends Menu {

    protected Map<Integer, Map<Integer, Button>> pages;
    protected Map<Integer, Button> defaultButtons;
    protected Menu previousMenu;
    protected int currentPage;
    protected boolean surroundGlass;

    public PaginatedMenu(Player player, String title, int size, boolean update) {
        super(player, title, size, update);
        this.surroundGlass = false;
        this.pages = new HashMap<>();
        this.defaultButtons = getDefaultButtons();
        this.previousMenu = null;
        this.currentPage = 1;
    }

    public PaginatedMenu(Player player, String title, int size, boolean update, boolean surroundGlass) {
        super(player, title, size, update);
        this.surroundGlass = surroundGlass;
        this.pages = new HashMap<>();
        this.defaultButtons = getDefaultButtons();
        this.previousMenu = null;
        this.currentPage = 1;
    }

    public PaginatedMenu(Player player, String title, Menu previousMenu, int size, boolean update, boolean surroundGlass) {
        super(player, title, size, update);
        this.pages = new HashMap<>();
        this.previousMenu = previousMenu;
        this.surroundGlass = surroundGlass;
        this.defaultButtons = getDefaultButtons();
        this.currentPage = 1;
    }

    @Override
    public void open() {
        // Calculate pages based on current buttons
        this.calcPages(getButtons(player));
        this.buttons = pages.get(currentPage);
        this.inventory = Bukkit.createInventory(null, size, title);

        for (Map.Entry<Integer, Button> entry : buttons.entrySet()) {
            inventory.setItem(entry.getKey() - 1, entry.getValue().getItemStack());
        }

        // Open and add to map
        player.openInventory(inventory);
        Azurite.getInstance().getMenuManager().getMenus().put(player.getUniqueId(), this);
    }

    @Override
    public void update() {
        if (!player.isOnline()) {
            destroy(); // They aren't online so just destroy it.
            return;
        }

        // Clear
        inventory.clear();
        pages.clear();

        // "Re-Fetch" the buttons and cache them again
        this.calcPages(getButtons(player));
        this.buttons = pages.get(currentPage);

        // Update the items in our inventory
        for (Map.Entry<Integer, Button> entry : buttons.entrySet()) {
            inventory.setItem(entry.getKey() - 1, entry.getValue().getItemStack());
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        pages.clear();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        return null;
    }

    private void calcPages(Map<Integer, Button> buttons) {
        if (buttons.isEmpty()) {
            pages.computeIfAbsent(1, k -> new HashMap<>(defaultButtons));
            return;
        }

        this.handleButtons(buttons);
    }

    private void handleButtons(Map<Integer, Button> buttons) {
        Set<Integer> exceptions = new HashSet<>();

        for (int i = 1; i <= 9; i++) {
            exceptions.add(i); // First row
        }

        // Handle left / right
        if (surroundGlass) {
            for (int i = 10; i <= size; i++) {
                if (i % 9 == 0 || (i - 1) % 9 == 0) exceptions.add(i);
            }
        }

        int counter = 9;
        int page = 1;
        int bottomSize = surroundGlass ? size - 9 : size;
        int maxPerPage = size - (exceptions.size() + (surroundGlass ? 9 : 0));
        int totalPages = (buttons.size() < maxPerPage ? 1 : buttons.size() / maxPerPage);

        for (int i = 1; i <= size * totalPages; i++) {
            Button button = buttons.get(i);

            if (button != null) {
                if (counter >= bottomSize) {
                    counter = 9;
                    page++;
                }

                while (exceptions.contains(counter)) {
                    counter++;

                    if (counter >= bottomSize) {
                        counter = 9;
                        page++;
                    }
                }

                Map<Integer, Button> pageButtons = pages.computeIfAbsent(page, k -> new HashMap<>(defaultButtons));
                pageButtons.put(counter++, button);
            }
        }
    }

    private Map<Integer, Button> getDefaultButtons() {
        Map<Integer, Button> map = new HashMap<>();

        if (AzuriteConfig.fillerEnabled.getValue()) {
            for (int i = 2; i <= 8; i++) {
                map.put(i, new Button() {
                    @Override
                    public void onClick(InventoryClickEvent e) {
                        e.setCancelled(true);
                    }

                    @Override
                    public ItemStack getItemStack() {
                        return new ItemBuilder(Material.valueOf(AzuriteConfig.fillerType.getValue()))
                                .setName("&7")
                                .data(AzuriteConfig.fillerData.getValue())
                                .toItemStack();
                    }
                });
            }

            if (surroundGlass) {
                Button button = new Button() {
                    @Override
                    public void onClick(InventoryClickEvent e) {
                        e.setCancelled(true);
                    }

                    @Override
                    public ItemStack getItemStack() {
                        return new ItemBuilder(Material.valueOf(AzuriteConfig.fillerType.getValue()))
                                .setName("&7")
                                .data(AzuriteConfig.fillerData.getValue())
                                .toItemStack();
                    }
                };

                for (int i = 9; i <= size; i++) {
                    if (i >= (size - 9)) {
                        map.put(i, button);
                        continue;
                    }

                    if (i % 9 == 0) {
                        map.put(i, button);
                        map.put(i + 1, button);
                    }
                }
            }
        }

        map.put(1, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);

                // At first page no going back
                if (currentPage > 1) {
                    currentPage--;
                    playClick();
                    update();
                }
            }

            @Override
            public ItemStack getItemStack() {
                UnaryOperator<String> replacer = s -> s
                        .replace("%page%", String.valueOf(currentPage))
                        .replace("%max-pages%", String.valueOf(pages.size()))
                        .replace("%back-page%", (currentPage == 1 ? "None" : String.valueOf(currentPage - 1)));

                return new ItemBuilder(Material.valueOf(AzuriteConfig.pageType.getValue()))
                        .setName(AzuriteConfig.pageBackDisplay.getValue())
                        .setLore(AzuriteConfig.pageBackLore.getValue().stream().map(replacer).collect(Collectors.toList()))
                        .data(AzuriteConfig.pageData.getValue())
                        .toItemStack();
            }
        });

        if (previousMenu != null) {
            map.put((surroundGlass ? size - 4 : 5), new Button() {
                @Override
                public void onClick(InventoryClickEvent e) {
                    e.setCancelled(true);
                    playClick();
                    previousMenu.open();
                }

                @Override
                public ItemStack getItemStack() {
                    return new ItemBuilder(Material.valueOf(AzuriteConfig.backButtonType.getValue()))
                            .setName(AzuriteConfig.backButtonDisplay.getValue())
                            .data(AzuriteConfig.backButtonData.getValue())
                            .toItemStack();
                }
            });
        }

        map.put(9, new Button() {
            @Override
            public void onClick(InventoryClickEvent e) {
                e.setCancelled(true);

                // Check if the next page exists
                if (pages.containsKey(currentPage + 1)) {
                    currentPage++;
                    playClick();
                    update();
                }
            }

            @Override
            public ItemStack getItemStack() {
                UnaryOperator<String> replacer = s -> s
                        .replace("%page%", String.valueOf(currentPage))
                        .replace("%max-pages%", String.valueOf(pages.size()))
                        .replace("%next-page%", (pages.size() == currentPage ? "None" : String.valueOf(currentPage + 1)));

                return new ItemBuilder(Material.valueOf(AzuriteConfig.pageType.getValue()))
                        .setName(AzuriteConfig.pageForwardDisplay.getValue())
                        .setLore(AzuriteConfig.pageForwardLore.getValue().stream().map(replacer).collect(Collectors.toList()))
                        .data(AzuriteConfig.pageData.getValue())
                        .toItemStack();
            }
        });

        return map;
    }
}