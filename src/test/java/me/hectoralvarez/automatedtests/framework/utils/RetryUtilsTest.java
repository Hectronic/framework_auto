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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.StaleElementReferenceException;

class RetryUtilsTest {

	@Test
	void testRecoversAfterTransientStaleElementException() {
		AtomicInteger calls = new AtomicInteger(0);
		String result = RetryUtils.retryOnStale(() -> {
			if (calls.incrementAndGet() < 3) {
				throw new StaleElementReferenceException("stale");
			}
			return "recovered";
		});

		assertEquals("recovered", result);
		assertEquals(3, calls.get());
	}

	@Test
	void testThrowsAfterMaxAttemptsExhausted() {
		AtomicInteger calls = new AtomicInteger(0);
		assertThrows(StaleElementReferenceException.class, () -> RetryUtils.retryOnStale(() -> {
			calls.incrementAndGet();
			throw new StaleElementReferenceException("always stale");
		}, 2));
		assertEquals(2, calls.get());
	}

	@Test
	void testDoesNotRetryUnrelatedExceptions() {
		AtomicInteger calls = new AtomicInteger(0);
		assertThrows(IllegalStateException.class, () -> RetryUtils.retryOnStale(() -> {
			calls.incrementAndGet();
			throw new IllegalStateException("fatal");
		}, 3));
		assertEquals(1, calls.get());
	}
}
