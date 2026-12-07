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

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import me.hectoralvarez.automatedtests.framework.context.TestContext;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;
import me.hectoralvarez.automatedtests.framework.utils.Assert;

/**
 * Reusable Cucumber step definitions for page navigation, window/iframe switching,
 * readiness waits, and URL assertions.
 */
public class NavigationSteps {

	private final TestContext context;
	private final BasicPOM pom;

	/**
	 * Constructs navigation step definitions wired by Cucumber PicoContainer.
	 *
	 * @param context scenario-scoped dependency container
	 */
	public NavigationSteps(TestContext context) {
		this.context = context;
		this.pom = context.getPom();
	}

	/**
	 * Ensures the browser is at {@code page}, navigating if needed and asserting the resulting URL.
	 *
	 * @param page page placeholder, relative path, or absolute URL
	 */
	@Given("the user is navigating at {string}")
	public void navigateAt(String page) {
		navigateAndAssert(page);
	}

	/**
	 * Ensures the browser is at {@code url}, navigating if needed and asserting the resulting URL.
	 *
	 * @param url page placeholder, relative path, or absolute URL
	 */
	@Given("the user is at {string}")
	public void ensureUserAt(String url) {
		navigateAndAssert(url);
	}

	/**
	 * Ensures the browser is at the page identified by placeholder {@code page}.
	 *
	 * @param page page placeholder from {@code uris.properties}
	 */
	@Given("the user is at {string} page")
	public void ensureUserAtPage(String page) {
		navigateAndAssert(page);
	}

	/**
	 * Navigates the browser to {@code page} if the current URL differs.
	 *
	 * @param page page placeholder, relative path, or absolute URL
	 */
	@When("the user navigates to {string}")
	public void navigateTo(String page) {
		String expectedUrl = context.getUrls().getUrl(page);
		String currentUrl = pom.getUrl();
		if (!expectedUrl.equals(currentUrl)) {
			pom.navigateToPage(page);
		}
	}

	/** Waits explicitly until {@code document.readyState} equals {@code "complete"}. */
	@When("the user waits for page to load")
	public void waitForPageToLoad() {
		pom.waiting().forPageToLoad();
	}

	/**
	 * Switches browser context into the iframe located by {@code locator}.
	 *
	 * @param locator iframe locator key or selector expression
	 */
	@When("the user switches to iframe {string}")
	public void switchToIframe(String locator) {
		pom.switchToIframe(locator);
	}

	/** Switches browser context back to the top-level page document. */
	@When("the user switches to default content")
	public void switchToDefaultContent() {
		pom.switchToDefaultContent();
	}

	/** Waits for a second browser window/tab to appear and switches focus to it. */
	@When("the user switches to the new window")
	public void switchToNewWindow() {
		pom.changeWindow();
	}

	/**
	 * Asserts that the current browser URL matches {@code url}.
	 *
	 * @param url expected page placeholder or absolute URL
	 */
	@Then("the user is at url {string}")
	public void assertAtUrl(String url) {
		String expectedUrl = context.getUrls().getUrl(url);
		String currentUrl = pom.getUrl();
		Assert.assertEquals(expectedUrl, currentUrl);
	}

	/**
	 * Asserts that the browser is located on {@code page}.
	 *
	 * @param page expected page placeholder or URL
	 */
	@Then("the user is located on the page {string}")
	public void assertLocatedOnPage(String page) {
		assertAtUrl(page);
	}

	/**
	 * Alias for {@link #assertLocatedOnPage(String)}.
	 *
	 * @param page expected page placeholder or URL
	 */
	@Then("the user can see the {string} page")
	public void assertCanSeePage(String page) {
		assertLocatedOnPage(page);
	}

	/** Reloads the active page. */
	@When("the user refreshes the screen")
	public void refreshScreen() {
		pom.refreshPage();
	}

	private void navigateAndAssert(String page) {
		String expectedUrl = context.getUrls().getUrl(page);
		String currentUrl = pom.getUrl();
		if (!expectedUrl.equals(currentUrl)) {
			pom.navigateToPage(page);
		}
		currentUrl = pom.getUrl();
		Assert.assertEquals(expectedUrl, currentUrl);
	}
}
