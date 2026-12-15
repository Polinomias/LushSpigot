package dev.azurite.spigot.menu;

import dev.azurite.spigot.framework.menu.button.Button;
import dev.azurite.spigot.framework.menu.paginated.PaginatedMenu;
import dev.azurite.spigot.menu.extra.ProfileType;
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
public class ProfileListMenu extends PaginatedMenu {

    private final ProfileType profileType;

    public ProfileListMenu(Player player, ProfileType profileType) {
        super(
                player,
                profileType.getTitle(),
                new MainAzuriteMenu(player),
                18,
                true,
                false
        );
        this.profileType = profileType;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> map = new HashMap<>();
        List<String> profiles = new ArrayList<>();
        int i = 1;

        profileType.addProfiles(profiles);

        for (String profile : profiles) {
            map.put(i++, new Button() {
                @Override
                public void onClick(InventoryClickEvent e) {
                    e.setCancelled(true);
                    playClick();
                    profileType.openEdit(player, profile, new ProfileListMenu(player, profileType));
                }

                @Override
                public ItemStack getItemStack() {
                    return new ItemBuilder(Material.BOOK)
                            .setName(profileType.getColor() + profile)
                            .setLore("&eClick to edit this profile.")
                            .toItemStack();
                }
            });
        }

        return map;
    }
}