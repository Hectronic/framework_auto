<!--
  framework_auto - E2E Web Test Automation Framework
  Copyright (C) 2026 Hector Alvarez

  This program is free software: you can redistribute it and/or modify
  it under the terms of the GNU General Public License as published by
  the Free Software Foundation, either version 3 of the License, or
  (at your option) any later version.

  This program is distributed in the hope that it will be useful,
  but WITHOUT ANY WARRANTY; without even the implied warranty of
  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
  GNU General Public License for more details.

  You should have received a copy of the GNU General Public License
  along with this program.  If not, see <https://www.gnu.org/licenses/>.

  SPDX-License-Identifier: GPL-3.0-or-later
-->
<template>
  <div class="dashboard" :class="theme">
    <header>
      <div class="header-content">
        <h1>Test Console</h1>
        <div class="header-actions">
          <div class="status-badge">
            <span class="status-dot" :class="{ connected: !loading }"></span>
            {{ loading ? 'Connecting...' : 'Connected' }}
          </div>
          <button class="icon-btn theme-btn" @click="toggleTheme" :title="theme === 'dark' ? 'Switch to Light Mode' : 'Switch to Dark Mode'">
            <svg v-if="theme === 'dark'" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
              <path d="M12 2.25a.75.75 0 01.75.75v2.25a.75.75 0 01-1.5 0V3a.75.75 0 01.75-.75zM7.5 12a4.5 4.5 0 119 0 4.5 4.5 0 01-9 0zM18.894 6.166a.75.75 0 00-1.06-1.06l-1.591 1.59a.75.75 0 101.06 1.061l1.591-1.59zM21.75 12a.75.75 0 01-.75.75h-2.25a.75.75 0 010-1.5H21a.75.75 0 01.75.75zM17.834 18.894a.75.75 0 001.06-1.06l-1.59-1.591a.75.75 0 10-1.061 1.06l1.59 1.591zM12 18a.75.75 0 01.75.75V21a.75.75 0 01-1.5 0v-2.25A.75.75 0 0112 18zM7.758 17.303a.75.75 0 00-1.061-1.06l-1.591 1.59a.75.75 0 001.06 1.061l1.591-1.59zM6 12a.75.75 0 01-.75.75H3a.75.75 0 010-1.5h2.25A.75.75 0 016 12zM6.697 7.757a.75.75 0 001.06-1.06l-1.59-1.591a.75.75 0 00-1.061 1.06l1.59 1.591z" />
            </svg>
            <svg v-else xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
              <path fill-rule="evenodd" d="M9.528 1.718a.75.75 0 01.162.819A8.97 8.97 0 009 6a9 9 0 009 9 8.97 8.97 0 003.463-.69.75.75 0 01.981.98 10.503 10.503 0 01-9.694 6.46c-5.799 0-10.5-4.701-10.5-10.5 0-4.368 2.667-8.112 6.46-9.694a.75.75 0 01.818.162z" clip-rule="evenodd" />
            </svg>
          </button>
          <button class="icon-btn tools-btn" @click="emit('open-tools')" title="Tools">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
              <path fill-rule="evenodd" d="M11.097 1.515a.75.75 0 01.589.882L10.666 7.5h4.47l-1.079-5.353a.75.75 0 011.486-.234L16.85 7.5h.292a.75.75 0 01.75.75v3a.75.75 0 01-.75.75h-3.185l.22 1.1a.75.75 0 01-.735.898H8.684a.75.75 0 01-.735-.898l.22-1.1H5a.75.75 0 01-.75-.75v-3a.75.75 0 01.75-.75h.292l1.305-5.55a.75.75 0 01.882-.589zM9.62 7.5l.96-4.8h-2.96l.96 4.8h1.04zm8.433 6.595a.75.75 0 00-1.058.06l-1.997 2.496H8.75l-1.996-2.496a.75.75 0 00-1.058-.06l-3.5 3.5a.75.75 0 000 1.06l1.75 1.75a.75.75 0 001.06 0l2.16-2.16h5.668l2.16 2.16a.75.75 0 001.06 0l1.75-1.75a.75.75 0 000-1.06l-3.5-3.5z" clip-rule="evenodd" />
            </svg>
          </button>
          <button class="icon-btn settings-btn" @click="showConfig = true" title="Settings">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
              <path fill-rule="evenodd" d="M11.078 2.25c-.917 0-1.699.663-1.85 1.567L9.05 5.389c-.42.12-.821.291-1.194.508l-1.216-.743a1.875 1.875 0 00-2.29.284l-.832.832a1.875 1.875 0 00-.283 2.29l.743 1.216c-.217.373-.388.774-.508 1.194l-1.567.179a1.875 1.875 0 00-1.567 1.85v1.176c0 .917.663 1.699 1.567 1.85l1.567.179c.12.42.291.821.508 1.194l-.743 1.216a1.875 1.875 0 00.284 2.29l.832.832c.6.6 1.582.729 2.29.283l1.216-.743c.373.217.774.388 1.194.508l.179 1.567a1.875 1.875 0 001.85 1.567h1.176c.917 0 1.699-.663 1.85-1.567l.179-1.567c.42-.12.821-.291 1.194-.508l1.216.743a1.875 1.875 0 002.29-.284l.832-.832a1.875 1.875 0 00.283-2.29l-.743-1.216c.217-.373.388-.774.508-1.194l1.567-.179a1.875 1.875 0 001.567-1.85V9.75c0-.917-.663-1.699-1.567-1.85l-1.567-.179a8.524 8.524 0 00-.508-1.194l.743-1.216a1.875 1.875 0 00-.284-2.29l-.832-.832a1.875 1.875 0 00-2.29-.283l-1.216.743a8.525 8.525 0 00-1.194-.508l-.179-1.567A1.875 1.875 0 0011.826 2.25h-1.176zm.75 6a3.75 3.75 0 100 7.5 3.75 3.75 0 000-7.5z" clip-rule="evenodd" />
            </svg>
          </button>
        </div>
      </div>
    </header>
    
    <div class="container">
      <!-- Column 1: Features -->
      <aside class="sidebar features-col" :style="{ width: featuresColWidth + 'px' }">
        <div class="section-header">
          <h2>Features</h2>
          <span class="badge">{{ filteredFeatures.length }}<template v-if="filteredFeatures.length !== features.length"> / {{ features.length }}</template></span>
        </div>

        <div class="sidebar-controls" v-if="!loading && features.length > 0">
          <div class="search-box">
            <input
              v-model="searchQuery"
              type="search"
              class="search-input"
              placeholder="Search features, scenarios, tags..."
              aria-label="Search features and scenarios"
            />
            <button v-if="searchQuery" class="clear-search-btn" @click="searchQuery = ''" title="Clear search">×</button>
          </div>

          <div class="tag-filter-bar" v-if="allTags.length > 0">
            <button
              v-for="tag in allTags"
              :key="tag"
              type="button"
              class="tag-pill"
              :class="{ selected: selectedTags.has(tag) }"
              @click="toggleTag(tag)">
              {{ tag }}
            </button>
            <button
              v-if="selectedTags.size > 0"
              type="button"
              class="tag-pill clear-pill"
              @click="clearTags">
              Clear
            </button>
          </div>
        </div>
        
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
        </div>
        
        <div v-else-if="filteredFeatures.length === 0" class="empty-state-sidebar">
          {{ features.length === 0 ? 'No features found' : 'No matching features' }}
        </div>

        <ul v-else class="feature-list">
          <li v-for="feature in filteredFeatures" :key="feature.file" 
              :class="{ active: selectedFeature?.file === feature.file }"
              @click="selectFeature(feature)">
            <div class="feature-item">
              <div class="feature-info">
                <span class="feature-name" :title="feature.name">{{ feature.name }}</span>
                <span class="scenarios-badge">{{ feature.scenarios.length }} scenarios</span>
              </div>
              <button class="icon-btn play-btn" @click.stop="runFeature(feature.file)" :disabled="isRunning" title="Run Feature">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
                  <path fill-rule="evenodd" d="M4.5 5.653c0-1.426 1.529-2.33 2.779-1.643l11.54 6.348c1.295.712 1.295 2.573 0 3.285L7.28 19.991c-1.25.687-2.779-.217-2.779-1.643V5.653z" clip-rule="evenodd" />
                </svg>
              </button>
            </div>
            <div class="tags">
              <span v-for="tag in feature.tags" :key="tag" class="tag">
                {{ tag }}
              </span>
            </div>
          </li>
        </ul>

        <div class="filter-section">
          <button
            v-if="selectedTags.size > 0"
            class="run-btn secondary-run-btn"
            @click="runSelectedTags"
            :disabled="isRunning">
            {{ isRunning ? 'Running...' : `Run Tags (${selectedTags.size})` }}
          </button>
          <button class="run-btn" @click="runSelectedFeature" :disabled="!selectedFeature || isRunning">
            {{ isRunning ? 'Running...' : 'Run Feature' }}
          </button>
        </div>
      </aside>

      <!-- Resizer Handle Left -->
      <div class="resizer" @mousedown="startResize('left')"></div>

      <!-- Column 2: Scenarios & Steps -->
      <section class="steps-col">
        <div class="section-header">
          <h2>{{ selectedFeature ? selectedFeature.name : 'Select a Feature' }}</h2>
        </div>
        
        <div class="scenarios-list" v-if="selectedFeature">
          <div v-for="(scenario, sIndex) in displayedScenarios" :key="sIndex" class="scenario-card">
            <div class="scenario-header">
              <div class="scenario-title">
                <span class="status-icon" :class="getScenarioStatus(scenario.name)"></span>
                <h3>{{ scenario.name }}</h3>
              </div>
              <button class="icon-btn play-btn" @click="runScenario(scenario.name)" :disabled="isRunning" title="Run Scenario">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
                  <path fill-rule="evenodd" d="M4.5 5.653c0-1.426 1.529-2.33 2.779-1.643l11.54 6.348c1.295.712 1.295 2.573 0 3.285L7.28 19.991c-1.25.687-2.779-.217-2.779-1.643V5.653z" clip-rule="evenodd" />
                </svg>
              </button>
            </div>
            <ul class="steps-list">
              <li v-for="(step, stIndex) in scenario.steps" :key="stIndex" 
                  class="step-item"
                  :class="getStepClasses(scenario.name, stIndex, step)">
                <div class="step-row">
                  <span class="step-keyword">{{ getStepKeyword(step) }}</span>
                  <span class="step-text">{{ getStepText(step) }}</span>
                  <span v-if="getStepResult(scenario.name, stIndex)?.durationMs > 0" class="step-duration">
                    {{ formatDuration(getStepResult(scenario.name, stIndex).durationMs) }}
                  </span>
                </div>
                <pre v-if="getStepResult(scenario.name, stIndex)?.errorMessage" class="step-error">{{ getStepResult(scenario.name, stIndex).errorMessage }}</pre>
              </li>
            </ul>
          </div>
        </div>
        <div v-else class="empty-state">
          Select a feature to view scenarios and steps
        </div>
      </section>

      <!-- Resizer Handle Right -->
      <div class="resizer" @mousedown="startResize('right')"></div>

      <!-- Column 3: Execution & Results -->
      <main class="execution-col" :style="{ width: executionColWidth + 'px' }">
        <!-- Tabs -->
        <div class="tabs">
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'screenshots' }"
            @click="activeTab = 'screenshots'">
            Screenshots
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'report' }"
            @click="activeTab = 'report'">
            Report
          </button>
          <button
            class="tab-btn"
            :class="{ active: activeTab === 'history' }"
            @click="activeTab = 'history'">
            History <span v-if="runHistory.length > 0" class="tab-count">{{ runHistory.length }}</span>
          </button>
        </div>

        <!-- Report Area -->
        <div v-if="activeTab === 'report'" class="report-area">
          <iframe :src="reportUrl" class="report-frame"></iframe>
        </div>

        <!-- History Area -->
        <div v-else-if="activeTab === 'history'" class="history-area">
          <div v-if="runHistory.length === 0" class="no-screenshot">
            <span>No test runs recorded yet</span>
          </div>
          <ul v-else class="history-list">
            <li v-for="entry in runHistory" :key="entry.id" class="history-item">
              <div class="history-top">
                <span class="history-status" :class="entry.exitCode === 0 ? 'passed' : 'failed'">
                  {{ entry.exitCode === 0 ? 'PASS' : 'FAIL' }}
                </span>
                <span class="history-target" :title="entry.target">{{ entry.target }}</span>
                <span class="history-duration">{{ formatDuration(entry.durationMs) }}</span>
              </div>
              <div class="history-meta">
                <span>{{ entry.browser }} · {{ entry.device }} · {{ entry.headless ? 'headless' : 'headed' }}</span>
                <span v-if="entry.totalScenarios > 0">
                  {{ entry.passedScenarios }}/{{ entry.totalScenarios }} passed
                  <template v-if="entry.failedScenarios > 0"> ({{ entry.failedScenarios }} failed)</template>
                </span>
                <span>{{ formatTimestamp(entry.startedAt) }}</span>
              </div>
            </li>
          </ul>
        </div>

        <!-- Screenshots Area -->
        <div v-else class="screenshots-area">
          <div class="current-screenshot-container">
            <img v-if="currentScreenshot" :src="currentScreenshot" class="main-screenshot" @click="openModal(currentScreenshot)" />
            <div v-else class="no-screenshot">
              <span>No screenshot available</span>
            </div>
          </div>
          <div class="screenshots-strip" v-if="screenshots.length > 0">
             <div v-for="shot in reversedScreenshots" :key="shot" class="strip-thumb" 
                  :class="{ active: currentScreenshot === shot }"
                  @click="currentScreenshot = shot">
              <img :src="shot" loading="lazy" />
            </div>
          </div>
        </div>

        <!-- Resizer Handle Horizontal -->
        <div class="resizer-horizontal" @mousedown="startResize('console')"></div>

        <!-- Console Output -->
        <div class="console-area" :style="{ height: consoleHeight + 'px' }">
          <div class="panel-header">
            <h2>Console Output</h2>
            <div class="actions">
              <button class="stop-btn" @click="stopTest" v-if="isRunning">
                <span class="stop-icon">■</span> Stop
              </button>
              <button class="clear-btn" @click="clearConsole">Clear</button>
            </div>
          </div>
          <div class="terminal" ref="terminal">
            <div v-for="(log, index) in logs" :key="index" :class="['log-line', log.type]">
              <span class="timestamp">{{ log.time }}</span>
              <span class="content">{{ log.content }}</span>
            </div>
          </div>
        </div>
      </main>
    </div>


    <!-- Config Modal -->
    <div class="modal-overlay" v-if="showConfig" @click.self="showConfig = false">
      <div class="modal">
        <div class="modal-header">
          <h2>Configuration</h2>
          <button class="close-btn" @click="showConfig = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>Browser</label>
            <select v-model="config.browser">
              <option value="chrome">Chrome</option>
              <option value="firefox">Firefox</option>
              <option value="edge">Microsoft Edge</option>
              <option value="safari">Safari</option>
            </select>
          </div>
          <div class="form-group">
            <label>Device</label>
            <select v-model="config.device">
              <option value="desktop">Desktop</option>
              <option value="mobile">Mobile</option>
              <option value="mobile_landscape">Mobile Landscape</option>
              <option value="tablet">Tablet</option>
              <option value="tablet_landscape">Tablet Landscape</option>
            </select>
          </div>
          <div class="form-group checkbox">
            <label>
              <input type="checkbox" v-model="config.headless">
              Headless Mode
            </label>
          </div>
          <div class="form-group checkbox">
            <label>
              <input type="checkbox" v-model="config.parallel">
              Parallel Execution
            </label>
          </div>
          <div class="form-group" v-if="config.parallel">
            <label>Parallel Workers (2–8)</label>
            <input type="number" min="2" max="8" v-model.number="config.parallelism" class="input-field" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="primary-btn" @click="showConfig = false">Done</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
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
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue';

