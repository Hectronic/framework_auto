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

import java.util.Properties;

import org.junit.jupiter.api.Test;

class URLManagerTest {

	@Test
	void testResolvesPlaceholdersAndAbsoluteUrls() {
		Properties configProps = new Properties();
		configProps.setProperty("env", "dev");
		configProps.setProperty("url_dev", "https://example.org/");
		Config config = Config.fromProperties(configProps);

		Properties uriProps = new Properties();
		uriProps.setProperty("home", "/");
		uriProps.setProperty("politica_privacidad", "/politica-privacidad");
		URLManager urls = URLManager.fromProperties(config, uriProps);

		assertEquals("https://example.org", urls.getUrl("home"));
		assertEquals("https://example.org/politica-privacidad", urls.getUrl("Política Privacidad"));
		assertEquals("https://other.example.com/page", urls.getUrl("https://other.example.com/page/"));
	}
}
