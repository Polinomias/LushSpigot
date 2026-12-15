package dev.azurite.spigot.generator;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.extra.Config;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.utils.CC;

import java.io.File;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class Generator extends Config {

    private final String name;

    public final ConfigSetting<Boolean> generateOceans = new ConfigSetting<>(true, "world", "Generate any oceans");
    public final ConfigSetting<Boolean> generateWaterLakes = new ConfigSetting<>(true, "world", "Generate any water lakes");
    public final ConfigSetting<Boolean> generateLavaLakes = new ConfigSetting<>(true, "world", "Generate any lava lakes");
    public final ConfigSetting<Boolean> flatBedrock = new ConfigSetting<>(false, "world", "Should worlds be generated with flat bedrock");
    public final ConfigSetting<Double> cavesMultiplier = new ConfigSetting<>(1.0, "world", "Multiply the amount of cave generation");
    public final ConfigSetting<Double> sugarCaneMultiplier = new ConfigSetting<>(1.0, "world", "Multiply the amount of cane generation");

    public final ConfigSetting<Boolean> biomePlains = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeDesert = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeDesertHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeExtremeHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeExtremeHillsPlus = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeForest = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeForestHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeTaiga = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeTaigaHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeSwampland = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeIcePlains = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeIceMountains = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeMushroomIsland = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeJungle = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeJungleHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeBirchForest = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeBirchForestHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeRoofedForest = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeColdTaiga = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeColdTaigaHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeMegaTaiga = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeMegaTaigaHills = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeSavanna = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeSavannaPlateau = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeMesa = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeMesaPlateauF = new ConfigSetting<>(true, "world.biomes");
    public final ConfigSetting<Boolean> biomeMesaPlateau = new ConfigSetting<>(true, "world.biomes");

    public final ConfigSetting<Integer> spawnBiomeRadius = new ConfigSetting<>(0, "world.spawn", "Radius of spawn biome (0, 0 coords)");
    public final ConfigSetting<String> spawnBiome = new ConfigSetting<>("Plains", "world.spawn", "Use custom biome to spawn within a certain radius", false);
    public final ConfigSetting<Boolean> spawnBiomeRivers = new ConfigSetting<>(true, "world.spawn", "Generate rivers in spawn biome");
    public final ConfigSetting<Boolean> spawnBiomeLakes = new ConfigSetting<>(true, "world.spawn", "Generate lakes in spawn biome");

    public final ConfigSetting<Double> emeraldMultiplier = new ConfigSetting<>(1.0, "ores.emerald", "Multiply the amount of emerald generation");
    public final ConfigSetting<Double> coalMultiplier = new ConfigSetting<>(1.0, "ores.coal", "Multiply the amount of coal generation");
    public final ConfigSetting<Integer> coalSize = new ConfigSetting<>(17, "ores.coal", "Maximum amount of coal can be generated in 1 chunk");
    public final ConfigSetting<Boolean> coalMustTouchAir = new ConfigSetting<>(false, "ores.coal", "Generate coal only in caves");
    public final ConfigSetting<Double> ironMultiplier = new ConfigSetting<>(1.0, "ores.iron", "Multiply the amount of iron generation");
    public final ConfigSetting<Integer> ironSize = new ConfigSetting<>(9, "ores.iron", "Maximum amount of iron can be generated in 1 chunk");
    public final ConfigSetting<Boolean> ironMustTouchAir = new ConfigSetting<>(false, "ores.iron", "Generate iron only in caves");
    public final ConfigSetting<Double> goldMultiplier = new ConfigSetting<>(1.0, "ores.gold", "Multiply the amount of gold generation");
    public final ConfigSetting<Integer> goldSize = new ConfigSetting<>(9, "ores.gold", "Maximum amount of gold can be generated in 1 chunk");
    public final ConfigSetting<Boolean> goldMustTouchAir = new ConfigSetting<>(false, "ores.gold", "Generate gold only in caves");
    public final ConfigSetting<Double> redstoneMultiplier = new ConfigSetting<>(1.0, "ores.redstone", "Multiply the amount of redstone generation");
    public final ConfigSetting<Integer> redstoneSize = new ConfigSetting<>(8, "ores.redstone", "Maximum amount of redstone can be generated in 1 chunk");
    public final ConfigSetting<Boolean> redstoneMustTouchAir = new ConfigSetting<>(false, "ores.redstone", "Generate redstone only in caves");
    public final ConfigSetting<Double> diamondMultiplier = new ConfigSetting<>(1.0, "ores.diamond", "Multiply the amount of diamond generation");
    public final ConfigSetting<Integer> diamondSize = new ConfigSetting<>(8, "ores.diamond", "Maximum amount of diamonds can be generated in 1 chunk");
    public final ConfigSetting<Boolean> diamondMustTouchAir = new ConfigSetting<>(false, "ores.diamond", "Generate diamonds only in caves");
    public final ConfigSetting<Double> lapisMultiplier = new ConfigSetting<>(1.0, "ores.lapis", "Multiply the amount of lapis generation");
    public final ConfigSetting<Integer> lapisSize = new ConfigSetting<>(7, "ores.lapis", "Maximum amount of lapis can be generated in 1 chunk");
    public final ConfigSetting<Boolean> lapisMustTouchAir = new ConfigSetting<>(false, "ores.lapis", "Generate lapis only in caves");

    public Generator(Azurite azurite, String name, File file) {
        super(azurite, file.getName() + File.separator + name, CC.getConfigHeader(name + " (Generator)"));
        this.name = name.replace(".yml", "");
    }

    public String getName() {
        return name;
    }
}
