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
package me.hectoralvarez.automatedtests.framework.context;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.cucumber.java.Scenario;
import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;
import me.hectoralvarez.automatedtests.framework.config.URLManager;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;
import me.hectoralvarez.automatedtests.framework.utils.Memory;

/**
 * Scenario-scoped dependency injection facade managed by Cucumber PicoContainer.
 *
 * <p>Aggregates all runtime collaborators ({@link Config}, {@link LocatorsManager},
 * {@link URLManager}, {@link Memory}, {@link BasicPOM}, and the active Cucumber
 * {@link Scenario}) so step definitions and hooks never rely on static mutable state.</p>
 */
public class TestContext {

	private static final Logger logger = LoggerFactory.getLogger(TestContext.class);

	private final Config config;
	private final LocatorsManager locators;
	private final URLManager urls;
	private final Memory memory;
	private final BasicPOM pom;
	private Scenario scenario;

	/**
	 * Constructs the scenario context. Wired automatically by Cucumber PicoContainer.
	 *
	 * @param config   scenario configuration and WebDriver lifecycle manager
	 * @param locators XPath locator resolver
	 * @param urls     page placeholder and URL resolver
	 * @param memory   scenario-scoped key-value store
	 * @param pom      base Page Object Model
	 */
	public TestContext(Config config, LocatorsManager locators, URLManager urls, Memory memory, BasicPOM pom) {
		this.config = config;
		this.locators = locators;
		this.urls = urls;
		this.memory = memory;
		this.pom = pom;
	}

	/**
	 * Returns the scenario configuration and WebDriver manager.
	 *
	 * @return scenario configuration and WebDriver manager
	 */
	public Config getConfig() {
		return config;
	}

	/**
	 * Returns the XPath locator resolver.
	 *
	 * @return XPath locator resolver
	 */
	public LocatorsManager getLocators() {
		return locators;
	}

	/**
	 * Returns the page URL resolver.
	 *
	 * @return page URL resolver
	 */
	public URLManager getUrls() {
		return urls;
	}

	/**
	 * Returns the scenario-scoped key-value memory store.
	 *
	 * @return scenario-scoped key-value memory store
	 */
	public Memory getMemory() {
		return memory;
	}

	/**
	 * Returns the base Page Object Model composed of browser capabilities.
	 *
	 * @return base Page Object Model composed of browser capabilities
	 */
	public BasicPOM getPom() {
		return pom;
	}

	/**
	 * Returns the active Cucumber scenario bound to this context.
	 *
	 * @return active Cucumber scenario, or {@code null} outside scenario execution
	 */
	public Scenario getScenario() {
		return scenario;
	}

	/**
	 * Binds the running Cucumber scenario to this context (invoked by {@code Hooks.@Before}).
	 *
	 * @param scenario active Cucumber scenario
	 */
	public void setScenario(Scenario scenario) {
		this.scenario = scenario;
	}

	/**
	 * Captures a PNG screenshot if and only if a WebDriver session is active, attaches
	 * it to the Cucumber scenario report, writes a copy to {@link Config#getScreenshotsDir()},
	 * and emits the {@code [[SCREENSHOT:<filename>]]} marker consumed by {@code console/server.js}.
	 */
	public void takeScreenshot() {
		if (!config.isDriverActive()) {
			logger.debug("Skipping screenshot because no WebDriver session is active.");
			return;
		}
		try {
			byte[] pngBytes = ((TakesScreenshot) config.getDriver()).getScreenshotAs(OutputType.BYTES);

			if (scenario != null) {
				scenario.attach(pngBytes, "image/png", scenario.getName() + ".png");
			}

			String screenshotsDir = config.getScreenshotsDir();
			if (screenshotsDir != null && !screenshotsDir.isBlank()) {
				String filename = "screenshot_" + Instant.now().toEpochMilli() + "_"
						+ UUID.randomUUID().toString().substring(0, 8) + ".png";
				Path destPath = Path.of(screenshotsDir, filename);
				Files.createDirectories(destPath.getParent());
				Files.write(destPath, pngBytes);
				// Contract marker parsed line-by-line by console/server.js SSE stream
				System.out.println("[[SCREENSHOT:" + filename + "]]");
			}
		} catch (WebDriverException | IOException e) {
			logger.warn("Unable to capture screenshot: {}", e.getMessage());
		}
	}
}
