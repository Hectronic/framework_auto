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
package me.hectoralvarez.automatedtests.framework.utils;

import java.util.function.Supplier;

import org.openqa.selenium.StaleElementReferenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bounded retry helpers for recovering cleanly from transient Selenium
 * {@link StaleElementReferenceException} errors during DOM re-renders.
 */
public final class RetryUtils {

	private static final Logger logger = LoggerFactory.getLogger(RetryUtils.class);

	/** Default maximum attempts for stale-element recovery. */
	public static final int DEFAULT_MAX_ATTEMPTS = 3;

	private RetryUtils() {
	}

	/**
	 * Executes {@code action}, retrying up to {@link #DEFAULT_MAX_ATTEMPTS} times when
	 * {@link StaleElementReferenceException} is thrown.
	 *
	 * @param <T>    return type of {@code action}
	 * @param action operation to execute
	 * @return result produced by {@code action}
	 */
	public static <T> T retryOnStale(Supplier<T> action) {
		return retryOnStale(action, DEFAULT_MAX_ATTEMPTS);
	}

	/**
	 * Executes {@code action}, retrying up to {@code maxAttempts} times when
	 * {@link StaleElementReferenceException} is thrown.
	 *
	 * @param <T>         return type of {@code action}
	 * @param action      operation to execute
	 * @param maxAttempts total attempts (minimum 1)
	 * @return result produced by {@code action}
	 */
	public static <T> T retryOnStale(Supplier<T> action, int maxAttempts) {
		int attempts = Math.max(1, maxAttempts);
		StaleElementReferenceException lastException = null;
		for (int attempt = 1; attempt <= attempts; attempt++) {
			try {
				return action.get();
			} catch (StaleElementReferenceException e) {
				lastException = e;
				logger.debug("Stale element on attempt {}/{}; retrying.", attempt, attempts);
			}
		}
		throw lastException;
	}

	/**
	 * Executes a void {@code action}, retrying up to {@link #DEFAULT_MAX_ATTEMPTS} times
	 * when {@link StaleElementReferenceException} is thrown.
	 *
	 * @param action operation to execute
	 */
	public static void retryOnStale(Runnable action) {
		retryOnStale(action, DEFAULT_MAX_ATTEMPTS);
	}

	/**
	 * Executes a void {@code action}, retrying up to {@code maxAttempts} times when
	 * {@link StaleElementReferenceException} is thrown.
	 *
	 * @param action      operation to execute
	 * @param maxAttempts total attempts (minimum 1)
	 */
	public static void retryOnStale(Runnable action, int maxAttempts) {
		retryOnStale(() -> {
			action.run();
			return null;
		}, maxAttempts);
	}
}