const emit = defineEmits(['open-tools']);

const features = ref([]);
const loading = ref(true);
const logs = ref([]);
const screenshots = ref([]);
const currentScreenshot = ref(null);
const selectedFeature = ref(null);
const terminal = ref(null);
const isRunning = ref(false);
const showConfig = ref(false);
const activeStep = ref(null);
const passedSteps = ref(new Set());
const executionColWidth = ref(600);
const featuresColWidth = ref(300);
const consoleHeight = ref(300);
const activeResizer = ref(null);
const scenarioStatus = ref({}); // Map scenario name to status: 'pending', 'running', 'passed', 'failed', 'skipped'
const stepResults = ref({}); // Map `${scenarioName}::${stepIndex}` -> { status, durationMs, errorMessage }
const runHistory = ref([]);
const searchQuery = ref('');
const selectedTags = ref(new Set());
const currentRunningScenario = ref(null);
const theme = ref('dark');
const activeTab = ref('screenshots');
const reportUrl = ref('/reports/cucumber.html');

const config = ref({
  browser: 'chrome',
  device: 'desktop',
  headless: true,
  parallel: false,
  parallelism: 2
});

const reversedScreenshots = computed(() => [...screenshots.value].reverse());

const allTags = computed(() => {
  const tags = new Set();
  for (const feature of features.value) {
    for (const tag of feature.tags || []) {
      tags.add(tag);
    }
  }
  return Array.from(tags).sort();
});

