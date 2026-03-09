package com.example.api.tests.publicres;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
import com.example.api.utils.TestDataManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Public Resources")
@Tag("public")
@DisplayName("PUT /v1/disk/resources/publish - Publish Resource Tests")
public class PublishResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/publish";

    @Test
    @DisplayName("TC_publish_v1_disk_resources__positive__200: Publish resource")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testPublishResourcePositive200() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.generateUniqueFilePath("publish_test");
        TestDataManager.createFile(filePath, "test content for publishing");
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", filePath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        assertFieldPresent(response, "href");
    }

    @Test
    @DisplayName("TC_publish_v1_disk_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("auth")
    @Tag("P0")
    void testPublishResourceAuth401() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();

        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", filePath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_publish_v1_disk_resources__validation__400_missing_path: Without path")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testPublishResourceMissingPathValidation400() {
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
    @DisplayName("TC_publish_v1_disk_resources__contract__404: Non-existing resource")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("contract")
    @Tag("P1")
    void testPublishResourceNonExistingContract404() {
        // Подготовка тестовых данных
        String nonExistingPath = LocalConfig.getNonExistingResourcePath();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", nonExistingPath)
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
    @DisplayName("TC_publish_v1_disk_resources__positive__200_with_settings: Publish with public settings")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testPublishResourceWithSettingsPositive200() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();
        String validToken = LocalConfig.getOAuthTokenValid();

        String requestBody = "{\n" +
                "  \"public_settings\": {\n" +
                "    \"view_enabled\": true,\n" +
                "    \"edit_enabled\": false\n" +
                "  }\n" +
                "}";

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", filePath)
                .contentType("application/json")
                .body(requestBody)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        assertFieldPresent(response, "href");
    }

    @Test
    @DisplayName("TC_publish_v1_disk_resources__contract__423_tech_work: Technical maintenance mode")
    @Severity(SeverityLevel.NORMAL)
    @Tag("contract")
    @Tag("P2")
    @Disabled("Requires technical maintenance mode")
    void testPublishResourceTechWorkContract423() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFileForDeletion();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", filePath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(423)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 423);
    }
}
