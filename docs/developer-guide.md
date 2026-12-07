# Developer & Contributor Guide

A technical handbook for software engineers and SDETs extending **framework_auto**, integrating it as a reusable Maven test library, or contributing to the Java core, Python tools, and Vue 3 / Express 5 Web Console.

---

## 1. Repository & Module Boundaries

`framework_auto` cleanly separates reusable runtime code from example tests and tooling:

```text
src/main/java/me/hectoralvarez/automatedtests/framework/   ← Reusable GPL-3.0-or-later library (zero JUnit compile dep)
src/test/java/me/hectoralvarez/automatedtests/framework/   ← JUnit 5 @Suite RunCucumberTest + fast non-browser unit tests
src/test/java/me/hectoralvarez/automatedtests/demo/        ← Embedded LocalDemoServer + RunLocalDemoE2ETest (offline smoke)
src/test/resources/                                        ← config.properties, junit-platform.properties, locators, uris, features/, demo-site/
tools/                                                     ← Python HTML/SPA analyzer, locator & feature generation CLI (`pyproject.toml`)
console/                                                   ← Vue 3 + Vite 8 UI and hardened Express 5 SSE backend (`app.js`, `server.test.js`)
```

### Licensing Boundary (Important)
- All source files in this repository are licensed under **GNU GPLv3 or later (`GPL-3.0-or-later`)** and MUST carry the full FSF copyright header + `SPDX-License-Identifier: GPL-3.0-or-later`.
- `src/main/java` intentionally avoids any compile-scoped JUnit (`EPL-2.0`) dependency; framework assertions live in `framework/utils/Assert.java` and throw standard `java.lang.AssertionError`, while all JUnit 5 Jupiter / Platform Suite dependencies remain `<scope>test</scope>`.

---

## 2. Dependency Injection Contract (Cucumber PicoContainer)

Every Cucumber scenario gets a brand-new, isolated object graph instantiated by `cucumber-picocontainer`. There is **zero static mutable state** anywhere in `src/main/java/`.

### Wiring Graph

```text
Config()
LocatorsManager()
URLManager(Config)
Memory()
BasicPOM(Config, LocatorsManager, URLManager)
TestContext(Config, LocatorsManager, URLManager, Memory, BasicPOM)
  ├── Hooks(TestContext)
  ├── BasicSteps(TestContext)
  ├── NavigationSteps(TestContext)
  └── YourCustomSteps(TestContext, YourCustomPage)
```

### The Single Public Constructor Rule
> **Critical:** Never add a second `public` constructor to any PicoContainer-managed class (`Config`, `LocatorsManager`, `URLManager`, `Memory`, `BasicPOM`, `TestContext`, or custom Page Objects).

PicoContainer greedily selects the public constructor with the most satisfiable parameters. Because JDK types like `java.util.Properties` have public no-arg constructors, adding a public `Config(Properties)` constructor would cause PicoContainer to inject an **empty** `new Properties()` instead of calling `Config()`.

**Approved pattern for unit-testable constructors:**
```java
public class CustomService {
    private final Properties settings;

    // Sole public constructor — used by PicoContainer
    public CustomService() {
        this(ResourceLoader.loadProperties(
                System.getProperty("custom.file"),
                "custom.properties",
                "src/test/resources/custom.properties"));
    }

    // Private constructor + static factory for fast unit tests
    private CustomService(Properties settings) {
        this.settings = settings;
    }

    public static CustomService fromProperties(Properties settings) {
        return new CustomService(settings == null ? new Properties() : settings);
    }
}
```

---

## 3. Extending the Java E2E Framework

### 3.1 Creating Custom Page Objects

Extend `BasicPOM`, inject `TestContext`, and reuse the shared capability graph (`waiting()`, `find()`, `click()`, `vision()`, `scroll()`, `keyboard()`) along with stateless `Button`/`Input` wrappers:

```java
package com.example.pages;

import me.hectoralvarez.automatedtests.framework.context.TestContext;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;
import me.hectoralvarez.automatedtests.framework.pom.elements.Button;
import me.hectoralvarez.automatedtests.framework.pom.elements.Input;

public class BookingPage extends BasicPOM {

    private final Input nameInput;
    private final Input emailInput;
    private final Button submitButton;

    public BookingPage(TestContext context) {
        super(context.getConfig(), context.getLocators(), context.getUrls());
        this.nameInput = new Input(this, "NAME_INPUT");
        this.emailInput = new Input(this, "EMAIL_INPUT");
        this.submitButton = new Button(this, "SUBMIT_BOOKING_BUTTON");
    }

    public void fillGuestDetails(String name, String email) {
        nameInput.clear();
        nameInput.setValue(name);
        emailInput.clear();
        emailInput.setValue(email);
    }

    public void submit() {
        submitButton.click();
        waiting().forPageToLoad();
    }

    public boolean isConfirmationVisible() {
        return vision().isElementVisible("BOOKING_CONFIRMATION");
    }
}
```

**Design guidelines for Page Objects:**
- Never cache `WebElement` references in fields (prevents `StaleElementReferenceException`).
- Always pass locator keys (never raw business strings) so `LocatorsManager` resolves them from `locators.properties`.
- Use `switchToIframe(locator)` / `switchToDefaultContent()` and `changeWindow()` on `BasicPOM` rather than calling `config.getDriver()` directly.

### 3.2 Adding a New POM Capability

If you introduce a new cross-cutting browser capability (for example, `SelectCapabilities` or `CookieCapabilities`):

1. Create `src/main/java/me/hectoralvarez/automatedtests/framework/pom/capabilities/<Name>Capabilities.java`.
2. Accept shared capability dependencies (`WaitCapabilities`, `FindCapabilities`, `ScrollCapabilities`) in a primary constructor, and optionally provide a `(Config, LocatorsManager)` convenience constructor for standalone usage.
3. Instantiate it once inside `BasicPOM`'s constructor reusing the existing `this.wait`, `this.find`, and `this.scroll` fields (avoid creating duplicate `WaitCapabilities`/`FindCapabilities` instances).
4. Expose an accessor on `BasicPOM` (e.g., `public SelectCapabilities select()`).
5. Ensure boolean query methods (like `VisionCapabilities.isElementVisible`) catch `TimeoutException` / `NoSuchElementException` and return `false` cleanly instead of leaking unchecked lookup exceptions.

### 3.3 Composable Command Actions (`IAction` / `Action`)

Use `Action` when a business workflow requires ordered, validated prerequisites (for example, `OpenBrowserAction` → `LoginAction` → `CheckoutAction`):

```java
package com.example.actions;

import me.hectoralvarez.automatedtests.framework.action.Action;
import me.hectoralvarez.automatedtests.framework.action.actions.OpenBrowserAction;
import me.hectoralvarez.automatedtests.framework.context.TestContext;

public class LoginAction extends Action {

    private final String username;

    public LoginAction(TestContext context, String username) {
        super(context);
        this.username = username;
        addPrerequisite(new OpenBrowserAction(context));
    }

    @Override
    public void execute() {
        pom.navigateToPage("login");
        pom.keyboard().input("EMAIL_INPUT", username);
        pom.click().element("LOGIN_SUBMIT_BUTTON");
    }

    @Override
    public boolean validate() {
        return pom.vision().isElementVisible("USER_PROFILE_MENU");
    }
}
```

Calling `loginAction.executePrerequisites()` recursively executes each prerequisite and verifies `prerequisite.validate()`, throwing `IllegalStateException` immediately if any precondition fails.

### 3.4 Writing New Step Definitions

Inject `TestContext` (and any custom Page Objects — PicoContainer injects the same `TestContext` into all of them within a scenario!):

```java
package com.example.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import me.hectoralvarez.automatedtests.framework.context.TestContext;
import me.hectoralvarez.automatedtests.framework.utils.Assert;
import com.example.pages.BookingPage;

public class BookingSteps {

    private final TestContext context;
    private final BookingPage bookingPage;

    public BookingSteps(TestContext context, BookingPage bookingPage) {
        this.context = context;
        this.bookingPage = bookingPage;
    }

    @When("the user submits a booking for {string} with email {string}")
    public void submitBooking(String name, String email) {
        bookingPage.fillGuestDetails(name, email);
        bookingPage.submit();
        context.getMemory().remember("guest_email", email);
    }

    @Then("the user sees the booking confirmation")
    public void assertBookingConfirmation() {
        Assert.assertTrue("Booking confirmation should be visible",
                bookingPage.isConfirmationVisible());
    }
}
```