const filteredFeatures = computed(() => {
  const query = searchQuery.value.trim().toLowerCase();
  const activeTags = selectedTags.value;

  return features.value.filter((feature) => {
    if (activeTags.size > 0) {
      const featureTags = new Set(feature.tags || []);
      const hasAnyTag = Array.from(activeTags).some((tag) => featureTags.has(tag));
      if (!hasAnyTag) return false;
    }

    if (!query) return true;
    if (feature.name.toLowerCase().includes(query)) return true;
    if (feature.file.toLowerCase().includes(query)) return true;
    if ((feature.tags || []).some((tag) => tag.toLowerCase().includes(query))) return true;
    return (feature.scenarios || []).some((scenario) => scenario.name.toLowerCase().includes(query));
  });
});

const displayedScenarios = computed(() => {
  if (!selectedFeature.value) return [];
  const query = searchQuery.value.trim().toLowerCase();
  if (!query) return selectedFeature.value.scenarios;

  const matches = selectedFeature.value.scenarios.filter((scenario) =>
    scenario.name.toLowerCase().includes(query)
  );
  return matches.length > 0 ? matches : selectedFeature.value.scenarios;
});

function toggleTag(tag) {
  const next = new Set(selectedTags.value);
  if (next.has(tag)) {
    next.delete(tag);
  } else {
    next.add(tag);
  }
  selectedTags.value = next;
}

