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

import java.util.Objects;

/**
 * Lightweight assertion helpers throwing standard {@link AssertionError} instances,
 * keeping {@code src/main/java} decoupled from test-runner libraries such as JUnit.
 */
public final class Assert {

	private Assert() {
	}

	/**
	 * Asserts that {@code condition} is {@code true}.
	 *
	 * @param condition boolean expression to evaluate
	 * @throws AssertionError if {@code condition} is {@code false}
	 */
	public static void assertTrue(boolean condition) {
		assertTrue(null, condition);
	}

	/**
	 * Asserts that {@code condition} is {@code true} with an optional diagnostic message.
	 *
	 * @param message   failure message, or {@code null} for a default message
	 * @param condition boolean expression to evaluate
	 * @throws AssertionError if {@code condition} is {@code false}
	 */
	public static void assertTrue(String message, boolean condition) {
		if (!condition) {
			fail(message == null ? "Expected condition to be true, but was false" : message);
		}
	}

	/**
	 * Asserts that {@code condition} is {@code false}.
	 *
	 * @param condition boolean expression to evaluate
	 * @throws AssertionError if {@code condition} is {@code true}
	 */
	public static void assertFalse(boolean condition) {
		assertFalse(null, condition);
	}

	/**
	 * Asserts that {@code condition} is {@code false} with an optional diagnostic message.
	 *
	 * @param message   failure message, or {@code null} for a default message
	 * @param condition boolean expression to evaluate
	 * @throws AssertionError if {@code condition} is {@code true}
	 */
	public static void assertFalse(String message, boolean condition) {
		if (condition) {
			fail(message == null ? "Expected condition to be false, but was true" : message);
		}
	}

	/**
	 * Asserts that two values are equal according to {@link Objects#equals(Object, Object)}.
	 *
	 * @param expected expected value
	 * @param actual   actual value
	 * @throws AssertionError if the values differ
	 */
	public static void assertEquals(Object expected, Object actual) {
		if (!Objects.equals(expected, actual)) {
			fail("expected:<[" + expected + "]> but was:<[" + actual + "]>");
		}
	}

	/**
	 * Asserts that {@code object} is non-null.
	 *
	 * @param object reference to check
	 * @throws AssertionError if {@code object} is {@code null}
	 */
	public static void assertNotNull(Object object) {
		if (object == null) {
			fail("Expected value to be non-null");
		}
	}

	/**
	 * Asserts that {@code actual} contains {@code expected} as a substring.
	 *
	 * @param actual   full text to inspect
	 * @param expected substring that must be present
	 * @throws AssertionError if either argument is {@code null} or the substring is missing
	 */
	public static void assertContains(String actual, String expected) {
		boolean condition = actual != null && expected != null && actual.contains(expected);
		String msg = "expected to contain:<[" + expected + "]> but was:<[" + actual + "]>";
		assertTrue(msg, condition);
	}

	/**
	 * Asserts that {@code actual} does not contain {@code expected} as a substring.
	 *
	 * @param actual   full text to inspect
	 * @param expected substring that must be absent
	 * @throws AssertionError if {@code expected} is found within {@code actual}
	 */
	public static void assertNotContains(String actual, String expected) {
		boolean condition = actual != null && expected != null && actual.contains(expected);
		String msg = "expected:<not present: [" + expected + "]> but was:<[" + actual + "]>";
		assertFalse(msg, condition);
	}

	/**
	 * Unconditionally fails with an {@link AssertionError}.
	 *
	 * @param message failure description
	 * @throws AssertionError always
	 */
	public static void fail(String message) {
		throw new AssertionError(message);
	}
}
