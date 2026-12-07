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

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AssertTest {

	@Test
	void testAssertionsPass() {
		Assert.assertTrue(true);
		Assert.assertFalse(false);
		Assert.assertEquals("hello", "hello");
		Assert.assertNotNull("value");
		Assert.assertContains("hello world", "world");
		Assert.assertNotContains("hello world", "planet");
	}

	@Test
	void testAssertContainsFailsWhenMissing() {
		assertThrows(AssertionError.class, () -> Assert.assertContains("hello", "world"));
	}

	@Test
	void testAssertNotContainsFailsWhenPresent() {
		assertThrows(AssertionError.class, () -> Assert.assertNotContains("hello world", "world"));
	}

	@Test
	void testAssertEqualsFailsOnMismatch() {
		assertThrows(AssertionError.class, () -> Assert.assertEquals("expected", "actual"));
	}
}
