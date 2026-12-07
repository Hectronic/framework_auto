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

/**
 * Controls when screenshots are captured during Cucumber scenario execution.
 */
public enum ScreenshotMode {

	/** Capture a screenshot only when a scenario fails (default for CLI/CI runs). */
	ON_FAILURE,

	/** Capture a screenshot after every step (used by the Web Console live viewer). */
	EVERY_STEP,

	/** Disable screenshot capture completely. */
	OFF;

	/**
	 * Parses a configuration string into a {@link ScreenshotMode}, defaulting to
	 * {@link #ON_FAILURE} when the input is blank or unrecognized.
	 *
	 * @param value raw property value (e.g., {@code "every_step"}, {@code "on_failure"}, {@code "off"})
	 * @return matching {@link ScreenshotMode}
	 */
	public static ScreenshotMode fromString(String value) {
		if (value == null || value.isBlank()) {
			return ON_FAILURE;
		}
		return switch (value.trim().toLowerCase().replace('-', '_')) {
			case "every_step", "always", "step" -> EVERY_STEP;
			case "off", "none", "disabled" -> OFF;
			default -> ON_FAILURE;
		};
	}
}
