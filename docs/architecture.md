# Architecture

**framework_auto** is structured as three loosely coupled subsystems that share clean file and stdout/HTTP contracts.

---

## 1. High-Level System Overview

```mermaid
flowchart LR
    subgraph Tools["Python Generation CLI (tools/)"]
        D["discover.py"] --> DEF["tools/definitions/*.yaml"]
        DEF --> A["analyzer.py"]
        A --> WS["tools/workspace/{pages,sections,forms}"]
        WS --> GL["generate_locators.py"]
        WS --> GT["generate_tests.py"]
    end

    subgraph Java["Java E2E Core (src/main & src/test)"]
        LOC["locators.properties"]
        FEAT["features/*.feature"]
        URI["uris.properties"]
        CFG["config.properties"]
        RUN["RunCucumberTest + PicoContainer"]
        POM["BasicPOM + Capabilities"]
        WD["Selenium WebDriver"]

        LOC --> RUN
        FEAT --> RUN
        URI --> RUN
        CFG --> RUN
        RUN --> POM --> WD
    end

    subgraph Console["Web Console (console/)"]
        UI["Vue 3 + Vite UI (:5173)"]
        API["Express 5 API + SSE (:3001)"]
        UI <--> API
    end

    GL --> LOC
    GT --> FEAT
    API -->|"spawn mvn (shell: false)"| RUN
    API -->|"spawn run_tool.sh"| Tools
    RUN -->|"stdout [[SCREENSHOT:...]] + PNG"| API
```

---

## 2. Java Framework Design (`src/main/java/`)

The runtime framework is packaged cleanly under `src/main/java/me/hectoralvarez/automatedtests/framework/`, separated from example features and test runners in `src/test/`. This allows the core library to be reused directly or extended inside larger projects.

### 2.1 Scenario-Scoped Dependency Injection (`cucumber-picocontainer`) & JUnit 5 Parallelism

All mutable runtime state is scoped strictly to a single Cucumber scenario. There are **no static singletons or global `WebDriver` references**, enabling safe JUnit 5 native parallel execution (`cucumber-junit-platform-engine` + `junit-platform-suite` `@Suite` configured in `src/test/resources/junit-platform.properties`). `WebDriverFactory` handles local (`chrome`, `firefox`, `edge`, `safari`) and remote (`RemoteWebDriver` via `remote.url`) browser creation with thread-safe `WebDriverManager.setup()` caching.

```mermaid
graph TD
    H["Hooks"] --> TC["TestContext"]
    BS["BasicSteps"] --> TC
    NS["NavigationSteps"] --> TC

    TC --> CFG["Config (WebDriver + Settings)"]
    TC --> LM["LocatorsManager"]
    TC --> UM["URLManager"]
    TC --> MEM["Memory"]
    TC --> POM["BasicPOM"]

    UM --> CFG
    POM --> CFG
    POM --> LM
    POM --> UM
```

Each PicoContainer-managed class exposes **exactly one `public` constructor** so dependency wiring is unambiguous. Unit tests construct isolated instances via `private` constructors exposed through static factories (`Config.fromProperties(...)`, `LocatorsManager.fromProperties(...)`, `URLManager.fromProperties(...)`).

### 2.2 Capability-Composed Page Object Model (`BasicPOM`)

Instead of a monolithic base class, `BasicPOM` delegates browser interactions to six focused capability classes under `framework/pom/capabilities/`:

| Capability | Responsibility |
| :--- | :--- |
| `WaitCapabilities` | Configurable explicit `WebDriverWait` timeouts (`wait.extra_short` 1s to `wait.extra_long` 24s) for visibility, invisibility, clickability, and `document.readyState === "complete"`. |
| `FindCapabilities` | Resolves multi-strategy locators via `LocatorsManager.getBy(...)` (`css:`, `id:`, `name:`, `testid:`, `xpath:`, etc.), waits for visibility, and locates single elements, lists, or child elements relative to a parent `WebElement`. |
| `ClickCapabilities` | Waits for clickability with bounded stale-element retries (`RetryUtils.retryOnStale`), scroll-and-retry on `ElementClickInterceptedException`, and opt-in JavaScript click fallback (`click.js_fallback=true`). |
| `VisionCapabilities` | Checks actual visibility (`WebElement::isDisplayed` with stale-element handling), DOM presence (`isPresent`), and element counts. |
| `ScrollCapabilities` | Smoothly centers elements into the viewport via JavaScript and logs failures with SLF4J. |
| `KeyboardCapabilities` | Scrolls elements into view and sends keyboard input or delete keys with stale-element retry support. |

