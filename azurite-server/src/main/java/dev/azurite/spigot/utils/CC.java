package dev.azurite.spigot.utils;

import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class CC {

    private static final String CONFIG_LINE_TOP = "================ ⚡ LushSpigot ⚡ ================";
    private static final String CONFIG_LINE_BOTTOM = "======================================================";

    private static String center(String string) {
        return StringUtils.center(string, CONFIG_LINE_TOP.length());
    }

    public static List<String> getConfigHeader(String... centerText) {
        List<String> header = new ArrayList<>();
        header.add(CONFIG_LINE_TOP);
        header.add("");

        for (String s : centerText) {
            header.add(CC.center(s));
        }

        header.add("");
        header.add(CONFIG_LINE_BOTTOM);
        return header;
    }

    public static String t(String t) {
        return ChatColor.translateAlternateColorCodes('&', t);
    }

    public static void sendMessage(CommandSender sender, String... strings) {
        for (String string : strings) {
            sender.sendMessage(CC.t(string));
        }
    }

    public static List<String> t(List<String> t) {
        return t.stream().map(CC::t).collect(Collectors.toList());
    }
}