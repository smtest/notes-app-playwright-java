package com.notes.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.notes.config.FrameworkConfig;

/**
 * Post-login home (notes) view.
 */
public class NotesPage {
    private static final String LOGOUT = "[data-testid='logout']";

    private final Page page;

    public NotesPage(Page page) {
        this.page = page;
        waitUntilLoaded();
    }

    public NotesPage waitUntilLoaded() {
        page.locator(LOGOUT).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
        return this;
    }

    public boolean isLoggedIn() {
        return page.locator(LOGOUT).isVisible();
    }

    public void logout() {
        page.locator(LOGOUT).click();
    }
}
