package com.notes.tests.ui;

import com.notes.api.users.UsersApi;
import com.notes.config.FrameworkConfig;
import com.notes.core.UiTestBase;
import com.notes.ui.pages.AdOverlayPage;
import com.notes.ui.pages.HomePage;
import com.notes.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

@Test(groups = {"ui", "login"})
public class LoginTest extends UiTestBase {

    @Test
    public void loginSucceedsWithValidCredentials() {
        UsersApi.RegisteredUser user = new UsersApi().registerUniqueUser();

        LoginPage loginPage = new LoginPage(page).open();
        loginPage.login(user.email(), user.password());

        HomePage homePage = new HomePage(page).waitUntilLoaded();
        Assert.assertTrue(homePage.isLoggedIn(), "Logout control should be visible after successful login");
    }

    @Test
    public void wrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage(page).open();
        loginPage.login("unknown.user@example.com", "wrongPassword!");

        loginPage.waitForErrorAlert();
        Assert.assertTrue(loginPage.hasErrorAlert(), "Error alert should appear for invalid credentials");
        Assert.assertTrue(loginPage.isLoginFormVisible(), "Login form should remain visible after failed login");
    }

    @Test
    public void configuredUserCanLogin() {
        if (!FrameworkConfig.hasConfiguredLogin()) {
            throw new SkipException(
                    "Skipped: set login.email / login.password in config or via -Dlogin.email=... -Dlogin.password=...");
        }

        LoginPage loginPage = new LoginPage(page).open();
        loginPage.login(FrameworkConfig.loginEmail(), FrameworkConfig.loginPassword());

        HomePage homePage = new HomePage(page).waitUntilLoaded();
        Assert.assertTrue(homePage.isLoggedIn(), "Configured user should land on the home view");
    }
}
