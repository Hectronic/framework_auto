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
import { ref, onMounted } from 'vue';

const emit = defineEmits(['navigate']);

const activeToolTab = ref('analyzer');
const toolInputs = ref({
  page: '',
  url: '',
  render: false,
  usePlaceholders: true,
  safeDir: false
});
const toolOutput = ref('');
const toolLoading = ref(false);
const isAnalyzerDone = ref(false);
const isLocatorsDone = ref(false);
const existingPages = ref([]);

async function checkStatus() {
  try {
    const res = await fetch('/api/tools/status');
    const data = await res.json();
    if (data.hasPages) isAnalyzerDone.value = true;
    if (data.hasLocators) isLocatorsDone.value = true;
    if (data.pages) existingPages.value = data.pages;
  } catch (e) {
    console.error('Failed to check tool status', e);
  }
}

async function runTool(tool) {
  toolLoading.value = true;
  toolOutput.value = '';
  
  try {
    let endpoint = '';
    if (tool === 'analyze') endpoint = '/api/tools/analyze';
    else if (tool === 'generate-tests') endpoint = '/api/tools/generate-tests';
    else if (tool === 'generate-locators') endpoint = '/api/tools/generate-locators';
    
    const res = await fetch(endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(toolInputs.value)
    });
    const data = await res.json();
    
    let output = `> ${data.command || tool}\n\n`;
    
    if (data.error) {
      output += `Error: ${data.error}\n${data.stderr || ''}`;
    } else {
      output += data.stdout || 'Success!';
      
      // Update state on success
      if (tool === 'analyze') {
        isAnalyzerDone.value = true;
        await checkStatus(); // Refresh pages list
      } else if (tool === 'generate-locators') {
        isLocatorsDone.value = true;
      } else if (tool === 'generate-tests') {
        await checkStatus(); // Refresh generated feature badges
      }
    }
    toolOutput.value = output;
  } catch (e) {
    toolOutput.value = `Error: ${e.message}`;
  } finally {
    toolLoading.value = false;
  }
}

function selectPage(page) {
  toolInputs.value.page = page.name;
  // If feature exists, maybe go to generator? Or just stay on analyzer to show it's loaded.
  // For now, let's just fill the input.
}

function selectToolTab(tab) {
  if (tab === 'locators' && !isAnalyzerDone.value) return;
  if (tab === 'generator' && !isLocatorsDone.value) return;
  activeToolTab.value = tab;
}

onMounted(() => {
  checkStatus();
});
</script>

