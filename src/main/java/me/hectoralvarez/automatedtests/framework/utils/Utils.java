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

import java.util.concurrent.ThreadLocalRandom;

/**
 * General-purpose string normalization, URL trimming, ordinal parsing, and
 * synthetic test-data generation helpers.
 */
public final class Utils {

	private static final char[] NIF_LETTERS = {
			'T', 'R', 'W', 'A', 'G', 'M', 'Y', 'F', 'P', 'D', 'X', 'B',
			'N', 'J', 'Z', 'S', 'Q', 'V', 'H', 'L', 'C', 'K', 'E'
	};

	private static final String[] NAMES = {
			"Alarico", "Ataulfo", "Walia", "Ragnahilda", "Goisuinta", "Clotilde",
			"Gala", "Teodegonda", "Eurico", "Teodorico", "Turismundo"
	};

	private static final String[] SURNAMES = {
			"Zuzunaga", "Garza", "Sandemetrio", "Urriaga", "Bonachera", "Vital",
			"Pregonas", "Sorda", "Enamorado", "Cama", "Pieldelobo", "Tenedor",
			"Verdugo", "Feo", "Parraverde"
	};

	private Utils() {
	}

	/**
	 * Translates English ordinal words ({@code first}..{@code fourth}) into 1-based integers.
	 *
	 * @param number ordinal word
	 * @return 1-based position, or {@code 0} if unrecognized or {@code null}
	 */
	public static int translateNumber(String number) {
		if (number == null) {
			return 0;
		}
		return switch (number.trim().toLowerCase()) {
			case "first" -> 1;
			case "second" -> 2;
			case "third" -> 3;
			case "fourth" -> 4;
			default -> 0;
		};
	}

	/**
	 * Removes a single trailing slash ({@code '/'}) from {@code url} if present.
	 *
	 * @param url input URL or path
	 * @return URL without trailing slash, or empty string if {@code null}
	 */
	public static String removeLastSlash(String url) {
		if (url == null || url.isEmpty()) {
			return "";
		}
		return url.charAt(url.length() - 1) == '/' ? url.substring(0, url.length() - 1) : url;
	}

	/**
	 * Removes a single leading slash ({@code '/'}) from {@code url} if present.
	 *
	 * @param url input path
	 * @return path without leading slash, or empty string if {@code null}
	 */
	public static String removeInitialSlash(String url) {
		if (url == null || url.isEmpty()) {
			return "";
		}
		return url.charAt(0) == '/' ? url.substring(1) : url;
	}

	/**
	 * Generates a random synthetic first name for test forms.
	 *
	 * @return sample first name
	 */
	public static String generateName() {
		return NAMES[ThreadLocalRandom.current().nextInt(NAMES.length)];
	}

	/**
	 * Generates a random synthetic surname for test forms.
	 *
	 * @return sample surname
	 */
	public static String generateSurname() {
		return SURNAMES[ThreadLocalRandom.current().nextInt(SURNAMES.length)];
	}

	/**
	 * Generates a valid synthetic Spanish NIF (8 digits + control letter).
	 *
	 * @param seed optional numeric suffix seed; if non-numeric, returns {@code "KO"}
	 * @return 9-character valid NIF, or {@code "KO"} on invalid seed
	 */
	public static String generateNif(String seed) {
		if (seed != null) {
			try {
				Integer.parseInt(seed);
			} catch (NumberFormatException ex) {
				return "KO";
			}
		} else {
			seed = "";
		}
		String randomDigits = String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
		String combined = randomDigits + seed;
		String fullDni = combined.substring(combined.length() - 8);

		int dniInt = Integer.parseInt(fullDni);
		return fullDni + NIF_LETTERS[dniInt % NIF_LETTERS.length];
	}

	/**
	 * Computes the control letter for an 8-digit Spanish NIF number.
	 *
	 * @param nif 8-digit numeric string
	 * @return single control letter, or {@code "Invalid NIF"} if malformed
	 */
	public static String calculateNifLetter(String nif) {
		if (nif == null || nif.length() != 8) {
			return "Invalid NIF";
		}
		String generated = generateNif(nif);
		if ("KO".equals(generated)) {
			return "Invalid NIF";
		}
		return generated.substring(8);
	}

	/**
	 * Validates a 9-character Spanish NIF against its control letter.
	 *
	 * @param nif 9-character NIF string
	 * @return {@code "OK"} if valid, {@code "KO"} if checksum fails, or {@code "Invalid NIF"} if wrong length
	 */
	public static String validateNif(String nif) {
		if (nif == null || nif.length() != 9) {
			return "Invalid NIF";
		}
		return nif.equalsIgnoreCase(generateNif(nif.substring(0, 8))) ? "OK" : "KO";
	}

	/**
	 * Normalizes a human-readable page name into a lowercase ASCII key suitable for
	 * looking up route placeholders in {@code uris.properties}.
	 *
	 * @param page raw page label
	 * @return normalized placeholder key, or empty string if {@code null}
	 */
	public static String formatPageName(String page) {
		if (page == null) {
			return "";
		}
		return page.trim()
				.toLowerCase()
				.replace(" ", "_")
				.replace("á", "a")
				.replace("é", "e")
				.replace("í", "i")
				.replace("ó", "o")
				.replace("ú", "u")
				.replace("ñ", "n")
				.replace(",", "");
	}
}
