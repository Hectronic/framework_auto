# AGENTS.md

Architecture, commands, contracts, and engineering guidelines for coding agents working in `framework_auto` (`me.hectoralvarez:framework-auto`, licensed under `GPL-3.0-or-later`).

---

## 1. Repository Overview

`framework_auto` is an open-source E2E web test automation suite composed of **three integrated subsystems**:

1. **Java E2E Framework (`src/main/java/` + `src/test/`)**: Java 17, Maven, Selenium 4.27.0, Cucumber 7.20.1 on **JUnit 5 `@Suite`** with native parallel execution, **PicoContainer DI**, WebDriverManager 5.9.2, `WebDriverFactory` (Chrome/Firefox/Edge/Safari + Selenium Grid), SLF4J 2.0.16, and optional Masterthought Cucumber Reporting (`-Preport`).
2. **Python Generation Pipeline (`tools/`)**: CLI scripts (`analyzer.py`, `generate_locators.py`, `generate_tests.py`, `discover.py`) plus unified `framework-auto-tools` CLI (`tools/src/cli.py`, `tools/pyproject.toml`) backed by `requests`, `beautifulsoup4`, and `PyYAML`, with centralized repo-relative paths in `tools/src/paths.py` and optional headless SPA rendering (`--render`).
3. **Web Console (`console/`)**: Vue 3 + Vite 8 frontend and Express 5 backend (`console/app.js` + `console/server.js`, port `3001`, Node test suite `console/server.test.js`) providing feature/scenario search, tag filtering, parallel execution controls, Maven SSE streaming, live screenshot viewing, structured `cucumber.json` step results, run history, Cucumber report embedding, and tool launchers.

---

## 2. Directory Layout

```text
framework_auto/
├── pom.xml                                       # Maven config (me.hectoralvarez:framework-auto, GPL-3.0-or-later)
├── LICENSE                                       # GNU General Public License v3.0 (GPL-3.0-or-later)
├── README.md / CONTRIBUTING.md                   # Public open-source documentation
├── docs/                                         # User, QA, developer & architecture guides (qa-guide, developer-guide, architecture, roadmap, ...)
├── .github/workflows/ci.yml                      # CI (Java unit + dry-run + javadoc, parallel local demo E2E, Python tests, Console tests + build)
├── src/
│   ├── main/java/me/hectoralvarez/automatedtests/framework/
│   │   ├── action/                               # Command pattern (IAction, Action, OpenBrowserAction)
│   │   ├── config/                               # Config, WebDriverFactory, LocatorsManager, URLManager, ResourceLoader, ScreenshotMode
│   │   ├── context/                              # Scenario-scoped TestContext (PicoContainer DI)
│   │   ├── pom/                                  # BasicPOM, capabilities/*, elements/*
│   │   ├── step_definitions/                     # BasicSteps, NavigationSteps, Hooks
│   │   └── utils/                                # Assert (zero JUnit compile dep), Memory, RetryUtils, Utils
│   └── test/
│       ├── java/me/hectoralvarez/automatedtests/
│       │   ├── framework/RunCucumberTest.java    # JUnit 5 @Suite Cucumber runner (excluded from default `mvn test`)
│       │   ├── framework/{action,config,context,utils}/*Test.java # Fast non-browser JUnit 5 unit tests
│       │   └── demo/                             # LocalDemoServer, LocalDemoHooks, RunLocalDemoE2ETest (offline E2E smoke)
│       └── resources/
│           ├── config.properties                 # Defaults (browser, Grid, timeouts, click fallback, device, env, screenshots)
│           ├── junit-platform.properties         # JUnit 5 Cucumber parallel defaults
│           ├── features/*.feature                # Cucumber feature files
│           ├── demo-site/ & demo-features/       # Local HTML fixture for offline E2E smoke tests
│           ├── locators/locators.properties      # Centralized multi-strategy selector catalog
│           └── url/uris.properties               # Page route placeholders
├── tools/
│   ├── pyproject.toml                            # Package metadata & `framework-auto-tools` console script
│   ├── analyzer.py / generate_locators.py / generate_tests.py / discover.py
│   ├── definitions/<page>_definition.yaml        # Page analysis definitions
│   ├── src/                                      # cli.py, paths.py, element_processor.py, element_utils.py, classes/*, *_test.py
│   ├── requirements.txt                          # beautifulsoup4, requests, PyYAML
│   └── run_*.sh                                  # Venv wrapper (`run_tool.sh`) and batch/test runners
└── console/
    ├── app.js / server.js / server.test.js       # Hardened Express 5 REST + SSE app factory, thin launcher, node:test suite
    ├── vite.config.js                            # Proxy /api, /reports, /screenshots -> http://localhost:3001
    └── src/components/                           # TestDashboard.vue, ToolsView.vue
```

