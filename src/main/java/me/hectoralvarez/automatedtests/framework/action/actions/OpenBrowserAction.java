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
package me.hectoralvarez.automatedtests.framework.action.actions;

import me.hectoralvarez.automatedtests.framework.action.Action;
import me.hectoralvarez.automatedtests.framework.context.TestContext;

/**
 * Command action that initializes the {@code WebDriver} browser session for the
 * active scenario {@link TestContext}.
 */
public class OpenBrowserAction extends Action {

	/**
	 * Creates an action to open the browser for {@code context}.
	 *
	 * @param context active scenario context
	 */
	public OpenBrowserAction(TestContext context) {
		super(context);
	}

	@Override
	public void execute() {
		context.getConfig().openBrowser();
	}

	@Override
	public boolean validate() {
		return context.getConfig().isDriverActive();
	}
}
