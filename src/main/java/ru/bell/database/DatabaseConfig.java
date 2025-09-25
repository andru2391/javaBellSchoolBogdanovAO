package ru.bell.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (input == null) {
                System.out.println("Файл database.properties не найден, используем значения по умолчанию");
                setDefaultProperties();
                return;
            }

            properties.load(input);
            System.out.println("Конфигурация БД загружена из файла");

        } catch (IOException e) {
            System.out.println("Ошибка загрузки конфигурации: " + e.getMessage());
            setDefaultProperties();
        }
    }

    private static void setDefaultProperties() {
        properties.setProperty("db.url", "jdbc:postgresql://localhost:5432/");
        properties.setProperty("db.name", "leasing_company");
        properties.setProperty("db.username", "postgres");
        properties.setProperty("db.password", "password");
    }

    public static String getUrl() {
        return properties.getProperty("db.url");
    }

    public static String getDatabaseName() {
        return properties.getProperty("db.name");
    }

    public static String getUsername() {
        return properties.getProperty("db.username");
    }

    public static String getPassword() {
        return properties.getProperty("db.password");
    }

    public static int getConnectionTimeout() {
        return Integer.parseInt(properties.getProperty("db.connection.timeout", "30"));
    }
}
