# framework_auto Web Console

Browser-based dashboard built with **Vue 3**, **Vite**, and **Express 5** for running Cucumber tests and invoking the Python generation tools in `framework_auto`.

## Features

- **Feature & Scenario Explorer**: Parses `src/test/resources/features/**/*.feature` with live search, clickable tag filter pills, and **Run Tags** execution.
- **Live Test Execution (SSE) & Parallelism**: Runs `mvn test -Dtest=RunCucumberTest` across Chrome, Firefox, Edge, or Safari with optional JUnit 5 parallel workers (`2–8`), real-time log streaming, and clean process-tree cancellation (`POST /api/stop`).
- **Exact Cucumber JSON Status & Run History**: Parses `target/cucumber-reports/cucumber.json` (`GET /api/report-summary` + SSE `summary` event) for accurate per-step pass/fail/skip badges, durations, and inline error diagnostics, while persisting run history (`GET /api/history`).
- **Live Screenshots & Reports**: Streams step screenshots (`-Dscreenshots.mode=every_step`) into the viewer and embeds the generated Cucumber HTML report at `/reports/cucumber.html`.
- **Automation Tools UI**: Triggers `tools/analyzer.py` (`--render`), `tools/generate_locators.py`, and `tools/generate_tests.py` (`--use-placeholders`, `--safe-dir`) through `tools/run_tool.sh`.

## Usage

```bash
cd console
npm install
npm start
```

- Frontend (Vite dev server): `http://localhost:5173`
- Backend API (Express): `http://localhost:3001` (override with `PORT=<port>`)

## Tests & Production Build

```bash
cd console
node --check app.js && node --check server.js
npm test
npm run build
```
