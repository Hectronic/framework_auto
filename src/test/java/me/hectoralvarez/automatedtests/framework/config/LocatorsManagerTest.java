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
package me.hectoralvarez.automatedtests.framework.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class LocatorsManagerTest {

	@Test
	void testResolvesNormalizedKeysAndRawXpathFallback() {
		Properties props = new Properties();
		props.setProperty("FOOTER_LINK_CONTACT", "//*[@data-test-id=\"footer-link-contact\"]");
		LocatorsManager manager = LocatorsManager.fromProperties(props);

		assertEquals("//*[@data-test-id=\"footer-link-contact\"]", manager.getXpath("footer-link-contact"));
		assertEquals("//*[@data-test-id=\"footer-link-contact\"]", manager.getXpath("footer link contact"));
		assertEquals("//*[@data-test-id=\"footer-link-contact\"]", manager.getXpath("FOOTER_LINK_CONTACT"));
		assertEquals("//div[@class='custom']", manager.getXpath("//div[@class='custom']"));
	}

	@Test
	void testMultiStrategyByParsing() {
		Properties props = new Properties();
		props.setProperty("CSS_ITEM", "css:.demo-item");
		props.setProperty("ID_BANNER", "id:cookie-banner");
		props.setProperty("NAME_EMAIL", "name:email");
		props.setProperty("TESTID_BTN", "testid:submit-btn");
		props.setProperty("DTI_LINK", "data-test-id:nav-contact");
		props.setProperty("CLASS_CARD", "class:card");
		props.setProperty("TAG_H1", "tag:h1");
		props.setProperty("LINK_HOME", "link:Home");
		props.setProperty("PLINK_PRIV", "partial-link:Privacy");
		props.setProperty("XPATH_EXPLICIT", "xpath://section[@id='hero']");
		props.setProperty("XPATH_BARE", "//footer[@id='main']");

		LocatorsManager manager = LocatorsManager.fromProperties(props);

		assertEquals(By.cssSelector(".demo-item"), manager.getBy("css item"));
		assertEquals(By.id("cookie-banner"), manager.getBy("id-banner"));
		assertEquals(By.name("email"), manager.getBy("name_email"));
		assertEquals(By.cssSelector("[data-test-id=\"submit-btn\"]"), manager.getBy("testid-btn"));
		assertEquals(By.cssSelector("[data-test-id=\"nav-contact\"]"), manager.getBy("dti-link"));
		assertEquals(By.className("card"), manager.getBy("class-card"));
		assertEquals(By.tagName("h1"), manager.getBy("tag-h1"));
		assertEquals(By.linkText("Home"), manager.getBy("link-home"));
		assertEquals(By.partialLinkText("Privacy"), manager.getBy("plink-priv"));
		assertEquals(By.xpath("//section[@id='hero']"), manager.getBy("xpath-explicit"));
		assertEquals(By.xpath("//footer[@id='main']"), manager.getBy("xpath-bare"));

		// Relative scoping: XPath gets leading ".", CSS stays untouched.
		assertEquals(By.xpath(".//section[@id='hero']"), manager.getRelativeBy("xpath-explicit"));
		assertEquals(By.xpath(".//footer[@id='main']"), manager.getRelativeBy("xpath-bare"));
		assertEquals(By.cssSelector(".demo-item"), manager.getRelativeBy("css item"));
	}

	@Test
	void testLoadsDefaultClasspathLocators() {
		LocatorsManager manager = new LocatorsManager();
		assertEquals("//*[@id=\"accept-cookie-consent\"]", manager.getXpath("accept-cookie-consent"));
	}

	@Test
	void testRejectsNullAndEmptyPrefixedLocator() {
		LocatorsManager manager = LocatorsManager.fromProperties(new Properties());
		assertThrows(IllegalArgumentException.class, () -> manager.getXpath(null));
		assertThrows(IllegalArgumentException.class, () -> manager.getBy("css:   "));
		assertThrows(IllegalArgumentException.class, () -> manager.getBy("   "));
	}
}
