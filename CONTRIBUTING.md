# Contributing to framework_auto

Thank you for your interest in contributing to `framework_auto`!

## Development Setup

1. Fork the repository and create a branch from `main`:
   ```bash
   git checkout -b feature/short-description
   ```
2. Verify your local environment runs all non-browser checks cleanly:
   ```bash
   # Java unit tests + Cucumber step-binding dry-run
   mvn test
   mvn test -Dtest=RunCucumberTest -Dcucumber.execution.dry-run=true

   # Python tools unit tests
   bash tools/run_tests.sh

   # Web console syntax check & production build
   cd console && npm ci && node --check server.js && npm run build
   ```

## Coding & Testing Guidelines

### Java (`src/main/java` & `src/test/java`)
- Keep all runtime framework code inside `src/main/java/` and tests/examples inside `src/test/`.
- **No static mutable state**: share per-scenario state exclusively through `TestContext` (injected by Cucumber PicoContainer).
- **No `Thread.sleep()`**: use explicit Selenium waits in `WaitCapabilities` (or `Actions.pause()` only for intentional user wait steps).
- **No empty `catch` blocks**: handle specific exceptions (`WebDriverException`, `IOException`, etc.) and log via SLF4J.
- Add JUnit tests for any new configuration, utility, or pure framework logic.

### Gherkin (`.feature`)
- Write steps in English, third person, referring to the actor as `"the user"`.
- Reuse existing steps from `BasicSteps` and `NavigationSteps` before adding new ones.
- Declare all XPath selectors in `src/test/resources/locators/locators.properties`, prioritizing `data-test-id` > `id` > `name`.
- Avoid adding `Scenario: Close browser` to new features — `Hooks.@After` automatically tears down the browser after each scenario.

### Python (`tools/`)
- Use centralized repository-relative paths from `tools/src/paths.py` so scripts work from any working directory.
- Add unit tests (`*_test.py`) for new modules and bug fixes, and verify with `bash tools/run_tests.sh`.

### Web Console (`console/`)
- Never pass user-supplied request parameters through shell string interpolation (`exec`). Always use `spawn` with `shell: false` and strict input validation.
- Keep `npm run build` passing cleanly before submitting a PR.

## Licensing

By contributing to `framework_auto`, you agree that your contributions will be licensed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**. Include the standard SPDX header in new source files:

```text
SPDX-License-Identifier: GPL-3.0-or-later
```
