package com.example.api.fixtures;

import com.example.api.config.LocalConfig;
import com.example.api.utils.TestDataManager;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.baseURI;

public class PublicResourceFixture {

    private static final Logger log = LoggerFactory.getLogger(PublicResourceFixture.class);

    private static String publicFilePath;
    private static String publicFolderPath;
    private static String publicFileKey;
    private static String publicFolderKey;
    private static boolean initialized = false;

    public static synchronized void setUp() {
        if (initialized) {
            log.debug("Public resources already initialized, skipping setup");
            return;
        }

        try {
            log.info("Setting up public resources for tests...");

            // Создание и публикация файла
            publicFilePath = TestDataManager.generateUniqueFilePath("public_test_file");
            TestDataManager.createFile(publicFilePath, "Public file content for testing");
            publicFileKey = publishResource(publicFilePath);
            log.info("Created public file: {} with key: {}", publicFilePath, publicFileKey);

            // Создание и публикация папки с вложенным файлом
            publicFolderPath = TestDataManager.generateUniqueFolderPath("public_test_folder");
            TestDataManager.createFolder(publicFolderPath);

            // Добавление файла внутри папки
            String nestedFilePath = publicFolderPath + "/nested_file.txt";
            TestDataManager.createFile(nestedFilePath, "Nested file content");

            publicFolderKey = publishResource(publicFolderPath);
            log.info("Created public folder: {} with key: {}", publicFolderPath, publicFolderKey);

            initialized = true;
            log.info("Public resources setup completed successfully");

        } catch (Exception e) {
            log.error("Failed to set up public resources", e);
            throw new IllegalStateException("Failed to set up public resources for tests", e);
        }
    }

    public static synchronized void tearDown() {
        if (!initialized) {
            log.debug("Public resources not initialized, skipping teardown");
            return;
        }

        try {
            log.info("Tearing down public resources...");

            // Отмена публикации ресурсов
            if (publicFilePath != null) {
                unpublishResource(publicFilePath);
                TestDataManager.deleteResource(publicFilePath);
                log.info("Deleted public file: {}", publicFilePath);
            }

            if (publicFolderPath != null) {
                unpublishResource(publicFolderPath);
                TestDataManager.deleteResource(publicFolderPath);
                log.info("Deleted public folder: {}", publicFolderPath);
            }

            // Сброс состояния
            publicFilePath = null;
            publicFolderPath = null;
            publicFileKey = null;
            publicFolderKey = null;
            initialized = false;

            log.info("Public resources teardown completed successfully");

        } catch (Exception e) {
            log.error("Failed to tear down public resources", e);
            // Не выбрасываем исключение при очистке, чтобы не маскировать ошибки тестов
        }
    }

    public static String getPublicFileKey() {
        if (!initialized || publicFileKey == null) {
            throw new IllegalStateException(
                "Public resources not initialized. Call PublicResourceFixture.setUp() in @BeforeAll");
        }
        return publicFileKey;
    }

    public static String getPublicFolderKey() {
        if (!initialized || publicFolderKey == null) {
            throw new IllegalStateException(
                "Public resources not initialized. Call PublicResourceFixture.setUp() in @BeforeAll");
        }
        return publicFolderKey;
    }

    public static String getPublicFilePath() {
        return publicFilePath;
    }

    public static String getPublicFolderPath() {
        return publicFolderPath;
    }

    public static boolean isInitialized() {
        return initialized;
    }

    // Вспомогательные методы

    private static String publishResource(String path) {
        String token = LocalConfig.getOAuthTokenValid();

        // Шаг 1: Публикация ресурса
        given()
                .baseUri(baseURI)
                .header("Authorization", "OAuth " + token)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .queryParam("path", path)
                .when()
                .put("/v1/disk/resources/publish")
                .then()
                .statusCode(200);

        // Шаг 2: Получение метаданных ресурса для извлечения public_key
        Response metaResponse = given()
                .baseUri(baseURI)
                .header("Authorization", "OAuth " + token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .get("/v1/disk/resources")
                .then()
                .statusCode(200)
                .extract()
                .response();

        String publicKey = metaResponse.jsonPath().getString("public_key");
        if (publicKey == null || publicKey.isEmpty()) {
            throw new IllegalStateException("Failed to get public_key from resource metadata for path: " + path);
        }

        return publicKey;
    }

    private static void unpublishResource(String path) {
        try {
            String token = LocalConfig.getOAuthTokenValid();

            given()
                    .baseUri(baseURI)
                    .header("Authorization", "OAuth " + token)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .queryParam("path", path)
                    .when()
                    .put("/v1/disk/resources/unpublish")
                    .then()
                    .statusCode(200);

        } catch (Exception e) {
            log.warn("Failed to unpublish resource: {}", path, e);
            // Не выбрасываем исключение - очистка по возможности
        }
    }
}
