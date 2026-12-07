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
package me.hectoralvarez.automatedtests.framework.pom;

import java.time.Duration;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;
import me.hectoralvarez.automatedtests.framework.config.URLManager;
import me.hectoralvarez.automatedtests.framework.pom.capabilities.ClickCapabilities;
import me.hectoralvarez.automatedtests.framework.pom.capabilities.FindCapabilities;
import me.hectoralvarez.automatedtests.framework.pom.capabilities.KeyboardCapabilities;
import me.hectoralvarez.automatedtests.framework.pom.capabilities.ScrollCapabilities;
import me.hectoralvarez.automatedtests.framework.pom.capabilities.VisionCapabilities;
import me.hectoralvarez.automatedtests.framework.pom.capabilities.WaitCapabilities;
import me.hectoralvarez.automatedtests.framework.utils.Assert;
import me.hectoralvarez.automatedtests.framework.utils.RetryUtils;
import me.hectoralvarez.automatedtests.framework.utils.Utils;

/**
 * Base Page Object Model composed of shared, fine-grained browser interaction capabilities.
 *
 * <p>Custom Page Objects should extend this class and interact with the browser through
 * {@link #waiting()}, {@link #find()}, {@link #click()}, {@link #vision()},
 * {@link #scroll()}, and {@link #keyboard()}.</p>
 */
public class BasicPOM {

	/** Convenience alias for {@link WaitCapabilities#EXTRA_SHORT_WAIT}. */
	public static final Duration EXTRA_SHORT_WAIT = WaitCapabilities.EXTRA_SHORT_WAIT;
	/** Convenience alias for {@link WaitCapabilities#SHORT_WAIT}. */
	public static final Duration SHORT_WAIT = WaitCapabilities.SHORT_WAIT;
	/** Convenience alias for {@link WaitCapabilities#MEDIUM_WAIT}. */
	public static final Duration MEDIUM_WAIT = WaitCapabilities.MEDIUM_WAIT;
	/** Convenience alias for {@link WaitCapabilities#LONG_WAIT}. */
	public static final Duration LONG_WAIT = WaitCapabilities.LONG_WAIT;
	/** Convenience alias for {@link WaitCapabilities#EXTRA_LONG_WAIT}. */
	public static final Duration EXTRA_LONG_WAIT = WaitCapabilities.EXTRA_LONG_WAIT;

	/** Scenario configuration and WebDriver lifecycle manager. */
	protected final Config config;
	/** Multi-strategy locator catalog resolver. */
	protected final LocatorsManager locators;
	/** Page placeholder and URL resolver. */
	protected final URLManager urls;

	/** Shared explicit wait capabilities. */
	protected final WaitCapabilities wait;
	/** Shared element lookup capabilities. */
	protected final FindCapabilities find;
	/** Shared click interaction capabilities. */
	protected final ClickCapabilities click;
	/** Shared visibility and counting capabilities. */
	protected final VisionCapabilities vision;
	/** Shared viewport scrolling capabilities. */
	protected final ScrollCapabilities scroll;
	/** Shared keyboard input capabilities. */
	protected final KeyboardCapabilities keyboard;

	/**
	 * Constructs a {@link BasicPOM} composing a shared graph of browser capabilities.
	 * Wired automatically by Cucumber PicoContainer.
	 *
	 * @param config   scenario configuration and WebDriver manager
	 * @param locators multi-strategy locator resolver
	 * @param urls     page placeholder and URL resolver
	 */
	public BasicPOM(Config config, LocatorsManager locators, URLManager urls) {
		this.config = config;
		this.locators = locators;
		this.urls = urls;
		this.wait = new WaitCapabilities(config, locators);
		this.scroll = new ScrollCapabilities(config);
		this.find = new FindCapabilities(config, locators, this.wait);
		this.click = new ClickCapabilities(config, this.wait, this.find, this.scroll);
		this.vision = new VisionCapabilities(this.find);
		this.keyboard = new KeyboardCapabilities(this.find, this.scroll);
	}

	/**
	 * Returns explicit wait capabilities.
	 *
	 * @return explicit wait capabilities
	 */
	public WaitCapabilities waiting() {
		return wait;
	}

	/**
	 * Returns element lookup capabilities.
	 *
	 * @return element lookup capabilities
	 */
	public FindCapabilities find() {
		return find;
	}

	/**
	 * Returns click capabilities.
	 *
	 * @return click capabilities
	 */
	public ClickCapabilities click() {
		return click;
	}

	/**
	 * Returns visibility and element-counting capabilities.
	 *
	 * @return visibility and element-counting capabilities
	 */
	public VisionCapabilities vision() {
		return vision;
	}

	/**
	 * Returns viewport scroll capabilities.
	 *
	 * @return viewport scroll capabilities
	 */
	public ScrollCapabilities scroll() {
		return scroll;
	}

	/**
	 * Returns keyboard input capabilities.
	 *
	 * @return keyboard input capabilities
	 */
	public KeyboardCapabilities keyboard() {
		return keyboard;
	}

