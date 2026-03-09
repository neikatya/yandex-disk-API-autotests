package com.example.api.tests.publicres;

import com.example.api.base.BaseTest;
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
@DisplayName("GET /v1/disk/public/resources - Get Public Resource Metadata")
public class GetPublicResourceMetaTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/public/resources";

    @BeforeAll
    static void setUp() {
        PublicResourceFixture.setUp();
    }

    @AfterAll
    static void tearDown() {
        PublicResourceFixture.tearDown();
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources__positive__200: Get metadata of public resource")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testGetPublicResourceMetaPositive200() {
        String publicKey = PublicResourceFixture.getPublicFileKey();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", publicKey)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("type", notNullValue())
                .body("name", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "type");
        assertFieldPresent(response, "name");
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources__validation__400_missing_public_key: Request without public_key param")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testGetPublicResourceMetaValidation400MissingPublicKey() {
        Response response = given()
                .spec(baseRequest())
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(400)
                .extract()
                .response();

        assertStatus(response, 400);
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources__contract__404: Request with invalid public_key")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("contract")
    @Tag("P1")
    void testGetPublicResourceMetaContract404() {
        String invalidKey = "invalid_public_key_" + System.currentTimeMillis();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", invalidKey)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(404)
                .extract()
                .response();

        assertStatus(response, 404);
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources__positive__200_with_path: Get metadata with path parameter")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testGetPublicResourceMetaPositive200WithPath() {
        String publicKey = PublicResourceFixture.getPublicFileKey();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", publicKey)
                .queryParam("path", "/")
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("type", notNullValue())
                .body("name", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "type");
        assertFieldPresent(response, "name");
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources__positive__200_folder_embedded: Get folder metadata with embedded items")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testGetPublicResourceMetaPositive200FolderEmbedded() {
        String publicFolderKey = PublicResourceFixture.getPublicFolderKey();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", publicFolderKey)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("type", notNullValue())
                .body("name", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "type");
        assertFieldPresent(response, "name");
        // Проверка, что это директория
        String type = response.jsonPath().getString("type");
        assertEquals("dir", type, "Public folder should have type='dir'");
    }
}
