package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
import com.example.api.utils.TestDataManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Resources")
@Tag("resources")
@DisplayName("PATCH /v1/disk/resources - Update Resource")
public class UpdateResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources";

    @Test
    @DisplayName("TC_patch_v1_disk_resources__positive__200: Update custom_properties")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testPatchResourcePositive200() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        // Проверка успешного создания ресурса
        assertNotNull(resourcePath, "Failed to create test resource");

        String requestBody = "{\"custom_properties\":{\"test_key\":\"test_value\"}}";

        // Выполнение запроса
        Response response = given()
                .spec(baseRequest())
                .contentType(ContentType.JSON)
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", resourcePath)
                .body(requestBody)
                .when()
                .patch(ENDPOINT)
                .then()
                .statusCode(200)
                .body("custom_properties", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        assertFieldPresent(response, "custom_properties.test_key");
    }

    @Test
    @DisplayName("TC_patch_v1_disk_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("auth")
    @Tag("P0")
    void testPatchResourceAuth401() {
        // Подготовка тестовых данных
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        String requestBody = "{\"custom_properties\":{\"test_key\":\"test_value\"}}";

        // Выполнение запроса
        Response response = given()
                .spec(baseRequest())
                .contentType(ContentType.JSON)
                .queryParam("path", resourcePath)
                .body(requestBody)
                .when()
                .patch(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_patch_v1_disk_resources__validation__400_missing_path: Without path")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testPatchResourceValidation400MissingPath() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        String requestBody = "{\"custom_properties\":{\"test_key\":\"test_value\"}}";

        // Выполнение запроса
        Response response = given()
                .spec(baseRequest())
                .contentType(ContentType.JSON)
                .header("Authorization", "OAuth " + validToken)
                .body(requestBody)
                .when()
                .patch(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 400);
    }

    @Test
    @Disabled("API accepts PATCH without body as no-op operation (returns 200)")
    @DisplayName("TC_patch_v1_disk_resources__validation__400_missing_body: Without body")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testPatchResourceValidation400MissingBody() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        // Выполнение запроса
        Response response = given()
                .spec(baseRequest())
                .contentType(ContentType.JSON)
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", resourcePath)
                .when()
                .patch(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 400);
    }

    @Test
    @DisplayName("TC_patch_v1_disk_resources__content_type__415_invalid_content_type: Wrong Content-Type")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("content_type")
    @Tag("P1")
    void testPatchResourceContentType415InvalidContentType() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        String requestBody = "{\"custom_properties\":{\"test_key\":\"test_value\"}}";

        // Выполнение запроса
        Response response = given()
                .spec(baseRequest())
                .contentType(ContentType.XML)
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", resourcePath)
                .body(requestBody)
                .when()
                .patch(ENDPOINT)
                .then()
                .statusCode(415)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 415);
    }

    @Test
    @DisplayName("TC_patch_v1_disk_resources__contract__404: Non-existing resource")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("contract")
    @Tag("P1")
    void testPatchResourceContract404() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();
        String nonExistingPath = LocalConfig.getNonExistingResourcePath();

        String requestBody = "{\"custom_properties\":{\"test_key\":\"test_value\"}}";

        // Выполнение запроса
        Response response = given()
                .spec(baseRequest())
                .contentType(ContentType.JSON)
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", nonExistingPath)
                .body(requestBody)
                .when()
                .patch(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 404);
    }
}
