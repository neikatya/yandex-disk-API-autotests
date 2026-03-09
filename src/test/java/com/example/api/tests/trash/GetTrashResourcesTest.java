package com.example.api.tests.trash;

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
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Epic("Yandex Disk API")
@Feature("Trash")
@Tag("trash")
@DisplayName("GET /v1/disk/trash/resources - Get Trash Resources Tests")
public class GetTrashResourcesTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/trash/resources";

    @Test
    @DisplayName("TC_get_v1_disk_trash_resources__positive__200_meta: Get trash metadata")
    @Severity(SeverityLevel.BLOCKER)
    void testGetTrashResourcesPositive200Meta() {
        // Подготовка тестовых данных
        String filePath = TestDataManager.createFile(
                TestDataManager.generateUniqueFilePath("trash_file"),
                "file content for trash"
        );

        String movedPath = TestDataManager.moveToTrash(filePath);
        assertNotNull(movedPath, "File should be moved to trash successfully");

        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("_embedded", notNullValue())
                .body("name", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
    }

    @Test
    @DisplayName("TC_get_v1_disk_trash_resources__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testGetTrashResourcesAuth401() {
        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(401)
                .body("error", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_get_v1_disk_trash_resources__positive__200_list: Get trash root listing")
    @Severity(SeverityLevel.CRITICAL)
    void testGetTrashResourcesPositive200List() {
        // Подготовка тестовых данных
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса - без параметра path возвращается список корневой корзины
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("_embedded", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        assertFieldPresent(response, "_embedded");
    }

    @Test
    @DisplayName("TC_get_v1_disk_trash_resources__contract__404_not_found: Non-existing trash resource")
    @Severity(SeverityLevel.CRITICAL)
    void testGetTrashResourcesNotFoundContract404() {
        // Подготовка тестовых данных
        String nonExistingTrashPath = "trash:/non_existing_file_" + System.currentTimeMillis() + ".txt";
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .queryParam("path", nonExistingTrashPath)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 404);
    }
}
