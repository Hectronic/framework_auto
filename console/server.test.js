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
import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

import {
    createApp,
    escapeRegex,
    parseCucumberReport,
    resolveFeatureRelativePath,
    validateHttpUrl,
    validatePageName,
    validateTag
} from './app.js';

describe('Console validation helpers', () => {
    it('validates safe page names and rejects injection payloads', () => {
        assert.equal(validatePageName('home_page-1'), true);
        assert.equal(validatePageName(''), false);
        assert.equal(validatePageName('../etc/passwd'), false);
        assert.equal(validatePageName('page; rm -rf /'), false);
        assert.equal(validatePageName('page$(whoami)'), false);
    });

    it('validates http(s) URLs and rejects unsafe schemes', () => {
        assert.equal(validateHttpUrl('https://example.com/pricing'), true);
        assert.equal(validateHttpUrl('http://127.0.0.1:8080'), true);
        assert.equal(validateHttpUrl('javascript:alert(1)'), false);
        assert.equal(validateHttpUrl('file:///etc/passwd'), false);
        assert.equal(validateHttpUrl('not a url'), false);
    });

    it('validates Cucumber tags and escapes scenario regex', () => {
        assert.equal(validateTag('@smoke'), true);
        assert.equal(validateTag('@ft-123_ok'), true);
        assert.equal(validateTag('smoke'), false);
        assert.equal(validateTag('@smoke; id'), false);
        assert.equal(escapeRegex('Price ($10.00) [USD]?'), 'Price \\(\\$10\\.00\\) \\[USD\\]\\?');
    });

    it('confines feature paths strictly inside featuresDir', () => {
        const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'fw-console-path-'));
        try {
            const featuresDir = path.join(tmp, 'src/test/resources/features');
            fs.mkdirSync(featuresDir, { recursive: true });
            fs.writeFileSync(path.join(featuresDir, 'login.feature'), 'Feature: Login\n');
            fs.writeFileSync(path.join(tmp, 'outside.feature'), 'Feature: Outside\n');

            assert.equal(
                resolveFeatureRelativePath('login.feature', featuresDir, tmp),
                'src/test/resources/features/login.feature'
            );
            assert.equal(resolveFeatureRelativePath('../../../../outside.feature', featuresDir, tmp), null);
            assert.equal(resolveFeatureRelativePath('missing.feature', featuresDir, tmp), null);
            assert.equal(resolveFeatureRelativePath('login.txt', featuresDir, tmp), null);
        } finally {
            fs.rmSync(tmp, { recursive: true, force: true });
        }
    });
});