function clearTags() {
  selectedTags.value = new Set();
}

function openModal(src) {
  window.open(src, '_blank');
}

onMounted(async () => {
  try {
    const [featuresRes, historyRes] = await Promise.all([
      fetch('/api/features'),
      fetch('/api/history').catch(() => null)
    ]);
    features.value = await featuresRes.json();
    if (features.value.length > 0) {
      selectedFeature.value = features.value[0];
    }
    if (historyRes && historyRes.ok) {
      const historyData = await historyRes.json();
      if (Array.isArray(historyData)) {
        runHistory.value = historyData;
      }
    }
  } catch (e) {
    console.error(e);
    logs.value.push({ type: 'error', content: 'Failed to load features', time: getTime() });
  } finally {
    loading.value = false;
  }
  
  window.addEventListener('mousemove', handleResize);
  window.addEventListener('mouseup', stopResize);
});

onUnmounted(() => {
  window.removeEventListener('mousemove', handleResize);
  window.removeEventListener('mouseup', stopResize);
});

function startResize(resizer) {
  activeResizer.value = resizer;
  document.body.style.cursor = resizer === 'console' ? 'row-resize' : 'col-resize';
  document.body.style.userSelect = 'none';
}

function handleResize(e) {
  if (!activeResizer.value) return;
  
  if (activeResizer.value === 'left') {
    const newWidth = e.clientX;
    if (newWidth > 200 && newWidth < 600) {
      featuresColWidth.value = newWidth;
    }
  } else if (activeResizer.value === 'right') {
    // Calculate new width from right edge of screen
    const newWidth = window.innerWidth - e.clientX;
    
    // Min/Max constraints
    if (newWidth > 300 && newWidth < window.innerWidth - 300) {
      executionColWidth.value = newWidth;
    }
  } else if (activeResizer.value === 'console') {
    // Calculate new height from bottom of screen
    const newHeight = window.innerHeight - e.clientY;
    
    // Min/Max constraints
    if (newHeight > 100 && newHeight < window.innerHeight - 200) {
      consoleHeight.value = newHeight;
    }
  }
}

function stopResize() {
  activeResizer.value = null;
  document.body.style.cursor = '';
  document.body.style.userSelect = '';
}

function selectFeature(feature) {
  selectedFeature.value = feature;
}

function getStepKeyword(step) {
  return step.split(' ')[0];
}

function getStepText(step) {
  return step.substring(step.indexOf(' ') + 1);
}

function isStepActive(step) {
  return activeStep.value === step;
}

function isStepPassed(step) {
  return passedSteps.value.has(step);
}

function getStepResult(scenarioName, stepIndex) {
  return stepResults.value[`${scenarioName}::${stepIndex}`] || null;
}

function getStepClasses(scenarioName, stepIndex, step) {
  const result = getStepResult(scenarioName, stepIndex);
  if (result) {
    return {
      passed: result.status === 'passed',
      failed: result.status === 'failed' || result.status === 'undefined' || result.status === 'ambiguous',
      skipped: result.status === 'skipped' || result.status === 'pending'
    };
  }
  return {
    active: isStepActive(step),
    passed: isStepPassed(step)
  };
}

