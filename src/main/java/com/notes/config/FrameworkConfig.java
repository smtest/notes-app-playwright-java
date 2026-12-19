package com.notes.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Central configuration. Precedence: system property > environment variable > config file.
 */
public final class FrameworkConfig {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = FrameworkConfig.class.getClassLoader()
                .getResourceAsStream("config/application.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load config/application.properties", e);
        }
    }

    private FrameworkConfig() {
    }

    public static String baseUrl() {
        return required("base.url", "BASE_URL");
    }

    public static String apiBaseUrl() {
        return required("api.base.url", "API_BASE_URL");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(resolve("headless", "HEADLESS", "true").trim());
    }

    public static String browser() {
        return resolve("browser", "BROWSER", "chromium").trim().toLowerCase();
    }

    public static String loginEmail() {
        return optional("login.email", "LOGIN_EMAIL");
    }

    public static String loginPassword() {
        return optional("login.password", "LOGIN_PASSWORD");
    }

    public static int defaultTimeoutMs() {
        return Integer.parseInt(resolve("default.timeout.ms", "DEFAULT_TIMEOUT_MS", "10000").trim());
    }

    public static String apiLogFile() {
        return resolve("api.log.file", "API_LOG_FILE", "logs/api-test.log");
    }

    public static String uiLogFile() {
        return resolve("ui.log.file", "UI_LOG_FILE", "logs/ui-test.log");
    }

    public static boolean hasConfiguredLogin() {
        return loginEmail() != null && loginPassword() != null;
    }

    private static String required(String key, String envKey) {
        String value = optional(key, envKey);
        if (value == null) {
            throw new IllegalStateException(key + " is not configured");
        }
        return value;
    }

    private static String optional(String key, String envKey) {
        return firstNonBlank(System.getProperty(key), System.getenv(envKey), PROPS.getProperty(key));
    }

    private static String resolve(String key, String envKey, String defaultValue) {
        String value = optional(key, envKey);
        return value != null ? value : defaultValue;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}

