package com.notes.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.notes.config.FrameworkConfig;

/**
 * Login view of the Notes app (data-testid hooks).
 */
public class LoginPage {
    private static final String EMAIL = "[data-testid='login-email']";
    private static final String PASSWORD = "[data-testid='login-password']";
    private static final String SUBMIT = "[data-testid='login-submit']";
    private static final String OPEN_LOGIN_VIEW = "a[href='/notes/app/login']";
    private static final String ERROR_ALERT = "[data-testid='alert-message']";

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public LoginPage open() {
        page.navigate(FrameworkConfig.baseUrl());
        page.locator(OPEN_LOGIN_VIEW).click();
        page.locator(EMAIL).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
        return this;
    }

    public LoginPage enterEmail(String email) {
        page.locator(EMAIL).fill(email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        page.locator(PASSWORD).fill(password);
        return this;
    }

    public LoginPage submit() {
        page.locator(SUBMIT).click();
        return this;
    }

    public LoginPage login(String email, String password) {
        return enterEmail(email).enterPassword(password).submit();
    }

    public boolean isLoginFormVisible() {
        return page.locator(EMAIL).isVisible();
    }

    public void waitForErrorAlert() {
        page.locator(ERROR_ALERT).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
    }

    public boolean hasErrorAlert() {
        return page.locator(ERROR_ALERT).isVisible();
    }

    public String errorAlertText() {
        return page.locator(ERROR_ALERT).innerText();
    }
}
