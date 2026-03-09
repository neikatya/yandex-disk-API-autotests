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
@DisplayName("POST /v1/disk/resources/move - Move Resource Tests")
public class MoveResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/move";

    private String sourceFilePath;
    private String sourceFolderPath;

    @BeforeEach
    public void setupMoveTestData() {
        // Создание исходного файла для тестов перемещения
        sourceFilePath = TestDataManager.generateUniqueFilePath("move_source");
        TestDataManager.createFile(sourceFilePath, "source file content for move");
        TestDataManager.registerForCleanup(sourceFilePath);

        // Создание исходной папки для тестов перемещения
        sourceFolderPath = TestDataManager.generateUniqueFolderPath("move_source_folder");
        TestDataManager.createFolder(sourceFolderPath);
        TestDataManager.registerForCleanup(sourceFolderPath);

        logger.info("Setup completed: sourceFile={}, sourceFolder={}", sourceFilePath, sourceFolderPath);
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_move__positive__201_file: Move file")
    @Severity(SeverityLevel.BLOCKER)
    void testMoveFilePositive201() {
        // Генерация уникального пути назначения для перемещаемого файла
        String destPath = TestDataManager.generateUniqueFilePath("move_dest");
        TestDataManager.registerForCleanup(destPath);

        logger.info("Moving file from {} to {}", sourceFilePath, destPath);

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

        logger.info("File moved successfully. Response: {}", response.asString());

        // Дополнительные проверки
        String href = response.jsonPath().getString("href");
        String method = response.jsonPath().getString("method");
        assertNotNull(href, "href should not be null");
        assertNotNull(method, "method should not be null");
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_move__positive__202_folder: Move folder")
    @Severity(SeverityLevel.BLOCKER)
    void testMoveFolderPositive202() {
        // Генерация уникального пути для папки назначения
        String destFolderPath = TestDataManager.generateUniqueFolderPath("move_dest_folder");
        TestDataManager.registerForCleanup(destFolderPath);

        logger.info("Moving folder from {} to {}", sourceFolderPath, destFolderPath);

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
        logger.info("Folder move completed with status: {}", statusCode);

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
    @DisplayName("TC_post_v1_disk_resources_move__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testMoveAuthError401() {
        String destPath = TestDataManager.generateUniqueFilePath("move_auth_dest");

        logger.info("Attempting to move without authentication");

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

        logger.info("Move correctly rejected with 401 Unauthorized. Response: {}", response.asString());
        assertEquals(401, response.getStatusCode());
    }

    @Test
    @DisplayName("TC_post_v1_disk_resources_move__contract__409_conflict: Move with conflict")
    @Severity(SeverityLevel.CRITICAL)
    void testMoveConflictContract409() {
        // Создание файла назначения для создания конфликта
        String destPath = TestDataManager.generateUniqueFilePath("move_conflict_dest");
        TestDataManager.createFile(destPath, "existing destination file");
        TestDataManager.registerForCleanup(destPath);

        logger.info("Attempting to move to existing destination: {}", destPath);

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

        logger.info("Move correctly rejected with 409 Conflict. Response: {}", response.asString());
        assertEquals(409, response.getStatusCode());
    }
}