	/**
	 * Asserts that the {@code class} HTML attribute of {@code locator} contains {@code text}.
	 *
	 * @param locator locator key or selector expression
	 * @param text    expected CSS class substring
	 */
	public void checkThatClassContains(String locator, String text) {
		String cssClass = RetryUtils.retryOnStale(() -> find.element(locator).getDomAttribute("class"));
		Assert.assertContains(cssClass, text);
	}

	/**
	 * Reads the current HTML {@code value} property of an input or form control.
	 *
	 * @param locator locator key or selector expression
	 * @return current control value, or {@code null} if absent
	 */
	public String getValue(String locator) {
		return RetryUtils.retryOnStale(() -> find.element(locator).getDomProperty("value"));
	}

	/**
	 * Returns the current browser URL with any trailing slash stripped.
	 *
	 * @return normalized current URL
	 */
	public String getUrl() {
		return Utils.removeLastSlash(config.getDriver().getCurrentUrl());
	}

	/**
	 * Pauses browser actions for {@code seconds} using Selenium's {@link Actions#pause(Duration)}
	 * without blocking via {@code Thread.sleep}.
	 *
	 * @param seconds duration to pause in seconds
	 */
	public void waitFor(long seconds) {
		new Actions(config.getDriver()).pause(Duration.ofSeconds(seconds)).perform();
	}

	/**
	 * Resolves {@code uri} through {@link URLManager} and navigates the browser to it.
	 *
	 * @param uri page placeholder, relative path, or absolute HTTP(S) URL
	 */
	public void navigateToPage(String uri) {
		String targetUrl = urls.getUrl(uri);
		config.getDriver().navigate().to(targetUrl);
	}

	/**
	 * Clears the value of an editable element matching {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 */
	public void clear(String locator) {
		RetryUtils.retryOnStale(() -> find.element(locator).clear());
	}

	/**
	 * Selects all text in an editable element using the platform modifier key
	 * ({@link Keys#COMMAND} on macOS, {@link Keys#CONTROL} elsewhere).
	 *
	 * @param locator locator key or selector expression
	 */
	public void selectText(String locator) {
		Keys modifier = Config.MACOS.equalsIgnoreCase(config.getOs()) ? Keys.COMMAND : Keys.CONTROL;
		RetryUtils.retryOnStale(() -> find.element(locator).sendKeys(modifier, "a"));
	}

	/**
	 * Selects an option by its visible text inside an HTML {@code <select>} dropdown.
	 *
	 * @param locator     dropdown locator key or selector expression
	 * @param visibleText exact visible option label to select
	 */
	public void selectOptionByText(String locator, String visibleText) {
		RetryUtils.retryOnStale(() -> new Select(find.element(locator)).selectByVisibleText(visibleText));
	}

	/**
	 * Moves a focused select dropdown one option down and confirms with {@link Keys#ENTER}.
	 *
	 * @param locator locator key or selector expression
	 */
	public void changeSelectOptionDown(String locator) {
		RetryUtils.retryOnStale(() -> find.element(locator).sendKeys(Keys.ARROW_DOWN, Keys.ENTER));
	}

	/**
	 * Moves a focused select dropdown one option up and confirms with {@link Keys#ENTER}.
	 *
	 * @param locator locator key or selector expression
	 */
	public void changeSelectOptionUp(String locator) {
		RetryUtils.retryOnStale(() -> find.element(locator).sendKeys(Keys.ARROW_UP, Keys.ENTER));
	}

	/**
	 * Retrieves the visible text of {@code locator}, scrolling into view on transient
	 * {@link WebDriverException} failures and retrying on stale elements.
	 *
	 * @param locator locator key or selector expression
	 * @return visible element text
	 */
	public String getText(String locator) {
		return RetryUtils.retryOnStale(() -> {
			try {
				return find.element(locator).getText();
			} catch (WebDriverException e) {
				WebElement element = find.element(locator);
				scroll.toElement(element);
				return element.getText();
			}
		});
	}

	/** Accepts the active browser JavaScript alert dialog. */
	public void acceptAlert() {
		config.getDriver().switchTo().alert().accept();
	}

	/**
	 * Reads an HTML attribute value from the element matching {@code locator}.
	 *
	 * @param locator   locator key or selector expression
	 * @param attribute HTML attribute name
	 * @return attribute value, or {@code null} if not present
	 */
	public String getElementAttribute(String locator, String attribute) {
		return RetryUtils.retryOnStale(() -> {
			WebElement element = find.element(locator);
			String domAttr = element.getDomAttribute(attribute);
			return domAttr != null ? domAttr : element.getDomProperty(attribute);
		});
	}

	/**
	 * Switches WebDriver context into an iframe resolved via {@link LocatorsManager}.
	 *
	 * @param locator iframe locator key or selector expression
	 */
	public void switchToIframe(String locator) {
		config.switchToIframe(locators.getBy(locator));
	}

	/** Switches WebDriver context back to the top-level document. */
	public void switchToDefaultContent() {
		config.switchToDefaultContent();
	}

	/** Waits for a secondary browser window/tab and switches focus to it. */
	public void changeWindow() {
		config.changeWindow();
	}

	/** Reloads the current page via JavaScript. */
	public void refreshPage() {
		JavascriptExecutor js = (JavascriptExecutor) config.getDriver();
		js.executeScript("location.reload()");
	}
}
