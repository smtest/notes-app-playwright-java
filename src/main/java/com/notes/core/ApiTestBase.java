package com.notes.core;

import com.notes.api.ApiLoggingFilter;
import com.notes.config.FrameworkConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

/**
 * Base class for API tests. Configures a shared RestAssured request specification.
 */
public abstract class ApiTestBase {
    protected RequestSpecification requestSpec;

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.apiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new ApiLoggingFilter())
                .build();
    }
}
