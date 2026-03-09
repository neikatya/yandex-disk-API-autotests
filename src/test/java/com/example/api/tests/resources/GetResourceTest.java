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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Resources")
@Tag("resources")
@DisplayName("GET /v1/disk/resources - Get Resource Metadata")
public class GetResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources";

    @Test
    @DisplayName("TC_get_v1_disk_resources__positive__200: Get metadata of existing resource")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testGetResourcePositive200() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", resourcePath)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("path", notNullValue())
                .body("type", notNullValue())
                .body("name", notNullValue())
                .body("created", notNullValue())
                .body("modified", notNullValue())
                .extract()
                .response();

        // Дополнительные проверки наличия полей и типов
        assertFieldPresent(response, "path");
        assertFieldPresent(response, "type");
        assertFieldPresent(response, "name");
        assertFieldPresent(response, "created");
        assertFieldPresent(response, "modified");
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources__auth__401: Request without token")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("auth")
    @Tag("P0")
    void testGetResourceAuth401() {
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        Response response = given()
                .spec(baseRequest())
                .queryParam("path", resourcePath)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources__validation__400_missing_path: Request without path param")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testGetResourceValidation400MissingPath() {
        String validToken = LocalConfig.getOAuthTokenValid();

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources__contract__404: Request non-existing resource")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("contract")
    @Tag("P1")
    void testGetResourceContract404() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String nonExistingPath = LocalConfig.getNonExistingResourcePath();

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", nonExistingPath)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        assertStatus(response, 404);
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources__validation__sort_enum_valid: With valid sort param")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("validation")
    @Tag("P1")
    void testGetResourceValidationSortEnumValid() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String folderPath = TestDataManager.getOrCreateFolderPath();

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", folderPath)
                .queryParam("sort", "name")
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("path", notNullValue())
                .body("type", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "path");
        assertFieldPresent(response, "type");
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources__positive__pagination: With limit/offset")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testGetResourcePositivePagination() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String folderPath = TestDataManager.getOrCreateFolderPath();

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", folderPath)
                .queryParam("limit", 10)
                .queryParam("offset", 5)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("path", notNullValue())
                .body("type", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "path");
        assertFieldPresent(response, "type");
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources__contract__429: Rate limit exceeded")
    @Severity(SeverityLevel.NORMAL)
    @Tag("contract")
    @Tag("P2")
    @Disabled("Requires rate limit testing - needs special setup")
    void testGetResourceContract429() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String resourcePath = TestDataManager.getOrCreateResourcePath();

        // Этот тест требует вызова условий ограничения скорости
        // В реальном сценарии это будет включать несколько быстрых запросов
        // для исчерпания квоты ограничения скорости

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("path", resourcePath)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(429)
                .extract()
                .response();

        assertStatus(response, 429);
    }
}
