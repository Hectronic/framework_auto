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

import java.util.Properties;

import me.hectoralvarez.automatedtests.framework.utils.Utils;

/**
 * Resolves logical page placeholders from {@code url/uris.properties} against the
 * active environment base URL in {@link Config}, while passing absolute HTTP(S)
 * URLs through directly.
 */
public class URLManager {

	private static final String DEFAULT_RESOURCE = "url/uris.properties";
	private static final String FALLBACK_PATH = "src/test/resources/url/uris.properties";

	private final Config config;
	private final Properties properties;

	/**
	 * Creates a {@link URLManager} bound to the scenario {@link Config} and loads route
	 * placeholders from {@code -Duris.file}, the classpath, or fallback path. Sole public
	 * constructor for PicoContainer DI.
	 *
	 * @param config scenario configuration providing the base URL
	 */
	public URLManager(Config config) {
		this(config, ResourceLoader.loadProperties(
				System.getProperty("uris.file"),
				DEFAULT_RESOURCE,
				FALLBACK_PATH));
	}

	private URLManager(Config config, Properties properties) {
		this.config = config;
		this.properties = properties == null ? new Properties() : properties;
	}

	/**
	 * Creates a {@link URLManager} backed by in-memory route properties (for unit tests).
	 *
	 * @param config     scenario configuration providing the base URL
	 * @param properties placeholder-to-URI map
	 * @return configured {@link URLManager}
	 */
	public static URLManager fromProperties(Config config, Properties properties) {
		return new URLManager(config, properties);
	}

	/**
	 * Resolves a page placeholder, relative path, or absolute HTTP(S) URL into a
	 * normalized full URL without a trailing slash.
	 *
	 * @param page logical page placeholder, relative path, or absolute URL
	 * @return resolved absolute URL without trailing slash
	 */
	public String getUrl(String page) {
		String uri = getUri(page).trim();
		if (uri.isEmpty()) {
			uri = "/";
		}
		if (isAbsoluteUrl(uri)) {
			return Utils.removeLastSlash(uri);
		}
		String baseUrl = Utils.removeLastSlash(config.getUrl());
		String normalizedPath = Utils.removeInitialSlash(uri);
		String resolved = normalizedPath.isEmpty() ? baseUrl : baseUrl + "/" + normalizedPath;
		return Utils.removeLastSlash(resolved);
	}

	/**
	 * Looks up the raw URI mapped to a normalized page placeholder.
	 *
	 * @param page logical page name or raw URI
	 * @return mapped URI if found, otherwise {@code page} (or {@code "/"} if {@code null})
	 */
	public String getUri(String page) {
		if (page == null) {
			return "/";
		}
		String formattedPage = Utils.formatPageName(page);
		String uri = properties.getProperty(formattedPage);
		return uri == null ? page : uri;
	}

	private static boolean isAbsoluteUrl(String value) {
		String lower = value.toLowerCase();
		return lower.startsWith("http://") || lower.startsWith("https://");
	}
}
