# Python Tools & Web Console

**framework_auto** ships with two productivity companions on top of the Java E2E engine: a **Python code-generation pipeline** (`tools/`) and an interactive **Vue 3 + Express 5 Web Console** (`console/`).

---

## 1. Python Generation Pipeline (`tools/`)

The Python tools inspect HTML pages, extract identifiable UI elements, keep `locators.properties` up to date, and scaffold runnable Cucumber `.feature` files.

### Workflow

```mermaid
flowchart LR
    A["1. Page Definition\ntools/definitions/<page>_definition.yaml"] --> B["2. analyzer.py\nFetch HTML + Extract Elements"]
    B --> C["tools/workspace/\npages/ · sections/ · forms/"]
    C --> D["3. generate_locators.py\nAppend XPaths"]
    C --> E["4. generate_tests.py\nBuild Gherkin Scenarios"]
    D --> F["src/test/resources/locators/locators.properties"]
    E --> G["src/test/resources/features/<page>.feature"]
```

### Page Definition Schema

Create a definition file at `tools/definitions/<page>_definition.yaml` (or let `analyzer.py --url` create one automatically):

```yaml
page_name: home
url: https://example.com
sections:
  navigation: main-navbar
  footer: main-footer
ignore:
  - cookie-banner
  - temporary-promo
```

- `sections`: Maps a logical section name to an HTML element identified by `data-test-id`, `id`, or `name`. Extracted elements are grouped into reusable section YAMLs under `tools/workspace/sections/`.
- `ignore`: Element keys excluded from generated scenarios.

### CLI Commands

All commands can be run from the repository root using `tools/run_tool.sh` (which manages `tools/.venv` and caches dependency installation by `requirements.txt` SHA-256):

```bash
# Optional: crawl links recursively to scaffold definitions
bash tools/run_tool.sh tools/discover.py home https://example.com

# 1. Analyze a single page (add --render for JS-rendered SPAs)
bash tools/run_tool.sh tools/analyzer.py home --url https://example.com

# 2. Update src/test/resources/locators/locators.properties (scans pages/, sections/, and forms/)
bash tools/run_tool.sh tools/generate_locators.py

# 3. Generate Cucumber feature (supports --use-placeholders, --safe-dir, and --dry-run)
bash tools/run_tool.sh tools/generate_tests.py home --use-placeholders --safe-dir

# Alternative: unified CLI entrypoint (also installable via `pip install -e tools/` as `framework-auto-tools`)
bash tools/run_tool.sh tools/src/cli.py analyze home --url https://example.com
bash tools/run_tool.sh tools/src/cli.py locators
bash tools/run_tool.sh tools/src/cli.py generate home --use-placeholders --safe-dir
```

Batch helpers and tests:

```bash
# Analyze every definition in tools/definitions/
bash tools/run_analysis.sh

# Generate features for every definition
bash tools/run_generate_test.sh

# Run the Python unit & pipeline test suite
bash tools/run_tests.sh
```

> **Note:** `analyzer.py` defaults to fast static HTML fetching with `requests` + `BeautifulSoup`. Pass `--render` to render client-side JavaScript SPAs via Playwright or Selenium (install optional extras with `pip install -e "tools/[spa]"`).

---

## 2. Web Console (`console/`)

The Web Console provides a local browser UI for exploring features, running tests with live step feedback and screenshots, inspecting Cucumber reports, and invoking the Python generators.

### Starting the Console

```bash
cd console
npm install
npm start
```

- **UI (Vite dev server)**: `http://localhost:5173`
- **API & SSE backend (Express 5)**: `http://localhost:3001` (configurable via `PORT`)

### Views

1. **Test Dashboard (`TestDashboard.vue`)**:
   - Lists all `.feature` files discovered in `src/test/resources/features/` with live **search**, clickable **tag filter pills**, and **Run Tags** execution.
   - Allows running a full feature, selected tags, or an individual scenario with configurable browser (`chrome`/`firefox`/`edge`/`safari`), device viewport (all 5 presets), headless toggle, and JUnit 5 **parallel execution** (`2–8` workers).
   - Streams live Maven output via SSE, displays real-time step screenshots (`-Dscreenshots.mode=every_step`), updates exact per-scenario/per-step statuses, durations, and inline error stack traces from parsed `cucumber.json`, tracks recent runs in the **History** tab, and embeds the Cucumber HTML report (`/reports/cucumber.html`).
   - Supports cancelling an active run (`Stop`) by terminating the entire Maven/WebDriver process tree.
2. **Automation Tools (`ToolsView.vue`)**:
   - Step-by-step UI wrapping `analyzer.py` (with `--render` toggle), `generate_locators.py`, and `generate_tests.py` (with `--use-placeholders` and `--safe-dir` toggles), showing analyzed pages in `tools/workspace/pages/` and whether a matching `.feature` exists.

### REST & SSE Endpoints (`console/app.js` / `console/server.js`)

| Method & Endpoint | Description |
| :--- | :--- |
| `GET /api/features` | Parses `src/test/resources/features/**/*.feature` and returns feature/scenario/step metadata. |
| `GET /api/report-summary` | Parses `target/cucumber-reports/cucumber.json` into exact per-scenario and per-step statuses/errors. |
| `GET /api/history` | Returns the recent execution history persisted in `target/console-history.json`. |
| `POST /api/run` | Spawns Maven (`shell: false`) with validated parameters and streams `stdout`, `stderr`, `screenshot`, `summary`, and `exit` SSE events. |
| `POST /api/stop` | Terminates the active Maven process group (`SIGTERM`). |
| `GET /api/tools/status` | Reports analyzed YAML pages, matching `.feature` files, and locator catalog presence. |
| `POST /api/tools/analyze` | Runs `tools/analyzer.py` for a validated page name, optional HTTP(S) URL, and optional `--render`. |
| `POST /api/tools/generate-locators` | Runs `tools/generate_locators.py`. |
| `POST /api/tools/generate-tests` | Runs `tools/generate_tests.py` with optional `--use-placeholders` and `--safe-dir`. |
| `GET /reports/*` | Serves generated reports from `target/cucumber-reports/`. |
| `GET /screenshots/*` | Serves live run screenshots from `console/public/screenshots/`. |

### Security Model & Automated Tests

`console/app.js` is intended for local/trusted developer environments and hardens all subprocess calls:
- Uses `child_process.spawn(..., { shell: false })` exclusively (never `exec` or shell string concatenation).
- Enforces strict allowlists for `browser` and `device`, confines `.feature` paths inside `src/test/resources/features/`, validates tags (`/^@[A-Za-z0-9_-]{1,64}$/`), validates page names against `/^[A-Za-z0-9_-]{1,64}$/`, validates URLs with `new URL()` (`http:`/`https:` only), and regex-escapes scenario names.
- Verified by Node's built-in test runner (`cd console && npm test` running `console/server.test.js`).