---

## 3. Architecture & Cross-Subsystem Contracts

### 3.1 Java Framework & Dependency Injection
- **Zero static mutable state**: Every scenario gets a fresh dependency graph instantiated by `cucumber-picocontainer`:
  - `Config` (1 public constructor; test factory `Config.fromProperties(...)`)
  - `LocatorsManager` (1 public constructor; test factory `LocatorsManager.fromProperties(...)`)
  - `URLManager` (1 public constructor taking `Config`; test factory `URLManager.fromProperties(...)`)
  - `Memory` (scenario-scoped key-value store)
  - `BasicPOM(Config, LocatorsManager, URLManager)`
  - `TestContext(Config, LocatorsManager, URLManager, Memory, BasicPOM)`
  - **Rule**: Never add a second `public` constructor to any PicoContainer-managed class (use `private` + static factory methods for tests so PicoContainer never ambiguously instantiates empty JDK types like `Properties`).
- **Resource loading (`ResourceLoader`)**: Loads properties in priority order: external `-D*.file` override → classpath (`src/test/resources/...`) → filesystem fallback.
- **Browser lifecycle & screenshots (`Hooks.java` + `TestContext.java`)**:
  - `@Before` attaches the Cucumber `Scenario` to `TestContext`.
  - `@AfterStep` captures screenshots **only** when `screenshots.mode=every_step`.
  - `@After` captures a screenshot on failure when `screenshots.mode=on_failure`, and **always** closes the `WebDriver` in a `finally` block.
  - `TestContext.takeScreenshot()` checks `config.isDriverActive()` first so it never spawns an orphaned browser after `closeBrowser()`.
- **POM Capabilities (`BasicPOM`)**: Composes `WaitCapabilities` (configurable `wait.*` timeouts), `FindCapabilities`, `ClickCapabilities` (stale retry + scroll-and-retry + opt-in `click.js_fallback`), `VisionCapabilities`, `ScrollCapabilities`, and `KeyboardCapabilities`. Multi-strategy selectors via `LocatorsManager.getBy(...)` (`css:`, `id:`, `name:`, `testid:`, `data-test-id:`, `class:`, `tag:`, `link:`, `partial-link:`, `xpath:`, bare XPath fallback). Explicit `WebDriverWait` only (no global implicit wait, no `Thread.sleep`).
- **WebDriver Creation (`WebDriverFactory`)**: Supports local `chrome`, `firefox`, `edge`, `safari`, and `RemoteWebDriver` (`remote.url`), with thread-safe `WebDriverManager.setup()` caching for parallel runs.

### 3.2 Java ↔ Web Console Contract (`console/app.js` & `console/server.js`)
- `console/app.js` spawns `mvn test -Dtest=RunCucumberTest -Dscreenshots.mode=every_step ...` with `shell: false` and strict input validation (whitelists for browser/device, path confinement inside `src/test/resources/features`, tag validation, regex escaping for scenario names).
- `TestContext.takeScreenshot()` writes PNGs to `config.getScreenshotsDir()` (default `console/public/screenshots/`) and prints `[[SCREENSHOT:<filename>]]` to `stdout`.
- `console/app.js` parses `[[SCREENSHOT:...]]` line-by-line from `stdout` and emits SSE `{ type: 'screenshot', filename }` events, parses `target/cucumber-reports/cucumber.json` into `{ type: 'summary', summary, historyEntry }` on completion, persists run history in `target/console-history.json`, serves screenshots on `/screenshots`, and serves `target/cucumber-reports` on `/reports`.
- **Do not change** the `[[SCREENSHOT:<filename>]]` marker format or default screenshot path without updating `console/app.js` and `TestDashboard.vue`.

