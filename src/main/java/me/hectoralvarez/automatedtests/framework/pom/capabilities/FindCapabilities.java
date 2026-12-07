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

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;

/**
 * Multi-strategy element lookup capabilities backed by {@link LocatorsManager}
 * and explicit waits.
 */
public class FindCapabilities {

	private final Config config;
	private final LocatorsManager locators;
	private final WaitCapabilities wait;

	/**
	 * Creates standalone lookup capabilities with a dedicated {@link WaitCapabilities}.
	 *
	 * @param config   scenario configuration providing the {@code WebDriver}
	 * @param locators multi-strategy locator resolver
	 */
	public FindCapabilities(Config config, LocatorsManager locators) {
		this(config, locators, new WaitCapabilities(config, locators));
	}

	/**
	 * Creates lookup capabilities reusing an existing {@link WaitCapabilities} instance.
	 *
	 * @param config   scenario configuration providing the {@code WebDriver}
	 * @param locators multi-strategy locator resolver
	 * @param wait     shared wait capabilities
	 */
	public FindCapabilities(Config config, LocatorsManager locators, WaitCapabilities wait) {
		this.config = config;
		this.locators = locators;
		this.wait = wait;
	}

	/**
	 * Waits up to {@link Config#getShortWait()} for an element to become visible
	 * and returns it.
	 *
	 * @param locator locator key or selector expression
	 * @return visible {@link WebElement}
	 */
	public WebElement element(String locator) {
		return element(locator, config.getShortWait());
	}

	/**
	 * Waits up to {@code timeout} for an element to become visible and returns it.
	 *
	 * @param locator locator key or selector expression
	 * @param timeout maximum wait duration
	 * @return visible {@link WebElement}
	 */
	public WebElement element(String locator, Duration timeout) {
		return wait.forElementToBeVisible(locator, timeout);
	}

	/**
	 * Waits up to {@link Config#getShortWait()} for a visible descendant element
	 * scoped strictly under {@code parent}.
	 *
	 * @param parent  parent container element
	 * @param locator locator key or selector expression
	 * @return visible descendant {@link WebElement}
	 */
	public WebElement element(WebElement parent, String locator) {
		By relativeBy = locators.getRelativeBy(locator);
		return new WebDriverWait(config.getDriver(), config.getShortWait())
				.until(driver -> {
					List<WebElement> matches = parent.findElements(relativeBy);
					for (WebElement candidate : matches) {
						if (candidate.isDisplayed()) {
							return candidate;
						}
					}
					return null;
				});
	}

	/**
	 * Immediately finds all DOM elements matching {@code locator} without waiting.
	 *
	 * @param locator locator key or selector expression
	 * @return list of matching {@link WebElement} instances (empty if none found)
	 */
	public List<WebElement> elements(String locator) {
		By by = locators.getBy(locator);
		return config.getDriver().findElements(by);
	}

	/**
	 * Immediately finds all descendant DOM elements under {@code parent} matching {@code locator}.
	 *
	 * @param parent  parent container element
	 * @param locator locator key or selector expression
	 * @return list of matching descendant {@link WebElement} instances
	 */
	public List<WebElement> elements(WebElement parent, String locator) {
		By relativeBy = locators.getRelativeBy(locator);
		return parent.findElements(relativeBy);
	}

	/**
	 * Returns the element at 0-based {@code position} among all matches for {@code locator}.
	 *
	 * @param locator  locator key or selector expression
	 * @param position 0-based index
	 * @return matching {@link WebElement}, or {@code null} if index is out of bounds
	 */
	public WebElement element(String locator, int position) {
		List<WebElement> elements = elements(locator);
		if (elements != null && position >= 0 && position < elements.size()) {
			return elements.get(position);
		}
		return null;
	}

	/**
	 * Returns the descendant element at 0-based {@code position} under {@code parent}.
	 *
	 * @param parent   parent container element
	 * @param locator  locator key or selector expression
	 * @param position 0-based index
	 * @return matching descendant {@link WebElement}, or {@code null} if index is out of bounds
	 */
	public WebElement element(WebElement parent, String locator, int position) {
		List<WebElement> elements = elements(parent, locator);
		if (elements != null && position >= 0 && position < elements.size()) {
			return elements.get(position);
		}
		return null;
	}
}