**Step definition standards:**
- Use clean Java `camelCase` method names (Cucumber binds by annotation expression, not method name).
- Keep step methods thin: delegate DOM logic to Page Objects and assertions to `framework/utils/Assert`.
- Log diagnostics with SLF4J (`LoggerFactory.getLogger(...)`); never call `e.printStackTrace()` or leave empty `catch` blocks.
- Never use `Thread.sleep()`. Use `WaitCapabilities` explicit waits (or `pom.waitFor(seconds)` only for intentional user pause steps).

### 3.5 Reusing `framework_auto` as a Maven Library

Because the core lives in `src/main/java` (with `slf4j-simple` marked `<optional>true</optional>` and sources + Javadoc jars attached on `package`), downstream Java projects can import it directly:

#### Option 1 — JitPack (Zero Auth)
```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.Hectronic</groupId>
    <artifactId>framework_auto</artifactId>
    <version>v1.0.0</version>
</dependency>
```

#### Option 2 — GitHub Packages (`me.hectoralvarez:framework-auto`)
```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/Hectronic/framework_auto</url>
    </repository>
</repositories>

<dependency>
    <groupId>me.hectoralvarez</groupId>
    <artifactId>framework-auto</artifactId>
    <version>1.0.0</version>
</dependency>
```
Configure a GitHub personal access token with `read:packages` in `~/.m2/settings.xml` under `<server><id>github</id>...</server>`.

#### Option 3 — Publishing Releases (GitHub Packages + JitPack + Optional Maven Central)
Publishing a GitHub Release (`vX.Y.Z`) automatically triggers `.github/workflows/release.yml`:
1. **`publish-github-packages`**: Runs `mvn -B clean deploy` to publish `.jar`, `-sources.jar`, and `-javadoc.jar` to GitHub Packages using `GITHUB_TOKEN`.
2. **`warm-jitpack`**: Requests JitPack to pre-build `com.github.Hectronic:framework_auto:vX.Y.Z` using `jitpack.yml` (`openjdk17`).
3. **`publish-maven-central` (optional)**: Activates automatically via `-Pcentral` (`maven-gpg-plugin` + `central-publishing-maven-plugin`) once repository secrets `CENTRAL_USERNAME`, `CENTRAL_PASSWORD`, `GPG_PRIVATE_KEY`, and `GPG_PASSPHRASE` are configured in GitHub Settings after verifying the `me.hectoralvarez` namespace on `central.sonatype.com`.

#### Downstream Project Setup
1. Provide project-specific `src/test/resources/config.properties`, `locators/locators.properties`, `url/uris.properties`, and `features/*.feature`.
2. Point the downstream Cucumber runner's `glue` at both `me.hectoralvarez.automatedtests.framework.step_definitions` and your own step package.

---

## 4. Java Testing & Strict Javadoc Verification

### Unit Test Standards
All non-browser unit tests live in `src/test/java/me/hectoralvarez/automatedtests/framework/` and execute automatically on `mvn test` using **JUnit 5 Jupiter** (`RunCucumberTest` and `RunLocalDemoE2ETest` are excluded from default `mvn test` and invoked via `-Dtest=...`).

> **Surefire + JUnit 5 `@Suite` Note:** `pom.xml` sets `<excludejunit5engines>cucumber</excludejunit5engines>` on `maven-surefire-plugin` and uses `@SelectClasspathResource("features")` on `RunCucumberTest` so passing `-Dcucumber.features=...` runs the targeted feature **once** inside the suite rather than twice.

