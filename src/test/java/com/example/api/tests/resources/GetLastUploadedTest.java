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
@Feature("Resources - Last Uploaded")
@Tag("resources")
@Tag("last-uploaded")
public class GetLastUploadedTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/last-uploaded";

    @Test
    @DisplayName("get_v1_disk_resources_last_uploaded__positive__200: Получить список последних загруженных файлов")
    @Severity(SeverityLevel.BLOCKER)
    void testGetLastUploadedPositive200() {
        Response response = given()
                .spec(authenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "items");
        assertFieldPresent(response, "limit");
    }

    @Test
    @DisplayName("get_v1_disk_resources_last_uploaded__auth__401: Попытка получить список без токена")
    @Severity(SeverityLevel.BLOCKER)
    void testGetLastUploadedAuth401() {
        Response response = given()
                .spec(unauthenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 401);
    }

    @Test
    @DisplayName("get_v1_disk_resources_last_uploaded__positive__200_with_limit: Получить список с ограничением (limit)")
    @Severity(SeverityLevel.CRITICAL)
    void testGetLastUploadedPositive200WithLimit() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("limit", 5)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
    }

    @Test
    @DisplayName("get_v1_disk_resources_last_uploaded__positive__200_media_type_video: Получить последние видео (media_type=video)")
    @Severity(SeverityLevel.CRITICAL)
    void testGetLastUploadedPositive200MediaTypeVideo() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("media_type", "video")
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
    }
}
