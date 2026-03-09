package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
import com.example.api.utils.TestDataManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Resources")
@Tag("resources")
@DisplayName("POST /v1/disk/resources/copy - Copy Resource Tests")
public class CopyResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/copy";

    private String sourceFilePath;
    private String sourceFolderPath;

    @BeforeEach
    public void setupCopyTestData() {
        // Создание исходного файла для тестов копирования
        sourceFilePath = TestDataManager.generateUniqueFilePath("copy_source");
        TestDataManager.createFile(sourceFilePath, "source file content for copy");
        TestDataManager.registerForCleanup(sourceFilePath);

        // Создание исходной папки для тестов копирования
        sourceFolderPath = TestDataManager.generateUniqueFolderPath("copy_source_folder");
        TestDataManager.createFolder(sourceFolderPath);
        TestDataManager.registerForCleanup(sourceFolderPath);

        logger.info("Setup completed: sourceFile={}, sourceFolder={}", sourceFilePath, sourceFolderPath);
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__positive__201_file: Copy file")
    @Severity(SeverityLevel.BLOCKER)
    void testCopyFilePositive201() {
        // Генерация уникального пути назначения
        String destPath = TestDataManager.generateUniqueFilePath("copy_dest");
        TestDataManager.registerForCleanup(destPath);

        logger.info("Copying file from {} to {}", sourceFilePath, destPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", sourceFilePath)
                .queryParam("path", destPath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        logger.info("File copied successfully. Response: {}", response.asString());

        // Дополнительные проверки
        String href = response.jsonPath().getString("href");
        String method = response.jsonPath().getString("method");
        assertNotNull(href, "href should not be null");
        assertNotNull(method, "method should not be null");
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__positive__202_folder: Copy folder")
    @Severity(SeverityLevel.BLOCKER)
    void testCopyFolderPositive202() {
        // Генерация уникального пути для папки назначения
        String destFolderPath = TestDataManager.generateUniqueFolderPath("copy_dest_folder");
        TestDataManager.registerForCleanup(destFolderPath);

        logger.info("Copying folder from {} to {}", sourceFolderPath, destFolderPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", sourceFolderPath)
                .queryParam("path", destFolderPath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .extract()
                .response();

        int statusCode = response.getStatusCode();
        logger.info("Folder copy completed with status: {}", statusCode);

        // Для асинхронных операций (202) проверяем наличие полей href и method
        if (statusCode == 202) {
            assertFieldPresent(response, "href");
            assertFieldPresent(response, "method");
            String href = response.jsonPath().getString("href");
            String method = response.jsonPath().getString("method");
            assertNotNull(href, "href should not be null for async operation");
            assertNotNull(method, "method should not be null for async operation");
        }
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__positive__202_force_async: Copy with force_async=true")
    @Severity(SeverityLevel.CRITICAL)
    void testCopyForceAsyncPositive202() {
        // Генерация уникального пути назначения
        String destPath = TestDataManager.generateUniqueFilePath("copy_async_dest");
        TestDataManager.registerForCleanup(destPath);

        logger.info("Copying file with force_async=true from {} to {}", sourceFilePath, destPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", sourceFilePath)
                .queryParam("path", destPath)
                .queryParam("force_async", true)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(202)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        logger.info("Async copy initiated. Response: {}", response.asString());

        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__contract__409_conflict: Copy with conflict")
    @Severity(SeverityLevel.CRITICAL)
    void testCopyConflictContract409() {
        // Создание файла назначения для создания конфликта
        String destPath = TestDataManager.generateUniqueFilePath("copy_conflict_dest");
        TestDataManager.createFile(destPath, "existing destination file");
        TestDataManager.registerForCleanup(destPath);

        logger.info("Attempting to copy to existing destination: {}", destPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", sourceFilePath)
                .queryParam("path", destPath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(409)
                .extract()
                .response();

        logger.info("Copy correctly rejected with 409 Conflict. Response: {}", response.asString());
        assertEquals(409, response.getStatusCode());
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__positive__201_overwrite: Copy with overwrite=true")
    @Severity(SeverityLevel.CRITICAL)
    void testCopyOverwritePositive201() {
        // Создание файла назначения для перезаписи
        String destPath = TestDataManager.generateUniqueFilePath("copy_overwrite_dest");
        TestDataManager.createFile(destPath, "file to be overwritten");
        TestDataManager.registerForCleanup(destPath);

        logger.info("Copying with overwrite to {}", destPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", sourceFilePath)
                .queryParam("path", destPath)
                .queryParam("overwrite", true)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        logger.info("File copied with overwrite. Response: {}", response.asString());

        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testCopyAuthError401() {
        String destPath = TestDataManager.generateUniqueFilePath("copy_auth_dest");

        logger.info("Attempting to copy without authentication");

        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("from", sourceFilePath)
                .queryParam("path", destPath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        logger.info("Copy correctly rejected with 401 Unauthorized. Response: {}", response.asString());
        assertEquals(401, response.getStatusCode());
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__validation__400_missing_from: Without from parameter")
    @Severity(SeverityLevel.BLOCKER)
    void testCopyMissingFromValidation400() {
        String destPath = TestDataManager.generateUniqueFilePath("copy_dest");

        logger.info("Attempting to copy without from parameter");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", destPath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        logger.info("Copy correctly rejected with 400. Response: {}", response.asString());
        assertEquals(400, response.getStatusCode());
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__validation__400_missing_path: Without path parameter")
    @Severity(SeverityLevel.BLOCKER)
    void testCopyMissingPathValidation400() {
        logger.info("Attempting to copy without path parameter");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", sourceFilePath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        logger.info("Copy correctly rejected with 400. Response: {}", response.asString());
        assertEquals(400, response.getStatusCode());
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_copy__contract__404_non_existing: Non-existing source")
    @Severity(SeverityLevel.CRITICAL)
    void testCopyNonExistingSourceContract404() {
        String nonExistingSource = "/disk/non_existing_file_" + System.currentTimeMillis() + ".txt";
        String destPath = TestDataManager.generateUniqueFilePath("copy_dest");

        logger.info("Attempting to copy non-existing source: {}", nonExistingSource);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("from", nonExistingSource)
                .queryParam("path", destPath)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        logger.info("Copy correctly rejected with 404 Not Found. Response: {}", response.asString());
        assertEquals(404, response.getStatusCode());
    }
}
