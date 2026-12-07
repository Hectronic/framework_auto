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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Scenario-scoped key-value store for sharing dynamic values across Cucumber steps
 * without leaking state between scenarios.
 */
public class Memory {

	private final Map<String, String> memories;

	/** Creates an empty scenario memory store. */
	public Memory() {
		this.memories = new HashMap<>();
	}

	/**
	 * Stores a value under {@code key}, overwriting any previous entry for that key.
	 *
	 * @param key   lookup key
	 * @param value value to store
	 */
	public void remember(String key, String value) {
		this.memories.put(key, value);
	}

	/**
	 * Retrieves the value previously stored under {@code key}.
	 *
	 * @param key lookup key
	 * @return stored value, or {@code null} if absent
	 */
	public String remember(String key) {
		return this.memories.get(key);
	}

	/**
	 * Checks whether {@code key} is present in memory.
	 *
	 * @param key lookup key
	 * @return {@code true} if the key exists
	 */
	public boolean contains(String key) {
		return this.memories.containsKey(key);
	}

	/**
	 * Removes the entry for {@code key} if present.
	 *
	 * @param key lookup key to remove
	 */
	public void forget(String key) {
		this.memories.remove(key);
	}

	/** Clears all stored entries. */
	public void clear() {
		this.memories.clear();
	}

	/**
	 * Returns an unmodifiable view of all entries currently stored in memory.
	 *
	 * @return unmodifiable map of key-value pairs
	 */
	public Map<String, String> getMemories() {
		return Collections.unmodifiableMap(this.memories);
	}
}
