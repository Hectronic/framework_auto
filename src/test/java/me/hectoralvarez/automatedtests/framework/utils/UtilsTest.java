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

import org.junit.jupiter.api.Test;

class UtilsTest {

	@Test
	void testFormatPageName() {
		assertEquals("politica_de_privacidad", Utils.formatPageName("Política de Privacidad,"));
		assertEquals("espana_norte", Utils.formatPageName(" España Norte "));
		assertEquals("", Utils.formatPageName(null));
	}

	@Test
	void testSlashHelpersHandleEdgeCases() {
		assertEquals("https://example.com", Utils.removeLastSlash("https://example.com/"));
		assertEquals("https://example.com", Utils.removeLastSlash("https://example.com"));
		assertEquals("", Utils.removeLastSlash(""));
		assertEquals("", Utils.removeLastSlash(null));

		assertEquals("contact", Utils.removeInitialSlash("/contact"));
		assertEquals("contact", Utils.removeInitialSlash("contact"));
		assertEquals("", Utils.removeInitialSlash(""));
		assertEquals("", Utils.removeInitialSlash(null));
	}

	@Test
	void testTranslateNumber() {
		assertEquals(1, Utils.translateNumber("first"));
		assertEquals(2, Utils.translateNumber("SECOND"));
		assertEquals(3, Utils.translateNumber("third"));
		assertEquals(4, Utils.translateNumber("fourth"));
		assertEquals(0, Utils.translateNumber("unknown"));
		assertEquals(0, Utils.translateNumber(null));
	}

	@Test
	void testNifGenerationAndValidation() {
		String generated = Utils.generateNif("12345678");
		assertEquals(9, generated.length());
		assertEquals("OK", Utils.validateNif(generated));
		assertEquals("KO", Utils.generateNif("not-a-number"));
		assertEquals("Invalid NIF", Utils.validateNif("123"));
	}
}
