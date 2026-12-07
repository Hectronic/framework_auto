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
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;

/**
 * Explicit wait capabilities built on top of Selenium's {@link WebDriverWait}.
 *
 * <p>Uses configurable timeout values from {@link Config} ({@code wait.*}) while
 * exposing standard default constants for callers that need explicit durations.</p>
 */
public class WaitCapabilities {

	/** Default extra-short explicit wait timeout (1 second). */
	public static final Duration EXTRA_SHORT_WAIT = Duration.ofSeconds(1);
	/** Default short explicit wait timeout (3 seconds). */
	public static final Duration SHORT_WAIT = Duration.ofSeconds(3);
	/** Default medium explicit wait timeout (6 seconds). */
	public static final Duration MEDIUM_WAIT = Duration.ofSeconds(6);
	/** Default long explicit wait timeout (12 seconds). */
	public static final Duration LONG_WAIT = Duration.ofSeconds(12);
	/** Default extra-long explicit wait timeout (24 seconds). */
	public static final Duration EXTRA_LONG_WAIT = Duration.ofSeconds(24);

	private final Config config;
	private final LocatorsManager locators;

	/**
	 * Creates explicit wait capabilities for the active scenario.
	 *
	 * @param config   scenario configuration providing the {@code WebDriver} and wait durations
	 * @param locators multi-strategy locator resolver
	 */
	public WaitCapabilities(Config config, LocatorsManager locators) {
		this.config = config;
		this.locators = locators;
	}

	/**
	 * Waits until an element matching {@code locator} is present and visible.
	 *
	 * @param locator  locator key or selector expression
	 * @param duration maximum wait timeout
	 * @return visible {@link WebElement}
	 */
	public WebElement forElementToBeVisible(String locator, Duration duration) {
		By by = locators.getBy(locator);
		return new WebDriverWait(config.getDriver(), duration)
				.until(ExpectedConditions.visibilityOfElementLocated(by));
	}

	/**
	 * Waits until all elements matching {@code locator} are visible.
	 *
	 * @param locator  locator key or selector expression
	 * @param duration maximum wait timeout
	 * @return list of visible {@link WebElement} instances
	 */
	public List<WebElement> forElementsToBeVisible(String locator, Duration duration) {
		By by = locators.getBy(locator);
		return new WebDriverWait(config.getDriver(), duration)
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(by));
	}

	/**
	 * Waits up to {@link Config#getShortWait()} until an element matching {@code locator}
	 * disappears or becomes hidden.
	 *
	 * @param locator locator key or selector expression
	 */
	public void forElementToNotBeVisible(String locator) {
		forElementToNotBeVisible(locator, config.getShortWait());
	}

	/**
	 * Waits until an element matching {@code locator} disappears or becomes hidden.
	 *
	 * @param locator  locator key or selector expression
	 * @param duration maximum wait timeout
	 */
	public void forElementToNotBeVisible(String locator, Duration duration) {
		By by = locators.getBy(locator);
		new WebDriverWait(config.getDriver(), duration)
				.until(ExpectedConditions.invisibilityOfElementLocated(by));
	}

	/**
	 * Waits up to {@link Config#getLongWait()} until an element matching {@code locator} is clickable.
	 *
	 * @param locator locator key or selector expression
	 * @return clickable {@link WebElement}
	 */
	public WebElement forElementToBeClickable(String locator) {
		return forElementToBeClickable(locator, config.getLongWait());
	}

	/**
	 * Waits up to {@code duration} until an element matching {@code locator} is clickable.
	 *
	 * @param locator  locator key or selector expression
	 * @param duration maximum wait timeout
	 * @return clickable {@link WebElement}
	 */
	public WebElement forElementToBeClickable(String locator, Duration duration) {
		By by = locators.getBy(locator);
		return new WebDriverWait(config.getDriver(), duration)
				.until(ExpectedConditions.elementToBeClickable(by));
	}

	/**
	 * Waits up to {@link Config#getLongWait()} until the given {@link WebElement} is clickable.
	 *
	 * @param element already located {@link WebElement}
	 * @return clickable {@link WebElement}
	 */
	public WebElement forElementToBeClickable(WebElement element) {
		return new WebDriverWait(config.getDriver(), config.getLongWait())
				.until(ExpectedConditions.elementToBeClickable(element));
	}

	/**
	 * Waits up to {@link Config#getLongWait()} until {@code document.readyState} equals {@code "complete"}.
	 */
	public void forPageToLoad() {
		new WebDriverWait(config.getDriver(), config.getLongWait())
				.until(webDriver -> "complete".equals(
						((JavascriptExecutor) webDriver).executeScript("return document.readyState")));
	}
}
