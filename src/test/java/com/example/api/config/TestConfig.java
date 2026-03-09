package com.example.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Класс конфигурации для управления свойствами тестов и переменными окружения.
 */
public class TestConfig {

    private static final String DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com";
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    // Загрузка свойств из файла test.properties
    private static void loadProperties() {
        try (InputStream input = TestConfig.class.getClassLoader()
                .getResourceAsStream("test.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Failed to load test.properties: " + e.getMessage());
        }
    }

    // Получение базового URL из системного свойства, переменной окружения или значения по умолчанию
    // Приоритет: System Property > Environment Variable > Properties File > Default
    public static String getBaseUrl() {
        String baseUrl = System.getProperty("baseUrl");

        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = System.getenv("BASE_URL");
        }

        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = properties.getProperty("base.url");
        }

        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = DEFAULT_BASE_URL;
        }

        return baseUrl;
    }

    // Получение таймаута для API запросов в секундах
    public static int getTimeout() {
        String timeout = System.getProperty("timeout",
                properties.getProperty("request.timeout", "30"));
        return Integer.parseInt(timeout);
    }
}