### 3.3 Python Tools (`tools/`)
- All scripts import centralized repo-relative paths from `tools/src/paths.py` (`PROJECT_ROOT`, `WORKSPACE_DIR`, `PAGES_DIR`, `SECTIONS_DIR`, `FORMS_DIR`, `LOCATORS_FILE`, `URIS_FILE`, `FEATURES_DIR`, `AUTOGENERATED_FEATURES_DIR`).
- Intermediate YAML outputs go to `tools/workspace/` (gitignored).
- `generate_locators.py` scans `pages/`, `sections/`, and `forms/` and updates `src/test/resources/locators/locators.properties` without overwriting existing entries.
- `generate_tests.py` generates visibility (sections, forms, unsectioned elements) and link scenarios into `src/test/resources/features/<page>.feature` (or `features/autogenerated/` with `--safe-dir`, supporting `--use-placeholders` and `--dry-run`).
- `tools/src/cli.py` exposes the unified `framework-auto-tools` CLI (`analyze`, `locators`, `generate`, `discover`).
- `tools/run_tool.sh` manages `tools/.venv` and caches `pip install` using a SHA-256 stamp of `requirements.txt`.

---

## 4. Verified Commands

### Java / Maven
```bash
# Fast compilation + all non-browser Java unit tests (RunCucumberTest & RunLocalDemoE2ETest excluded by default)
mvn test

# Verify all Cucumber Gherkin step bindings without launching a browser
mvn test -Dtest=RunCucumberTest -Dcucumber.execution.dry-run=true

# Run self-contained parallel headless Chrome local demo E2E suite (no internet required)
mvn test -Dtest=RunLocalDemoE2ETest -Dbrowser=chrome -Dheadless=true \
  -Dcucumber.execution.parallel.enabled=true \
  -Dcucumber.execution.parallel.config.fixed.parallelism=3

# Run full Cucumber E2E suite in headless Chrome (optionally parallel)
mvn test -Dtest=RunCucumberTest -Dheadless=true \
  -Dcucumber.execution.parallel.enabled=true \
  -Dcucumber.execution.parallel.config.fixed.parallelism=4

# Filter by tag, feature, or exact scenario
mvn test -Dtest=RunCucumberTest -Dheadless=true -Dcucumber.filter.tags="@autogenerated"
mvn test -Dtest=RunCucumberTest -Dheadless=true \
  -Dcucumber.features="src/test/resources/features/index.feature" \
  -Dcucumber.filter.name="^Visibility of section footer$"

# Generate Masterthought HTML report (reports/html-reports/)
mvn test -Dtest=RunCucumberTest -Dheadless=true -Preport
```

### Python (`tools/`)
```bash
# Run all Python unit tests
bash tools/run_tests.sh

# Analyze a page (add --render for JS-rendered SPAs), update locators, and generate a .feature file
bash tools/run_tool.sh tools/analyzer.py example --url https://example.com
bash tools/run_tool.sh tools/generate_locators.py
bash tools/run_tool.sh tools/generate_tests.py example --use-placeholders --safe-dir

# Unified CLI entrypoint
bash tools/run_tool.sh tools/src/cli.py --help
```

### Web Console (`console/`)
```bash
cd console && npm ci
cd console && node --check app.js && node --check server.js
cd console && npm test
cd console && npm run build
cd console && npm start
```

---

## 5. Conventions & Guardrails

- **License**: Every new source file must include `SPDX-License-Identifier: GPL-3.0-or-later` (GNU GPL v3 or later). Keep `src/main/java` free of compile-scoped JUnit (`EPL-1.0`) dependencies.
- **Gherkin**: English, third person, actor `"the user"`. Prefer readable locator keys (normalized by `LocatorsManager`) and `uris.properties` placeholders. Do not add `Scenario: Close browser` to new features (`Hooks.@After` closes the driver).
- **Java**: No `Thread.sleep()`, no empty `catch` blocks, no static mutable state, log with SLF4J, explicit waits via `WaitCapabilities`.
- **Security (`console/`)**: Never reintroduce `child_process.exec` or shell string concatenation; keep `spawn(..., { shell: false })` and strict request validation.
- **Git**: Never commit runtime outputs, logs, screenshots, `tools/workspace/`, binaries, or secrets. Keep branches small and focused.
