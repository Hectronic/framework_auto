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
package me.hectoralvarez.automatedtests.demo;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;

/**
 * Cucumber suite-level lifecycle hooks for {@link RunLocalDemoE2ETest} that spin up
 * {@link LocalDemoServer} and configure temporary system properties pointing to it.
 */
public final class LocalDemoHooks {

	private static final String[] OVERRIDDEN_KEYS = {
			"url", "locators.file", "uris.file", "headless", "screenshots.mode"
	};

	private static LocalDemoServer server;
	private static Map<String, String> previousProps;

	private LocalDemoHooks() {
	}

	@BeforeAll
	public static void startLocalDemoServer() throws IOException {
		previousProps = new HashMap<>();
		for (String key : OVERRIDDEN_KEYS) {
			previousProps.put(key, System.getProperty(key));
		}

		server = LocalDemoServer.start();
		System.setProperty("url", server.getBaseUrl());
		System.setProperty("locators.file", "src/test/resources/demo-locators.properties");
		System.setProperty("uris.file", "src/test/resources/demo-uris.properties");
		if (System.getProperty("headless") == null) {
			System.setProperty("headless", "true");
		}
		if (System.getProperty("screenshots.mode") == null) {
			System.setProperty("screenshots.mode", "on_failure");
		}
	}

	@AfterAll
	public static void stopLocalDemoServer() {
		try {
			if (server != null) {
				server.close();
				server = null;
			}
		} finally {
			if (previousProps != null) {
				for (Map.Entry<String, String> entry : previousProps.entrySet()) {
					if (entry.getValue() == null) {
						System.clearProperty(entry.getKey());
					} else {
						System.setProperty(entry.getKey(), entry.getValue());
					}
				}
				previousProps = null;
			}
		}
	}
}
