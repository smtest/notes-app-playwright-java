package com.notes.core;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.notes.config.FrameworkConfig;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base class for UI tests. Reuses a per-thread browser and opens a fresh
 * browser context (and page) for every test method — safe for parallel methods.
 */
public abstract class UiTestBase {
    protected BrowserContext context;
    protected Page page;

    @BeforeMethod(alwaysRun = true)
    public void setUpUi() {
        context = PlaywrightManager.browser().newContext();
        context.setDefaultTimeout(FrameworkConfig.defaultTimeoutMs());
        page = context.newPage();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownUi() {
        if (context != null) {
            try {
                context.close();
            } catch (RuntimeException ignored) {
                // best-effort teardown
            }
            context = null;
            page = null;
        }
    }
}