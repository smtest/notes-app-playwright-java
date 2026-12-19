package com.notes.api.users;

import com.notes.api.ApiClient;
import com.notes.testdata.User;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Users API helpers (register / login) for test data setup and API tests.
 */
public class UsersApi {
    private final ApiClient client;

    public UsersApi() {
        this(new ApiClient());
    }

    public UsersApi(ApiClient client) {
        this.client = client;
    }

    public Response register(String name, String email, String password) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("password", password);
        return client.post("/users/register", body);
    }

    public Response login(String email, String password) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("email", email);
        body.put("password", password);
        return client.post("/users/login", body);
    }

    public Response healthCheck() {
        return client.get("/health-check");
    }

    /**
     * Registers a unique user and returns credentials for UI/API follow-up tests.
     */
    public User registerUniqueUser() {
        String email = "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12) + "@example.com";
        String password = "Password123!";
        String name = "Test User";

        Response response = register(name, email, password);
        if (response.statusCode() != 201) {
            throw new IllegalStateException(
                    "Failed to register user via API. status=" + response.statusCode()
                            + " body=" + response.asString());
        }
        return User.builder()
                .name(name)
                .password(password)
                .email(email)
                .build();
    }

    public record RegisteredUser(String name, String email, String password) {
    }
}
