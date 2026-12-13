package com.notes.api;

import com.notes.config.FrameworkConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Thin RestAssured wrapper for the Notes API.
 * All calls are logged (URL, request body, status, response body) via {@link ApiLoggingFilter}.
 */
public class ApiClient {
    private static final ApiLoggingFilter LOGGING_FILTER = new ApiLoggingFilter();

    private final RequestSpecification baseSpec;

    public ApiClient() {
        this.baseSpec = new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.apiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(LOGGING_FILTER)
                .build();
    }

    public Response get(String path) {
        return RestAssured.given().spec(baseSpec).when().get(path);
    }

    public Response get(String path, String authToken) {
        return RestAssured.given().spec(baseSpec)
                .header("x-auth-token", authToken)
                .when().get(path);
    }

    public Response post(String path, Map<String, ?> body) {
        return RestAssured.given()
                .baseUri(FrameworkConfig.apiBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .filter(LOGGING_FILTER)
                .body(body)
                .when().post(path);
    }

    public Response delete(String path, String authToken) {
        return RestAssured.given().spec(baseSpec)
                .header("x-auth-token", authToken)
                .when().delete(path);
    }
}

