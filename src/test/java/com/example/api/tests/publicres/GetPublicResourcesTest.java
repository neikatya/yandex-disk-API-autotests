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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Public Resources")
@Tag("public")
@DisplayName("GET /v1/disk/resources/public - Get Public Resources Tests")
public class GetPublicResourcesTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/public";

    @Test
    @DisplayName("TC_get_v1_disk_resources_public__positive__200_list: Get list of public resources")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testGetPublicResourcesPositive200List() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources_public__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("auth")
    @Tag("P0")
    void testGetPublicResourcesAuth401() {
        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources_public__positive__200_with_pagination: With pagination")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testGetPublicResourcesPositive200WithPagination() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("limit", 10)
                .queryParam("offset", 5)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
    }

    @Test
    @DisplayName("TC_get_v1_disk_resources_public__positive__200_type_file: Filter by type=file")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testGetPublicResourcesPositive200TypeFile() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("type", "file")
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
    }
}