When modifying configuration, utilities, actions, or context logic:
- Use static test factories (`Config.fromProperties(...)`, `LocatorsManager.fromProperties(...)`, `URLManager.fromProperties(...)`) so tests run offline in milliseconds with zero browser startup.
- Clean up any `System.setProperty(...)` overrides inside a `finally` block (see `ConfigTest.java`).
- Use `RetryUtils.retryOnStale(...)` when adding DOM interactions susceptible to transient `StaleElementReferenceException`.

### Verification Commands
```bash
# 1. Compile and run all Java unit tests
mvn clean test

# 2. Verify every Gherkin step binds to Java step definitions without launching a browser
mvn test -Dtest=RunCucumberTest -Dcucumber.execution.dry-run=true

# 3. Run the self-contained local demo E2E suite in parallel headless Chrome
mvn test -Dtest=RunLocalDemoE2ETest -Dbrowser=chrome -Dheadless=true \
  -Dcucumber.execution.parallel.enabled=true \
  -Dcucumber.execution.parallel.config.fixed.parallelism=3

# 4. Validate strict Javadoc across src/main/java (0 errors, 0 warnings)
CP=$(mvn -B -q dependency:build-classpath -Dmdep.outputFile=/dev/stdout)
javadoc -d target/site/apidocs -Xdoclint:all -Werror -quiet \
  -encoding UTF-8 -charset UTF-8 -classpath "$CP" \
  $(find src/main/java -name '*.java')
```

---

## 5. Extending the Python Generation Tools (`tools/`)

### Module Structure
- `tools/pyproject.toml`: PEP 621 package metadata exporting the `framework-auto-tools` CLI (`tools/src/cli.py`).
- `tools/src/paths.py`: Single source of truth for all repository-relative paths (`PROJECT_ROOT`, `TOOLS_DIR`, `DEFINITIONS_DIR`, `WORKSPACE_DIR`, `PAGES_DIR`, `SECTIONS_DIR`, `FORMS_DIR`, `LOCATORS_FILE`, `URIS_FILE`, `FEATURES_DIR`, `AUTOGENERATED_FEATURES_DIR`).
- `tools/src/element_utils.py`: DOM traversal predicates (`IDENTIFIABLE_ATTRS = ("data-test-id", "id", "name")`).
- `tools/src/element_processor.py`: Flat and hierarchical extraction routines.
- `tools/src/classes/`: Domain models (`DefinitionFile`, `PageElement`, `PageFile`, `SectionFile`, `FormFile`, `Feature`, `Scenario`).
- CLI entrypoints: `analyzer.py` (with optional `--render`), `generate_locators.py` (scans `pages/`, `sections/`, `forms/`), `generate_tests.py` (supports forms, `--use-placeholders`, `--safe-dir`, `--dry-run`), `discover.py`, and unified `src/cli.py`.

### Engineering Rules for `tools/`
- **CWD independence**: Never hardcode relative paths like `'../src/...'`. Always import paths from `src/paths.py` and allow overriding them via CLI flags / function parameters for isolated unit tests.
- **Keep generated artifacts out of Git**: Write intermediate YAML and logs exclusively inside `tools/workspace/` (gitignored).
- **Code style**: PEP 8 with 4-space indentation, English docstrings, no mutable default arguments (`None` instead of `{}`/`[]`), and explicit HTTP timeouts (`timeout=30`) on `requests.get`.
- **Tests**: Add unit tests in `tools/src/*_test.py` or `tools/src/classes/*_test.py` (using `tempfile.TemporaryDirectory()` for filesystem tests) and verify with:
  ```bash
  bash tools/run_tests.sh
  ```

---

## 6. Extending the Web Console (`console/`)

