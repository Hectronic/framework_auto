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
package me.hectoralvarez.automatedtests.framework.pom.capabilities;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import me.hectoralvarez.automatedtests.framework.config.Config;

/**
 * Viewport scrolling capabilities implemented via {@link JavascriptExecutor}.
 */
public class ScrollCapabilities {

	private static final Logger logger = LoggerFactory.getLogger(ScrollCapabilities.class);

	private final Config config;

	/**
	 * Creates scroll capabilities bound to the scenario {@link Config}.
	 *
	 * @param config scenario configuration providing the {@code WebDriver}
	 */
	public ScrollCapabilities(Config config) {
		this.config = config;
	}

	/**
	 * Scrolls the browser viewport so {@code element} is centered vertically when possible.
	 *
	 * @param element target element to bring into view
	 */
	public void toElement(WebElement element) {
		try {
			JavascriptExecutor js = (JavascriptExecutor) config.getDriver();
			js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
		} catch (WebDriverException e) {
			logger.warn("Failed to scroll element into view: {}", e.getMessage());
		}
	}
}
