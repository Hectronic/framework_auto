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
package me.hectoralvarez.automatedtests.framework.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import me.hectoralvarez.automatedtests.framework.config.ScreenshotMode;
import me.hectoralvarez.automatedtests.framework.context.TestContext;

/**
 * Cucumber lifecycle hooks responsible for binding scenario metadata, executing
 * configurable screenshot capture, and guaranteeing {@code WebDriver} teardown
 * after every scenario.
 */
public class Hooks {

	private final TestContext context;

	/**
	 * Constructs hooks wired by Cucumber PicoContainer.
	 *
	 * @param context scenario-scoped dependency container
	 */
	public Hooks(TestContext context) {
		this.context = context;
	}

	/**
	 * Attaches the running Cucumber {@link Scenario} to {@link TestContext} before
	 * the first step executes.
	 *
	 * @param scenario active Cucumber scenario
	 */
	@Before
	public void setUpScenario(Scenario scenario) {
		context.setScenario(scenario);
	}

	/**
	 * Captures a screenshot after each step when {@link ScreenshotMode#EVERY_STEP} is active.
	 */
	@AfterStep
	public void afterStep() {
		if (context.getConfig().getScreenshotMode() == ScreenshotMode.EVERY_STEP) {
			context.takeScreenshot();
		}
	}

	/**
	 * Captures a failure screenshot when {@link ScreenshotMode#ON_FAILURE} is active and
	 * unconditionally terminates any open {@code WebDriver} session.
	 *
	 * @param scenario finished Cucumber scenario
	 */
	@After
	public void tearDownScenario(Scenario scenario) {
		try {
			if (context.getConfig().getScreenshotMode() == ScreenshotMode.ON_FAILURE && scenario.isFailed()) {
				context.takeScreenshot();
			}
		} finally {
			context.getConfig().closeBrowser();
		}
	}
}