### Architecture & Security Invariants (`console/app.js` & `console/server.js`)
The Express 5 backend is split into a testable app factory (`console/app.js`, tested by `console/server.test.js` via Node's built-in `node:test`) and a thin HTTP launcher (`console/server.js`), bridging the Vue 3 UI (`src/components/TestDashboard.vue`, `ToolsView.vue`) to local Maven and Python subprocesses.

**Mandatory security rules:**
1. **Never use `child_process.exec` or shell string concatenation.** Always use `spawn(command, argsArray, { cwd: projectRoot, shell: false })`.
2. **Validate every user-supplied input strictly:**
   - `browser` against `ALLOWED_BROWSERS` (`chrome`, `firefox`, `edge`, `safari`)
   - `device` against `ALLOWED_DEVICES`
   - `feature` confined inside `featuresDir` via `path.resolve` + prefix check (`resolveFeatureRelativePath`)
   - `tags` against `/^@[A-Za-z0-9_-]{1,64}$/` (`validateTag`)
   - `page` against `/^[A-Za-z0-9_-]{1,64}$/` (`validatePageName`)
   - `url` parsed via `new URL()` allowing only `http:` / `https:` (`validateHttpUrl`)
   - `scenario` regex-escaped via `escapeRegex(...)`
3. **Clean process teardown**: Spawn Maven with `detached: true` on POSIX and kill the full process group (`process.kill(-child.pid, 'SIGTERM')`) on `/api/stop` and SSE disconnect (`req.on('close', ...)`) so browser child processes never leak.

### Java ↔ Console Streaming Contract
- `app.js` always passes `-Dscreenshots.mode=every_step` to Maven and clears old PNGs in `console/public/screenshots/` before each run.
- `TestContext.takeScreenshot()` writes PNGs to `config.getScreenshotsDir()` and prints `[[SCREENSHOT:<filename>]]` to `stdout`.
- `app.js` line-buffers `stdout`, emits `{ type: 'screenshot', filename }` over SSE, parses `target/cucumber-reports/cucumber.json` into `{ type: 'summary', summary, historyEntry }` on completion, persists run history in `target/console-history.json`, and serves static assets on `/screenshots` and `/reports` (proxied by `console/vite.config.js` in dev mode).
- `TestDashboard.vue` accumulates SSE chunks in `sseBuffer` before splitting on `\n\n` so fragmented network chunks never drop JSON events.

### Console Verification Commands
```bash
cd console
npm ci
node --check app.js && node --check server.js
npm test
npm run build
```

---

## 7. CI/CD Integration Patterns

The repository ships with `.github/workflows/ci.yml`, which runs four parallel jobs on every push and pull request:
1. **`java-framework`**: `mvn -B test`, Cucumber step-binding `dry-run`, and strict `javadoc -Xdoclint:all -Werror`.
2. **`e2e-local-demo`**: `mvn -B test -Dtest=RunLocalDemoE2ETest` running real parallel headless Chrome scenarios against the embedded `LocalDemoServer`.
3. **`python-tools`**: `bash tools/run_tests.sh`.
4. **`web-console`**: `npm ci`, syntax checks (`app.js` + `server.js`), `npm test`, and `npm run build`.

### Running Headless E2E Suites in CI (Example Workflow)
To add a scheduled or manual E2E browser job in GitHub Actions (against your target staging URL):

```yaml
  e2e-smoke:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'
      - name: Run headless Chrome smoke suite
        run: |
          mvn -B test -Dtest=RunCucumberTest \
            -Dbrowser=chrome \
            -Dheadless=true \
            -Durl="${{ vars.TARGET_URL }}" \
            -Dcucumber.filter.tags="@smoke" \
            -Preport
      - name: Upload Cucumber HTML reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: cucumber-reports
          path: |
            target/cucumber-reports/
            reports/html-reports/
```

---

## 8. Pre-PR Engineering Checklist

Before opening a pull request:
- [ ] All new/modified source files include the full FSF **GNU GPLv3 or later** copyright header + `SPDX-License-Identifier: GPL-3.0-or-later`.
- [ ] No static mutable state introduced in `src/main/java/`, and every PicoContainer class has **one** public constructor.
- [ ] All public Java classes and methods have complete, warning-free Javadoc (`javadoc -Xdoclint:all -Werror`).
- [ ] `mvn test`, `RunCucumberTest` dry-run, and `RunLocalDemoE2ETest` pass.
- [ ] `bash tools/run_tests.sh` passes.
- [ ] `cd console && node --check app.js && node --check server.js && npm test && npm run build` passes.
- [ ] No runtime logs, screenshots, `tools/workspace/`, binaries, or secrets are staged.
