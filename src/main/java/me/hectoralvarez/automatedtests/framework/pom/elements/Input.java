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
package me.hectoralvarez.automatedtests.framework.pom.elements;

import org.openqa.selenium.WebElement;

import me.hectoralvarez.automatedtests.framework.pom.BasicPOM;

/**
 * Stateless Page Object component wrapper for form input controls.
 */
public class Input {

	private final BasicPOM pom;
	private final String selector;

	/**
	 * Creates an input wrapper backed by {@code pom}.
	 *
	 * @param pom      owning Page Object
	 * @param selector locator key or raw XPath
	 */
	public Input(BasicPOM pom, String selector) {
		this.pom = pom;
		this.selector = selector;
	}

	/**
	 * Locates and returns a fresh visible {@link WebElement} for this input.
	 *
	 * @return visible {@link WebElement}
	 */
	public WebElement load() {
		return this.pom.find().element(selector);
	}

	/**
	 * Reads the current HTML {@code value} attribute of this input.
	 *
	 * @return current input value
	 */
	public String getValue() {
		return this.pom.getValue(selector);
	}

	/**
	 * Scrolls this input into view and types {@code value}.
	 *
	 * @param value text to enter
	 */
	public void setValue(String value) {
		this.pom.keyboard().input(selector, value);
	}

	/** Clears the current content of this input. */
	public void clear() {
		this.pom.clear(selector);
	}
}
