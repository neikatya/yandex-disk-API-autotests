package com.example.api.tests;

import com.example.api.utils.RestAssuredConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * API тесты для User endpoints.
 * Использует JSONPlaceholder как демо API (https://jsonplaceholder.typicode.com).
 */
@DisplayName("User API Tests")
public class UserApiTest extends RestAssuredConfig {

    @Test
    @DisplayName("GET /users - should return list of users")
    public void testGetAllUsers() {
        given()
                .spec(requestSpec)
        .when()
                .get("/users")
        .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].email", notNullValue());
    }

    @Test
    @DisplayName("GET /users/1 - should return specific user")
    public void testGetUserById() {
        int userId = 1;

        Response response = given()
                .spec(requestSpec)
        .when()
                .get("/users/" + userId)
        .then()
                .statusCode(200)
                .contentType("application/json")
                .body("id", equalTo(userId))
                .body("name", notNullValue())
                .body("email", matchesRegex(".*@.*\\..*"))
                .body("address", notNullValue())
                .body("address.city", notNullValue())
                .extract().response();

        // Дополнительные проверки с извлечением данных из ответа
        assertEquals(userId, response.jsonPath().getInt("id"));
        assertNotNull(response.jsonPath().getString("username"));
    }

    @Test
    @DisplayName("GET /users/999 - should return 404 for non-existent user")
    public void testGetNonExistentUser() {
        given()
                .spec(requestSpec)
        .when()
                .get("/users/999")
        .then()
                .statusCode(404);
    }
}
