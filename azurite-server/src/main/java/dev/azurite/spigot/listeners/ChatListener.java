package dev.azurite.spigot.listeners;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.api.knockback.IKnockback;
import dev.azurite.spigot.configs.LanguageConfig;
import dev.azurite.spigot.configs.extra.ConfigEdit;
import dev.azurite.spigot.configs.extra.ConfigSetting;
import dev.azurite.spigot.framework.menu.Menu;
import dev.azurite.spigot.knockback.KnockbackManager;
import dev.azurite.spigot.knockback.extra.KnockbackEdit;
import dev.azurite.spigot.utils.CC;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class ChatListener implements Listener {

    @EventHandler(priority = EventPriority.LOW)
    public void onChatKnockback(AsyncPlayerChatEvent e) {
        Player player = e.getPlayer();
        KnockbackEdit edit = Azurite.getInstance().getKnockbackManager().getEditing().get(player.getUniqueId());

        if (edit != null) {
            KnockbackManager manager = Azurite.getInstance().getKnockbackManager();
            String message = e.getMessage();
            ConfigSetting<?> setting = edit.getSetting();
            IKnockback knockback = manager.getByName(edit.getProfile());

            e.setCancelled(true);

            if (message.equalsIgnoreCase("cancel")) {
                manager.getEditing().remove(player.getUniqueId());
                CC.sendMessage(player, LanguageConfig.editCancelled.getValue()
                        .replace("%setting%", setting.getName())
                );
                return;
            }

            if (knockback == null) {
                manager.getEditing().remove(player.getUniqueId());
                CC.sendMessage(player, LanguageConfig.profileNotFound.getValue()
                        .replace("%name%", edit.getProfile())
                );
                return;
            }

            Object value = setting.parseValue(message);

            if (value == null) {
                CC.sendMessage(player, LanguageConfig.notValidType.getValue()
                        .replace("%value%", message)
                        .replace("%type%", setting.getValue().getClass().getSimpleName())
                );
                return;
            }

            manager.getEditing().remove(player.getUniqueId());
            setting.set(value, true);
            CC.sendMessage(player, LanguageConfig.editSettingValue.getValue()
                    .replace("%setting%", setting.getName())
                    .replace("%value%", value.toString())
                    .replace("%profile%", knockback.getName())
            );
        }
    }

    @EventHandler
    public void onChatConfig(AsyncPlayerChatEvent e) {
        Player player = e.getPlayer();
        ConfigEdit edit = Azurite.getInstance().getConfigEdits().get(player.getUniqueId());

        if (edit != null) {
            String message = e.getMessage();
            ConfigSetting<?> setting = edit.getSetting();
            Menu menu = edit.getMenu();
            e.setCancelled(true);

            if (message.equalsIgnoreCase("cancel")) {
                Azurite.getInstance().getConfigEdits().remove(player.getUniqueId());
                CC.sendMessage(player, LanguageConfig.configEditCancelled.getValue()
                        .replace("%setting%", setting.getName())
                );
                return;
            }

            Object value = setting.parseValue(message);

            if (value == null) {
                CC.sendMessage(player, LanguageConfig.notValidType.getValue()
                        .replace("%value%", message)
                        .replace("%type%", setting.getValue().getClass().getSimpleName())
                );
                return;
            }

            Azurite.getInstance().getConfigEdits().remove(player.getUniqueId());
            setting.set(value, true, false);
            menu.open();
            Azurite.getInstance().reload();
            CC.sendMessage(player, LanguageConfig.configEditSetValue.getValue()
                    .replace("%setting%", setting.getName())
                    .replace("%value%", value.toString())
            );
        }
    }
}