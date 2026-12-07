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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;

class ConfigTest {

	@Test
	void testLoadsClasspathConfigProperties() {
		Config config = new Config();
		assertEquals("chrome", config.getBrowser());
		assertEquals("pro", config.getEnv());
		assertEquals("desktop", config.getDevice());
		assertEquals(ScreenshotMode.ON_FAILURE, config.getScreenshotMode());
		assertEquals(Duration.ofSeconds(3), config.getShortWait());
		assertEquals(Duration.ofSeconds(12), config.getLongWait());
		assertFalse(config.isDriverActive());
		assertFalse(config.isRemote());
		assertFalse(config.isJsClickFallback());
	}

	@Test
	void testEnvironmentFallbackWaitOverridesAndRemoteUrl() {
		Properties props = new Properties();
		props.setProperty("env", "staging");
		props.setProperty("url_dev", "https://dev.example.com");
		props.setProperty("device", "mobile_landscape");
		props.setProperty("screenshots.mode", "every_step");
		props.setProperty("remote.url", "http://grid:4444/wd/hub");
		props.setProperty("wait.short", "5");
		props.setProperty("wait.medium", "invalid");
		props.setProperty("wait.long", "20");
		props.setProperty("click.js_fallback", "true");
		props.setProperty("browser.args", "--lang=es-ES, --mute-audio");

		Config config = Config.fromProperties(props);
		assertEquals("https://dev.example.com", config.getUrl());
		assertTrue(config.isMobileLandscape());
		assertEquals(ScreenshotMode.EVERY_STEP, config.getScreenshotMode());
		assertTrue(config.isRemote());
		assertEquals("http://grid:4444/wd/hub", config.getRemoteUrl());
		assertEquals(Duration.ofSeconds(5), config.getShortWait());
		assertEquals(Duration.ofSeconds(6), config.getMediumWait());
		assertEquals(Duration.ofSeconds(20), config.getLongWait());
		assertTrue(config.isJsClickFallback());
		assertEquals(List.of("--lang=es-ES", "--mute-audio"), config.getBrowserArgs());
	}

	@Test
	void testSystemPropertyOverrides() {
		System.setProperty("browser", "firefox");
		System.setProperty("screenshots.mode", "off");
		System.setProperty("wait.short", "7");
		try {
			Properties props = new Properties();
			props.setProperty("browser", "chrome");
			props.setProperty("screenshots.mode", "every_step");
			props.setProperty("wait.short", "2");

			Config config = Config.fromProperties(props);
			assertEquals("firefox", config.getBrowser());
			assertEquals(ScreenshotMode.OFF, config.getScreenshotMode());
			assertEquals(Duration.ofSeconds(7), config.getShortWait());
		} finally {
			System.clearProperty("browser");
			System.clearProperty("screenshots.mode");
			System.clearProperty("wait.short");
		}
	}
}