High-level element wrappers (`Button`, `Input` under `framework/pom/elements/`) and the Command pattern (`IAction`, `Action`, `OpenBrowserAction` under `framework/action/`) build cleanly on top of `BasicPOM` and `TestContext`.

### 2.3 Scenario Lifecycle & Screenshot Handling

```mermaid
sequenceDiagram
    participant C as Cucumber Runner
    participant H as Hooks
    participant TC as TestContext
    participant S as Steps / BasicPOM
    participant W as WebDriver

    C->>H: @Before setUpScenario(scenario)
    H->>TC: setScenario(scenario)
    C->>S: Execute Gherkin Step
    S->>W: Browser Interaction (lazy open on first use)
    C->>H: @AfterStep afterStep()
    alt screenshots.mode == EVERY_STEP and driver active
        H->>TC: takeScreenshot()
        TC->>W: getScreenshotAs(BYTES)
        TC-->>C: scenario.attach(png) + stdout [[SCREENSHOT:file]]
    end
    C->>H: @After tearDownScenario(scenario)
    alt screenshots.mode == ON_FAILURE and scenario.isFailed()
        H->>TC: takeScreenshot()
    end
    H->>W: finally -> closeBrowser() (driver.quit())
```

Key guarantees:
- **No zombie browsers**: `TestContext.takeScreenshot()` checks `config.isDriverActive()` first, so closing the browser mid-scenario will never cause `@AfterStep` or `@After` to spawn a new browser window.
- **Guaranteed teardown**: `Hooks.@After` always closes the browser in a `finally` block regardless of whether the scenario passed or failed.

### 2.4 Zero Compile-Time Test-Runner Lock-In

`framework/utils/Assert.java` raises standard Java `AssertionError` instances directly without depending on JUnit in `src/main/java/`. This keeps the main artifact independent of JUnit (`EPL-1.0`) and compatible with any Cucumber runner.

---

## 3. Cross-Subsystem Contracts

### 3.1 Java ↔ Web Console Streaming Protocol
1. `console/app.js` (started by `console/server.js`) invokes Maven using `spawn('mvn', args, { shell: false, detached: true })` with `-Dscreenshots.mode=every_step` (and optional JUnit 5 parallel flags when enabled).
2. When `TestContext.takeScreenshot()` saves a PNG to `console/public/screenshots/<filename>`, it writes `[[SCREENSHOT:<filename>]]` to `stdout`.
3. `console/app.js` buffers `stdout` line-by-line, parses the marker, and emits SSE events:
   - `{ type: "stdout", content: "..." }`
   - `{ type: "stderr", content: "..." }`
   - `{ type: "screenshot", filename: "..." }`
   - `{ type: "summary", summary: { ... }, historyEntry: { ... } }` (parsed from `target/cucumber-reports/cucumber.json` on exit and persisted to `target/console-history.json`)
   - `{ type: "exit", code: 0 }`
4. The Vue 3 dashboard renders live screenshots from `/screenshots/<filename>`, updates exact per-scenario/per-step statuses and inline errors from `summary`, updates the **History** tab, and embeds the HTML report from `/reports/cucumber.html`.

### 3.2 Python Tools ↔ Java Test Resources
- All Python scripts (and the unified `framework-auto-tools` CLI in `tools/src/cli.py`) import paths from `tools/src/paths.py`, rooted relative to the repository (`PROJECT_ROOT`).
- Intermediate YAML artifacts stay isolated in `tools/workspace/` (gitignored).
- `generate_locators.py` scans `pages/`, `sections/`, and `forms/` and writes directly into `src/test/resources/locators/locators.properties`, preserving existing hand-tuned selectors.
- `generate_tests.py` writes `.feature` files (including form scenarios) into `src/test/resources/features/` or `src/test/resources/features/autogenerated/` (`--safe-dir`), optionally mapping URLs to `uris.properties` placeholders (`--use-placeholders`).
