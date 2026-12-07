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

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Properties;

import org.junit.jupiter.api.Test;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;
import me.hectoralvarez.automatedtests.framework.config.URLManager;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;
import me.hectoralvarez.automatedtests.framework.utils.Memory;

class TestContextTest {

	@Test
	void testTakeScreenshotDoesNotOpenBrowserWhenInactive() {
		Config config = Config.fromProperties(new Properties());
		LocatorsManager locators = LocatorsManager.fromProperties(new Properties());
		URLManager urls = URLManager.fromProperties(config, new Properties());
		Memory memory = new Memory();
		BasicPOM pom = new BasicPOM(config, locators, urls);
		TestContext context = new TestContext(config, locators, urls, memory, pom);

		// Regression test: taking a screenshot after closeBrowser() must not spawn a new WebDriver.
		context.takeScreenshot();
		assertFalse(config.isDriverActive());
	}
}