function getScenarioStatus(scenarioName) {
  return scenarioStatus.value[scenarioName] || 'pending';
}

function formatDuration(ms) {
  if (!ms || ms < 0) return '0ms';
  if (ms < 1000) return `${ms}ms`;
  return `${(ms / 1000).toFixed(1)}s`;
}

function formatTimestamp(iso) {
  if (!iso) return '';
  try {
    return new Date(iso).toLocaleString();
  } catch {
    return iso;
  }
}

function applyStructuredSummary(summary) {
  if (!summary || !summary.available || !summary.scenarios) return;
  const nextStepResults = { ...stepResults.value };
  for (const [scenarioName, info] of Object.entries(summary.scenarios)) {
    scenarioStatus.value[scenarioName] = info.status;
    (info.steps || []).forEach((stepInfo, idx) => {
      nextStepResults[`${scenarioName}::${idx}`] = stepInfo;
    });
  }
  stepResults.value = nextStepResults;
}

function getTime() {
  return new Date().toLocaleTimeString();
}

async function runSelectedFeature() {
  if (!selectedFeature.value) return;
  runTest({ feature: selectedFeature.value.file });
}

async function runSelectedTags() {
  if (selectedTags.value.size === 0) return;
  runTest({ tags: Array.from(selectedTags.value) });
}

async function runFeature(featureFile) {
  runTest({ feature: featureFile });
}

async function runScenario(scenarioName) {
  if (!selectedFeature.value) return;
  runTest({ feature: selectedFeature.value.file, scenario: scenarioName });
}

async function runTest(payload) {
  if (isRunning.value) return;
  
  logs.value = [{ type: 'info', content: 'Starting test execution...', time: getTime() }];
  screenshots.value = [];
  currentScreenshot.value = null;
  isRunning.value = true;
  activeStep.value = null;
  passedSteps.value.clear();
  stepResults.value = {};
  let receivedStructuredSummary = false;
  
  // Reset statuses
  if (payload.scenario) {
    scenarioStatus.value[payload.scenario] = 'running';
    currentRunningScenario.value = payload.scenario;
  } else {
    scenarioStatus.value = {};
    currentRunningScenario.value = null;
  }
  
  const finalPayload = { ...payload, config: config.value };
  
  try {
    const response = await fetch('/api/run', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(finalPayload)
    });
    
    if (!response.ok) {
       const err = await response.json();
       throw new Error(err.error || 'Failed to start test');
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let sseBuffer = '';

    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      
      sseBuffer += decoder.decode(value, { stream: true });
      const lines = sseBuffer.split('\n\n');
      sseBuffer = lines.pop() ?? '';
      
      for (const line of lines) {
        if (line.startsWith('data: ')) {
          try {
            const data = JSON.parse(line.substring(6));
            if (data.type === 'summary') {
              if (data.historyEntry) {
                runHistory.value = [data.historyEntry, ...runHistory.value].slice(0, 30);
              }
              if (data.summary?.available) {
                receivedStructuredSummary = true;
                applyStructuredSummary(data.summary);
                logs.value.push({
                  type: 'info',
                  content: `Summary: ${data.summary.passedScenarios}/${data.summary.totalScenarios} passed (${data.summary.failedScenarios} failed, ${data.summary.skippedScenarios} skipped)`,
                  time: getTime()
                });
              }
            } else if (data.type === 'exit') {
              logs.value.push({ type: 'info', content: `Process exited with code ${data.code}`, time: getTime() });
              
              // Fallback status if structured JSON report was not produced
              if (!receivedStructuredSummary && currentRunningScenario.value) {
                 if (data.code === 0) {
                   scenarioStatus.value[currentRunningScenario.value] = 'passed';
                 } else {
                   scenarioStatus.value[currentRunningScenario.value] = 'failed';
                 }
              }
              
              isRunning.value = false;
              // Refresh report
              reportUrl.value = `/reports/cucumber.html?t=${Date.now()}`;
              activeStep.value = null;
              currentRunningScenario.value = null;
            } else if (data.type === 'screenshot') {
              const url = `/screenshots/${data.filename}`;
              screenshots.value.push(url);
              currentScreenshot.value = url;
              logs.value.push({ type: 'info', content: `Captured screenshot: ${data.filename}`, time: getTime() });
            } else {
              logs.value.push({ type: data.type, content: data.content, time: getTime() });
              
              // Try to match step
              // Basic matching logic: check if log line contains step text
              if (selectedFeature.value) {
                // Check for Scenario start in logs (Cucumber output format dependent)
                // Assuming standard Cucumber output: "Scenario: [Name]"
                const scenarioMatch = data.content.match(/^Scenario: (.+)$/);
                if (scenarioMatch) {
                   const newScenario = scenarioMatch[1].trim();
                   // If we were running another scenario, assume it passed if we reached here without error
                   // (This is simplistic, ideally we track failures more robustly)
                   if (currentRunningScenario.value && currentRunningScenario.value !== newScenario && !payload.scenario) {
                      if (scenarioStatus.value[currentRunningScenario.value] !== 'failed') {
                        scenarioStatus.value[currentRunningScenario.value] = 'passed';
                      }
                   }
                   currentRunningScenario.value = newScenario;
                   scenarioStatus.value[newScenario] = 'running';
                }

                for (const scenario of selectedFeature.value.scenarios) {
                  // Only match steps for current scenario if known
                  if (currentRunningScenario.value && scenario.name !== currentRunningScenario.value) continue;

                  for (const step of scenario.steps) {
                    // Remove keyword for matching
                    const stepText = getStepText(step);
                    if (data.content.includes(stepText)) {
                      if (activeStep.value && activeStep.value !== step) {
                        passedSteps.value.add(activeStep.value);
                      }
                      activeStep.value = step;
                    }
                  }
                }
                
                // Detect failures
                if (data.type === 'error' || data.content.includes('Failures:')) {
                   if (currentRunningScenario.value) {
                     scenarioStatus.value[currentRunningScenario.value] = 'failed';
                   }
                }
              }
            }
            scrollToBottom();
          } catch (e) {
            // ignore partial json
          }
        }
      }
    }
  } catch (e) {
    logs.value.push({ type: 'error', content: `Error: ${e.message}`, time: getTime() });
    isRunning.value = false;
  }
}

