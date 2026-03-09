package com.example.api.utils;

import io.qameta.allure.Allure;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Custom Allure filter that masks Authorization header in reports.
 */
public class AllureRestAssuredFilter extends AllureRestAssured {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                          FilterableResponseSpecification responseSpec,
                          FilterContext ctx) {

        // Mask Authorization header ONLY for Allure reporting, but keep real token in request
        String authHeader = requestSpec.getHeaders().getValue("Authorization");
        if (authHeader != null && !authHeader.isEmpty()) {
            String maskedAuth = maskAuthorizationHeader(authHeader);
            // Attach masked version to Allure report only
            Allure.addAttachment("Request Authorization", "Masked: " + maskedAuth);
        }

        // Send request with real token
        return super.filter(requestSpec, responseSpec, ctx);
    }

    private String maskAuthorizationHeader(String authHeader) {
        if (authHeader.startsWith("OAuth ")) {
            String token = authHeader.substring(7);
            if (token.length() > 8) {
                return "OAuth " + token.substring(0, 4) + "****" + token.substring(token.length() - 4);
            }
            return "OAuth ****";
        } else if (authHeader.startsWith("OAuth ")) {
            String token = authHeader.substring(6);
            if (token.length() > 8) {
                return "OAuth " + token.substring(0, 4) + "****" + token.substring(token.length() - 4);
            }
            return "OAuth ****";
        }
        return "****";
    }
}
