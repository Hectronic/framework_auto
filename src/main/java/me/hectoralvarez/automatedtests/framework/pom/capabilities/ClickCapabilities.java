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

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;
import me.hectoralvarez.automatedtests.framework.utils.RetryUtils;

/**
 * Click interaction capabilities with explicit clickability waits, stale-element
 * recovery, automatic scroll-and-retry on click interception, and opt-in JavaScript
 * click fallback ({@code click.js_fallback=true}).
 */
public class ClickCapabilities {

	private static final Logger logger = LoggerFactory.getLogger(ClickCapabilities.class);

	private final Config config;
	private final WaitCapabilities wait;
	private final FindCapabilities find;
	private final ScrollCapabilities scroll;

	/**
	 * Creates standalone click capabilities.
	 *
	 * @param config   scenario configuration providing the {@code WebDriver}
	 * @param locators multi-strategy locator resolver
	 */
	public ClickCapabilities(Config config, LocatorsManager locators) {
		this(
				config,
				new WaitCapabilities(config, locators),
				new FindCapabilities(config, locators),
				new ScrollCapabilities(config)
		);
	}

	/**
	 * Creates click capabilities reusing shared wait, lookup, and scroll capabilities.
	 *
	 * @param config scenario configuration
	 * @param wait   shared wait capabilities
	 * @param find   shared lookup capabilities
	 * @param scroll shared scroll capabilities
	 */
	public ClickCapabilities(Config config, WaitCapabilities wait, FindCapabilities find, ScrollCapabilities scroll) {
		this.config = config;
		this.wait = wait;
		this.find = find;
		this.scroll = scroll;
	}

	/**
	 * Waits until the element matching {@code locator} is clickable and clicks it,
	 * recovering automatically from transient stale references and click interceptions.
	 *
	 * @param locator locator key or selector expression
	 */
	public void element(String locator) {
		RetryUtils.retryOnStale(() -> {
			WebElement target = wait.forElementToBeClickable(locator);
			clickWithInterceptionRecovery(target, locator);
		});
	}

	/**
	 * Clicks the element at 0-based {@code index} among all matches for {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 * @param index   0-based element index
	 * @throws IndexOutOfBoundsException if {@code index} is out of range for the matched elements
	 */
	public void element(String locator, int index) {
		RetryUtils.retryOnStale(() -> {
			List<WebElement> elements = find.elements(locator);
			if (index < 0 || index >= elements.size()) {
				throw new IndexOutOfBoundsException(
						"Element index " + index + " out of bounds for locator '" + locator
								+ "' (matched " + elements.size() + " element(s))");
			}
			WebElement target = wait.forElementToBeClickable(elements.get(index));
			clickWithInterceptionRecovery(target, locator);
		});
	}

	/**
	 * Finds a descendant element under {@code parent}, waits until clickable, and clicks it.
	 *
	 * @param parent  parent container element
	 * @param locator locator key or selector expression
	 */
	public void element(WebElement parent, String locator) {
		RetryUtils.retryOnStale(() -> {
			WebElement target = wait.forElementToBeClickable(find.element(parent, locator));
			clickWithInterceptionRecovery(target, locator);
		});
	}

	private void clickWithInterceptionRecovery(WebElement element, String locator) {
		try {
			element.click();
		} catch (ElementClickInterceptedException firstError) {
			logger.debug("Click intercepted on '{}'; scrolling into center view and retrying.", locator);
			scroll.toElement(element);
			try {
				element.click();
			} catch (ElementClickInterceptedException secondError) {
				if (config.isJsClickFallback()) {
					logger.warn("Click still intercepted on '{}'; using opt-in JavaScript click fallback.", locator);
					((JavascriptExecutor) config.getDriver()).executeScript("arguments[0].click();", element);
				} else {
					throw secondError;
				}
			}
		}
	}
}
