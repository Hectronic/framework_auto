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

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads UTF-8 {@link Properties} files using a deterministic priority order:
 * explicit external file override, classpath resource, then filesystem fallback.
 */
public final class ResourceLoader {

	private static final Logger logger = LoggerFactory.getLogger(ResourceLoader.class);

	private ResourceLoader() {
	}

	/**
	 * Loads a {@link Properties} object from the first available source.
	 *
	 * @param externalPath      optional external filesystem path override (e.g. from {@code -Dconfig.file})
	 * @param classpathResource classpath resource path relative to the root (e.g. {@code "config.properties"})
	 * @param fallbackPath      optional relative filesystem fallback path
	 * @return loaded properties, or an empty {@link Properties} instance if neither classpath nor fallback exists
	 * @throws IllegalStateException if {@code externalPath} is provided but missing, or if an I/O error occurs
	 */
	public static Properties loadProperties(String externalPath, String classpathResource, String fallbackPath) {
		Properties properties = new Properties();

		if (externalPath != null && !externalPath.isBlank()) {
			Path path = Path.of(externalPath);
			if (Files.exists(path)) {
				loadFromFile(path, properties);
				return properties;
			}
			throw new IllegalStateException("Configured properties file not found: " + externalPath);
		}

		InputStream stream = getClasspathStream(classpathResource);
		if (stream != null) {
			try (InputStream is = stream;
			     InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
				properties.load(reader);
				return properties;
			} catch (IOException e) {
				throw new IllegalStateException("Failed to load classpath resource: " + classpathResource, e);
			}
		}

		if (fallbackPath != null && !fallbackPath.isBlank()) {
			Path path = Path.of(fallbackPath);
			if (Files.exists(path)) {
				loadFromFile(path, properties);
				return properties;
			}
		}

		logger.warn("Properties resource '{}' not found on classpath or fallback '{}'; using empty properties.",
				classpathResource, fallbackPath);
		return properties;
	}

	private static void loadFromFile(Path path, Properties properties) {
		try (InputStream is = Files.newInputStream(path);
		     InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
			properties.load(reader);
		} catch (IOException e) {
			throw new IllegalStateException("Failed to load properties file: " + path, e);
		}
	}

	private static InputStream getClasspathStream(String resource) {
		if (resource == null || resource.isBlank()) {
			return null;
		}
		ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
		InputStream stream = contextLoader != null ? contextLoader.getResourceAsStream(resource) : null;
		if (stream == null) {
			stream = ResourceLoader.class.getClassLoader().getResourceAsStream(resource);
		}
		return stream;
	}
}
