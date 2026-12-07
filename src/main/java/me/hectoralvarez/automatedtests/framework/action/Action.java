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

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import me.hectoralvarez.automatedtests.framework.context.TestContext;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;

/**
 * Base Command implementation providing prerequisite chaining and access to the
 * scenario {@link TestContext} and {@link BasicPOM}.
 */
public abstract class Action implements IAction {

	/** Ordered prerequisite actions executed before this action. */
	protected final List<IAction> prerequisites;
	/** Scenario-scoped dependency container. */
	protected final TestContext context;
	/** Base Page Object Model for browser interactions. */
	protected final BasicPOM pom;

	/**
	 * Initializes an action bound to the current scenario {@link TestContext}.
	 *
	 * @param context active scenario context
	 */
	protected Action(TestContext context) {
		this.context = Objects.requireNonNull(context, "TestContext must not be null");
		this.prerequisites = new LinkedList<>();
		this.pom = context.getPom();
	}

	@Override
	public void executePrerequisites() {
		for (IAction prerequisite : this.prerequisites) {
			prerequisite.executePrerequisites();
			prerequisite.execute();
			if (!prerequisite.validate()) {
				throw new IllegalStateException(
						"Prerequisite action failed validation: " + prerequisite.getClass().getSimpleName());
			}
		}
	}

	@Override
	public boolean validatePrerequisites() {
		for (IAction prerequisite : this.prerequisites) {
			if (!prerequisite.validate()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void addPrerequisite(IAction prerequisite) {
		this.prerequisites.add(Objects.requireNonNull(prerequisite, "Prerequisite action must not be null"));
	}
}
