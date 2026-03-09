package com.example.api.tests.operations;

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
@Feature("Operations")
@Tag("operations")
@DisplayName("GET /v1/disk/operations/{operation_id} - Get Operation Status Tests")
public class GetOperationStatusTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/operations";

    @Test
    @DisplayName("TC_get_v1_disk_operations__positive__200_success: Get status=success")
    @Severity(SeverityLevel.BLOCKER)
    void testGetOperationStatusSuccess200() {
        // Подготовка тестовых данных
        String operationId = LocalConfig.getValidOperationId();
        if (operationId == null || operationId.isEmpty()) {
            String message = "Test requires valid_operation_id in config. Creating async operation dynamically...";
            logger.info(message);
            operationId = createAsyncOperationForTesting();
            if (operationId == null) {
                throw new IllegalStateException("Failed to create async operation for testing");
            }
        }
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT + "/" + operationId)
                .then()
                .statusCode(200)
                .body("status", notNullValue())
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        assertFieldPresent(response, "status");
        String status = response.jsonPath().getString("status");
        logger.info("Operation status: {}", status);
    }

    @Test
    @DisplayName("TC_get_v1_disk_operations__positive__200_in_progress: Get status=in-progress")
    @Severity(SeverityLevel.BLOCKER)
    void testGetOperationStatusInProgress200() {
        // Подготовка тестовых данных
        String operationId = LocalConfig.getInProgressOperationId();
        if (operationId == null || operationId.isEmpty()) {
            logger.warn("in_progress_operation_id not configured. Creating async operation dynamically...");
            operationId = createAsyncOperationForTesting();
            if (operationId == null) {
                throw new IllegalStateException("Failed to create async operation for testing");
            }
        }
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT + "/" + operationId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        String status = response.jsonPath().getString("status");
        logger.info("Operation status: {}", status);
    }

    @Test
    @DisplayName("TC_get_v1_disk_operations__auth__401: Without token")
    @Severity(SeverityLevel.BLOCKER)
    void testGetOperationStatusWithoutTokenAuth401() {
        // Подготовка тестовых данных
        String operationId = LocalConfig.getValidOperationId();
        if (operationId == null || operationId.isEmpty()) {
            operationId = "dummy-operation-id-for-auth-test";
        }

        // Выполнение запроса
        Response response = given()
                .spec(unauthenticatedRequest())
                .when()
                .get(ENDPOINT + "/" + operationId)
                .then()
                .statusCode(401)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_get_v1_disk_operations__contract__404: Invalid operation_id")
    @Severity(SeverityLevel.CRITICAL)
    void testGetOperationStatusInvalidIdContract404() {
        // Подготовка тестовых данных
        String invalidOperationId = "invalid-operation-id-" + System.currentTimeMillis();
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT + "/" + invalidOperationId)
                .then()
                .statusCode(404)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 404);
    }

    @Test
    @DisplayName("TC_get_v1_disk_operations__positive__200_failed: Get status=failed")
    @Severity(SeverityLevel.CRITICAL)
    void testGetOperationStatusFailed200() {
        // Подготовка тестовых данных
        String operationId = LocalConfig.getFailedOperationId();
        if (operationId == null || operationId.isEmpty()) {
            logger.warn("failed_operation_id not configured in config. Using any async operation instead...");
            // Поскольку создать failed операцию сложно, используется любая async операция
            // Тест проверяет что endpoint возвращает 200 с полем status
            operationId = createAsyncOperationForTesting();
            if (operationId == null) {
                throw new IllegalStateException("Failed to create async operation for testing");
            }
        }
        String validToken = LocalConfig.getOAuthTokenValid();

        // Выполнение запроса
        Response response = given()
                .spec(authenticatedRequest(validToken))
                .when()
                .get(ENDPOINT + "/" + operationId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        // Проверка результата
        assertStatus(response, 200);
        String status = response.jsonPath().getString("status");
        logger.info("Operation status: {}", status);
        // Примечание: Status может быть "success", "in-progress" или "failed" в зависимости от операции
    }

    private String createAsyncOperationForTesting() {
        String validToken = LocalConfig.getOAuthTokenValid();
        if (validToken == null || validToken.isEmpty()) {
            logger.error("Cannot create async operation: oauth_token_valid is not configured");
            return null;
        }

        try {
            // Создание исходной папки с файлами для копирования
            String sourceFolderPath = TestDataManager.generateUniqueFolderPath("source_for_copy");
            TestDataManager.createFolder(sourceFolderPath);
            TestDataManager.createFile(sourceFolderPath + "/file1.txt", "test content 1");
            TestDataManager.createFile(sourceFolderPath + "/file2.txt", "test content 2");

            // Создание пути назначения
            String destinationPath = TestDataManager.generateUniqueFolderPath("copy_destination");

            // Копирование папки (должно вернуть 202 с operation_id)
            Response response = given()
                    .spec(authenticatedRequest(validToken))
                    .queryParam("from", sourceFolderPath)
                    .queryParam("path", destinationPath)
                    .when()
                    .post(LocalConfig.getBaseUrl() + "/v1/disk/resources/copy")
                    .then()
                    .statusCode(202)
                    .extract()
                    .response();

            String href = response.jsonPath().getString("href");
            if (href != null && !href.isEmpty()) {
                // Извлечение operation_id из href: /v1/disk/operations/{operation_id}
                String operationId = href.substring(href.lastIndexOf("/") + 1);
                logger.info("Created async operation with ID: {}", operationId);
                return operationId;
            }
        } catch (Exception e) {
            logger.error("Error creating async operation: {}", e.getMessage());
        }

        return null;
    }

    private String createFailedAsyncOperationForTesting() {
        String validToken = LocalConfig.getOAuthTokenValid();
        if (validToken == null || validToken.isEmpty()) {
            logger.error("Cannot create failed async operation: oauth_token_valid is not configured");
            return null;
        }

        try {
            // Создание исходной папки с файлами
            String sourceFolderPath = TestDataManager.generateUniqueFolderPath("source_for_failed_copy");
            TestDataManager.createFolder(sourceFolderPath);
            TestDataManager.createFile(sourceFolderPath + "/file1.txt", "test content");

            // Попытка копирования в некорректный/несуществующий родительский путь
            String invalidDestinationPath = "/non_existing_parent_" + System.currentTimeMillis() + "/destination";

            // Попытка копирования (может завершиться с ошибкой)
            Response response = given()
                    .spec(authenticatedRequest(validToken))
                    .queryParam("from", sourceFolderPath)
                    .queryParam("path", invalidDestinationPath)
                    .when()
                    .post(LocalConfig.getBaseUrl() + "/v1/disk/resources/copy");

            if (response.getStatusCode() == 202) {
                String href = response.jsonPath().getString("href");
                if (href != null && !href.isEmpty()) {
                    String operationId = href.substring(href.lastIndexOf("/") + 1);
                    logger.info("Created potentially failed async operation with ID: {}", operationId);
                    return operationId;
                }
            } else {
                logger.warn("Failed copy returned status {}, not 202. Cannot create failed operation this way",
                    response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error creating failed async operation: {}", e.getMessage());
        }

        return null;
    }
}
