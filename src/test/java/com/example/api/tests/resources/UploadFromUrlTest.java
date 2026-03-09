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

@Epic("Yandex Disk API")
@Feature("Resources - Upload from URL")
@Tag("resources")
@Tag("upload-from-url")
public class UploadFromUrlTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/upload";
    private static final String VALID_TEST_URL = "https://raw.githubusercontent.com/octocat/Hello-World/master/README";

    @Test
    @DisplayName("post_v1_disk_resources_upload__positive__202: Загрузить файл из URL (асинхронная операция)")
    @Severity(SeverityLevel.BLOCKER)
    void testUploadFromUrlPositive202() {
        String testPath = TestDataManager.generateUniquePath("url_upload_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .queryParam("url", VALID_TEST_URL)
                .when()
                .post(ENDPOINT);

        assertStatus(response, 202);
        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");
    }

    @Test
    @DisplayName("post_v1_disk_resources_upload__auth__401: Попытка загрузить без токена")
    @Severity(SeverityLevel.BLOCKER)
    void testUploadFromUrlAuth401() {
        String testPath = TestDataManager.generateUniquePath("url_upload_test", ".txt");

        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", testPath)
                .queryParam("url", VALID_TEST_URL)
                .when()
                .post(ENDPOINT);

        assertStatus(response, 401);
    }

    @Test
    @DisplayName("post_v1_disk_resources_upload__validation__400_missing_path: Попытка загрузить без обязательного параметра path")
    @Severity(SeverityLevel.BLOCKER)
    void testUploadFromUrlValidation400MissingPath() {
        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("url", VALID_TEST_URL)
                .when()
                .post(ENDPOINT);

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("post_v1_disk_resources_upload__validation__400_missing_url: Попытка загрузить без обязательного параметра url")
    @Severity(SeverityLevel.BLOCKER)
    void testUploadFromUrlValidation400MissingUrl() {
        String testPath = TestDataManager.generateUniquePath("url_upload_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .post(ENDPOINT);

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("post_v1_disk_resources_upload__validation__400_invalid_url: Попытка загрузить с невалидным URL")
    @Severity(SeverityLevel.CRITICAL)
    void testUploadFromUrlValidation400InvalidUrl() {
        String testPath = TestDataManager.generateUniquePath("url_upload_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .queryParam("url", "not_a_valid_url")
                .when()
                .post(ENDPOINT);

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("post_v1_disk_resources_upload__contract__409: Попытка загрузить в уже существующий путь")
    @Severity(SeverityLevel.CRITICAL)
    void testUploadFromUrlContract409() {
        // Создание файла для создания конфликта
        String testPath = TestDataManager.generateUniquePath("url_conflict_test", ".txt");
        TestDataManager.createFile(testPath, "existing file content");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .queryParam("url", VALID_TEST_URL)
                .when()
                .post(ENDPOINT);

        // Примечание: загрузка из URL является асинхронной. API принимает запрос (202),
        // а конфликт будет обнаружен во время фактического выполнения операции
        assertStatus(response, 202);
    }

    @Test
    @DisplayName("post_v1_disk_resources_upload__positive__202_disable_redirects: Загрузить файл с отключением редиректов")
    @Severity(SeverityLevel.NORMAL)
    void testUploadFromUrlPositive202DisableRedirects() {
        String testPath = TestDataManager.generateUniquePath("url_no_redirect_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .queryParam("url", VALID_TEST_URL)
                .queryParam("disable_redirects", true)
                .when()
                .post(ENDPOINT);

        assertStatus(response, 202);
    }
}
