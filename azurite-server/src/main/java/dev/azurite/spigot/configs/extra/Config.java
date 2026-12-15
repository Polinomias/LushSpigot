package dev.azurite.spigot.configs.extra;

import dev.azurite.spigot.Azurite;
import dev.azurite.spigot.configs.PearlConfig;
import dev.azurite.spigot.knockback.Knockback;
import net.minecraft.server.MinecraftServer;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
public class Config {

    private final List<ConfigSetting<?>> configSettings;
    private final File file;
    private final YamlConfiguration bukkitConfig;
    private final ConfigCommenter configCommenter;

    public Config(Azurite azurite, String name, List<String> header) {
        this.configSettings = new ArrayList<>();
        this.file = new File(ConfigFolder.AZURITE_DIRECTORY, name + (name.endsWith(".yml") ? "" : ".yml"));
        this.bukkitConfig = YamlConfiguration.loadConfiguration(file);
        this.configCommenter = new ConfigCommenter();

        configCommenter.setHeader(String.join("\n", header));
        azurite.getConfigs().add(this);
    }

    public String getName() {
        return file.getName();
    }

    public List<ConfigSetting<?>> getSettings() {
        return configSettings;
    }

    public void delete() {
        if (file.exists()) {
            file.delete();
        }
    }

    public void save(boolean async) {
        if (async) {
            Azurite.getInstance().getThreadingManager().getAsyncExecutor().execute(() -> this.save(false));
            return;
        }

        try {

            for (ConfigSetting<?> setting : getSettings()) {
                bukkitConfig.set(setting.getFullPath(), setting.getValue());
            }

            bukkitConfig.save(file);
            configCommenter.saveComments(file);

        } catch (IOException e) {
            MinecraftServer.LOGGER.error(e);
        }
    }

    public void reload() {
        try {

            bukkitConfig.load(file); // Read the file again

            for (ConfigSetting<?> configSetting : configSettings) {
                Object fetch = fetchValue(configSetting); // Fetch from config and set
                if (fetch == null) fetch = configSetting.getValue();
                configSetting.set(fetch, false);
            }

        } catch (IOException | InvalidConfigurationException e) {
            throw new RuntimeException(e);
        }
    }

    private static List<Field> getAllConfigFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();

        while (type != null && Config.class.isAssignableFrom(type)) {
            for (Field field : type.getDeclaredFields()) {
                fields.add(field);
            }
            type = type.getSuperclass();
        }

        return fields;
    }

    public void load() {
        try {
            List<ConfigSetting<?>> loading = new ArrayList<>();

            for (Field field : getAllConfigFields(getClass())) {
                if (field.getType() == ConfigSetting.class) {
                    ConfigSetting<?> configSetting = (ConfigSetting<?>) field.get(this);
                    configSetting.setConfig(this);
                    configSetting.setName(field.getName());
                    loading.add(configSetting);

                    // This will keep the order of knockback values
                    if (configSetting.getName().equals("knockbackType") && this instanceof Knockback) {
                        Knockback knockback = (Knockback) this;
                        loading.addAll(knockback.getKnockbackSettings());
                    }
                }
            }

            if (this instanceof PearlConfig) {
                PearlConfig pearlConfig = (PearlConfig) this;
                loading.addAll(pearlConfig.fetchPearlConfigs());
            }

            for (ConfigSetting<?> configSetting : loading) {
                String path = configSetting.getFullPath();
                Object fetch = fetchValue(configSetting);
                if (fetch == null) fetch = configSetting.getValue();

                if (configSetting.getCommentAbove() != null) {
                    configCommenter.addComment(path, configSetting.getCommentAbove());
                }

                if (configSetting.getComment() != null) {
                    configCommenter.addCommentNextTo(path, configSetting.getComment());
                }

                configSetting.set(fetch, false);
                configSettings.add(configSetting);
            }

            this.save(false);

        } catch (Exception e) {
            MinecraftServer.LOGGER.error(e);
        }
    }

    private Object fetchValue(ConfigSetting<?> setting) {
        Object defaultValue = setting.getValue();
        String path = setting.getFullPath();

        if (defaultValue instanceof String) {
            return bukkitConfig.getString(path);

        } else if (defaultValue instanceof List) {
            return bukkitConfig.getList(path);

        } else if (bukkitConfig.contains(path)) {
            if (defaultValue instanceof Boolean) {
                return bukkitConfig.getBoolean(path);

            } else if (defaultValue instanceof Number) {
                Number number = (Number) bukkitConfig.get(path);

                if (defaultValue instanceof Integer) {
                    return number.intValue();

                } else if (defaultValue instanceof Float) {
                    return number.floatValue();

                } else if (defaultValue instanceof Double) {
                    return number.doubleValue();
                }
            }
        }

        return null;
    }
}
