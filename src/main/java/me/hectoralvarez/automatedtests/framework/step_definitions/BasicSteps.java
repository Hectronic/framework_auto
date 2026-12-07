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

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import me.hectoralvarez.automatedtests.framework.action.actions.OpenBrowserAction;
import me.hectoralvarez.automatedtests.framework.context.TestContext;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;
import me.hectoralvarez.automatedtests.framework.utils.Assert;

/**
 * Reusable Cucumber step definitions for common browser interactions, form controls,
 * scenario memory, and element assertions.
 */
public class BasicSteps {

	private static final Logger logger = LoggerFactory.getLogger(BasicSteps.class);

	private final TestContext context;
	private final BasicPOM pom;

	/**
	 * Constructs step definitions wired by Cucumber PicoContainer.
	 *
	 * @param context scenario-scoped dependency container
	 */
	public BasicSteps(TestContext context) {
		this.context = context;
		this.pom = context.getPom();
	}

	/** Opens the configured browser session explicitly. */
	@Given("the user opens the browser")
	public void openBrowser() {
		new OpenBrowserAction(context).execute();
	}

	/**
	 * Accepts the cookie consent banner ({@code ACCEPT_COOKIE_CONSENT}) once per scenario
	 * if visible; logs and continues when no banner is displayed.
	 */
	@Given("the user has accepted the cookies")
	public void acceptCookies() {
		if (context.getConfig().isCookiesAccepted()) {
			return;
		}
		try {
			pom.click().element("ACCEPT_COOKIE_CONSENT");
			context.getConfig().setCookiesAccepted(true);
		} catch (WebDriverException e) {
			logger.info("Cookies banner not found or already accepted: {}", e.getMessage());
		}
	}

	/**
	 * Clicks the element resolved by {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 */
	@When("the user clicks on element {string}")
	public void clickOnElement(String locator) {
		pom.click().element(locator);
	}

	/**
	 * Clicks the button resolved by {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 */
	@When("the user clicks {string} button")
	public void clickButton(String locator) {
		pom.click().element(locator);
	}

	/**
	 * Clicks the element resolved by {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 */
	@When("the user clicks {string} element")
	public void clickElement(String locator) {
		pom.click().element(locator);
	}

	/**
	 * Types {@code text} into the editable element resolved by {@code locator}.
	 *
	 * @param text    text to enter
	 * @param locator locator key or selector expression
	 */
	@When("the user types {string} into {string}")
	public void typeIntoElement(String text, String locator) {
		pom.keyboard().input(locator, text);
	}

	/**
	 * Clears the value of the editable element resolved by {@code locator}.
	 *
	 * @param locator locator key or selector expression
	 */
	@When("the user clears {string}")
	public void clearElement(String locator) {
		pom.clear(locator);
	}

	/**
	 * Clears any existing content and types {@code text} into {@code locator}.
	 *
	 * @param text    text to enter
	 * @param locator locator key or selector expression
	 */
	@When("the user clears and types {string} into {string}")
	public void clearAndTypeIntoElement(String text, String locator) {
		pom.clear(locator);
		pom.keyboard().input(locator, text);
	}

	/**
	 * Selects an option by its visible label in a {@code <select>} dropdown.
	 *
	 * @param optionText visible option text
	 * @param locator    dropdown locator key or selector expression
	 */
	@When("the user selects {string} in {string}")
	public void selectOptionInDropdown(String optionText, String locator) {
		pom.selectOptionByText(locator, optionText);
	}

	/**
	 * Stores the visible text of {@code locator} into scenario-scoped {@code Memory} under {@code key}.
	 *
	 * @param locator locator key or selector expression
	 * @param key     memory key name
	 */
	@When("the user remembers text of {string} as {string}")
	public void rememberElementText(String locator, String key) {
		context.getMemory().remember(key, pom.getText(locator));
	}

