package com.example.api.tests.resources;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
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
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Resources")
@Tag("resources")
public class CreateFolderTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/resources";

    @Test
    @DisplayName("TC_put_v1_disk_resources__positive__201: Create new folder")
    @Severity(SeverityLevel.BLOCKER)
    void testCreateFolderPositive201() {
        // Генерируем уникальный путь к папке и регистрируем для очистки
        String folderPath = TestDataManager.generateUniqueFolderPath("test_create");
        TestDataManager.registerForCleanup(folderPath);

        logger.info("Creating folder at path: {}", folderPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", folderPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        logger.info("Folder created successfully. Response: {}", response.asString());

        // Дополнительные проверки
        String href = response.jsonPath().getString("href");
        String method = response.jsonPath().getString("method");
        assertNotNull(href, "href should not be null");
        assertNotNull(method, "method should not be null");
    }

    @Test
    @DisplayName("TC_put_v1_disk_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testCreateFolderAuth401() {
        String folderPath = TestDataManager.generateUniqueFolderPath("test_auth");

        logger.info("Attempting to create folder without authentication: {}", folderPath);

        Response response = given()
                .spec(unauthenticatedRequest())
                .queryParam("path", folderPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        logger.info("Request correctly rejected with 401. Response: {}", response.asString());
    }

    @Test
    @DisplayName("TC_put_v1_disk_resources__validation__400_missing_path: Without path")
    @Severity(SeverityLevel.BLOCKER)
    void testCreateFolderValidation400MissingPath() {
        logger.info("Attempting to create folder without path parameter");

        Response response = given()
                .spec(authenticatedRequest())
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        logger.info("Request correctly rejected with 400. Response: {}", response.asString());
    }

    @Test
    @DisplayName("TC_put_v1_disk_resources__contract__409: Path already exists")
    @Severity(SeverityLevel.CRITICAL)
    void testCreateFolderContract409PathExists() {
        String folderPath = TestDataManager.generateUniqueFolderPath("test_409");
        TestDataManager.registerForCleanup(folderPath);

        logger.info("Creating folder for conflict test: {}", folderPath);

        // Создаем папку первый раз - должно быть успешно
        Response firstResponse = given()
                .spec(authenticatedRequest())
                .queryParam("path", folderPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(201)
                .extract()
                .response();

        logger.info("Folder created successfully on first attempt");

        // Пытаемся создать ту же папку снова - должен вернуться 409 Conflict
        logger.info("Attempting to create same folder again - should get 409");

        Response secondResponse = given()
                .spec(authenticatedRequest())
                .queryParam("path", folderPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(409)
                .extract()
                .response();

        logger.info("Request correctly rejected with 409 Conflict. Response: {}", secondResponse.asString());
    }

    @Test
    @DisplayName("TC_put_v1_disk_resources__contract__507: Insufficient space")
    @Severity(SeverityLevel.NORMAL)
    @Disabled("Requires quota/space limit setup")
    void testCreateFolderContract507InsufficientSpace() {
        String folderPath = TestDataManager.generateUniqueFolderPath("test_507");

        logger.info("Creating folder when insufficient space: {}", folderPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", folderPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(507)
                .extract()
                .response();

        logger.info("Request correctly rejected with 507. Response: {}", response.asString());
    }

    @Test
    @DisplayName("TC_put_v1_disk_resources__contract__403: Quota exceeded")
    @Severity(SeverityLevel.NORMAL)
    @Disabled("Requires quota/space limit setup")
    void testCreateFolderContract403QuotaExceeded() {
        String folderPath = TestDataManager.generateUniqueFolderPath("test_403");

        logger.info("Creating folder when quota exceeded: {}", folderPath);

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", folderPath)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(403)
                .extract()
                .response();

        logger.info("Request correctly rejected with 403. Response: {}", response.asString());
    }

    @Test
    @DisplayName("TC_put_v1_disk_resources__positive__201_with_fields: With fields param")
    @Severity(SeverityLevel.NORMAL)
    void testCreateFolderPositive201WithFields() {
        String folderPath = TestDataManager.generateUniqueFolderPath("test_fields");
        TestDataManager.registerForCleanup(folderPath);

        logger.info("Creating folder with fields parameter: {}", folderPath);

        // Запрашиваем конкретные поля в ответе
        String fields = "href,method";

        Response response = given()
                .spec(authenticatedRequest())
                .queryParam("path", folderPath)
                .queryParam("fields", fields)
                .when()
                .put(ENDPOINT)
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        logger.info("Folder created successfully with fields. Response: {}", response.asString());

        String href = response.jsonPath().getString("href");
        String method = response.jsonPath().getString("method");
        assertNotNull(href, "href field should be present");
        assertNotNull(method, "method field should be present");
    }
}
