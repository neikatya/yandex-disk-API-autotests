package com.example.api.utils;

import com.example.api.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import java.util.concurrent.TimeUnit;

public abstract class RestAssuredConfig {

    protected static RequestSpecification requestSpec;

    @BeforeAll
    public static void setupRestAssured() {
        String baseUrl = TestConfig.getBaseUrl();
        int timeout = TestConfig.getTimeout();

        System.out.println("Configuring RestAssured with Base URL: " + baseUrl);

        RestAssured.baseURI = baseUrl;

        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();

        RestAssured.config = RestAssured.config()
                .httpClient(io.restassured.config.HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout * 1000)
                        .setParam("http.socket.timeout", timeout * 1000));
    }

    protected static RequestSpecification getRequestSpec() {
        return RestAssured.given().spec(requestSpec);
    }
}
