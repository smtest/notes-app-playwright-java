package com.notes.ui.flows;

import com.microsoft.playwright.Page;
import com.notes.api.users.UsersApi;
import com.notes.testdata.User;
import com.notes.ui.pages.HomePage;
import com.notes.ui.pages.LoginPage;
import com.notes.ui.pages.RegisterPage;

public final class UserFlowUi {
    public static RegisterPage register(Page page, User user) {
        new HomePage(page).openRegister();
        return new RegisterPage(page)
                .enterEmail(user.getEmail())
                .enterName(user.getName())
                .enterPassword(user.getPassword())
                .confirmPassword(user.getPassword())
                .submit();
    }

    public static LoginPage login(Page page, String email, String password) {
        return new LoginPage(page)
                .enterEmail(email)
                .enterPassword(password)
                .submit();
    }
}