<template>
  <div class="tools-view">
    <header class="tools-header">
      <div class="header-left">
        <button class="back-btn" @click="emit('navigate', 'dashboard')">
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" class="icon">
            <path fill-rule="evenodd" d="M11.03 3.97a.75.75 0 010 1.06l-6.22 6.22H21a.75.75 0 010 1.5H4.81l6.22 6.22a.75.75 0 11-1.06 1.06l-7.5-7.5a.75.75 0 010-1.06l7.5-7.5a.75.75 0 011.06 0z" clip-rule="evenodd" />
          </svg>
          Back to Dashboard
        </button>
        <h1>Automation Tools</h1>
      </div>
    </header>

    <div class="tools-container">
      <aside class="tools-sidebar">
        <div class="step-indicator" :class="{ active: activeToolTab === 'analyzer', completed: isAnalyzerDone }" @click="selectToolTab('analyzer')">
          <div class="step-number">1</div>
          <div class="step-info">
            <h3>Analyzer</h3>
            <p>Extract elements from web pages</p>
          </div>
        </div>
        
        <div class="step-line"></div>

        <div class="step-indicator" :class="{ active: activeToolTab === 'locators', completed: isLocatorsDone, disabled: !isAnalyzerDone }" @click="selectToolTab('locators')">
          <div class="step-number">2</div>
          <div class="step-info">
            <h3>Locator Generator</h3>
            <p>Map elements to XPaths</p>
          </div>
        </div>

        <div class="step-line"></div>

        <div class="step-indicator" :class="{ active: activeToolTab === 'generator', disabled: !isLocatorsDone }" @click="selectToolTab('generator')">
          <div class="step-number">3</div>
          <div class="step-info">
            <h3>Test Generator</h3>
            <p>Create Cucumber scenarios</p>
          </div>
        </div>

        <div class="saved-pages-section" v-if="existingPages.length > 0">
          <h3>Saved Pages</h3>
          <ul class="saved-pages-list">
            <li v-for="page in existingPages" :key="page.name" @click="selectPage(page)" :class="{ active: toolInputs.page === page.name }">
              <span class="page-name">{{ page.name }}</span>
              <div class="page-badges">
                <span class="badge yaml" title="YAML Definition">Y</span>
                <span class="badge feature" :class="{ active: page.hasFeature }" title="Feature File">F</span>
              </div>
            </li>
          </ul>
        </div>
      </aside>

      <main class="tool-main">
        <div class="tool-panel">
          <!-- Analyzer -->
          <div v-if="activeToolTab === 'analyzer'" class="tool-content">
            <h2>Page Analyzer</h2>
            <p class="tool-desc">Enter a page name and optional URL to analyze the HTML structure and generate YAML definitions.</p>
            
            <div class="form-grid">
              <div class="form-group">
                <label>Page Name</label>
                <input v-model="toolInputs.page" type="text" placeholder="e.g. login_page" class="input-field" list="page-options">
                <datalist id="page-options">
                  <option v-for="page in existingPages" :key="page.name" :value="page.name" />
                </datalist>
              </div>
              <div class="form-group">
                <label>URL (Optional)</label>
                <input v-model="toolInputs.url" type="text" placeholder="https://example.com" class="input-field">
              </div>
            </div>

            <div class="checkbox-group">
              <label class="checkbox-label">
                <input type="checkbox" v-model="toolInputs.render" />
                <span>Headless Browser Render (<code>--render</code>) for JS-rendered SPAs</span>
              </label>
            </div>
            
            <button class="primary-btn action-btn" @click="runTool('analyze')" :disabled="toolLoading">
              <span v-if="toolLoading" class="spinner"></span>
              {{ toolLoading ? 'Analyzing...' : 'Run Analysis' }}
            </button>
          </div>

          <!-- Locator Generator -->
          <div v-if="activeToolTab === 'locators'" class="tool-content">
            <h2>Locator Generator</h2>
            <p class="tool-desc">Process all YAML definitions to update <code>src/test/resources/locators/locators.properties</code>.</p>
            
            <div class="info-box">
              <p>This will scan <code>tools/workspace/pages/</code>, <code>tools/workspace/sections/</code>, and <code>tools/workspace/forms/</code>.</p>
            </div>

            <button class="primary-btn action-btn" @click="runTool('generate-locators')" :disabled="toolLoading">
              <span v-if="toolLoading" class="spinner"></span>
              {{ toolLoading ? 'Generating...' : 'Generate Locators' }}
            </button>
          </div>

          <!-- Test Generator -->
          <div v-if="activeToolTab === 'generator'" class="tool-content">
            <h2>Test Generator</h2>
            <p class="tool-desc">Generate a Cucumber <code>.feature</code> file with basic scenarios for the selected page.</p>
            
            <div class="form-group">
              <label>Page Name</label>
              <input v-model="toolInputs.page" type="text" placeholder="e.g. login_page" class="input-field" list="page-options">
            </div>

            <div class="checkbox-group">
              <label class="checkbox-label">
                <input type="checkbox" v-model="toolInputs.usePlaceholders" />
                <span>Use URI placeholders from <code>uris.properties</code> (<code>--use-placeholders</code>)</span>
              </label>
              <label class="checkbox-label">
                <input type="checkbox" v-model="toolInputs.safeDir" />
                <span>Write to <code>features/autogenerated/</code> to avoid overwriting curated suites (<code>--safe-dir</code>)</span>
              </label>
            </div>

            <button class="primary-btn action-btn" @click="runTool('generate-tests')" :disabled="toolLoading">
              <span v-if="toolLoading" class="spinner"></span>
              {{ toolLoading ? 'Generating...' : 'Generate Tests' }}
            </button>
          </div>
        </div>

        <div class="output-panel">
          <h3>Console Output</h3>
          <pre class="terminal-output">{{ toolOutput || 'Waiting for command...' }}</pre>
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped>
.tools-view {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg-dark);
  color: var(--text-main);
}

