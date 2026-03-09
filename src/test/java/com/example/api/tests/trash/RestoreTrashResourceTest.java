package com.example.api.tests.trash;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
import com.example.api.utils.TestDataManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Yandex Disk API")
@Feature("Trash")
@Tag("trash")
@DisplayName("PUT /v1/disk/trash/resources/restore - Restore Trash Resources Tests")
public class RestoreTrashResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/trash/resources/restore";

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__positive__201_sync: Restore trash resource (sync)")
    @Severity(SeverityLevel.BLOCKER)
    void testRestoreTrashResourcePositive201Sync() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_restore_sync"),
                "file content for trash"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 201);
        assertFieldPresent(response, "href");
    }

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__positive__202_async: Restore trash resource (async)")
    @Severity(SeverityLevel.BLOCKER)
    void testRestoreTrashResourcePositive202Async() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_restore_async"),
                "file content for trash"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .extract()
                .response();

        // Проверка результата - принимаются оба варианта sync (201) и async (202)
        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 201 || statusCode == 202,
                   "Status should be 201 (sync) or 202 (async), got: " + statusCode);

        // Для async операций проверяется поле href
        if (statusCode == 202) {
            assertFieldPresent(response, "href");
        }
    }

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testRestoreTrashResourceAuth401() {
        // Подготовка тестовых данных
        String trashPath = "trash:/test_file.txt";

        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", trashPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(401)
                .body("error", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__validation__400_missing_path: Missing path parameter")
    @Severity(SeverityLevel.CRITICAL)
    void testRestoreTrashResourceMissingPathValidation400() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 400);
    }

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__contract__404_not_found: Non-existing trash resource")
    @Severity(SeverityLevel.CRITICAL)
    void testRestoreTrashResourceNotFoundContract404() {
        // Подготовка тестовых данных
        String nonExistingTrashPath = "trash:/non_existing_file_" + System.currentTimeMillis() + ".txt";
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", nonExistingTrashPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 404);
    }

    @Test
    @Disabled("API does not return 409 for trash restore - auto-renames or overwrites (returns 201)")
    @DisplayName("TC_restore_v1_disk_trash_resources__contract__409_conflict: Resource already exists")
    @Severity(SeverityLevel.CRITICAL)
    void testRestoreTrashResourceConflict409() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_conflict"),
                "original file"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        // Создание нового файла с тем же путем что и восстанавливаемый файл
        TestDataManager.createFile(filePath, "conflict file");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса - явное отключение перезаписи для вызова конфликта
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .queryParam("overwrite", false)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(409)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 409);
    }

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__positive__201_with_name: Restore with custom name")
    @Severity(SeverityLevel.CRITICAL)
    void testRestoreTrashResourcePositive201WithName() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_custom_name"),
                "file content for trash"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        String customName = "restored_with_custom_name_" + System.currentTimeMillis() + ".txt";
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .queryParam("name", customName)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 201);
        assertFieldPresent(response, "href");
    }

    @Test
    @DisplayName("TC_restore_v1_disk_trash_resources__positive__201_with_overwrite: Restore with overwrite")
    @Severity(SeverityLevel.CRITICAL)
    void testRestoreTrashResourcePositive201WithOverwrite() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_overwrite"),
                "original content"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        // Создание нового файла с тем же путем
        TestDataManager.createFile(filePath, "new content");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .queryParam("overwrite", true)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 201);
        assertFieldPresent(response, "href");
    }
}
