package dev.azurite.spigot.menu.extra;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.knockback.IKnockback;
import dev.azurite.spigot.framework.menu.Menu;
import dev.azurite.spigot.generator.Generator;
import dev.azurite.spigot.knockback.Knockback;
import dev.azurite.spigot.menu.ConfigEditMenu;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public enum ProfileType {

    KNOCKBACK("&6Knockback Profiles", "&4"),
    GENERATOR("&6Generator Profiles", "&a");

    private final String title;
    private final String color;

    ProfileType(String title, String color) {
        this.title = title;
        this.color = color;
    }

    public String getTitle() {
        return title;
    }

    public String getColor() {
        return color;
    }

    public void openEdit(Player player, String string, Menu previous) {
        switch (this) {
            case KNOCKBACK:
                IKnockback knockback = Azurite.getInstance().getKnockbackManager().getByName(string);
                new ConfigEditMenu(player, (Knockback) knockback, previous, ((Knockback) knockback).getActiveSettings()).open();
                break;

            case GENERATOR:
                Generator generator = Azurite.getInstance().getGeneratorManager().getOrCreate(string);
                new ConfigEditMenu(player, generator, previous, generator.getSettings()).open();
                break;
        }
    }

    public void addProfiles(List<String> list) {
        switch (this) {
            case GENERATOR:
                list.addAll(Azurite.getInstance().getGeneratorManager().getGenerators().values()
                        .stream()
                        .map(Generator::getName)
                        .collect(Collectors.toList()));
                break;

            case KNOCKBACK:
                list.addAll(Azurite.getInstance().getKnockbackManager().getProfiles()
                        .stream()
                        .map(IKnockback::getName)
                        .collect(Collectors.toList()));
                break;
        }
    }
}