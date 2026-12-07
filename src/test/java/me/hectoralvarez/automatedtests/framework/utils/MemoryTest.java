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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MemoryTest {

	@Test
	void testRememberMultipleValues() {
		Memory memory = new Memory();
		memory.remember("name", "John");
		memory.remember("age", "30");
		assertEquals("John", memory.remember("name"));
		assertEquals("30", memory.remember("age"));
		assertTrue(memory.contains("name"));
	}

	@Test
	void testRememberNonExistent() {
		Memory memory = new Memory();
		assertNull(memory.remember("nonexistent"));
		assertFalse(memory.contains("nonexistent"));
	}

	@Test
	void testScenarioIsolationAcrossInstances() {
		Memory scenarioA = new Memory();
		Memory scenarioB = new Memory();
		scenarioA.remember("token", "abc");
		assertNull(scenarioB.remember("token"));
	}

	@Test
	void testForgetAndClear() {
		Memory memory = new Memory();
		memory.remember("k1", "v1");
		memory.remember("k2", "v2");
		memory.forget("k1");
		assertNull(memory.remember("k1"));
		assertEquals("v2", memory.remember("k2"));
		memory.clear();
		assertTrue(memory.getMemories().isEmpty());
	}
}
