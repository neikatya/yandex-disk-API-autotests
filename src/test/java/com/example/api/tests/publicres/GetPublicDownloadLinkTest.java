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
@DisplayName("GET /v1/disk/public/resources/download - Get Public Download Link")
public class GetPublicDownloadLinkTest extends BaseTest {

    private static final String ENDPOINT = "/v1/disk/public/resources/download";

    @BeforeAll
    static void setUpPublicResources() {
        PublicResourceFixture.setUp();
    }

    @AfterAll
    static void tearDownPublicResources() {
        PublicResourceFixture.tearDown();
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources_download__positive__200: Get download link for public resource")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("positive")
    @Tag("P0")
    void testGetPublicDownloadLinkPositive200() {
        String publicFileKey = PublicResourceFixture.getPublicFileKey();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", publicFileKey)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");

        // Проверка, что href является валидным URL
        String href = response.jsonPath().getString("href");
        assertTrue(href.startsWith("http"), "href should be a valid HTTP(S) URL");
    }

    @Test
    @DisplayName("TC_get_v1_disk_public_resources_download__validation__400_missing_public_key: Request without public_key param")
    @Severity(SeverityLevel.BLOCKER)
    @Tag("validation")
    @Tag("P0")
    void testGetPublicDownloadLinkValidation400MissingPublicKey() {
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
    @DisplayName("TC_get_v1_disk_public_resources_download__contract__404: Request with invalid public_key")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("contract")
    @Tag("P1")
    void testGetPublicDownloadLinkContract404() {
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
    @DisplayName("TC_get_v1_disk_public_resources_download__positive__200_file_from_folder: Get download link for file in public folder")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("positive")
    @Tag("P1")
    void testGetPublicDownloadLinkPositive200FileFromFolder() {
        String publicFolderKey = PublicResourceFixture.getPublicFolderKey();

        Response response = given()
                .spec(baseRequest())
                .queryParam("public_key", publicFolderKey)
                .queryParam("path", "/")
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", notNullValue())
                .extract()
                .response();

        assertStatus(response, 200);
        assertFieldPresent(response, "href");
        assertFieldPresent(response, "method");

        // Проверка, что href является валидным URL
        String href = response.jsonPath().getString("href");
        assertTrue(href.startsWith("http"), "href should be a valid HTTP(S) URL");
    }
}