.tools-header {
  padding: 1rem 2rem;
  background: var(--bg-card);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  font-size: 0.9rem;
  transition: color 0.2s;
}

.back-btn:hover {
  color: var(--primary);
}

.icon {
  width: 1.25rem;
  height: 1.25rem;
}

h1 {
  font-size: 1.25rem;
  font-weight: 600;
  margin: 0;
}

.tools-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.tools-sidebar {
  width: 300px;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border);
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.step-indicator {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.step-indicator:hover:not(.disabled) {
  background: var(--bg-card);
}

.step-indicator.active {
  background: var(--bg-card);
  border-color: var(--primary);
}

.step-indicator.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.step-number {
  width: 2rem;
  height: 2rem;
  border-radius: 50%;
  background: var(--bg-dark);
  border: 2px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  color: var(--text-muted);
}

.step-indicator.active .step-number {
  border-color: var(--primary);
  color: var(--primary);
}

.step-indicator.completed .step-number {
  background: var(--success);
  border-color: var(--success);
  color: white;
}

.step-info h3 {
  margin: 0;
  font-size: 1rem;
  font-weight: 500;
}

.step-info p {
  margin: 0.25rem 0 0;
  font-size: 0.8rem;
  color: var(--text-muted);
}

.step-line {
  width: 2px;
  height: 20px;
  background: var(--border);
  margin-left: 2rem; /* Center with step number */
}

.saved-pages-section {
  margin-top: 2rem;
  border-top: 1px solid var(--border);
  padding-top: 1rem;
}

.saved-pages-section h3 {
  font-size: 0.85rem;
  text-transform: uppercase;
  color: var(--text-muted);
  margin: 0 0 0.5rem 0;
  padding-left: 0.5rem;
}

.saved-pages-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.saved-pages-list li {
  padding: 0.5rem 1rem;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 4px;
  transition: background 0.2s;
}

.saved-pages-list li:hover {
  background: var(--bg-card);
}

.saved-pages-list li.active {
  background: var(--bg-card);
  border-left: 3px solid var(--primary);
}

.page-name {
  font-size: 0.9rem;
  color: var(--text-main);
}

.page-badges {
  display: flex;
  gap: 0.25rem;
}

.badge {
  font-size: 0.7rem;
  padding: 0.1rem 0.3rem;
  border-radius: 3px;
  background: var(--bg-dark);
  color: var(--text-muted);
  border: 1px solid var(--border);
}

.badge.yaml {
  color: var(--primary);
  border-color: var(--primary);
}

.badge.feature.active {
  color: var(--success);
  border-color: var(--success);
}

.tool-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 2rem;
  gap: 2rem;
  overflow-y: auto;
}

.tool-panel {
  background: var(--bg-card);
  border-radius: 8px;
  padding: 2rem;
  border: 1px solid var(--border);
}

.tool-content h2 {
  margin-top: 0;
  margin-bottom: 0.5rem;
}

.tool-desc {
  color: var(--text-muted);
  margin-bottom: 2rem;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  font-size: 0.9rem;
  font-weight: 500;
  color: var(--text-muted);
}

.input-field {
  padding: 0.75rem;
  background: var(--bg-dark);
  border: 1px solid var(--border);
  border-radius: 6px;
  color: var(--text-main);
  font-size: 0.95rem;
}

.input-field:focus {
  outline: none;
  border-color: var(--primary);
}

.action-btn {
  padding: 0.75rem 2rem;
  font-size: 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  margin-bottom: 1.5rem;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  color: var(--text-main);
  cursor: pointer;
}

.output-panel {
  flex: 1;
  background: var(--bg-terminal);
  border-radius: 8px;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  border: 1px solid var(--border);
  min-height: 300px;
}

.output-panel h3 {
  margin: 0 0 1rem 0;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: var(--text-muted);
}

.terminal-output {
  flex: 1;
  font-family: 'Fira Code', monospace;
  font-size: 0.9rem;
  color: #e5e7eb;
  white-space: pre-wrap;
  overflow-y: auto;
  margin: 0;
}

.spinner {
  width: 1rem;
  height: 1rem;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
