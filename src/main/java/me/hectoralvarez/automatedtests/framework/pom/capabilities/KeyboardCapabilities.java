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

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;
import me.hectoralvarez.automatedtests.framework.utils.RetryUtils;

/**
 * Keyboard input capabilities with automatic scroll-into-view and stale-element recovery.
 */
public class KeyboardCapabilities {

	private final FindCapabilities find;
	private final ScrollCapabilities scroll;

	/**
	 * Creates standalone keyboard capabilities.
	 *
	 * @param config   scenario configuration providing the {@code WebDriver}
	 * @param locators multi-strategy locator resolver
	 */
	public KeyboardCapabilities(Config config, LocatorsManager locators) {
		this(new FindCapabilities(config, locators), new ScrollCapabilities(config));
	}

	/**
	 * Creates keyboard capabilities reusing shared lookup and scroll capabilities.
	 *
	 * @param find   shared lookup capabilities
	 * @param scroll shared scroll capabilities
	 */
	public KeyboardCapabilities(FindCapabilities find, ScrollCapabilities scroll) {
		this.find = find;
		this.scroll = scroll;
	}

	/**
	 * Sends a single {@link Keys#DELETE} keystroke to the element matching {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 */
	public void deleteKey(String locator) {
		RetryUtils.retryOnStale(() -> {
			WebElement webElement = find.element(locator);
			webElement.sendKeys(Keys.DELETE);
		});
	}

	/**
	 * Scrolls the target element into view and types {@code text} character by character.
	 *
	 * @param locator locator key or selector expression
	 * @param text    text to type
	 */
	public void input(String locator, String text) {
		RetryUtils.retryOnStale(() -> {
			WebElement webElement = find.element(locator);
			scroll.toElement(webElement);
			for (char c : text.toCharArray()) {
				webElement.sendKeys(String.valueOf(c));
			}
		});
	}
}