async function stopTest() {
  try {
    await fetch('/api/stop', { method: 'POST' });
    logs.value.push({ type: 'info', content: 'Stopping test execution...', time: getTime() });
  } catch (e) {
    console.error(e);
  }
}

function clearConsole() {
  logs.value = [];
}

function scrollToBottom() {
  nextTick(() => {
    if (terminal.value) {
      terminal.value.scrollTop = terminal.value.scrollHeight;
    }
  });
}

function toggleTheme() {
  theme.value = theme.value === 'dark' ? 'light' : 'dark';
}

</script>

<style scoped>
/* Variables */
.dashboard {
  --bg-dark: #1a1a1a;
  --bg-sidebar: #252525;
  --bg-card: #2f2f2f;
  --bg-terminal: #0f0f0f;
  --primary: #6366f1;
  --primary-hover: #4f46e5;
  --text-main: #ffffff;
  --text-muted: #a1a1aa;
  --border: #3f3f46;
  --success: #10b981;
  --error: #ef4444;
  --highlight: rgba(99, 102, 241, 0.2);
  --shadow-color: rgba(0, 0, 0, 0.3);
}

.dashboard.light {
  --bg-dark: #f3f4f6;
  --bg-sidebar: #f9fafb; /* Slightly off-white for sidebar */
  --bg-card: #ffffff;
  --bg-terminal: #ffffff; /* Light terminal background */
  --primary: #4f46e5;
  --primary-hover: #4338ca;
  --text-main: #111827;
  --text-muted: #6b7280;
  --border: #e5e7eb;
  --success: #059669;
  --error: #dc2626;
  --highlight: rgba(79, 70, 229, 0.1);
  --shadow-color: rgba(0, 0, 0, 0.05);
}

.dashboard {
  font-family: 'Inter', sans-serif;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-dark);
  color: var(--text-main);
  transition: background-color 0.3s, color 0.3s;
}

/* Header */
header {
  background: var(--bg-sidebar);
  border-bottom: 1px solid var(--border);
  padding: 0.5rem 1rem; /* Compact header */
  flex-shrink: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: nowrap; /* Prevent wrapping */
  gap: 1rem;
  height: 100%; /* Ensure full height usage */
}

h1 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  background: linear-gradient(to right, #6366f1, #a855f7);
  -webkit-background-clip: text;
  white-space: nowrap; /* Prevent title wrapping */
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: var(--text-muted);
  background: rgba(255, 255, 255, 0.05);
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  border: 1px solid transparent;
}

.dashboard.light .status-badge {
  background: rgba(0, 0, 0, 0.05);
  border-color: var(--border);
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: var(--error);
  box-shadow: 0 0 8px var(--error);
  transition: all 0.3s ease;
}

.status-dot.connected {
  background-color: var(--success);
  box-shadow: 0 0 12px var(--success);
}

/* Feature Info */
.feature-info {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  flex: 1;
  min-width: 0;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
  margin-top: 0.5rem;
}

.tag {
  font-size: 0.7rem;
  padding: 0.125rem 0.375rem;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  color: var(--text-muted);
}

/* Container Grid */
.container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* Column 1: Features */
.features-col {
  height: 100%; /* Ensure full height */
  flex-shrink: 0;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 200px; /* Ensure it doesn't collapse completely */
}

.feature-list {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
  list-style: none;
  margin: 0;
  min-height: 0; /* Important for nested flex scrolling */
}

.empty-state-sidebar {
  padding: 1rem;
  color: var(--text-muted);
  font-size: 0.875rem;
  text-align: center;
  font-style: italic;
}

.section-header {
  padding: 0.75rem; /* Compact section header */
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid var(--border);
  background: var(--bg-sidebar);
}

.section-header h2 {
  margin: 0;
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-muted); /* Adaptable color */
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.badge {
  background: var(--border);
  color: var(--text-muted);
  padding: 0.125rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
}

.feature-list {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
  list-style: none;
  margin: 0;
}

.feature-list li {
  padding: 0.4rem 0.75rem; /* Compact list item */
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 0.25rem;
  border: 1px solid transparent; /* Prevent layout shift on hover */
}

.feature-list li:hover {
  background: var(--highlight);
}

.feature-list li.active {
  background: var(--highlight);
  border: 1px solid var(--primary);
}

.feature-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feature-name {
  font-size: 0.875rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-main); /* Ensure visible color */
  font-weight: 500;
}

.scenarios-badge {
  font-size: 0.75rem;
  color: var(--text-muted);
}

.play-btn {
  color: var(--primary);
  opacity: 0;
  transition: opacity 0.2s;
}

.feature-list li:hover .play-btn {
  opacity: 1;
}

