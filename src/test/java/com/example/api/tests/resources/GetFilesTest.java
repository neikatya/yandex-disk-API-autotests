package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@Epic("Yandex Disk API")
@Feature("Resources - Files List")
@Tag("resources")
@Tag("files")
public class GetFilesTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/files";

    @Test
    @DisplayName("get_v1_disk_resources_files__positive__200: Получить плоский список всех файлов")
    @Severity(SeverityLevel.BLOCKER)
    void testGetFilesPositive200() {
        Response response = given()
                .spec(authenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "items");
        assertFieldPresent(response, "limit");
        assertFieldPresent(response, "offset");
    }

    @Test
    @DisplayName("get_v1_disk_resources_files__auth__401: Попытка получить список без токена")
    @Severity(SeverityLevel.BLOCKER)
    void testGetFilesAuth401() {
        Response response = given()
                .spec(unauthenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 401);
    }

    @Test
    @DisplayName("get_v1_disk_resources_files__positive__200_with_limit: Получить список с пагинацией (limit)")
    @Severity(SeverityLevel.CRITICAL)
    void testGetFilesPositive200WithLimit() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("limit", 10)
                .queryParam("offset", 0)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
    }

    @Test
    @DisplayName("get_v1_disk_resources_files__positive__200_media_type_image: Получить список файлов определенного типа (media_type=image)")
    @Severity(SeverityLevel.CRITICAL)
    void testGetFilesPositive200MediaTypeImage() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("media_type", "image")
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "items");
    }

    @Test
    @DisplayName("get_v1_disk_resources_files__positive__200_with_fields: Получить список с выборочными полями (fields)")
    @Severity(SeverityLevel.NORMAL)
    void testGetFilesPositive200WithFields() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("fields", "items.name,items.size,items.path")
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
    }
}