describe('Console HTTP API & Cucumber report parsing', () => {
    let tmpDir;
    let server;
    let baseUrl;

    before(async () => {
        tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), 'fw-console-api-'));
        const featuresDir = path.join(tmpDir, 'src/test/resources/features');
        const reportsDir = path.join(tmpDir, 'target/cucumber-reports');
        const pagesDir = path.join(tmpDir, 'tools/workspace/pages');
        const locatorsFile = path.join(tmpDir, 'src/test/resources/locators/locators.properties');
        const historyFile = path.join(tmpDir, 'target/console-history.json');

        fs.mkdirSync(featuresDir, { recursive: true });
        fs.mkdirSync(reportsDir, { recursive: true });
        fs.mkdirSync(pagesDir, { recursive: true });
        fs.mkdirSync(path.dirname(locatorsFile), { recursive: true });

        fs.writeFileSync(
            path.join(featuresDir, 'sample.feature'),
            [
                '@smoke @demo',
                'Feature: Sample Feature',
                '  Scenario: Passing scenario',
                '    Given the user is at "home" page',
                '    Then the user can see element "logo"',
                '  Scenario: Failing scenario',
                '    When the user clicks on element "missing"'
            ].join('\n')
        );
        fs.writeFileSync(path.join(pagesDir, 'sample.yaml'), 'page_name: sample\n');
        fs.writeFileSync(locatorsFile, 'LOGO = id:logo\n');
        fs.writeFileSync(
            path.join(reportsDir, 'cucumber.json'),
            JSON.stringify([
                {
                    name: 'Sample Feature',
                    elements: [
                        {
                            type: 'scenario',
                            name: 'Passing scenario',
                            steps: [
                                { keyword: 'Given ', name: 'the user is at "home" page', result: { status: 'passed', duration: 15_000_000 } },
                                { keyword: 'Then ', name: 'the user can see element "logo"', result: { status: 'passed', duration: 5_000_000 } }
                            ]
                        },
                        {
                            type: 'scenario',
                            name: 'Failing scenario',
                            steps: [
                                {
                                    keyword: 'When ',
                                    name: 'the user clicks on element "missing"',
                                    result: { status: 'failed', duration: 20_000_000, error_message: 'TimeoutException: element not found' }
                                }
                            ]
                        }
                    ]
                }
            ])
        );
        fs.writeFileSync(
            historyFile,
            JSON.stringify([
                {
                    id: '1',
                    startedAt: '2026-12-07T07:00:00.000Z',
                    durationMs: 1200,
                    target: 'sample.feature',
                    browser: 'chrome',
                    device: 'desktop',
                    headless: true,
                    exitCode: 0,
                    totalScenarios: 2,
                    passedScenarios: 1,
                    failedScenarios: 1
                }
            ])
        );

        const app = createApp({
            projectRoot: tmpDir,
            featuresDir,
            reportsDir,
            toolsPagesDir: pagesDir,
            locatorsFile,
            historyFile
        });

        await new Promise((resolve) => {
            server = app.listen(0, '127.0.0.1', () => {
                baseUrl = `http://127.0.0.1:${server.address().port}`;
                resolve();
            });
        });
    });

    after(async () => {
        await new Promise((resolve) => server.close(resolve));
        fs.rmSync(tmpDir, { recursive: true, force: true });
    });

    it('GET /api/features lists discovered features, tags, and scenarios', async () => {
        const res = await fetch(`${baseUrl}/api/features`);
        assert.equal(res.status, 200);
        const features = await res.json();
        assert.equal(features.length, 1);
        assert.equal(features[0].name, 'Sample Feature');
        assert.deepEqual(features[0].tags, ['@smoke', '@demo']);
        assert.equal(features[0].scenarios.length, 2);
    });

    it('GET /api/report-summary returns exact scenario and step statuses', async () => {
        const res = await fetch(`${baseUrl}/api/report-summary`);
        assert.equal(res.status, 200);
        const summary = await res.json();
        assert.equal(summary.available, true);
        assert.equal(summary.totalScenarios, 2);
        assert.equal(summary.passedScenarios, 1);
        assert.equal(summary.failedScenarios, 1);
        assert.equal(summary.scenarios['Passing scenario'].status, 'passed');
        assert.equal(summary.scenarios['Failing scenario'].status, 'failed');
        assert.match(summary.scenarios['Failing scenario'].steps[0].errorMessage, /TimeoutException/);
    });

    it('GET /api/history and GET /api/tools/status return expected payloads', async () => {
        const histRes = await fetch(`${baseUrl}/api/history`);
        assert.equal(histRes.status, 200);
        const history = await histRes.json();
        assert.equal(history.length, 1);
        assert.equal(history[0].target, 'sample.feature');

        const statusRes = await fetch(`${baseUrl}/api/tools/status`);
        assert.equal(statusRes.status, 200);
        const status = await statusRes.json();
        assert.equal(status.hasPages, true);
        assert.equal(status.hasLocators, true);
        assert.deepEqual(status.pages, [{ name: 'sample', hasFeature: true }]);
    });

    it('POST /api/run rejects unsafe browsers, devices, paths, and tags', async () => {
        const badBrowser = await fetch(`${baseUrl}/api/run`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ config: { browser: 'chrome; id' } })
        });
        assert.equal(badBrowser.status, 400);

        const badDevice = await fetch(`${baseUrl}/api/run`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ config: { browser: 'chrome', device: 'tv' } })
        });
        assert.equal(badDevice.status, 400);

        const badFeature = await fetch(`${baseUrl}/api/run`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ feature: '../../pom.xml' })
        });
        assert.equal(badFeature.status, 400);

        const badTag = await fetch(`${baseUrl}/api/run`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ tags: ['@smoke && rm -rf /'] })
        });
        assert.equal(badTag.status, 400);
    });

    it('POST /api/tools/* rejects command injection and non-HTTP URLs', async () => {
        const badPage = await fetch(`${baseUrl}/api/tools/analyze`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ page: 'home; whoami', url: 'https://example.com' })
        });
        assert.equal(badPage.status, 400);

        const badUrl = await fetch(`${baseUrl}/api/tools/analyze`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ page: 'home', url: 'file:///etc/passwd' })
        });
        assert.equal(badUrl.status, 400);

        const badGen = await fetch(`${baseUrl}/api/tools/generate-tests`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ page: '../evil' })
        });
        assert.equal(badGen.status, 400);
    });

    it('parseCucumberReport handles missing report file gracefully', () => {
        const missing = parseCucumberReport(path.join(tmpDir, 'nonexistent.json'));
        assert.equal(missing.available, false);
        assert.equal(missing.totalScenarios, 0);
    });
});
