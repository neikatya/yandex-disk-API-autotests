package com.example.api.tests.publicres;

import com.example.api.base.BaseTest;
import com.example.api.config.LocalConfig;
import com.example.api.fixtures.PublicResourceFixture;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Yandex Disk API")
@Feature("Public Resources")
@Tag("public-resources")
@DisplayName("POST /v1/disk/public/resources/save-to-disk - Save Public Resource to Disk")
public class SavePublicResourceTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/public/resources/save-to-disk";

    @BeforeAll
    static void setUp() {
        PublicResourceFixture.setUp();
    }

    @AfterAll
    static void tearDown() {
        PublicResourceFixture.tearDown();
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__positive__201_sync: Save public resource synchronously")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testSavePublicResourcePositive201Sync() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String publicKey = PublicResourceFixture.getPublicFileKey();

        if (validToken == null || validToken.isEmpty()) {
            throw new IllegalStateException("Test requires oauth_token_valid in config");
        }

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("public_key", publicKey)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(201)
                .extract()
                .response();

        assertStatus(response, 201);
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__positive__202_async: Save public resource asynchronously")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testSavePublicResourcePositive202Async() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String publicKey = PublicResourceFixture.getPublicFileKey();

        if (validToken == null || validToken.isEmpty()) {
            throw new IllegalStateException("Test requires oauth_token_valid in config");
        }

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("public_key", publicKey)
                .queryParam("async", true)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .extract()
                .response();

        // Принимаем как синхронный (201), так и асинхронный (202) response
        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 201 || statusCode == 202,
                   "Status should be 201 (sync) or 202 (async), got: " + statusCode);
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__auth__401: Request without authentication")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("auth")
    @Tag("P0")
    void testSavePublicResourceAuth401() {
        String publicKey = PublicResourceFixture.getPublicFileKey();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", publicKey)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(401)
                .extract()
                .response();

        assertStatus(response, 401);
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__validation__400_missing_public_key: Request without public_key param")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testSavePublicResourceValidation400MissingPublicKey() {
        String validToken = LocalConfig.getOAuthTokenValid();

        if (validToken == null || validToken.isEmpty()) {
            throw new IllegalStateException("Test requires oauth_token_valid in config");
        }

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__contract__404: Request with invalid public_key")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("contract")
    @Tag("P1")
    void testSavePublicResourceContract404() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String invalidKey = "invalid_public_key_" + System.currentTimeMillis();

        if (validToken == null || validToken.isEmpty()) {
            throw new IllegalStateException("Test requires oauth_token_valid in config");
        }

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("public_key", invalidKey)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        assertStatus(response, 404);
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__positive__201_custom_name: Save with custom name")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testSavePublicResourcePositive201CustomName() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String publicKey = PublicResourceFixture.getPublicFileKey();

        if (validToken == null || validToken.isEmpty()) {
            throw new IllegalStateException("Test requires oauth_token_valid in config");
        }

        String customName = "saved_resource_" + System.currentTimeMillis() + ".txt";

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("public_key", publicKey)
                .queryParam("name", customName)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(201)
                .extract()
                .response();

        assertStatus(response, 201);
    }

    @Test
    @DisplayName("TC_post_v1_disk_public_resources_save_to_disk__contract__507_insufficient_space: Insufficient disk space")
    @Severity(SeverityLevel.NORMAL)
    @Tag("contract")
    @Tag("P2")
    @Disabled("Requires quota limit setup")
    void testSavePublicResourceContract507InsufficientSpace() {
        String validToken = LocalConfig.getOAuthTokenValid();
        String publicKey = PublicResourceFixture.getPublicFileKey();

        if (validToken == null || validToken.isEmpty()) {
            throw new IllegalStateException("Test requires oauth_token_valid in config");
        }

        Response response = given()
                .spec(baseRequest())
                .header("Authorization", "OAuth " + validToken)
                .queryParam("public_key", publicKey)
                .when()
                .post(ENDPOINT)
                .then()
                .statusCode(507)
                .extract()
                .response();

        assertStatus(response, 507);
    }
}