	/**
	 * Pauses browser actions for {@code seconds} second(s).
	 *
	 * @param seconds duration in seconds
	 */
	@When("the user waits {int} second(s)")
	public void waitSeconds(Integer seconds) {
		pom.waitFor(seconds);
	}

	/** Accepts the active browser alert dialog. */
	@When("the user accepts the alert")
	public void acceptAlert() {
		pom.acceptAlert();
	}

	/**
	 * Asserts that {@code locator} has HTML attribute {@code attribute} equal to {@code value}.
	 *
	 * @param locator   locator key or selector expression
	 * @param attribute HTML attribute name
	 * @param value     expected attribute value
	 */
	@Then("element {string} should have attribute {string} with value {string}")
	public void assertElementAttribute(String locator, String attribute, String value) {
		Assert.assertEquals(value, pom.getElementAttribute(locator, attribute));
	}

	/**
	 * Asserts that the input/control {@code locator} has HTML {@code value} equal to {@code value}.
	 *
	 * @param locator locator key or selector expression
	 * @param value   expected input value
	 */
	@Then("element {string} should have value {string}")
	public void assertElementValue(String locator, String value) {
		Assert.assertEquals(value, pom.getValue(locator));
	}

	/**
	 * Asserts that {@code locator}'s CSS {@code class} attribute contains {@code expectedClass}.
	 *
	 * @param locator       locator key or selector expression
	 * @param expectedClass CSS class name substring
	 */
	@Then("element {string} should have class containing {string}")
	public void assertElementClassContains(String locator, String expectedClass) {
		pom.checkThatClassContains(locator, expectedClass);
	}

	/**
	 * Asserts that the text inside {@code element} contains {@code query}.
	 *
	 * @param query   expected text substring
	 * @param element locator key or selector expression
	 */
	@Then("the user sees {string} at {string}")
	public void assertTextAtElement(String query, String element) {
		String text = pom.getText(element);
		Assert.assertContains(text, query);
	}

	/**
	 * Asserts that the text inside {@code element} contains the value previously stored
	 * in scenario memory under {@code key}.
	 *
	 * @param key     memory key previously saved via {@link #rememberElementText(String, String)}
	 * @param element locator key or selector expression
	 */
	@Then("the user sees remembered {string} at {string}")
	public void assertRememberedTextAtElement(String key, String element) {
		String expected = context.getMemory().remember(key);
		Assert.assertNotNull(expected);
		Assert.assertContains(pom.getText(element), expected);
	}

	/**
	 * Asserts that at least one element matching {@code element} is currently displayed.
	 *
	 * @param element locator key or selector expression
	 */
	@Then("the user can see element {string}")
	public void assertElementVisible(String element) {
		Assert.assertTrue("Expected element to be visible: " + element, pom.vision().isVisible(element));
	}

	/**
	 * Waits up to {@code wait.short} for {@code element} to disappear and asserts it is not visible.
	 *
	 * @param element locator key or selector expression
	 */
	@Then("the user cannot see element {string}")
	public void assertElementNotVisible(String element) {
		try {
			pom.waiting().forElementToNotBeVisible(element);
		} catch (TimeoutException ignored) {
			// Fall through to assertion for a clear failure message.
		}
		Assert.assertFalse("Expected element to be hidden or absent: " + element, pom.vision().isVisible(element));
	}

	/**
	 * Asserts the exact number of DOM elements matching {@code locator}.
	 *
	 * @param expectedCount expected match count
	 * @param locator       locator key or selector expression
	 */
	@Then("the user sees {int} element(s) matching {string}")
	public void assertElementCount(Integer expectedCount, String locator) {
		Assert.assertEquals(expectedCount.intValue(), pom.vision().countElements(locator));
	}

	/** Explicitly closes the active browser session mid-scenario. */
	@Then("the user closes the browser")
	public void closeBrowser() {
		context.getConfig().closeBrowser();
	}
}
