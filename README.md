# framework_auto

[![License: GPL v3+](https://img.shields.io/badge/License-GPLv3%2B-blue.svg)](./LICENSE)
[![CI](https://github.com/Hectronic/framework_auto/actions/workflows/ci.yml/badge.svg)](https://github.com/Hectronic/framework_auto/actions/workflows/ci.yml)
[![JitPack](https://jitpack.io/v/Hectronic/framework_auto.svg)](https://jitpack.io/#Hectronic/framework_auto)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](./pom.xml)
[![Selenium 4](https://img.shields.io/badge/Selenium-4.27-green.svg)](./pom.xml)
[![Cucumber 7](https://img.shields.io/badge/Cucumber-7.20-brightgreen.svg)](./pom.xml)
[![JUnit 5](https://img.shields.io/badge/JUnit-5.11-blue.svg)](./pom.xml)

An open-source, modular End-to-End (E2E) web test automation suite combining:

1. **Java E2E Core (`src/main/java/`)** — Selenium 4.27 + Cucumber 7.20 + JUnit 5 parallel `@Suite` + PicoContainer DI + `WebDriverFactory` (Chrome, Firefox, Edge, Safari & Selenium Grid) + multi-strategy locators (`css:`, `id:`, `testid:`, `xpath:`) + capability-composed Page Object Model (`BasicPOM`).
2. **Python Page Analysis & Generation CLI (`tools/`)** — Inspects static or JS-rendered SPA pages (`--render`), extracts identifiable selectors (`data-test-id` > `id` > `name`) including forms, updates `locators.properties`, and scaffolds Cucumber `.feature` files via standalone scripts or the unified `framework-auto-tools` CLI.
3. **Web Test Console (`console/`)** — Vue 3 + Vite + Express 5 dashboard with feature/scenario search, tag filtering, parallel execution controls, Server-Sent Events (SSE) log & live screenshot streaming, exact per-step status & error diagnostics from `cucumber.json`, execution history, embedded HTML reports, and Python generator launchers.

---

## Architecture

```text
framework_auto/
├── pom.xml                                  # Maven build (me.hectoralvarez:framework-auto)
├── LICENSE                                  # GNU General Public License v3.0 or later
├── src/
│   ├── main/java/me/hectoralvarez/automatedtests/framework/
│   │   ├── action/                          # Command pattern (IAction, Action, OpenBrowserAction)
│   │   ├── config/                          # Config, WebDriverFactory, LocatorsManager, URLManager, ResourceLoader, ScreenshotMode
│   │   ├── context/                         # Scenario-scoped TestContext (Cucumber PicoContainer DI)
│   │   ├── pom/                             # BasicPOM, capabilities/*, elements/*
│   │   ├── step_definitions/                # Reusable BasicSteps, NavigationSteps, Hooks
│   │   └── utils/                           # Assert, Memory, RetryUtils, Utils
│   └── test/
│       ├── java/.../framework/              # JUnit 5 RunCucumberTest + unit test suite
│       ├── java/.../demo/                   # Self-contained LocalDemoServer + RunLocalDemoE2ETest
│       └── resources/
│           ├── config.properties            # Default browser, Grid, timeouts, env, screenshot settings
│           ├── junit-platform.properties    # JUnit 5 Cucumber parallel execution defaults
│           ├── features/                    # Cucumber .feature files
│           ├── demo-site/ & demo-features/  # Local HTML fixture for offline E2E smoke tests
│           ├── locators/locators.properties # Centralized multi-strategy selector catalog
│           └── url/uris.properties          # Page route placeholders
├── tools/                                   # Python HTML/SPA analyzer, locator & feature generators (`pyproject.toml`)
├── console/                                 # Vue 3 + Express 5 web console (`app.js`, `server.test.js`)
├── docs/                                    # Framework guides (architecture, tests, tools & console)
└── .github/workflows/ci.yml                 # GitHub Actions CI pipeline
```

### Key Design Principles

- **Scenario Isolation & Parallel Readiness**: All runtime state (`Config`, `WebDriver`, `Memory`, `Scenario`, `BasicPOM`) is injected per scenario via Cucumber PicoContainer (`TestContext`) with zero static mutable globals.
- **Guaranteed Browser Teardown**: `Hooks.@After` always quits the active `WebDriver`, preventing orphaned browser processes even on mid-scenario failures.
- **Explicit Waits Only**: Built on Selenium `WebDriverWait` capabilities (`WaitCapabilities`, `FindCapabilities`, `ClickCapabilities`, `VisionCapabilities`, `ScrollCapabilities`, `KeyboardCapabilities`) without global implicit waits or `Thread.sleep()`.
- **Classpath-First Resource Loading**: Configuration, locators, and URI placeholders load cleanly from the classpath and support `-Dconfig.file`, `-Dlocators.file`, and `-Duris.file` overrides.

---

## Prerequisites

- **Java 17+** and **Apache Maven 3.8+**
- **Chrome** or **Firefox** (drivers are managed automatically by WebDriverManager)
- **Python 3.10+** (for `tools/`)
- **Node.js 20+** and **npm** (for `console/`)

---

## Quick Start

### Use as a Maven / Gradle Dependency

#### Option A: JitPack (No Authentication Required)

Add the JitPack repository and dependency to your project's `pom.xml`:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.Hectronic</groupId>
        <artifactId>framework_auto</artifactId>
        <version>v1.0.0</version>
    </dependency>
</dependencies>
```

#### Option B: GitHub Packages (`me.hectoralvarez:framework-auto`)

Add the repository to your `pom.xml` (with a GitHub token carrying `read:packages` in `~/.m2/settings.xml`):

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/Hectronic/framework_auto</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>me.hectoralvarez</groupId>
        <artifactId>framework-auto</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```

> **SLF4J Logging**: `slf4j-simple` is marked `<optional>true</optional>` so downstream projects can use their own SLF4J provider (Logback, Log4j 2, or `slf4j-simple`) without binding conflicts.

### 1. Run Java Unit Tests & Local E2E Smoke Suite

```bash
# Fast non-browser unit tests (JUnit 5)
mvn test

# Self-contained real headless Chrome E2E suite in parallel (no internet required)
mvn test -Dtest=RunLocalDemoE2ETest \
  -Dbrowser=chrome \
  -Dheadless=true \
  -Dcucumber.execution.parallel.enabled=true \
  -Dcucumber.execution.parallel.config.fixed.parallelism=3
```

### 2. Run Cucumber E2E Tests

```bash
# Run all features in headless Chrome (parallel with 4 workers)
mvn test -Dtest=RunCucumberTest \
  -Dheadless=true \
  -Dcucumber.execution.parallel.enabled=true \
  -Dcucumber.execution.parallel.config.fixed.parallelism=4

# Filter by tag
mvn test -Dtest=RunCucumberTest -Dheadless=true -Dcucumber.filter.tags="@autogenerated"

# Run a specific feature or scenario
mvn test -Dtest=RunCucumberTest -Dheadless=true \
  -Dcucumber.features="src/test/resources/features/index.feature" \
  -Dcucumber.filter.name="^Visibility of section footer$"

# Customize browser, Selenium Grid, viewport, wait timeouts, or screenshot mode
mvn test -Dtest=RunCucumberTest \
  -Dbrowser=edge \
  -Dremote.url="http://localhost:4444/wd/hub" \
  -Ddevice=mobile \
  -Dwait.long=20 \
  -Dheadless=true \
  -Dscreenshots.mode=on_failure

# Generate Masterthought HTML report in reports/html-reports/
mvn test -Dtest=RunCucumberTest -Dheadless=true -Preport
```

### 3. Run the Web Console

```bash
cd console
npm install
npm start
```

Open the Vite UI at `http://localhost:5173` (backed by Express on `http://localhost:3001`).

### 4. Generate Locators & Features with Python Tools

```bash
# 1. Analyze a web page into tools/workspace/
bash tools/run_tool.sh tools/analyzer.py example --url https://example.com

# 2. Update src/test/resources/locators/locators.properties
bash tools/run_tool.sh tools/generate_locators.py

# 3. Generate src/test/resources/features/example.feature
bash tools/run_tool.sh tools/generate_tests.py example

# Run the Python unit test suite
bash tools/run_tests.sh
```

See [tools/README.md](./tools/README.md) and [console/README.md](./console/README.md) for detailed usage.

---

## Configuration Reference

Default values live in [src/test/resources/config.properties](./src/test/resources/config.properties) and can be overridden with `-D<key>=<value>`:

| Property | Values / Example | Default |
| :--- | :--- | :--- |
| `browser` | `chrome`, `firefox`, `edge`, `safari` | `chrome` |
| `remote.url` | Remote Selenium Grid / Selenoid URL (`http://grid:4444/wd/hub`) | *(local driver)* |
| `device` | `desktop`, `mobile`, `mobile_landscape`, `tablet`, `tablet_landscape` | `desktop` |
| `headless` | `true`, `false` | `true` |
| `browser.accept_insecure_certs` | `true`, `false` | `false` |
| `browser.proxy` / `browser.user_agent` / `browser.download_dir` / `browser.args` | Custom proxy, UA, download folder, comma-separated CLI flags | *(unset)* |
| `wait.extra_short` / `wait.short` / `wait.medium` / `wait.long` / `wait.extra_long` | Explicit wait durations in seconds | `1` / `3` / `6` / `12` / `24` |
| `click.js_fallback` | Allow JavaScript click fallback after intercepted-click retry | `false` |
| `env` | `dev`, `test`, `beta`, `pro` (resolves `url_<env>`, falls back to `url_dev`) | `pro` |
| `url` | Explicit base URL override (`https://...`) | *(from `url_<env>`)* |
| `screenshots.mode` | `on_failure`, `every_step`, `off` | `on_failure` |
| `screenshots.dir` | Directory where PNG screenshots are written | `console/public/screenshots` |
| `config.file` / `locators.file` / `uris.file` | External `.properties` file override path | *(classpath)* |

---

## Writing Features & Locators

- Write Gherkin steps in **English**, in **third person**, referring to the actor as `"the user"`.
- Store selectors in [src/test/resources/locators/locators.properties](./src/test/resources/locators/locators.properties) using `UPPER_SNAKE_CASE` keys. Both prefixed strategies (`testid:`, `id:`, `name:`, `css:`, `class:`, `tag:`, `link:`, `partial-link:`, `xpath:`) and bare XPath expressions are supported. Prefer `data-test-id` > `id` > `name`.
- Feature files may reference locators in readable lowercase with spaces or hyphens (e.g., `"footer-link-contact"` or `"footer link contact"`); `LocatorsManager` normalizes them automatically.
- Page placeholders declared in [src/test/resources/url/uris.properties](./src/test/resources/url/uris.properties) can be used in navigation steps (e.g., `Given the user is at "contacto" page`).

---

## Documentation

Detailed guides are available in [docs/](./docs/README.md):

- [QA Engineer Guide](./docs/qa-guide.md) — end-to-end QA handbook (Web Console, Gherkin step catalog, locators, generators, and troubleshooting)
- [Developer & Contributor Guide](./docs/developer-guide.md) — PicoContainer DI rules, custom Page Objects, capabilities, Actions, extending `tools/` & `console/`, and CI/CD
- [Getting Started](./docs/getting-started.md) — setup, configuration, running suites, and HTML reports
- [Architecture](./docs/architecture.md) — system diagrams, `BasicPOM` composition, hooks lifecycle, and console SSE protocol
- [Writing Tests & Page Objects](./docs/writing-tests.md) — quick reference for Gherkin steps, locators, URIs, and custom POMs
- [Python Tools & Web Console](./docs/tools-and-console.md) — code-generation pipeline and Vue 3/Express 5 dashboard
- [Improvement Roadmap](./docs/roadmap.md) — prioritized enhancements planned beyond `1.0.0`

---

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](./CONTRIBUTING.md) before opening a pull request.

---

## License

Copyright (C) 2026 Hector Alvarez.

This program is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License** as published by the Free Software Foundation, either **version 3 of the License**, or **(at your option) any later version**.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the [LICENSE](./LICENSE) file for the full text of the GNU General Public License.
