package com.example.api.tests;

import com.example.api.utils.RestAssuredConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * API tests for Post endpoints.
 * Demonstrates GET, POST operations with JSONPlaceholder API.
 */
@DisplayName("Post API Tests")
public class PostApiTest extends RestAssuredConfig {

    @Test
    @DisplayName("GET /posts - should return list of posts")
    public void testGetAllPosts() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", equalTo(100))
                .body("[0].userId", notNullValue())
                .body("[0].id", notNullValue())
                .body("[0].title", notNullValue())
                .body("[0].body", notNullValue());
    }

    @Test
    @DisplayName("GET /posts?userId=1 - should return posts for specific user")
    public void testGetPostsByUserId() {
        int userId = 1;

        given()
                .spec(requestSpec)
                .queryParam("userId", userId)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", greaterThan(0))
                .body("userId", everyItem(equalTo(userId)));
    }

    @Test
    @DisplayName("POST /posts - should create new post")
    public void testCreatePost() {
        Map<String, Object> newPost = new HashMap<>();
        newPost.put("userId", 1);
        newPost.put("title", "Test Post Title");
        newPost.put("body", "Test post body content for automation testing");

        Response response = given()
                .spec(requestSpec)
                .body(newPost)
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .contentType("application/json")
                .body("userId", equalTo(1))
                .body("title", equalTo("Test Post Title"))
                .body("body", equalTo("Test post body content for automation testing"))
                .body("id", notNullValue())
                .extract().response();

        // Verify created post has ID
        int createdId = response.jsonPath().getInt("id");
        assertTrue(createdId > 0, "Created post should have positive ID");
    }
}
