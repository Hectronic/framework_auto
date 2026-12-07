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

import org.openqa.selenium.By;

/**
 * Resolves human-readable locator keys (e.g., {@code "footer-link-contact"} or
 * {@code "footer link contact"}) to Selenium {@link By} selectors declared in
 * {@code locators/locators.properties}.
 *
 * <p>Supports multi-strategy prefixes: {@code css:}, {@code id:}, {@code name:},
 * {@code testid:} / {@code data-test-id:}, {@code class:}, {@code tag:}, {@code link:},
 * {@code partial-link:}, and {@code xpath:}. Unprefixed expressions default to
 * {@link By#xpath(String)} for full backwards compatibility.</p>
 */
public class LocatorsManager {

	private static final String DEFAULT_RESOURCE = "locators/locators.properties";
	private static final String FALLBACK_PATH = "src/test/resources/locators/locators.properties";

	private final Properties properties;

	/**
	 * Loads the locator catalog from {@code -Dlocators.file}, the classpath, or the
	 * default filesystem fallback. Sole public constructor for PicoContainer DI.
	 */
	public LocatorsManager() {
		this(ResourceLoader.loadProperties(
				System.getProperty("locators.file"),
				DEFAULT_RESOURCE,
				FALLBACK_PATH));
	}

	private LocatorsManager(Properties properties) {
		this.properties = properties == null ? new Properties() : properties;
	}

	/**
	 * Creates a {@link LocatorsManager} backed by in-memory properties (for unit tests).
	 *
	 * @param properties locator key-to-selector map
	 * @return configured {@link LocatorsManager}
	 */
	public static LocatorsManager fromProperties(Properties properties) {
		return new LocatorsManager(properties);
	}

	/**
	 * Resolves a locator key into its raw configured expression, returning {@code locator}
	 * verbatim when not found in {@code locators.properties}.
	 *
	 * @param locator locator key (case/space/hyphen-insensitive) or raw selector expression
	 * @return raw configured selector string, or {@code locator} verbatim
	 * @throws IllegalArgumentException if {@code locator} is {@code null}
	 */
	public String getXpath(String locator) {
		if (locator == null) {
			throw new IllegalArgumentException("Locator must not be null");
		}
		String normalizedKey = normalizeKey(locator);
		String resolved = properties.getProperty(normalizedKey);
		return resolved == null ? locator : resolved.trim();
	}

	/**
	 * Resolves a locator key or prefixed selector string into a Selenium {@link By}.
	 *
	 * @param locator locator key or raw/prefixed selector expression
	 * @return Selenium {@link By} instance
	 * @throws IllegalArgumentException if {@code locator} is {@code null} or blank after prefix
	 */
	public By getBy(String locator) {
		return parseSelector(getXpath(locator), false);
	}

	/**
	 * Resolves a locator key or selector string for child lookups scoped inside a parent
	 * {@code WebElement}. XPath expressions are automatically prefixed with {@code "."}
	 * when not already relative; CSS/ID/name selectors scope naturally under the parent.
	 *
	 * @param locator locator key or raw/prefixed selector expression
	 * @return parent-scoped Selenium {@link By} instance
	 * @throws IllegalArgumentException if {@code locator} is {@code null} or blank after prefix
	 */
	public By getRelativeBy(String locator) {
		return parseSelector(getXpath(locator), true);
	}

	/**
	 * Parses a raw or strategy-prefixed selector string into a Selenium {@link By}.
	 *
	 * @param rawExpression selector expression (optionally prefixed with {@code css:}, {@code id:}, etc.)
	 * @param relative      whether XPath expressions should be scoped with a leading {@code "."}
	 * @return parsed Selenium {@link By}
	 */
	public static By parseSelector(String rawExpression, boolean relative) {
		if (rawExpression == null || rawExpression.isBlank()) {
			throw new IllegalArgumentException("Selector expression must not be null or blank");
		}
		String trimmed = rawExpression.trim();
		int colonIndex = trimmed.indexOf(':');
		if (colonIndex > 0) {
			String prefix = trimmed.substring(0, colonIndex).trim().toLowerCase();
			String value = trimmed.substring(colonIndex + 1).trim();
			switch (prefix) {
				case "css" -> {
					requireValue(prefix, value);
					return By.cssSelector(value);
				}
				case "id" -> {
					requireValue(prefix, value);
					return By.id(value);
				}
				case "name" -> {
					requireValue(prefix, value);
					return By.name(value);
				}
				case "testid", "data-test-id" -> {
					requireValue(prefix, value);
					String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
					return By.cssSelector("[data-test-id=\"" + escaped + "\"]");
				}
				case "class" -> {
					requireValue(prefix, value);
					return By.className(value);
				}
				case "tag" -> {
					requireValue(prefix, value);
					return By.tagName(value);
				}
				case "link" -> {
					requireValue(prefix, value);
					return By.linkText(value);
				}
				case "partial-link" -> {
					requireValue(prefix, value);
					return By.partialLinkText(value);
				}
				case "xpath" -> {
					requireValue(prefix, value);
					return By.xpath(toXpath(value, relative));
				}
				default -> {
					// Unknown prefix (e.g., XPath axes such as descendant::div) -> treat as XPath
				}
			}
		}
		return By.xpath(toXpath(trimmed, relative));
	}

	private static String toXpath(String xpath, boolean relative) {
		if (relative && !xpath.startsWith(".")) {
			return "." + xpath;
		}
		return xpath;
	}

	private static void requireValue(String prefix, String value) {
		if (value.isEmpty()) {
			throw new IllegalArgumentException("Empty selector value after prefix '" + prefix + ":'");
		}
	}

	/**
	 * Normalizes a human-readable locator name into {@code UPPER_SNAKE_CASE}.
	 *
	 * @param locator raw locator name
	 * @return normalized property key
	 */
	public static String normalizeKey(String locator) {
		return locator.trim().toUpperCase().replace(" ", "_").replace("-", "_");
	}
}
