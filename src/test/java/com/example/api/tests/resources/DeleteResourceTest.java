package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
import com.example.api.utils.TestDataManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Resources")
@Tag("resources")
@DisplayName("DELETE /v1/disk/resources - Resource Deletion Tests")
public class DeleteResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources";

    @Test
    @DisplayName("TC_delete_v1_disk_resources__positive__204_file: Delete file (sync)")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteFilePositive204() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", filePath)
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
    @DisplayName("TC_delete_v1_disk_resources__positive__202_nonempty_folder: Delete non-empty folder (async)")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteNonEmptyFolderPositive202() {
        // Подготовка тестовых данных
        String folderPath = TestDataManager.createNonEmptyFolder();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", folderPath)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(202)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 202);
        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");
    }

    @Test
    @DisplayName("TC_delete_v1_disk_resources__positive__202_force_async: Delete with force_async=true")
    @Severity(SeverityLevel.CRITICAL)
    void testDeleteForceAsyncPositive202() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", filePath)
                .queryParam("force_async", true)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(202)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 202);
    }

    @Test
    @DisplayName("TC_delete_v1_disk_resources__positive__204_permanently: Delete permanently=true")
    @Severity(SeverityLevel.CRITICAL)
    void testDeletePermanentlyPositive204() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", filePath)
                .queryParam("permanently", true)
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
    @DisplayName("TC_delete_v1_disk_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteWithoutTokenAuth401() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();

        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", filePath)
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_delete_v1_disk_resources__validation__400_missing_path: Without path")
    @Severity(SeverityLevel.BLOCKER)
    void testDeleteMissingPathValidation400() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 400);
    }

    @Test
    @DisplayName("TC_delete_v1_disk_resources__contract__404: Non-existing resource")
    @Severity(SeverityLevel.CRITICAL)
    void testDeleteNonExistingResourceContract404() {
        // Подготовка тестовых данных
        String nonExistingPath = LocalConfig.getNonExistingResourcePath();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", nonExistingPath)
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
    @DisplayName("TC_delete_v1_disk_resources__validation__400_md5_for_folder: md5 param for folder")
    @Severity(SeverityLevel.NORMAL)
    void testDeleteFolderWithMd5Validation400() {
        // Подготовка тестовых данных
        String folderPath = TestDataManager.generateUniqueFolderPath("test_folder_md5");
        TestDataManager.createFolder(folderPath);
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", folderPath)
                .queryParam("md5", "d41d8cd98f00b204e9800998ecf8427e")
                .when()
                .delete(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 400);
    }
}
