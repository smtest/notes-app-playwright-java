package com.notes.tests.api;

import com.notes.api.users.UsersApi;
import com.notes.config.FrameworkConfig;
import com.notes.core.ApiTestBase;
import com.notes.testdata.User;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test(groups = {"api"})
public class UsersApiTest extends ApiTestBase {

    @Test
    public void healthCheckIsUp() {
        Response response = new UsersApi().healthCheck();
        Assert.assertEquals(response.statusCode(), 200, "Health check should return 200");
        Assert.assertTrue(response.asString().toLowerCase().contains("running"),
                "Health check body should indicate API is running");
    }

    @Test
    public void userCanRegisterAndLogin() {
        UsersApi usersApi = new UsersApi();
        User user = usersApi.registerUniqueUser();

        Response loginResponse = usersApi.login(user.getEmail(), user.getPassword());
        Assert.assertEquals(loginResponse.statusCode(), 200, "Login should return 200");
        String token = loginResponse.jsonPath().getString("data.token");
        Assert.assertNotNull(token, "Login response should include data.token");
        Assert.assertFalse(token.isBlank(), "Auth token should not be blank");
    }

    @Test
    public void registeredUserCanLogin() {
        UsersApi usersApi = new UsersApi();
        Response loginResponse = usersApi.login(FrameworkConfig.loginEmail(), FrameworkConfig.loginPassword());
        Assert.assertEquals(loginResponse.statusCode(), 200, "Login should return 200");
        String token = loginResponse.jsonPath().getString("data.token");
        Assert.assertNotNull(token, "Login response should include data.token");
        Assert.assertFalse(token.isBlank(), "Auth token should not be blank");
    }
}
