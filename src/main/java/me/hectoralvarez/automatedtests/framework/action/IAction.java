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
package me.hectoralvarez.automatedtests.framework.action;

/**
 * Command interface for composable browser actions supporting recursive prerequisite
 * execution and post-condition validation.
 */
public interface IAction {

	/**
	 * Recursively executes and validates all prerequisite actions registered via
	 * {@link #addPrerequisite(IAction)}.
	 *
	 * @throws IllegalStateException if any prerequisite fails post-execution validation
	 */
	void executePrerequisites();

	/**
	 * Validates that every registered prerequisite currently satisfies {@link #validate()}.
	 *
	 * @return {@code true} if all prerequisites report valid state
	 */
	boolean validatePrerequisites();

	/** Executes this action's main behavior. */
	void execute();

	/**
	 * Evaluates whether this action's post-conditions hold.
	 *
	 * @return {@code true} if valid
	 */
	boolean validate();

	/**
	 * Registers a prerequisite action to run before this action.
	 *
	 * @param prerequisite action to add to the prerequisite chain
	 */
	void addPrerequisite(IAction prerequisite);
}
