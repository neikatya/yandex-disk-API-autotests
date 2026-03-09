package com.example.api.utils;

import com.example.api.config.LocalConfig;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static io.restassured.RestAssured.given;

public class TestDataManager {

    private static final Logger logger = LoggerFactory.getLogger(TestDataManager.class);
    private static final Set<String> createdResources = Collections.synchronizedSet(new HashSet<>());
    private static final String TRASH_PREFIX = "trash:/";

    public static String generateUniquePath(String prefix, String extension) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return String.format("%s/%s_%s_%s%s", LocalConfig.getTestRootPath(), prefix, timestamp, uuid, extension);
    }

    public static String generateUniqueFolderPath(String prefix) {
        return generateUniquePath(prefix + "_folder", "");
    }

    public static String generateUniqueFilePath(String prefix) {
        return generateUniquePath(prefix + "_file", ".txt");
    }

    public static void ensureTestRootExists() {
        String testRoot = LocalConfig.getTestRootPath();
        String token = LocalConfig.getOAuthTokenValid();

        if (token == null || token.isEmpty()) {
            logger.warn("Cannot ensure test root exists: oauth_token_valid is not configured");
            return;
        }

        try {
            Response response = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", testRoot)
                    .when()
                    .put(LocalConfig.getBaseUrl() + "/v1/disk/resources");

            if (response.getStatusCode() == 201) {
                logger.info("Test root folder created: {}", testRoot);
                createdResources.add(testRoot);
            } else if (response.getStatusCode() == 409) {
                logger.debug("Test root folder already exists: {}", testRoot);
            } else {
                logger.warn("Failed to create test root folder: {} - Status: {}", testRoot, response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error ensuring test root exists: {}", e.getMessage());
        }
    }

    public static String createFolder(String path) {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            logger.warn("Cannot create folder: oauth_token_valid is not configured");
            return null;
        }

        try {
            Response response = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", path)
                    .when()
                    .put(LocalConfig.getBaseUrl() + "/v1/disk/resources");

            if (response.getStatusCode() == 201 || response.getStatusCode() == 409) {
                logger.info("Folder created or already exists: {}", path);
                createdResources.add(path);
                return path;
            } else {
                logger.warn("Failed to create folder: {} - Status: {}", path, response.getStatusCode());
                return null;
            }
        } catch (Exception e) {
            logger.error("Error creating folder: {}", e.getMessage());
            return null;
        }
    }

    public static String createFile(String path, String content) {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            logger.warn("Cannot create file: oauth_token_valid is not configured");
            return null;
        }

        try {
            // Получение URL для загрузки
            Response response = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", path)
                    .queryParam("overwrite", true)
                    .when()
                    .get(LocalConfig.getBaseUrl() + "/v1/disk/resources/upload");

            if (response.getStatusCode() == 200) {
                String uploadUrl = response.jsonPath().getString("href");

                // Загрузка содержимого
                Response uploadResponse = given()
                        .body(content.getBytes())
                        .when()
                        .put(uploadUrl);

                if (uploadResponse.getStatusCode() == 201 || uploadResponse.getStatusCode() == 200) {
                    logger.info("File created: {}", path);
                    createdResources.add(path);
                    return path;
                } else {
                    logger.warn("Failed to upload file content: {} - Status: {}", path, uploadResponse.getStatusCode());
                    return null;
                }
            } else {
                logger.warn("Failed to get upload URL for: {} - Status: {}", path, response.getStatusCode());
                return null;
            }
        } catch (Exception e) {
            logger.error("Error creating file: {}", e.getMessage());
            return null;
        }
    }

    public static String moveToTrash(String path) {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            logger.warn("Cannot move to trash: oauth_token_valid is not configured");
            return null;
        }

        try {
            // Шаг 1: Перемещение в корзину
            Response response = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", path)
                    // БЕЗ флага permanently - перемещает в корзину вместо удаления
                    .when()
                    .delete(LocalConfig.getBaseUrl() + "/v1/disk/resources");

            if (response.getStatusCode() == 204 || response.getStatusCode() == 202) {
                logger.info("Resource moved to trash: {}", path);

                // Ожидание завершения операции
                if (response.getStatusCode() == 202) {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }

                // Шаг 2: Получение path в корзине с суффиксом через запрос к корзине
                // Извлечение имени файла из path (все после последнего /)
                String filename = path.substring(path.lastIndexOf('/') + 1);

                Response trashResponse = given()
                        .header("Authorization", "OAuth " + token)
                        .queryParam("limit", 100)
                        .when()
                        .get(LocalConfig.getBaseUrl() + "/v1/disk/trash/resources");

                if (trashResponse.getStatusCode() == 200) {
                    // Поиск файла в корзине по совпадению имени
                    try {
                        var items = trashResponse.jsonPath().getList("_embedded.items");
                        for (Object item : items) {
                            @SuppressWarnings("unchecked")
                            var itemMap = (java.util.Map<String, Object>) item;
                            String trashName = (String) itemMap.get("name");
                            String trashPath = (String) itemMap.get("path");
                            String originPath = (String) itemMap.get("origin_path");

                            // Сопоставление по имени и origin_path
                            if (filename.equals(trashName) && originPath != null && originPath.endsWith(path)) {
                                logger.info("Found trash path: {} (original: {})", trashPath, path);
                                return trashPath;
                            }
                        }
                        logger.warn("Could not find trash path for: {}", path);
                        // Резервный вариант: возврат исходного path (может работать с параметром origin_path)
                        return path;
                    } catch (Exception e) {
                        logger.warn("Error parsing trash response: {}", e.getMessage());
                        return path;
                    }
                } else {
                    logger.warn("Failed to query trash: Status {}", trashResponse.getStatusCode());
                    return path;
                }
            } else if (response.getStatusCode() == 404) {
                logger.warn("Resource not found, cannot move to trash: {}", path);
                return null;
            } else {
                logger.warn("Failed to move to trash: {} - Status: {}", path, response.getStatusCode());
                return null;
            }
        } catch (Exception e) {
            logger.error("Error moving to trash: {}", e.getMessage());
            return null;
        }
    }

    public static void deleteResource(String path) {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            logger.warn("Cannot delete resource: oauth_token_valid is not configured");
            return;
        }

        try {
            Response response = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", path)
                    .queryParam("permanently", true)
                    .when()
                    .delete(LocalConfig.getBaseUrl() + "/v1/disk/resources");

            if (response.getStatusCode() == 204 || response.getStatusCode() == 404) {
                logger.info("Resource deleted or not found: {}", path);
            } else if (response.getStatusCode() == 202) {
                logger.info("Resource deletion initiated (async): {}", path);
                // Небольшое ожидание для асинхронного удаления
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } else {
                logger.warn("Failed to delete resource: {} - Status: {}", path, response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error deleting resource: {}", e.getMessage());
        }
    }

    public static void cleanupAll() {
        if (!LocalConfig.isCleanupEnabled()) {
            logger.info("Cleanup is disabled. Skipping cleanup of {} resources", createdResources.size());
            return;
        }

        logger.info("Starting cleanup of {} created resources", createdResources.size());

        // Сортировка по глубине (сначала самые глубокие) для удаления дочерних элементов перед родительскими
        List<String> sortedResources = new ArrayList<>(createdResources);
        sortedResources.sort((a, b) -> {
            int depthA = a.split("/").length;
            int depthB = b.split("/").length;
            return Integer.compare(depthB, depthA);
        });

        for (String resource : sortedResources) {
            deleteResource(resource);
        }

        createdResources.clear();
        logger.info("Cleanup completed");
    }

    public static String getOrCreateResourcePath() {
        String existingPath = LocalConfig.getExistingResourcePath();
        if (existingPath != null && !existingPath.isEmpty()) {
            return existingPath;
        }

        // Создание тестового файла
        String path = generateUniqueFilePath("test_resource");
        return createFile(path, "test content");
    }

    public static String getOrCreateFolderPath() {
        String existingPath = LocalConfig.getExistingFolderPath();
        if (existingPath != null && !existingPath.isEmpty()) {
            return existingPath;
        }

        // Создание тестовой папки
        String path = generateUniqueFolderPath("test_folder");
        return createFolder(path);
    }

    public static String createFileForDeletion() {
        String path = generateUniqueFilePath("file_to_delete");
        return createFile(path, "file to be deleted");
    }

    public static String createNonEmptyFolder() {
        String folderPath = generateUniqueFolderPath("nonempty_folder");
        createFolder(folderPath);

        // Создание файла внутри папки
        createFile(folderPath + "/file1.txt", "content 1");
        createFile(folderPath + "/file2.txt", "content 2");

        return folderPath;
    }

    public static void registerForCleanup(String path) {
        createdResources.add(path);
    }

    public static int getCreatedResourcesCount() {
        return createdResources.size();
    }

    public static String createPublicFile(String filename) {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            logger.warn("Cannot create public file: oauth_token_valid is not configured");
            return null;
        }

        try {
            // Шаг 1: Создание файла
            String path = filename != null ?
                LocalConfig.getTestRootPath() + "/" + filename :
                generateUniqueFilePath("public_file");

            String createdPath = createFile(path, "Public file content for API testing");
            if (createdPath == null) {
                logger.error("Failed to create file for publishing: {}", path);
                return null;
            }

            // Шаг 2: Публикация файла
            Response publishResponse = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", path)
                    .when()
                    .put(LocalConfig.getBaseUrl() + "/v1/disk/resources/publish");

            if (publishResponse.getStatusCode() == 200) {
                logger.info("File published: {}", path);

                // Шаг 3: Получение метаданных для извлечения public_key и public_url
                Response metaResponse = given()
                        .header("Authorization", "OAuth " + token)
                        .queryParam("path", path)
                        .when()
                        .get(LocalConfig.getBaseUrl() + "/v1/disk/resources");

                if (metaResponse.getStatusCode() == 200) {
                    String publicKey = metaResponse.jsonPath().getString("public_key");
                    String publicUrl = metaResponse.jsonPath().getString("public_url");

                    if (publicKey != null && !publicKey.isEmpty()) {
                        logger.info("File published successfully!");
                        logger.info("  Path: {}", path);
                        logger.info("  Public URL: {}", publicUrl);
                        logger.info("  Public Key: {}", publicKey);
                        return publicKey;
                    } else {
                        logger.warn("File metadata has no public_key");
                        return null;
                    }
                } else {
                    logger.error("Failed to get metadata: Status {}", metaResponse.getStatusCode());
                    return null;
                }
            } else {
                logger.error("Failed to publish file: {} - Status: {}", path, publishResponse.getStatusCode());
                logger.error("Response: {}", publishResponse.asString());
                return null;
            }
        } catch (Exception e) {
            logger.error("Error creating public file: {}", e.getMessage());
            return null;
        }
    }

    public static String createPublicFolder(String foldername) {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            logger.warn("Cannot create public folder: oauth_token_valid is not configured");
            return null;
        }

        try {
            // Шаг 1: Создание папки
            String path = foldername != null ?
                LocalConfig.getTestRootPath() + "/" + foldername :
                generateUniqueFolderPath("public_folder");

            String createdPath = createFolder(path);
            if (createdPath == null) {
                logger.error("Failed to create folder for publishing: {}", path);
                return null;
            }

            // Шаг 2: Добавление файлов в папку
            createFile(path + "/file1.txt", "First file in public folder");
            createFile(path + "/file2.txt", "Second file in public folder");
            createFile(path + "/readme.txt", "This is a public folder for API testing");

            // Шаг 3: Публикация папки
            Response publishResponse = given()
                    .header("Authorization", "OAuth " + token)
                    .queryParam("path", path)
                    .when()
                    .put(LocalConfig.getBaseUrl() + "/v1/disk/resources/publish");

            if (publishResponse.getStatusCode() == 200) {
                logger.info("Folder published: {}", path);

                // Шаг 4: Получение метаданных для извлечения public_key и public_url
                Response metaResponse = given()
                        .header("Authorization", "OAuth " + token)
                        .queryParam("path", path)
                        .when()
                        .get(LocalConfig.getBaseUrl() + "/v1/disk/resources");

                if (metaResponse.getStatusCode() == 200) {
                    String publicKey = metaResponse.jsonPath().getString("public_key");
                    String publicUrl = metaResponse.jsonPath().getString("public_url");

                    if (publicKey != null && !publicKey.isEmpty()) {
                        logger.info("Folder published successfully!");
                        logger.info("  Path: {}", path);
                        logger.info("  Public URL: {}", publicUrl);
                        logger.info("  Public Key: {}", publicKey);
                        return publicKey;
                    } else {
                        logger.warn("Folder metadata has no public_key");
                        return null;
                    }
                } else {
                    logger.error("Failed to get folder metadata: Status {}", metaResponse.getStatusCode());
                    return null;
                }
            } else {
                logger.error("Failed to publish folder: {} - Status: {}", path, publishResponse.getStatusCode());
                logger.error("Response: {}", publishResponse.asString());
                return null;
            }
        } catch (Exception e) {
            logger.error("Error creating public folder: {}", e.getMessage());
            return null;
        }
    }

    public static void setupPublicResources() {
        logger.info("=== Setting up public resources ===");

        String publicFileKey = createPublicFile("test_public_file.txt");
        String publicFolderKey = createPublicFolder("test_public_folder");

        logger.info("");
        logger.info("=== Public Resources Created ===");
        logger.info("Add these to your local.properties:");
        logger.info("");
        if (publicFileKey != null) {
            logger.info("valid_public_key={}", publicFileKey);
            logger.info("valid_public_file_key={}", publicFileKey);
        }
        if (publicFolderKey != null) {
            logger.info("valid_public_folder_key={}", publicFolderKey);
        }
        logger.info("");
        logger.info("===================================");
    }
}
