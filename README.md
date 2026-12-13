# Notes App Test Framework (Java + TestNG + Maven)

UI and API automation for the ExpandTesting Notes app:

- UI: https://practice.expandtesting.com/notes/app
- API: https://practice.expandtesting.com/notes/api

Stack: **Java 17**, **Maven**, **TestNG**, **Playwright (Java)**, **RestAssured**.

## Features

- Page Object Model for UI flows
- RestAssured API client for Notes users endpoints
- TestNG suite with `parallel="methods"` (thread-count 4)
- Thread-safe Playwright: one browser per worker thread, fresh `BrowserContext` per test
- Config precedence: system property > env var > `application.properties`

## Project structure

```
pom.xml
src/main/java/com/notes/
  config/FrameworkConfig.java     # base URL, browser, credentials, timeouts
  core/PlaywrightManager.java     # ThreadLocal Playwright/Browser
  core/UiTestBase.java            # UI setup/teardown (context per method)
  core/ApiTestBase.java           # RestAssured request spec
  api/ApiClient.java              # HTTP helper
  api/users/UsersApi.java         # register / login / health-check
  ui/pages/LoginPage.java         # login view POM
  ui/pages/HomePage.java          # post-login view POM
src/main/resources/config/
  application.properties
src/test/java/com/notes/tests/
  ui/LoginTest.java               # UI login scenarios
  api/UsersApiTest.java           # API smoke (health + register/login)
src/test/resources/
  testng.xml                      # parallel methods suite
```

## Configuration

File: `src/main/resources/config/application.properties`

| Key | Default | Description |
|-----|---------|-------------|
| `base.url` | Notes UI URL | App under test |
| `api.base.url` | Notes API URL | API root |
| `browser` | `chromium` | `chromium`, `chrome`, `msedge`, `firefox`, `webkit` |
| `headless` | `true` | Headless by default |
| `login.email` / `login.password` | empty | Optional user for configured-login test |
| `default.timeout.ms` | `10000` | Playwright default timeout |

Overrides:

```bash
-Dheadless=false -Dbrowser=chrome -Dlogin.email=user@example.com -Dlogin.password=secret
```

Env vars: `BASE_URL`, `API_BASE_URL`, `BROWSER`, `HEADLESS`, `LOGIN_EMAIL`, `LOGIN_PASSWORD`.

## Prerequisites

- JDK 17+
- Maven 3.9+
- First Playwright run downloads browsers (`mvn test` triggers install)

## Execution

```bash
# Full suite (UI + API), parallel methods
mvn test

# Headed Chrome
mvn test -Dheadless=false -Dbrowser=chrome

# Run with a pre-created login user (enables configuredUserCanLogin)
mvn test -Dlogin.email=user@example.com -Dlogin.password=secret

# UI tests only
mvn test -Dgroups=ui

# API tests only
mvn test -Dgroups=api
```

Notes:

- Suite parallel mode is defined in `src/test/resources/testng.xml` (`parallel="methods"`, `thread-count="4"`).
- `loginSucceedsWithValidCredentials` creates a fresh user via API, then logs in through the UI — no pre-seeded account required.
- `configuredUserCanLogin` is **skipped** when credentials are not configured.
- Each UI test method gets an isolated browser context (cookies/storage), so parallel runs do not collide.