.play-btn:hover {
  color: var(--primary-hover);
  background: rgba(99, 102, 241, 0.1);
  border-radius: 4px;
}

.filter-section {
  padding: 0.75rem 1rem;
  border-top: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.sidebar-controls {
  padding: 0.5rem 0.75rem;
  border-bottom: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
}

.search-input {
  width: 100%;
  padding: 0.4rem 1.75rem 0.4rem 0.6rem;
  background: var(--bg-dark);
  border: 1px solid var(--border);
  border-radius: 6px;
  color: var(--text-main);
  font-size: 0.8rem;
  box-sizing: border-box;
}

.search-input:focus {
  outline: none;
  border-color: var(--primary);
}

.clear-search-btn {
  position: absolute;
  right: 0.35rem;
  background: transparent;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  font-size: 1rem;
  line-height: 1;
}

.tag-filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
  max-height: 76px;
  overflow-y: auto;
}

.tag-pill {
  font-size: 0.7rem;
  padding: 0.15rem 0.45rem;
  border-radius: 999px;
  border: 1px solid var(--border);
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  transition: all 0.15s;
}

.tag-pill:hover {
  border-color: var(--primary);
  color: var(--text-main);
}

.tag-pill.selected {
  background: var(--primary);
  border-color: var(--primary);
  color: #ffffff;
}

.tag-pill.clear-pill {
  border-style: dashed;
}

.secondary-run-btn {
  background: #0f766e;
}

.secondary-run-btn:hover:not(:disabled) {
  background: #115e59;
}

