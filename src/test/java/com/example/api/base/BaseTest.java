package com.example.api.base;

import com.example.api.config.LocalConfig;
import com.example.api.utils.AllureRestAssuredFilter;
import com.example.api.utils.TestDataManager;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseTest {

    protected static final Logger logger = LoggerFactory.getLogger(BaseTest.class);
    protected static final String BASE_URL = LocalConfig.getBaseUrl();

    @BeforeAll
    public static void globalSetup() {
        logger.info("=== Global Test Setup ===");
        logger.info("Base URL: {}", BASE_URL);
        RestAssured.baseURI = BASE_URL;

        // Включение детального логирования
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        // Логирование информации о token (замаскированной)
        String token = LocalConfig.getOAuthTokenValid();
        if (token != null && !token.isEmpty()) {
            logger.info("OAuth token configured: {}...{} (length: {})",
                token.substring(0, Math.min(10, token.length())),
                token.length() > 10 ? token.substring(token.length() - 4) : "",
                token.length());
        } else {
            logger.warn("OAuth token NOT configured!");
        }

        // Проверка существования корневой директории для тестов
        TestDataManager.ensureTestRootExists();
    }

    @AfterAll
    public static void globalTeardown() {
        logger.info("=== Global Test Teardown ===");
        TestDataManager.cleanupAll();
        logger.info("All tests completed");
    }

    @BeforeEach
    public void setUp(TestInfo testInfo) {
        logger.info("Starting test: {}", testInfo.getDisplayName());
    }

    @AfterEach
    public void tearDown(TestInfo testInfo) {
        logger.info("Completed test: {}", testInfo.getDisplayName());
    }

    @Step("Create authenticated request with token")
    protected RequestSpecification baseRequest() {
        return new RequestSpecBuilder()
                .addFilter(new AllureRestAssuredFilter())
                .build();
    }

    @Step("Create authenticated request with token")
    protected RequestSpecification authenticatedRequest(String token) {
        logger.info("Creating authenticated request with token: {}...", token.substring(0, Math.min(10, token.length())));
        RequestSpecification spec = new RequestSpecBuilder()
                .addFilter(new AllureRestAssuredFilter())
                .addHeader("Authorization", "OAuth " + token)
                .setConfig(RestAssured.config().logConfig(
                    io.restassured.config.LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails()
                ))
                .build();
        logger.info("Authorization header set: OAuth {}...{}",
            token.substring(0, Math.min(4, token.length())),
            token.length() > 8 ? token.substring(token.length() - 4) : "");
        return spec;
    }

    protected RequestSpecification authenticatedRequest() {
        String token = LocalConfig.getOAuthTokenValid();
        if (token == null || token.isEmpty()) {
            throw new IllegalStateException("oauth_token_valid is not configured. Please set it in local.properties");
        }
        logger.info("Using token from config: {}...", token.substring(0, Math.min(10, token.length())));
        return authenticatedRequest(token);
    }

    protected RequestSpecification unauthenticatedRequest() {
        return baseRequest();
    }

    @Step("Execute request and log response")
    protected Response executeAndLog(RequestSpecification spec, String method, String path) {
        Response response = spec.when().request(method, path);

        logger.info("Response Status: {}", response.getStatusCode());
        logger.debug("Response Body: {}", response.getBody().asString());

        return response;
    }

    @Step("Assert response status is {expectedStatus}")
    protected void assertStatus(Response response, int expectedStatus) {
        int actualStatus = response.getStatusCode();
        if (actualStatus != expectedStatus) {
            logger.error("Expected status {}, but got {}. Response: {}",
                expectedStatus, actualStatus, response.getBody().asString());
        }
        Assertions.assertEquals(expectedStatus, actualStatus,
            "Expected status " + expectedStatus + " but got " + actualStatus);
    }

    @Step("Assert field '{fieldPath}' is present")
    protected void assertFieldPresent(Response response, String fieldPath) {
        Object value = response.jsonPath().get(fieldPath);
        Assertions.assertNotNull(value, "Field '" + fieldPath + "' should be present in response");
    }

    @Step("Assert field '{fieldPath}' has type {expectedType}")
    protected void assertFieldType(Response response, String fieldPath, Class<?> expectedType) {
        Object value = response.jsonPath().get(fieldPath);
        Assertions.assertNotNull(value, "Field '" + fieldPath + "' should be present");
        Assertions.assertInstanceOf(expectedType, value,
            "Field '" + fieldPath + "' should be of type " + expectedType.getSimpleName());
    }

    @Step("Assert field '{fieldPath}' matches pattern")
    protected void assertFieldMatchesPattern(Response response, String fieldPath, String pattern) {
        String value = response.jsonPath().getString(fieldPath);
        Assertions.assertNotNull(value, "Field '" + fieldPath + "' should be present");
        Assertions.assertTrue(value.matches(pattern),
            "Field '" + fieldPath + "' value '" + value + "' should match pattern '" + pattern + "'");
    }

    @Step("Assert field '{fieldPath}' is one of allowed values")
    protected void assertFieldInEnum(Response response, String fieldPath, String... allowedValues) {
        String value = response.jsonPath().getString(fieldPath);
        Assertions.assertNotNull(value, "Field '" + fieldPath + "' should be present");

        boolean found = false;
        for (String allowed : allowedValues) {
            if (allowed.equals(value)) {
                found = true;
                break;
            }
        }

        Assertions.assertTrue(found,
            "Field '" + fieldPath + "' value '" + value + "' should be one of: " + String.join(", ", allowedValues));
    }

    protected void requireConfig(String configName, String configValue) {
        if (configValue == null || configValue.isEmpty()) {
            throw new IllegalStateException("Test requires configuration: " + configName + ". Please set it in local.properties");
        }
    }
}
