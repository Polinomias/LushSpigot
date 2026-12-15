package dev.azurite.spigot.generator;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.extra.ConfigFolder;

import java.io.File;
import java.util.Map;
import java.util.TreeMap;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class GeneratorManager {

    private final Map<String, Generator> generators;
    private final ConfigFolder parentFile;
    private Generator defaultConfig;

    public GeneratorManager() {
        this.generators = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        this.parentFile = new ConfigFolder("generator");
        this.load();
    }

    private void load() {
        File[] files = parentFile.listFiles();

        if (files != null) {
            for (File file : files) {
                this.createGenerator(file.getName());
            }
        }

        this.defaultConfig = this.getOrCreate("Default");
    }

    public void save(boolean async) {
        for (Generator generator : generators.values()) {
            generator.save(async);
        }
    }

    private Generator createGenerator(String name) {
        Generator generator = new Generator(Azurite.getInstance(), name, parentFile);
        generator.load();
        generator.save(false);
        generators.put(generator.getName(), generator);
        return generator;
    }

    public Generator getOrCreate(String name) {
        Generator generator = generators.get(name);

        if (generator == null) {
            generator = createGenerator(name);
        }

        return generator;
    }

    public Generator getDefaultConfig() {
        return defaultConfig;
    }

    public Map<String, Generator> getGenerators() {
        return generators;
    }
}