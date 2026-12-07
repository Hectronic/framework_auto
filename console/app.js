/*
 * framework_auto - E2E Web Test Automation Framework
 * Copyright (C) 2026 Hector Alvarez
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
import express from 'express';
import cors from 'cors';
import { glob } from 'glob';
import { spawn } from 'child_process';
import path from 'path';
import fs from 'fs';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

export const ALLOWED_BROWSERS = new Set(['chrome', 'firefox', 'edge', 'safari']);
export const ALLOWED_DEVICES = new Set([
    'desktop',
    'mobile',
    'mobile_landscape',
    'tablet',
    'tablet_landscape'
]);
const PAGE_NAME_PATTERN = /^[A-Za-z0-9_-]{1,64}$/;
const TAG_PATTERN = /^@[A-Za-z0-9_-]{1,64}$/;
const MAX_HISTORY_ENTRIES = 30;

/** Escapes regular-expression metacharacters for exact Cucumber scenario-name filtering. */
export function escapeRegex(value) {
    return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/** Confines a requested .feature path strictly inside featuresDir and returns its repo-relative path. */
export function resolveFeatureRelativePath(feature, featuresDir, projectRoot) {
    if (typeof feature !== 'string' || !feature.endsWith('.feature')) {
        return null;
    }
    const normalizedRoot = path.resolve(featuresDir);
    const resolved = path.resolve(normalizedRoot, feature);
    if (!resolved.startsWith(normalizedRoot + path.sep) || !fs.existsSync(resolved)) {
        return null;
    }
    return path.relative(projectRoot, resolved).split(path.sep).join('/');
}

/** Validates logical page names before passing them to Python CLI tools. */
export function validatePageName(page) {
    return typeof page === 'string' && PAGE_NAME_PATTERN.test(page);
}

/** Validates that a supplied URL uses the http or https scheme. */
export function validateHttpUrl(value) {
    if (typeof value !== 'string') return false;
    try {
        const parsed = new URL(value);
        return parsed.protocol === 'http:' || parsed.protocol === 'https:';
    } catch {
        return false;
    }
}

/** Validates a Cucumber tag expression token (e.g., @smoke). */
export function validateTag(tag) {
    return typeof tag === 'string' && TAG_PATTERN.test(tag);
}

/**
 * Parses Cucumber's JSON report into an exact per-scenario and per-step status summary.
 */
export function parseCucumberReport(reportPath) {
    if (!fs.existsSync(reportPath)) {
        return {
            available: false,
            totalScenarios: 0,
            passedScenarios: 0,
            failedScenarios: 0,
            skippedScenarios: 0,
            scenarios: {}
        };
    }

    const raw = fs.readFileSync(reportPath, 'utf-8').trim();
    if (!raw) {
        return {
            available: false,
            totalScenarios: 0,
            passedScenarios: 0,
            failedScenarios: 0,
            skippedScenarios: 0,
            scenarios: {}
        };
    }

    const features = JSON.parse(raw);
    const scenarios = {};
    let totalScenarios = 0;
    let passedScenarios = 0;
    let failedScenarios = 0;
    let skippedScenarios = 0;

    for (const feature of Array.isArray(features) ? features : []) {
        for (const element of feature.elements || []) {
            if (element.type !== 'scenario') continue;

            const steps = (element.steps || []).map((step) => {
                const status = step.result?.status || 'skipped';
                const durationMs = Math.round((step.result?.duration || 0) / 1_000_000);
                return {
                    keyword: (step.keyword || '').trim(),
                    name: step.name || '',
                    status,
                    durationMs,
                    errorMessage: step.result?.error_message || null
                };
            });

            let status = 'passed';
            if (steps.some((s) => s.status === 'failed' || s.status === 'undefined' || s.status === 'ambiguous')) {
                status = 'failed';
                failedScenarios += 1;
            } else if (steps.length === 0 || steps.some((s) => s.status === 'skipped' || s.status === 'pending')) {
                status = 'skipped';
                skippedScenarios += 1;
            } else {
                passedScenarios += 1;
            }
            totalScenarios += 1;

            scenarios[element.name] = {
                name: element.name,
                featureName: feature.name || '',
                status,
                steps
            };
        }
    }

    return {
        available: true,
        totalScenarios,
        passedScenarios,
        failedScenarios,
        skippedScenarios,
        scenarios
    };
}

/**
 * Creates the Express 5 console application with configurable paths for testability.
 */
export function createApp(options = {}) {
    const projectRoot = options.projectRoot || path.resolve(__dirname, '..');
    const featuresDir = options.featuresDir || path.join(projectRoot, 'src/test/resources/features');
    const reportsDir = options.reportsDir || path.join(projectRoot, 'target/cucumber-reports');
    const screenshotsDir = options.screenshotsDir || path.join(__dirname, 'public/screenshots');
    const toolsPagesDir = options.toolsPagesDir || path.join(projectRoot, 'tools/workspace/pages');
    const locatorsFile = options.locatorsFile || path.join(projectRoot, 'src/test/resources/locators/locators.properties');
    const historyFile = options.historyFile || path.join(projectRoot, 'target/console-history.json');
    const reportJsonFile = path.join(reportsDir, 'cucumber.json');

    const app = express();
    let activeProcess = null;

    app.use(cors());
    app.use(express.json());
    app.use('/reports', express.static(reportsDir));
    app.use('/screenshots', express.static(screenshotsDir));

    function loadHistory() {
        try {
            if (!fs.existsSync(historyFile)) return [];
            const data = JSON.parse(fs.readFileSync(historyFile, 'utf-8'));
            return Array.isArray(data) ? data : [];
        } catch {
            return [];
        }
    }

    function appendHistory(entry) {
        const entries = loadHistory();
        entries.unshift(entry);
        const trimmed = entries.slice(0, MAX_HISTORY_ENTRIES);
        try {
            fs.mkdirSync(path.dirname(historyFile), { recursive: true });
            fs.writeFileSync(historyFile, JSON.stringify(trimmed, null, 2), 'utf-8');
        } catch {
            // Ignore non-fatal history persistence failures.
        }
        return trimmed;
    }

    function clearPreviousScreenshots() {
        if (!fs.existsSync(screenshotsDir)) {
            return;
        }
        for (const file of fs.readdirSync(screenshotsDir)) {
            if (file.endsWith('.png')) {
                try {
                    fs.unlinkSync(path.join(screenshotsDir, file));
                } catch {
                    // Ignore transient file cleanup errors.
                }
            }
        }
    }

    function terminateProcessTree(child) {
        if (!child || child.killed) {
            return;
        }
        try {
            if (process.platform !== 'win32' && child.pid) {
                process.kill(-child.pid, 'SIGTERM');
            } else {
                child.kill('SIGTERM');
            }
        } catch {
            try {
                child.kill('SIGTERM');
            } catch {
                // Process already exited.
            }
        }
    }

    // Discover Cucumber features, tags, scenarios, and steps
    app.get('/api/features', async (req, res) => {
        try {
            if (!fs.existsSync(featuresDir)) {
                return res.json([]);
            }
            const files = await glob('**/*.feature', { cwd: featuresDir });
            const features = [];

            for (const file of files.sort()) {
                const content = fs.readFileSync(path.join(featuresDir, file), 'utf-8');
                const tags = new Set();
                const scenarios = [];
                let featureName = file;
                let currentScenario = null;

                for (const line of content.split('\n')) {
                    const trimmed = line.trim();
                    if (trimmed.startsWith('@')) {
                        trimmed.split(/\s+/).forEach((tag) => tags.add(tag));
                    } else if (trimmed.startsWith('Feature:')) {
                        featureName = trimmed.substring(8).trim();
                    } else if (trimmed.startsWith('Scenario:') || trimmed.startsWith('Scenario Outline:')) {
                        if (currentScenario) {
                            scenarios.push(currentScenario);
                        }
                        const prefixLen = trimmed.startsWith('Scenario Outline:') ? 17 : 9;
                        currentScenario = {
                            name: trimmed.substring(prefixLen).trim(),
                            steps: []
                        };
                    } else if (currentScenario && (
                        trimmed.startsWith('Given ') ||
                        trimmed.startsWith('When ') ||
                        trimmed.startsWith('Then ') ||
                        trimmed.startsWith('And ') ||
                        trimmed.startsWith('But ')
                    )) {
                        currentScenario.steps.push(trimmed);
                    }
                }
                if (currentScenario) {
                    scenarios.push(currentScenario);
                }

                features.push({
                    file,
                    name: featureName,
                    tags: Array.from(tags),
                    scenarios
                });
            }

            res.json(features);
        } catch (error) {
            console.error(error);
            res.status(500).json({ error: 'Failed to list features' });
        }
    });

    // Latest structured Cucumber JSON summary
    app.get('/api/report-summary', (req, res) => {
        try {
            res.json(parseCucumberReport(reportJsonFile));
        } catch (error) {
            res.status(500).json({ error: `Failed to parse Cucumber report: ${error.message}` });
        }
    });

    // Execution history
    app.get('/api/history', (req, res) => {
        res.json(loadHistory());
    });

    // Run Cucumber tests and stream stdout/stderr, screenshots, and final JSON summary via SSE
    app.post('/api/run', (req, res) => {
        if (activeProcess) {
            return res.status(409).json({ error: 'Test execution already in progress' });
        }

        const { tags, feature, scenario, config } = req.body || {};
        const args = ['test', '-Dtest=RunCucumberTest', '-Dscreenshots.mode=every_step'];

        const browser = config?.browser ?? 'chrome';
        if (!ALLOWED_BROWSERS.has(browser)) {
            return res.status(400).json({ error: `Unsupported browser: ${browser}` });
        }
        args.push(`-Dbrowser=${browser}`);

        const device = config?.device ?? 'desktop';
        if (!ALLOWED_DEVICES.has(device)) {
            return res.status(400).json({ error: `Unsupported device: ${device}` });
        }
        args.push(`-Ddevice=${device}`);

        const headless = config?.headless !== undefined ? Boolean(config.headless) : true;
        args.push(`-Dheadless=${headless}`);

        if (config?.parallel) {
            const threads = Math.min(8, Math.max(1, Number(config.parallelism) || 2));
            args.push('-Dcucumber.execution.parallel.enabled=true');
            args.push('-Dcucumber.execution.parallel.config.strategy=fixed');
            args.push(`-Dcucumber.execution.parallel.config.fixed.parallelism=${threads}`);
        }

        if (feature) {
            const safeFeaturePath = resolveFeatureRelativePath(feature, featuresDir, projectRoot);
            if (!safeFeaturePath) {
                return res.status(400).json({ error: 'Invalid feature path' });
            }
            args.push(`-Dcucumber.features=${safeFeaturePath}`);
        }

        if (scenario) {
            if (typeof scenario !== 'string' || scenario.length > 256) {
                return res.status(400).json({ error: 'Invalid scenario name' });
            }
            args.push(`-Dcucumber.filter.name=^${escapeRegex(scenario)}$`);
        } else if (Array.isArray(tags) && tags.length > 0) {
            if (!tags.every(validateTag)) {
                return res.status(400).json({ error: 'Invalid tag filter' });
            }
            args.push(`-Dcucumber.filter.tags=${tags.join(' or ')}`);
        }

        clearPreviousScreenshots();
        const startedAt = Date.now();
        const targetLabel = scenario
            ? `${feature || 'suite'} :: ${scenario}`
            : feature
                ? feature
                : Array.isArray(tags) && tags.length > 0
                    ? tags.join(', ')
                    : 'All features';

        console.log(`Executing: mvn ${args.join(' ')}`);

        const child = spawn('mvn', args, {
            cwd: projectRoot,
            shell: false,
            detached: process.platform !== 'win32'
        });
        activeProcess = child;

        res.setHeader('Content-Type', 'text/event-stream');
        res.setHeader('Cache-Control', 'no-cache');
        res.setHeader('Connection', 'keep-alive');

        let stdoutBuffer = '';

        const emitEvent = (payload) => {
            if (!res.writableEnded) {
                res.write(`data: ${JSON.stringify(payload)}\n\n`);
            }
        };

        const processStdoutLines = (chunk) => {
            stdoutBuffer += chunk.toString();
            const lines = stdoutBuffer.split('\n');
            stdoutBuffer = lines.pop() ?? '';

            for (const line of lines) {
                const screenshotMatch = line.match(/\[\[SCREENSHOT:([A-Za-z0-9._-]+)\]\]/);
                if (screenshotMatch) {
                    emitEvent({ type: 'screenshot', filename: screenshotMatch[1] });
                }
                emitEvent({ type: 'stdout', content: line });
            }
        };

        child.stdout.on('data', processStdoutLines);
        child.stderr.on('data', (data) => {
            emitEvent({ type: 'stderr', content: data.toString() });
        });

        child.on('error', (err) => {
            if (activeProcess === child) {
                activeProcess = null;
            }
            emitEvent({ type: 'stderr', content: `Failed to start Maven: ${err.message}` });
            emitEvent({ type: 'exit', code: 1 });
            if (!res.writableEnded) {
                res.end();
            }
        });

        child.on('close', (code) => {
            if (stdoutBuffer) {
                emitEvent({ type: 'stdout', content: stdoutBuffer });
                stdoutBuffer = '';
            }
            if (activeProcess === child) {
                activeProcess = null;
            }

            let summary = null;
            try {
                summary = parseCucumberReport(reportJsonFile);
            } catch {
                summary = null;
            }

            const historyEntry = {
                id: `${startedAt}`,
                startedAt: new Date(startedAt).toISOString(),
                durationMs: Date.now() - startedAt,
                target: targetLabel,
                browser,
                device,
                headless,
                exitCode: code ?? 1,
                totalScenarios: summary?.totalScenarios ?? 0,
                passedScenarios: summary?.passedScenarios ?? 0,
                failedScenarios: summary?.failedScenarios ?? 0
            };
            appendHistory(historyEntry);

            emitEvent({ type: 'summary', summary, historyEntry });
            emitEvent({ type: 'exit', code: code ?? 1 });
            if (!res.writableEnded) {
                res.end();
            }
        });

        req.on('close', () => {
            if (activeProcess === child) {
                terminateProcessTree(child);
                activeProcess = null;
            }
        });
    });

    // Stop active Maven execution and its child browser processes
    app.post('/api/stop', (req, res) => {
        if (activeProcess) {
            const proc = activeProcess;
            activeProcess = null;
            terminateProcessTree(proc);
            res.json({ message: 'Process termination requested' });
        } else {
            res.status(400).json({ error: 'No active process' });
        }
    });

    // Python generation tools endpoints
    app.post('/api/tools/analyze', (req, res) => {
        const { page, url, render } = req.body || {};
        if (!validatePageName(page)) {
            return res.status(400).json({ error: 'Valid page name (alphanumeric, _, -) is required' });
        }

        const args = ['tools/run_tool.sh', 'tools/analyzer.py', page];
        if (url) {
            if (!validateHttpUrl(url)) {
                return res.status(400).json({ error: 'URL must be a valid http(s) URL' });
            }
            args.push('--url', url);
        }
        if (render) {
            args.push('--render');
        }

        executeTool('bash', args, res);
    });

    app.post('/api/tools/generate-tests', (req, res) => {
        const { page, usePlaceholders, safeDir } = req.body || {};
        if (!validatePageName(page)) {
            return res.status(400).json({ error: 'Valid page name (alphanumeric, _, -) is required' });
        }

        const args = ['tools/run_tool.sh', 'tools/generate_tests.py', page];
        if (usePlaceholders) args.push('--use-placeholders');
        if (safeDir) args.push('--safe-dir');

        executeTool('bash', args, res);
    });

    app.post('/api/tools/generate-locators', (req, res) => {
        executeTool('bash', ['tools/run_tool.sh', 'tools/generate_locators.py'], res);
    });

    app.get('/api/tools/status', async (req, res) => {
        try {
            let hasPages = false;
            let pages = [];
            if (fs.existsSync(toolsPagesDir)) {
                const files = await fs.promises.readdir(toolsPagesDir);
                const featureFiles = await glob('**/*.feature', { cwd: featuresDir }).catch(() => []);
                const featureNames = new Set(featureFiles.map((f) => path.basename(f)));

                pages = files
                    .filter((f) => (f.endsWith('.yaml') || f.endsWith('.yml')) && !f.endsWith('_hierarchical.yaml'))
                    .sort()
                    .map((f) => {
                        const name = path.parse(f).name;
                        return { name, hasFeature: featureNames.has(`${name}.feature`) };
                    });
                hasPages = pages.length > 0;
            }

            const hasLocators = fs.existsSync(locatorsFile);
            res.json({ hasPages, hasLocators, pages });
        } catch (error) {
            console.error(`Error checking tool status: ${error.message}`);
            res.status(500).json({ error: error.message });
        }
    });

    function executeTool(command, args, res) {
        const printable = `${command} ${args.join(' ')}`;
        console.log(`\n[TOOL] Executing: ${printable}\n`);

        const child = spawn(command, args, {
            cwd: projectRoot,
            shell: false
        });

        let stdout = '';
        let stderr = '';

        child.stdout.on('data', (chunk) => {
            stdout += chunk.toString();
        });
        child.stderr.on('data', (chunk) => {
            stderr += chunk.toString();
        });
        child.on('error', (error) => {
            res.status(500).json({ command: printable, error: error.message, stdout, stderr });
        });
        child.on('close', (code) => {
            if (code !== 0) {
                return res.status(500).json({
                    command: printable,
                    error: `Tool exited with code ${code}`,
                    stdout,
                    stderr
                });
            }
            res.json({ command: printable, stdout, stderr });
        });
    }

    return app;
}
