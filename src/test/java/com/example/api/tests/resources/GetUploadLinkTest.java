package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
import com.example.api.utils.TestDataManager;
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
@Feature("Resources - Upload Link")
@Tag("resources")
@Tag("upload")
public class GetUploadLinkTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources/upload";

    @Test
    @DisplayName("get_v1_disk_resources_upload__positive__200: Получить ссылку для загрузки файла")
    @Severity(SeverityLevel.BLOCKER)
    void testGetUploadLinkPositive200() {
        String testPath = TestDataManager.generateUniquePath("upload_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");
        assertFieldPresent(response, "operation_id");
    }

    @Test
    @DisplayName("get_v1_disk_resources_upload__auth__401: Попытка получить ссылку без токена")
    @Severity(SeverityLevel.BLOCKER)
    void testGetUploadLinkAuth401() {
        String testPath = TestDataManager.generateUniquePath("upload_test", ".txt");

        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 401);
    }

    @Test
    @DisplayName("get_v1_disk_resources_upload__validation__400_missing_path: Попытка получить ссылку без обязательного параметра path")
    @Severity(SeverityLevel.BLOCKER)
    void testGetUploadLinkValidation400MissingPath() {
        Response response = given()
                .spec(authenticatedRequest())
                .when()
                .get(ENDPOINT);

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("get_v1_disk_resources_upload__contract__409: Попытка получить ссылку для существующего файла без overwrite")
    @Severity(SeverityLevel.CRITICAL)
    void testGetUploadLinkContract409() {
        // Сначала создаем файл
        String testPath = TestDataManager.generateUniquePath("conflict_test", ".txt");
        TestDataManager.createFile(testPath, "existing file content");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 409);
    }

    @Test
    @DisplayName("get_v1_disk_resources_upload__positive__200_overwrite: Получить ссылку с перезаписью существующего файла")
    @Severity(SeverityLevel.CRITICAL)
    void testGetUploadLinkPositive200Overwrite() {
        String testPath = TestDataManager.generateUniquePath("overwrite_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .queryParam("overwrite", true)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 200);
        assertFieldPresent(response, "href");
    }

    @Test
    @Disabled("Requires disk to be full - manual test")
    @DisplayName("get_v1_disk_resources_upload__contract__507: Попытка получить ссылку при недостатке места")
    @Severity(SeverityLevel.NORMAL)
    void testGetUploadLinkContract507() {
        String testPath = TestDataManager.generateUniquePath("full_disk_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 507);
    }

    @Test
    @Disabled("Requires file size exceed limit - manual test")
    @DisplayName("get_v1_disk_resources_upload__contract__413: Попытка загрузить слишком большой файл")
    @Severity(SeverityLevel.NORMAL)
    void testGetUploadLinkContract413() {
        String testPath = TestDataManager.generateUniquePath("huge_file", ".bin");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 413);
        assertFieldPresent(response, "error");
    }

    @Test
    @Disabled("Requires traffic limit exceeded - manual test")
    @DisplayName("get_v1_disk_resources_upload__contract__423: Попытка загрузить при превышении месячного лимита трафика")
    @Severity(SeverityLevel.NORMAL)
    void testGetUploadLinkContract423() {
        String testPath = TestDataManager.generateUniquePath("traffic_limit_test", ".txt");

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", testPath)
                .when()
                .get(ENDPOINT);

        assertStatus(response, 423);
    }
}
