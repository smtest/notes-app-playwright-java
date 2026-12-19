package com.notes.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import com.notes.config.FrameworkConfig;

public class HomePage {
    private static final String OPEN_LOGIN_VIEW = "a[href='/notes/app/login']";
    private static final String OPEN_REGISTER_VIEW = "a[href='/notes/app/register']";

    private final Page page;

    public HomePage(Page page) {
        this.page = page;
        open().waitUntilLoaded();
    }

    public HomePage open() {
        page.navigate(FrameworkConfig.baseUrl(),
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        return this;
    }

    public void openLogin() {
        page.navigate(FrameworkConfig.baseUrl(),
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        page.locator(OPEN_LOGIN_VIEW).click();
    }

    public HomePage openRegister() {
        page.navigate(FrameworkConfig.baseUrl(),
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        page.locator(OPEN_REGISTER_VIEW).click();
        return this;
    }

    public HomePage waitUntilLoaded() {
        page.locator(OPEN_LOGIN_VIEW).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(FrameworkConfig.defaultTimeoutMs()));
        return this;
    }
}
