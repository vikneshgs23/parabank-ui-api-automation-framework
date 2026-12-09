# ParaBank UI + API Automation Framework

# ParaBank UI + API Automation Framework

![Regression](https://github.com/vikneshgs23/parabank-ui-api-automation-framework/actions/workflows/regression.yml/badge.svg)
[![Live Report](https://img.shields.io/badge/Live%20Report-Extent%20Report-blue)](https://vikneshgs23.github.io/parabank-ui-api-automation-framework/)

**[View the latest test report](https://vikneshgs23.github.io/parabank-ui-api-automation-framework/)**, rebuilt on every push to `main`.

End-to-end test automation for [ParaBank](https://parabank.parasoft.com), Parasoft's demo banking application. It combines Selenium UI tests with REST Assured API checks, including hybrid tests that use both in one scenario.

## What it tests

| Area | UI | API |
| --- | --- | --- |
| Registration | valid, empty form, password mismatch, duplicate username | |
| Login / logout | valid, wrong password, empty credentials, logout | |
| Accounts | open checking and savings, overview total equals sum of balances | get account, create account |
| Transfer funds | balances move correctly, invalid amounts rejected | transfer |
| Bill pay | balance reduced, empty form, mismatched account numbers | transactions |
| Find transactions | find a bill payment by amount | |
| Hybrid | UI balances match API, UI transfer verified through API, API-created account appears in UI, UI bill payment appears in API transactions | |

## Tech stack

Java 17, Selenium WebDriver 4, TestNG, REST Assured, Extent Reports, Maven, GitHub Actions.

## Design

- **Page Object Model:** one class per page, plus a shared `NavBar` component.
- **Explicit waits only:** all waiting goes through `WaitUtils`, with no implicit waits and no `Thread.sleep`.
- **Thread-safe driver:** `ThreadLocal<WebDriver>` in `BaseTest`.
- **Config:** `config.properties`, overridable from the command line with `-D` flags.
- **Isolated tests:** every test registers its own user with generated data, so tests never depend on existing records.
- **Hybrid tests:** the UI creates the user, the API creates and verifies data, and balances are compared as `BigDecimal`.
- **Reporting:** Extent HTML report with an embedded screenshot on every failure.

## Project structure

```
src/test/java/com/automation/
├── api/        REST Assured client and response models
├── base/       BaseTest (browser setup and teardown)
├── pages/      page objects
├── tests/      test classes
└── utils/      ConfigReader, WaitUtils, ScreenshotUtil, report manager, listener, data generators
src/test/resources/config.properties
testng.xml
```

## Running the tests

Requires Java 17+ and Chrome.

```bash
# against the public ParaBank demo
mvn clean test

# headless
mvn clean test -Dheadless=true

# against a local ParaBank instance
mvn clean test -Dbase.url=http://localhost:8080/parabank/ -Dapi.base.url=http://localhost:8080/parabank/services/bank
```

The report is written to `test-output/ExtentReport.html` and failure screenshots to `target/screenshots`.

## CI

The GitHub Actions workflow builds ParaBank from source, runs it in Docker, and runs the full suite against that local instance. The public demo is a shared site that can return server errors, so a private instance keeps CI reliable. The HTML report is uploaded as a build artifact on every run.
After every run on `main`, the Extent report is published to GitHub Pages: [live report](https://vikneshgs23.github.io/parabank-ui-api-automation-framework/).

## Notes

- The public demo database is shared and can be reset, which is why tests create their own data.
- ParaBank occasionally returns "An internal error has occurred" on the public demo. This is a server-side issue, not a test failure.
