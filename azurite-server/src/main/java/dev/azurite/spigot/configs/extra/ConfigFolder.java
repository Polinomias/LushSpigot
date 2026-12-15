package dev.azurite.spigot.configs.extra;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class ConfigFolder extends File {

    public static final File AZURITE_DIRECTORY = new File("lushspigot");
    private static final File LEGACY_DIRECTORY = new File("azurite");

    static {
        try {
            Path currentDirectory = AZURITE_DIRECTORY.toPath();
            Path legacyDirectory = LEGACY_DIRECTORY.toPath();

            if (!Files.exists(currentDirectory) && Files.exists(legacyDirectory)) {
                Files.move(legacyDirectory, currentDirectory);
            } else {
                Files.createDirectories(currentDirectory);
                if (Files.isDirectory(legacyDirectory)) {
                    copyMissingFiles(legacyDirectory, currentDirectory);
                }
            }

            Path legacyConfig = currentDirectory.resolve("azurite.yml");
            Path currentConfig = currentDirectory.resolve("lushspigot.yml");
            if (!Files.exists(currentConfig) && Files.exists(legacyConfig)) {
                Files.move(legacyConfig, currentConfig);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static void copyMissingFiles(Path source, Path target) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : (Iterable<Path>) paths::iterator) {
                if (Files.isSymbolicLink(path)) {
                    continue;
                }

                Path destination = target.resolve(source.relativize(path));
                if (Files.isDirectory(path)) {
                    Files.createDirectories(destination);
                } else if (Files.isRegularFile(path) && !Files.exists(destination)) {
                    Files.copy(path, destination, StandardCopyOption.COPY_ATTRIBUTES);
                }
            }
        }
    }

    public ConfigFolder(@NotNull String pathname) {
        super(AZURITE_DIRECTORY, pathname);
        if (!this.exists()) this.mkdir();
    }
}