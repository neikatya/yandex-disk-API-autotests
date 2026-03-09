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
@DisplayName("DELETE /v1/disk/trash/resources - Delete Trash Resources Tests")
public class DeleteTrashResourcesTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/trash/resources";

    @Test
    @DisplayName("TC_delete_v1_disk_trash_resources__positive__204_sync: Delete trash resource (sync)")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteTrashResourcesPositive204Sync() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_sync"),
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
                .delete(ENDPOINT)
                .then()
                .statusCode(204)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 204);
    }

    @Test
    @DisplayName("TC_delete_v1_disk_trash_resources__positive__202_async: Delete trash resource (async)")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteTrashResourcesPositive202Async() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_async"),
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
                .delete(ENDPOINT)
                .then()
                .statusCode(anyOf(is(204), is(202)))
                .extract()
                .response();

        // Проверка результата - принимаются оба варианта sync (204) и async (202)
        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 204 || statusCode == 202,
                   "Status should be 204 (sync) or 202 (async), got: " + statusCode);

        // Для async операций проверяется поле href
        if (statusCode == 202) {
            assertFieldPresent(response, "href");
        }
    }

    @Test
    @DisplayName("TC_delete_v1_disk_trash_resources__positive__204_clear_all: Clear entire trash")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteTrashResourcesPositive204ClearAll() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_clear"),
                "file content for trash"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса - без параметра path очищается вся корзина
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(anyOf(is(204), is(202)))
                .extract()
                .response();

        // Проверка результата - принимаются оба варианта sync (204) и async (202)
        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 204 || statusCode == 202,
                   "Status should be 204 (sync) or 202 (async), got: " + statusCode);

        // Для async операций проверяется поле href
        if (statusCode == 202) {
            assertFieldPresent(response, "href");
        }
    }

    @Test
    @DisplayName("TC_delete_v1_disk_trash_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteTrashResourcesAuth401() {
        // Подготовка тестовых данных
        String trashPath = "trash:/test_file.txt";

        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", trashPath)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(401)
                .body("error", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_delete_v1_disk_trash_resources__contract__404_not_found: Non-existing trash resource")
    @Severity(SeverityLevel.CRITICAL)
    void testDeleteTrashResourcesNotFoundContract404() {
        // Подготовка тестовых данных
        String nonExistingTrashPath = "trash:/non_existing_file_" + System.currentTimeMillis() + ".txt";
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", nonExistingTrashPath)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 404);
    }

    @Test
    @DisplayName("TC_delete_v1_disk_trash_resources__positive__202_force_async: Delete with force_async")
    @Severity(SeverityLevel.CRITICAL)
    void testDeleteTrashResourcesPositive202ForceAsync() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file_force_async"),
                "file content for trash"
        );

        String trashPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(trashPath, "File should be moved to trash successfully");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .queryParam("force_async", true)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(202)
                .body("href", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 202);
        assertFieldPresent(response, "href");
    }

    @Test
    @Disabled("Requires technical maintenance mode")
    @DisplayName("TC_delete_v1_disk_trash_resources__error__423_tech_work: Technical maintenance")
    @Severity(SeverityLevel.NORMAL)
    void testDeleteTrashResourcesError423TechWork() {
        // Подготовка тестовых данных
        String trashPath = "trash:/test_file.txt";
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", trashPath)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(423)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 423);
    }
}