.run-btn {
  width: 100%;
  padding: 0.75rem;
  background: var(--primary);
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.run-btn:disabled {
  background: var(--border);
  cursor: not-allowed;
}

/* Column 2: Scenarios & Steps */
.steps-col {
  flex: 1;
  min-width: 0; /* Allow shrinking */
  background: var(--bg-dark);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.scenarios-list {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
}

.scenario-card {
  background: var(--bg-card);
  border: 1px solid var(--border);
  box-shadow: 0 2px 4px var(--shadow-color);
  border-radius: 8px;
  padding: 1rem; /* Compact card padding */
  margin-bottom: 1rem; /* Compact card margin */
}

.scenario-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.scenario-header h3 {
  margin: 0;
  font-size: 1rem;
  color: var(--primary);
}

.scenario-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.status-icon {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: var(--border);
  display: inline-block;
  transition: all 0.3s;
}

.status-icon.running {
  background: #fbbf24; /* Amber */
  box-shadow: 0 0 12px rgba(251, 191, 36, 0.6);
  animation: pulse 1.5s infinite;
}

.status-icon.passed {
  background: var(--success);
  box-shadow: 0 0 12px var(--success);
}

.status-icon.failed {
  background: var(--error);
  box-shadow: 0 0 12px var(--error);
}

.status-icon.skipped {
  background: #9ca3af;
}

@keyframes pulse {
  0% { opacity: 1; }
  50% { opacity: 0.5; }
  100% { opacity: 1; }
}

.scenario-header .play-btn {
  opacity: 0;
  transition: opacity 0.2s;
}

.scenario-card:hover .play-btn {
  opacity: 1;
}

.steps-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.step-item {
  padding: 0.25rem 0.5rem; /* Compact step item */
  border-radius: 4px;
  margin-bottom: 0.125rem; /* Compact step margin */
  font-family: 'Fira Code', monospace;
  font-size: 0.875rem;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.step-row {
  display: flex;
  gap: 0.5rem;
  align-items: baseline;
}

.step-duration {
  margin-left: auto;
  font-size: 0.7rem;
  color: var(--text-muted);
}

.step-item.active {
  background: rgba(255, 255, 0, 0.1);
  border-left: 3px solid yellow;
}

.step-item.passed {
  color: var(--success);
}

.step-item.failed {
  color: var(--error);
  background: rgba(239, 68, 68, 0.08);
  border-left: 3px solid var(--error);
}

.step-item.skipped {
  color: var(--text-muted);
  opacity: 0.7;
}

.step-error {
  margin: 0.25rem 0 0.25rem 0.5rem;
  padding: 0.5rem;
  background: rgba(239, 68, 68, 0.12);
  border: 1px solid rgba(239, 68, 68, 0.35);
  border-radius: 4px;
  color: var(--error);
  font-size: 0.72rem;
  white-space: pre-wrap;
  max-height: 150px;
  overflow-y: auto;
}

.step-keyword {
  color: #a855f7;
  font-weight: 600;
  min-width: 40px;
}

/* Column 3: Execution */
.execution-col {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: #000;
  overflow: hidden;
}

.resizer {
  width: 6px;
  background: transparent;
  cursor: col-resize;
  z-index: 10;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.2s;
}

.resizer::after {
  content: "";
  width: 2px;
  height: 100%;
  background: #52525b; /* Visible grey */
  transition: all 0.2s;
  border-radius: 1px;
}

.resizer:hover::after, .resizer:active::after {
  background: var(--primary);
  width: 2px;
  box-shadow: 0 0 4px var(--primary);
}

.resizer:hover, .resizer:active {
  background: var(--primary);
}

.screenshots-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
  border-bottom: 1px solid var(--border);
  min-height: 300px;
}

.current-screenshot-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  overflow: hidden;
}

.main-screenshot {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  border-radius: 4px;
  cursor: zoom-in;
}

.no-screenshot {
  color: var(--text-muted);
  font-style: italic;
}

.screenshots-strip {
  height: 100px;
  background: #000;
  display: flex;
  gap: 0.5rem;
  padding: 0.5rem;
  overflow-x: auto;
  border-top: 1px solid var(--border);
}

.strip-thumb {
  height: 100%;
  aspect-ratio: 16/9;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  opacity: 0.6;
  transition: all 0.2s;
  flex-shrink: 0; /* Prevent shrinking */
}

.strip-thumb.active {
  border-color: var(--primary);
  opacity: 1;
}

.strip-thumb:hover {
  opacity: 1;
}

.strip-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.console-area {
  /* height is set dynamically */
  display: flex;
  flex-direction: column;
  background: var(--bg-terminal);
  flex-shrink: 0;
}

.resizer-horizontal {
  height: 6px;
  background: transparent;
  cursor: row-resize;
  z-index: 10;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.2s;
  width: 100%;
}

.resizer-horizontal::after {
  content: "";
  height: 2px;
  width: 100%;
  background: #52525b;
  transition: all 0.2s;
  border-radius: 1px;
}

.resizer-horizontal:hover::after, .resizer-horizontal:active::after {
  background: var(--primary);
  height: 2px;
  box-shadow: 0 0 4px var(--primary);
}

.terminal {
  flex: 1;
  padding: 1rem;
  overflow-y: auto;
  font-family: 'Fira Code', monospace;
  font-size: 0.75rem;
}

.log-line {
  display: flex;
  gap: 1rem;
  margin-bottom: 0.25rem;
}

.timestamp {
  color: #52525b;
  min-width: 70px;
}

.content {
  color: #d4d4d4;
  white-space: pre-wrap;
}

.dashboard.light .content {
  color: #1f2937; /* Dark text for light mode */
}

.info .content { color: #818cf8; }
.error .content { color: #ef4444; }

/* Actions */
.actions {
  display: flex;
  gap: 0.5rem;
}

.stop-btn {
  background: #ef4444;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 0.25rem 0.75rem;
  font-size: 0.75rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.clear-btn {
  background: transparent;
  border: 1px solid var(--border);
  color: var(--text-muted);
  padding: 0.25rem 0.75rem;
  border-radius: 4px;
  font-size: 0.75rem;
  cursor: pointer;
}

.icon-btn {
  background: transparent;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: 4px;
}

.icon {
  width: 20px;
  height: 20px;
}

/* Modal */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal {
  background: var(--bg-card); /* Adaptable background */
  border: 1px solid var(--border);
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
  box-shadow: 0 4px 6px var(--shadow-color);
}

.tools-modal {
  width: 600px;
}

.modal-header {
  padding: 1rem;
  border-bottom: 1px solid var(--border);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.close-btn {
  background: transparent;
  border: none;
  color: var(--text-muted);
  font-size: 1.5rem;
  cursor: pointer;
}

.modal-body {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: var(--text-main); /* Adaptable color */
}

.form-group select, .input-field {
  width: 100%;
  padding: 0.5rem;
  background: var(--bg-dark); /* Adaptable background */
  border: 1px solid var(--border);
  color: var(--text-main); /* Adaptable color */
  border-radius: 4px;
}

.tool-output {
  margin-top: 1rem;
  padding: 1rem;
  background: #111;
  color: #eee;
  border-radius: 4px;
  max-height: 200px;
  overflow-y: auto;
  font-family: monospace;
  font-size: 0.8rem;
  white-space: pre-wrap;
}

.tool-content {
  margin-top: 1rem;
}

.modal-footer {
  padding: 1rem;
  border-top: 1px solid var(--border);
  display: flex;
  justify-content: flex-end;
  margin-top: 1.5rem;
}

.primary-btn {
  background: var(--primary);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
}

.primary-btn:hover {
  background: var(--primary-hover);
}

/* Tabs */
.tabs {
  display: flex;
  background: var(--bg-sidebar);
  border-bottom: 1px solid var(--border);
}

.tab-btn {
  flex: 1;
  padding: 0.75rem;
  background: transparent;
  border: none;
  border-bottom: 2px solid transparent;
  color: var(--text-muted);
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: var(--text-main);
  background: var(--highlight);
}

.tab-btn.active {
  color: var(--primary);
  border-bottom-color: var(--primary);
  background: rgba(99, 102, 241, 0.05);
}

.tab-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}

/* Report Area */
.report-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white; /* Reports are usually white */
  min-height: 300px;
}

.report-frame {
  flex: 1;
  width: 100%;
  height: 100%;
  border: none;
}

.tab-count {
  margin-left: 0.3rem;
  padding: 0.05rem 0.4rem;
  border-radius: 999px;
  background: var(--border);
  font-size: 0.7rem;
}

/* History Area */
.history-area {
  flex: 1;
  overflow-y: auto;
  padding: 0.75rem;
  background: var(--bg-card);
  border-bottom: 1px solid var(--border);
  min-height: 300px;
}

.history-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.history-item {
  padding: 0.65rem 0.75rem;
  border-radius: 6px;
  border: 1px solid var(--border);
  background: var(--bg-sidebar);
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.history-top {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.history-status {
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  color: #ffffff;
}

.history-status.passed {
  background: var(--success);
}

.history-status.failed {
  background: var(--error);
}

.history-target {
  font-size: 0.82rem;
  font-weight: 500;
  color: var(--text-main);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.history-duration {
  font-size: 0.75rem;
  color: var(--text-muted);
  font-family: 'Fira Code', monospace;
}

.history-meta {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 0.5rem;
  font-size: 0.72rem;
  color: var(--text-muted);
}
</style>

