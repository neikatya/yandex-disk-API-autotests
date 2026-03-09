package com.example.api.tests.disk;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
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

@Epic("Yandex Disk API")
@Feature("Disk")
@Tag("disk")
public class GetDiskTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk";

    @Test
    @DisplayName("TC_get_v1_disk__positive__200: Получить метаданные диска с валидным токеном")
    @Severity(SeverityLevel.BLOCKER)
    void testGetDiskPositive200() {
        Response response = given()
                .spec(authenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "total_space");
        assertFieldPresent(response, "used_space");
        assertFieldPresent(response, "trash_size");
        assertFieldPresent(response, "system_folders");
    }

    @Test
    @DisplayName("TC_get_v1_disk__auth__401: Запрос без токена авторизации")
    @Severity(SeverityLevel.BLOCKER)
    void testGetDiskAuth401() {
        Response response = given()
                .spec(unauthenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 401);
        assertFieldPresent(response, "error");
    }

    // Примечание: Этот тест требует OAuth token с недостаточными правами (без cloud_api:disk.info).
    // Такие token должны быть созданы через OAuth приложение с ограниченными правами.
    @Test
    @Disabled("Requires OAuth token with insufficient scope (without cloud_api:disk.info)")
    @DisplayName("TC_get_v1_disk__auth__403: Запрос с недостаточными правами")
    @Severity(SeverityLevel.CRITICAL)
    void testGetDiskAuth403() {
        String insufficientToken = LocalConfig.getOAuthTokenInsufficientScope();

        if (insufficientToken == null || insufficientToken.isEmpty()) {
            logger.warn("Skipping test: oauth_token_insufficient_scope is not configured");
            throw new IllegalStateException("Test requires oauth_token_insufficient_scope in config");
        }

        Response response = given()
                .spec(authenticatedRequest(insufficientToken))
                .when()
                .get(ENDPOINT);

        assertStatus(response, 403);
    }

    @Test
    @DisplayName("TC_get_v1_disk__positive__200_with_fields: Получить с параметром fields")
    @Severity(SeverityLevel.CRITICAL)
    void testGetDiskPositive200WithFields() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("fields", "total_space,used_space")
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "total_space");
        assertFieldPresent(response, "used_space");
    }
}
