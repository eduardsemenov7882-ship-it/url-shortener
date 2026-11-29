package ru.shortener;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = Config.class
                .getResourceAsStream("/config.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Файл конфигурации не найден");
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Ошибка загрузки конфигурации", e);
        }
    }

    public static long getLifetimeHours() {
        return Long.parseLong(
                properties.getProperty("link.lifetime.hours"));
    }

    public static long getDefaultLimit() {
        return Long.parseLong(
                properties.getProperty("link.default.limit"));
    }

    public static String getPrefix() {
        return properties.getProperty("link.prefix");
    }
}