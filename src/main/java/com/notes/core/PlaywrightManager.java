package com.notes.core;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import com.notes.config.FrameworkConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Thread-safe Playwright lifecycle for parallel TestNG execution.
 *
 * <p>Each worker thread gets its own {@link Playwright} and {@link Browser}.
 * Tests should create a fresh {@link com.microsoft.playwright.BrowserContext}
 * per method for isolation.
 */
public final class PlaywrightManager {
    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final List<Playwright> ALL_PLAYWRIGHT = new ArrayList<>();
    private static final List<Browser> ALL_BROWSERS = new ArrayList<>();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(PlaywrightManager::closeAll, "playwright-shutdown"));
    }

    private PlaywrightManager() {
    }

    public static Browser browser() {
        Browser browser = BROWSER.get();
        if (browser == null || !browser.isConnected()) {
            browser = launchBrowser(playwright());
            BROWSER.set(browser);
            synchronized (ALL_BROWSERS) {
                ALL_BROWSERS.add(browser);
            }
        }
        return browser;
    }

    public static void closeThreadResources() {
        Browser browser = BROWSER.get();
        if (browser != null) {
            closeQuietly(browser);
            BROWSER.remove();
        }

        Playwright playwright = PLAYWRIGHT.get();
        if (playwright != null) {
            closeQuietly(playwright);
            PLAYWRIGHT.remove();
        }
    }

    private static void closeAll() {
        synchronized (ALL_BROWSERS) {
            for (Browser browser : ALL_BROWSERS) {
                closeQuietly(browser);
            }
            ALL_BROWSERS.clear();
        }
        synchronized (ALL_PLAYWRIGHT) {
            for (Playwright playwright : ALL_PLAYWRIGHT) {
                closeQuietly(playwright);
            }
            ALL_PLAYWRIGHT.clear();
        }
    }

    private static void closeQuietly(Browser browser) {
        try {
            if (browser != null && browser.isConnected()) {
                browser.close();
            }
        } catch (RuntimeException ignored) {
            // best-effort teardown
        }
    }

    private static void closeQuietly(Playwright playwright) {
        try {
            if (playwright != null) {
                playwright.close();
            }
        } catch (RuntimeException ignored) {
            // best-effort teardown
        }
    }

    private static Playwright playwright() {
        Playwright playwright = PLAYWRIGHT.get();
        if (playwright == null) {
            playwright = Playwright.create();
            PLAYWRIGHT.set(playwright);
            synchronized (ALL_PLAYWRIGHT) {
                ALL_PLAYWRIGHT.add(playwright);
            }
        }
        return playwright;
    }

    private static Browser launchBrowser(Playwright playwright) {
        String browserName = FrameworkConfig.browser();
        BrowserType type = switch (browserName) {
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> playwright.chromium();
        };

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(FrameworkConfig.isHeadless());

        if (!FrameworkConfig.isHeadless()) {
            if ("chrome".equals(browserName)) {
                options.setChannel("chrome");
            } else if ("msedge".equals(browserName)) {
                options.setChannel("msedge");
            }
        }

        if (!"firefox".equals(browserName) && !"webkit".equals(browserName)) {
            // Required in containerized/CI environments where the Chromium
            // sandbox is unavailable (e.g. non-elevated Windows sessions).
            List<String> args = new ArrayList<>();
            args.add("--no-sandbox");
            args.add("--disable-dev-shm-usage");
            options.setArgs(args);
        }

        return type.launch(options);
    }
}
