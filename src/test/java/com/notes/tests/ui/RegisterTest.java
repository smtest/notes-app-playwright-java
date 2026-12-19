package com.notes.tests.ui;

import com.notes.api.users.UsersApi;
import com.notes.core.UiTestBase;
import com.notes.testdata.FakeUserGenerator;
import com.notes.testdata.User;
import com.notes.ui.flows.UserFlowUi;
import com.notes.ui.pages.NotesPage;
import com.notes.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegisterTest extends UiTestBase {

    @Test
    public void userCanRegisterAndLogin() {
        User user = FakeUserGenerator.generate();
        RegisterPage registerPage = UserFlowUi.register(page, user);

        Assert.assertTrue(registerPage.isLoginLinkDisplayed(), "New user should land on the register view");
        registerPage.openLogin();
        UserFlowUi.login(page, user.getEmail(), user.getPassword());

        Assert.assertTrue(new NotesPage(page).isLoggedIn(), "User should land on the home view");
    }

    @Test
    public void alreadyRegisteredShowsError() {
        User user = new UsersApi().registerUniqueUser();
        RegisterPage registerPage = UserFlowUi.register(page, user);

        Assert.assertTrue(registerPage.hasErrorAlert(), "Error alert should appear for already registered");
        Assert.assertTrue(registerPage.isRegisterFormVisible(), "Register form should remain visible after failed register");
    }
}
