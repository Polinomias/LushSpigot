package dev.azurite.spigot.listeners;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.pearls.PearlHandler;
import dev.azurite.spigot.configs.PearlConfig;
import dev.azurite.spigot.utils.Utils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.material.Gate;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class PearlListener implements Listener {

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void handlePearl(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) return;
        if (e.getItem() == null || e.getItem().getType() != Material.ENDER_PEARL) return;
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = e.getPlayer();
        Block block = e.getClickedBlock();
        String material = block.getType().name();
        boolean shouldPearl = (material.contains("FENCE_GATE") && ((Gate) block.getState().getData()).isOpen() &&
                PearlConfig.launchOnFenceClick.getValue()) ||
                PearlConfig.launchOnOtherClick.getValue().contains(material);

        if (shouldPearl) {
            for (PearlHandler pearlHandler : Azurite.getInstance().getPearlHandlers()) {
                if (pearlHandler.hasCooldown(player)) return;
            }
            e.setCancelled(true);
            player.launchProjectile(EnderPearl.class);
            Utils.takeItemInHand(player, 1);
        }
    }
}