package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Epic("Yandex Disk API")
@Feature("Resources - Download Link")
@Tag("resources")
@Tag("download")
public class GetDownloadLinkTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/download";

    @Test
    @DisplayName("get_v1_disk_resources_download__positive__200: Получить ссылку для скачивания файла")
    @Severity(SeverityLevel.BLOCKER)
    void testGetDownloadLinkPositive200() {
        // Создание тестового файла для скачивания
        String testPath = TestDataManager.generateUniquePath("download_test", ".txt");
        String createdPath = TestDataManager.createFile(testPath, "test content for download");

        // Проверка успешного создания файла
        assertNotNull(createdPath, "Failed to create test file");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "href");
    }

    @Test
    @DisplayName("get_v1_disk_resources_download__contract__404: Попытка получить ссылку на несуществующий файл")
    @Severity(SeverityLevel.CRITICAL)
    void testGetDownloadLinkContract404() {
        String nonExistingPath = TestDataManager.generateUniquePath("non_existing", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", nonExistingPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 404);
    }

    @Test
    @DisplayName("get_v1_disk_resources_download__auth__401: Попытка получить ссылку без токена")
    @Severity(SeverityLevel.BLOCKER)
    void testGetDownloadLinkAuth401() {
        String testPath = TestDataManager.generateUniquePath("download_test", ".txt");

        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 401);
    }
}
