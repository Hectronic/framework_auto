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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import me.hectoralvarez.automatedtests.framework.config.Config;
import me.hectoralvarez.automatedtests.framework.config.LocatorsManager;
import me.hectoralvarez.automatedtests.framework.config.URLManager;
import me.hectoralvarez.automatedtests.framework.context.TestContext;
import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;
import me.hectoralvarez.automatedtests.framework.utils.Memory;

class ActionTest {

	private TestContext createContext() {
		Config config = Config.fromProperties(new Properties());
		LocatorsManager locators = LocatorsManager.fromProperties(new Properties());
		URLManager urls = URLManager.fromProperties(config, new Properties());
		Memory memory = new Memory();
		BasicPOM pom = new BasicPOM(config, locators, urls);
		return new TestContext(config, locators, urls, memory, pom);
	}

	private static final class RecordingAction extends Action {
		private final String name;
		private final List<String> log;
		private final boolean validAfterExecute;
		private boolean executed = false;

		RecordingAction(TestContext context, String name, List<String> log, boolean validAfterExecute) {
			super(context);
			this.name = name;
			this.log = log;
			this.validAfterExecute = validAfterExecute;
		}

		@Override
		public void execute() {
			executed = true;
			log.add(name);
		}

		@Override
		public boolean validate() {
			return executed && validAfterExecute;
		}
	}

	@Test
	void testPrerequisiteChainExecutesInOrder() {
		TestContext context = createContext();
		List<String> log = new ArrayList<>();

		Action step1 = new RecordingAction(context, "step1", log, true);
		Action step2 = new RecordingAction(context, "step2", log, true);
		Action mainAction = new RecordingAction(context, "main", log, true);

		step2.addPrerequisite(step1);
		mainAction.addPrerequisite(step2);

		assertFalse(mainAction.validatePrerequisites());
		mainAction.executePrerequisites();
		mainAction.execute();

		assertTrue(mainAction.validatePrerequisites());
		assertEquals(List.of("step1", "step2", "main"), log);
	}

	@Test
	void testFailedPrerequisiteValidationThrows() {
		TestContext context = createContext();
		List<String> log = new ArrayList<>();

		Action failingPrerequisite = new RecordingAction(context, "bad", log, false);
		Action mainAction = new RecordingAction(context, "main", log, true);
		mainAction.addPrerequisite(failingPrerequisite);

		assertThrows(IllegalStateException.class, mainAction::executePrerequisites);
	}
}
