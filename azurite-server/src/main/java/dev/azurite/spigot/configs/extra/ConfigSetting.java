package dev.azurite.spigot.configs.extra;

import java.util.Objects;

/**
 * Copyright (c) 2024. Keano
 * Use or redistribution of source or file is
 * only permitted if given explicit permission.
 */
@SuppressWarnings("unchecked")
public class ConfigSetting<T> {

    private T value;
    private Config config;
    private String name;
    private String path;
    private String comment;
    private String commentAbove;
    private boolean editable;

    public ConfigSetting(T value, String path, String comment, String commentAbove, boolean editable) {
        this.value = value;
        this.config = null;
        this.name = "";
        this.path = path;
        this.comment = comment;
        this.commentAbove = commentAbove;
        this.editable = editable;
    }

    public ConfigSetting(T value, String path, String comment, String commentAbove) {
        this(value, path, comment, commentAbove, true);
    }

    public ConfigSetting(T value, String path, String comment) {
        this(value, path, comment, null);
    }

    public ConfigSetting(T value, String path, String comment, boolean editable) {
        this(value, path, comment, null, editable);
    }

    public ConfigSetting(T value, String path) {
        this(value, path, null, null);
    }

    public ConfigSetting(T value, String path, boolean editable) {
        this(value, path, null, null, editable);
    }

    public String getFullPath() {
        return (!path.isEmpty() ? path + "." : "") + name;
    }

    public T getValue() {
        return value;
    }

    public Object parseValue(String string) {
        try {

            if (value instanceof String) {
                return string;

            } else if (value instanceof Integer) {
                return Integer.parseInt(string);

            } else if (value instanceof Double) {
                return Double.parseDouble(string);

            } else if (value instanceof Float) {
                return Float.parseFloat(string);

            } else if (value instanceof Boolean) {
                boolean isBool = string.equalsIgnoreCase("false") || string.equalsIgnoreCase("true");
                if (isBool) return Boolean.parseBoolean(string);
            }

        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public void set(Object value, boolean save) {
        this.set(value, save, true);
    }

    public void set(Object value, boolean save, boolean saveAsync) {
        this.value = (T) value;

        if (save) {
            config.save(saveAsync);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getCommentAbove() {
        return commentAbove;
    }

    public void setCommentAbove(String commentAbove) {
        this.commentAbove = commentAbove;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setConfig(Config config) {
        this.config = config;
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ConfigSetting<?> that = (ConfigSetting<?>) o;
        return Objects.equals(value, that.value) && Objects.equals(config, that.config) && Objects.equals(name, that.name) && Objects.equals(path, that.path);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(value);
        result = 31 * result + Objects.hashCode(config);
        result = 31 * result + Objects.hashCode(name);
        result = 31 * result + Objects.hashCode(path);
        return result;
    }
}