package com.notes.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.notes.config.FrameworkConfig;

public class RegisterPage {
    private static final String EMAIL = "[data-testid='register-email']";
    private static final String PASSWORD = "[data-testid='register-password']";
    private static final String CONFIRM_PASSWORD = "[data-testid='register-confirm-password']";
    private static final String NAME = "[data-testid='register-name']";
    private static final String REGISTER = "[data-testid='register-submit']";
    private static final String OPEN_LOGIN_VIEW = "[data-testid='login-view']";
    private static final String ERROR_ALERT = "[data-testid='alert-message']";

    private final Page page;

    public RegisterPage(Page page) {
        this.page = page;
        waitUntilLoaded();
    }

    public RegisterPage enterEmail(String email) {
        page.locator(EMAIL).fill(email);
        return this;
    }

    public RegisterPage enterName(String name) {
        page.locator(NAME).fill(name);
        return this;
    }

    public RegisterPage enterPassword(String password) {
        page.locator(PASSWORD).fill(password);
        return this;
    }

    public RegisterPage confirmPassword(String password) {
        page.locator(CONFIRM_PASSWORD).fill(password);
        return this;
    }

    public RegisterPage submit() {
        page.locator(REGISTER).click();
        return this;
    }

    public RegisterPage openLogin() {
        page.locator(OPEN_LOGIN_VIEW).click();
        return this;
    }

    public RegisterPage waitUntilLoaded() {
        page.locator(EMAIL).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
        return this;
    }

    public void waitForErrorAlert() {
        page.locator(ERROR_ALERT).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
    }

    public boolean hasErrorAlert() {
        waitForErrorAlert();
        return page.locator(ERROR_ALERT).isVisible();
    }

    public boolean isRegisterFormVisible() {
        return page.locator(EMAIL).isVisible();
    }

    public boolean isSuccessfulLoginDisplayed() {
        return page.locator(EMAIL).isVisible();
    }

    public boolean isLoginLinkDisplayed() {
        page.locator(OPEN_LOGIN_VIEW).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
        return page.locator(OPEN_LOGIN_VIEW).isVisible();
    }
}
