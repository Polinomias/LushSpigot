package dev.azurite.spigot.utils;

import net.minecraft.server.World;
import org.bukkit.craftbukkit.generator.NormalChunkGenerator;

public class VoidChunkGenerator extends NormalChunkGenerator {
    public VoidChunkGenerator(World world, long seed) {
        super(world, seed);
    }
}
