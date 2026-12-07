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

import java.util.List;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;

/**
 * Visibility, DOM presence, and element-counting checks.
 *
 * <p>All boolean checks in this class return {@code false} cleanly when an element
 * is missing, hidden, or times out, rather than throwing unchecked Selenium lookup
 * exceptions.</p>
 */
public class VisionCapabilities {

	private final FindCapabilities find;

	/**
	 * Creates standalone visibility capabilities.
	 *
	 * @param config   scenario configuration providing the {@code WebDriver}
	 * @param locators XPath locator resolver
	 */
	public VisionCapabilities(Config config, LocatorsManager locators) {
		this(new FindCapabilities(config, locators));
	}

	/**
	 * Creates visibility capabilities reusing a shared {@link FindCapabilities} instance.
	 *
	 * @param find shared lookup capabilities
	 */
	public VisionCapabilities(FindCapabilities find) {
		this.find = find;
	}

	/**
	 * Immediately checks whether at least one element matching {@code locator} is
	 * currently displayed on the page (does not wait).
	 *
	 * @param locator locator key or raw XPath
	 * @return {@code true} if at least one matching element is displayed
	 */
	public boolean isVisible(String locator) {
		List<WebElement> elements = find.elements(locator);
		for (WebElement element : elements) {
			try {
				if (element.isDisplayed()) {
					return true;
				}
			} catch (StaleElementReferenceException ignored) {
				// Ignore stale nodes and keep inspecting remaining matches.
			}
		}
		return false;
	}

	/**
	 * Immediately checks whether at least one matching element exists in the DOM,
	 * regardless of CSS visibility.
	 *
	 * @param locator locator key or raw XPath
	 * @return {@code true} if at least one node exists in the DOM
	 */
	public boolean isPresent(String locator) {
		return !find.elements(locator).isEmpty();
	}

	/**
	 * Waits up to {@link WaitCapabilities#SHORT_WAIT} for an element matching
	 * {@code locator} to become visible.
	 *
	 * @param locator locator key or raw XPath
	 * @return {@code true} if the element becomes visible before timeout, {@code false} otherwise
	 */
	public boolean isElementVisible(String locator) {
		try {
			return find.element(locator) != null;
		} catch (TimeoutException | NoSuchElementException e) {
			return false;
		}
	}

	/**
	 * Waits up to {@link WaitCapabilities#SHORT_WAIT} for a descendant element under
	 * {@code parent} to become visible.
	 *
	 * @param parent  parent container element
	 * @param locator locator key or relative XPath
	 * @return {@code true} if a matching descendant becomes visible before timeout, {@code false} otherwise
	 */
	public boolean isVisible(WebElement parent, String locator) {
		try {
			return find.element(parent, locator) != null;
		} catch (TimeoutException | NoSuchElementException e) {
			return false;
		}
	}

	/**
	 * Counts all DOM elements currently matching {@code locator}.
	 *
	 * @param locator locator key or raw XPath
	 * @return number of matching elements
	 */
	public int countElements(String locator) {
		List<WebElement> elements = find.elements(locator);
		return elements != null ? elements.size() : 0;
	}
}
