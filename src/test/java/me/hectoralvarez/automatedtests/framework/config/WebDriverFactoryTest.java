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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URL;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariOptions;

class WebDriverFactoryTest {

	@Test
	void testBuildsChromeOptionsWithCustomCapabilities() {
		Properties props = new Properties();
		props.setProperty("browser", "chrome");
		props.setProperty("headless", "true");
		props.setProperty("browser.accept_insecure_certs", "true");
		props.setProperty("browser.proxy", "127.0.0.1:8080");
		props.setProperty("browser.user_agent", "FrameworkAutoBot/1.0");
		props.setProperty("browser.download_dir", "/tmp/downloads");
		props.setProperty("browser.args", "--lang=en-US, --disable-gpu");

		Config config = Config.fromProperties(props);
		ChromeOptions options = assertInstanceOf(ChromeOptions.class, WebDriverFactory.buildOptions(config));

		assertTrue(Boolean.TRUE.equals(options.getCapability("acceptInsecureCerts")));
		assertNotNull(options.getCapability("proxy"));
		String serialized = options.asMap().toString();
		assertTrue(serialized.contains("--headless=new"));
		assertTrue(serialized.contains("--user-agent=FrameworkAutoBot/1.0"));
		assertTrue(serialized.contains("--lang=en-US"));
		assertTrue(serialized.contains("--disable-gpu"));
		assertTrue(serialized.contains("/tmp/downloads"));
	}

	@Test
	void testBuildsFirefoxEdgeAndSafariOptions() {
		Properties ffProps = new Properties();
		ffProps.setProperty("browser", "firefox");
		ffProps.setProperty("headless", "true");
		ffProps.setProperty("browser.user_agent", "CustomFF");
		FirefoxOptions ffOptions = assertInstanceOf(
				FirefoxOptions.class, WebDriverFactory.buildOptions(Config.fromProperties(ffProps)));
		assertTrue(ffOptions.asMap().toString().contains("-headless"));
		assertTrue(ffOptions.asMap().toString().contains("CustomFF"));

		Properties edgeProps = new Properties();
		edgeProps.setProperty("browser", "edge");
		edgeProps.setProperty("headless", "true");
		EdgeOptions edgeOptions = assertInstanceOf(
				EdgeOptions.class, WebDriverFactory.buildOptions(Config.fromProperties(edgeProps)));
		assertTrue(edgeOptions.asMap().toString().contains("--headless=new"));

		Properties safariProps = new Properties();
		safariProps.setProperty("browser", "safari");
		assertInstanceOf(SafariOptions.class, WebDriverFactory.buildOptions(Config.fromProperties(safariProps)));
	}

	@Test
	void testRejectsUnsupportedBrowser() {
		Properties props = new Properties();
		props.setProperty("browser", "opera-mini");
		Config config = Config.fromProperties(props);
		assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.buildOptions(config));
	}

	@Test
	void testValidatesRemoteGridUrl() {
		URL valid = WebDriverFactory.parseRemoteUrl("http://localhost:4444/wd/hub");
		assertEquals("http://localhost:4444/wd/hub", valid.toString());

		assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.parseRemoteUrl(""));
		assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.parseRemoteUrl("ftp://grid:4444"));
		assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.parseRemoteUrl("not a url"));
	}
}
