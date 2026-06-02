package com.hiretrack.util;

import com.hiretrack.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigUtil {

    private static final Properties PROPS = load();

    private ConfigUtil() {
    }

    public static String get(String key, String defaultValue) {
        return PROPS.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        String value = PROPS.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new DatabaseException("Invalid integer for config key: " + key);
        }
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = ConfigUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new DatabaseException("Failed to load config.properties", e);
        }
        return props;
    }
}
