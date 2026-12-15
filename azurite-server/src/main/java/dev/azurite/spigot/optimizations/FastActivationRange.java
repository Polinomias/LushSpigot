package dev.azurite.spigot.optimizations;

import net.minecraft.server.Entity;
import net.minecraft.server.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.World;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class FastActivationRange {

    /**
     * Find what entities are in range of the players in the world and set
     * active if in range.
     *
     * @param world world to activate in
     */
    public static void activateEntities(World world) {
        final int miscActivationRange = world.spigotConfig.miscActivationRange;
        final int animalActivationRange = world.spigotConfig.animalActivationRange;
        final int monsterActivationRange = world.spigotConfig.monsterActivationRange;

        // Azurite start - Full recode of activation range
        for (Entity entity : world.entityList) {
            // Entity is already activated.
            if (MinecraftServer.currentTick < entity.activatedTick) continue;

            // Entities that are always activated
            if (entity.defaultActivationState || entity instanceof EntityPlayer) {
                entity.activatedTick = MinecraftServer.currentTick;
                continue;
            }

            int range = (entity.activationType == 1 ? monsterActivationRange : (entity.activationType == 2 ? animalActivationRange : miscActivationRange));

            if (world.playerMap.shouldActivate(entity, range, true)) {
                entity.activatedTick = MinecraftServer.currentTick;
            }
        }
        // Azurite end
    }
}