package com.notes.tests.ui;

import com.notes.api.users.UsersApi;
import com.notes.config.FrameworkConfig;
import com.notes.core.UiTestBase;
import com.notes.testdata.User;
import com.notes.ui.flows.UserFlowUi;
import com.notes.ui.pages.HomePage;
import com.notes.ui.pages.NotesPage;
import com.notes.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

@Test(groups = {"ui", "login"})
public class LoginTest extends UiTestBase {

    @Test
    public void loginSucceedsWithValidCredentials() {
        User user = new UsersApi().registerUniqueUser();
        new HomePage(page).openLogin();
        UserFlowUi.login(page, user.getEmail(), user.getPassword());

        Assert.assertTrue(new NotesPage(page).isLoggedIn(), "Logout control should be visible after successful login");
    }

    @Test
    public void wrongPasswordShowsError() {
        new HomePage(page).openLogin();
        LoginPage loginPage = UserFlowUi.login(page, "unknown.user@example.com", "wrongPassword!");

        Assert.assertTrue(loginPage.hasErrorAlert(), "Error alert should appear for invalid credentials");
        Assert.assertTrue(loginPage.isLoginFormVisible(), "Login form should remain visible after failed login");
    }

    @Test
    public void configuredUserCanLogin() {
        if (!FrameworkConfig.hasConfiguredLogin()) {
            throw new SkipException(
                    "Skipped: set login.email / login.password in config or via -Dlogin.email=... -Dlogin.password=...");
        }

        new HomePage(page).openLogin();
        UserFlowUi.login(page, FrameworkConfig.loginEmail(), FrameworkConfig.loginPassword());

        Assert.assertTrue(new NotesPage(page).isLoggedIn(), "Configured user should land on the home view");
    }
}
