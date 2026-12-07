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
package me.hectoralvarez.automatedtests.framework.config;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * Factory responsible for constructing configured local or remote ({@link RemoteWebDriver})
 * Selenium browser sessions from a scenario {@link Config}.
 *
 * <p>Supports Chrome, Firefox, Edge, and Safari locally, as well as remote Selenium Grid /
 * Selenoid endpoints when {@link Config#getRemoteUrl()} is configured.</p>
 */
public final class WebDriverFactory {

	private static final Logger logger = LoggerFactory.getLogger(WebDriverFactory.class);
	private static final Object DRIVER_SETUP_LOCK = new Object();
	private static final Set<String> INITIALIZED_DRIVERS = new HashSet<>();

	private WebDriverFactory() {
	}

	/**
	 * Creates a new {@link WebDriver} instance according to {@code config}.
	 *
	 * @param config active scenario configuration
	 * @return initialized {@link WebDriver}
	 * @throws IllegalArgumentException if the browser or remote URL is invalid
	 */
	public static WebDriver createDriver(Config config) {
		if (config.isRemote()) {
			URL gridUrl = parseRemoteUrl(config.getRemoteUrl());
			Capabilities options = buildOptions(config);
			logger.info("Connecting to remote WebDriver at {} (browser={})", gridUrl, config.getBrowser());
			return new RemoteWebDriver(gridUrl, options);
		}

		String browser = config.getBrowser();
		if (Config.CHROME.equalsIgnoreCase(browser)) {
			setupDriverSafely(WebDriverManager.chromedriver(), "chromedriver");
			return new ChromeDriver(buildChromeOptions(config));
		}
		if (Config.FIREFOX.equalsIgnoreCase(browser)) {
			setupDriverSafely(WebDriverManager.firefoxdriver(), "geckodriver");
			return new FirefoxDriver(buildFirefoxOptions(config));
		}
		if (Config.EDGE.equalsIgnoreCase(browser)) {
			setupDriverSafely(WebDriverManager.edgedriver(), "edgedriver");
			return new EdgeDriver(buildEdgeOptions(config));
		}
		if (Config.SAFARI.equalsIgnoreCase(browser)) {
			return new SafariDriver(buildSafariOptions(config));
		}
		throw new IllegalArgumentException("Unsupported browser configured: " + browser);
	}

	/**
	 * Builds browser-specific Selenium {@link Capabilities} for the browser configured
	 * in {@code config}.
	 *
	 * @param config scenario configuration
	 * @return browser options instance
	 * @throws IllegalArgumentException if the browser name is unsupported
	 */
	public static Capabilities buildOptions(Config config) {
		String browser = config.getBrowser();
		if (Config.CHROME.equalsIgnoreCase(browser)) {
			return buildChromeOptions(config);
		}
		if (Config.FIREFOX.equalsIgnoreCase(browser)) {
			return buildFirefoxOptions(config);
		}
		if (Config.EDGE.equalsIgnoreCase(browser)) {
			return buildEdgeOptions(config);
		}
		if (Config.SAFARI.equalsIgnoreCase(browser)) {
			return buildSafariOptions(config);
		}
		throw new IllegalArgumentException("Unsupported browser configured: " + browser);
	}

	/**
	 * Builds configured {@link ChromeOptions}.
	 *
	 * @param config scenario configuration
	 * @return configured Chrome options
	 */
	public static ChromeOptions buildChromeOptions(Config config) {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--remote-allow-origins=*");
		if (config.isHeadless()) {
			options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
		}
		if (!config.getUserAgent().isEmpty()) {
			options.addArguments("--user-agent=" + config.getUserAgent());
		}
		if (!config.getDownloadDir().isEmpty()) {
			Map<String, Object> prefs = new HashMap<>();
			prefs.put("download.default_directory", config.getDownloadDir());
			prefs.put("download.prompt_for_download", false);
			options.setExperimentalOption("prefs", prefs);
		}
		for (String arg : config.getBrowserArgs()) {
			options.addArguments(arg);
		}
		options.setAcceptInsecureCerts(config.isAcceptInsecureCerts());
		applyProxy(options, config.getProxy());
		return options;
	}

	/**
	 * Builds configured {@link FirefoxOptions}.
	 *
	 * @param config scenario configuration
	 * @return configured Firefox options
	 */
	public static FirefoxOptions buildFirefoxOptions(Config config) {
		FirefoxOptions options = new FirefoxOptions();
		if (config.isHeadless()) {
			options.addArguments("-headless");
		}
		if (!config.getUserAgent().isEmpty()) {
			options.addPreference("general.useragent.override", config.getUserAgent());
		}
		if (!config.getDownloadDir().isEmpty()) {
			options.addPreference("browser.download.folderList", 2);
			options.addPreference("browser.download.dir", config.getDownloadDir());
		}
		for (String arg : config.getBrowserArgs()) {
			options.addArguments(arg);
		}
		options.setAcceptInsecureCerts(config.isAcceptInsecureCerts());
		applyProxy(options, config.getProxy());
		return options;
	}

	/**
	 * Builds configured {@link EdgeOptions}.
	 *
	 * @param config scenario configuration
	 * @return configured Edge options
	 */
	public static EdgeOptions buildEdgeOptions(Config config) {
		EdgeOptions options = new EdgeOptions();
		options.addArguments("--remote-allow-origins=*");
		if (config.isHeadless()) {
			options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
		}
		if (!config.getUserAgent().isEmpty()) {
			options.addArguments("--user-agent=" + config.getUserAgent());
		}
		if (!config.getDownloadDir().isEmpty()) {
			Map<String, Object> prefs = new HashMap<>();
			prefs.put("download.default_directory", config.getDownloadDir());
			prefs.put("download.prompt_for_download", false);
			options.setExperimentalOption("prefs", prefs);
		}
		for (String arg : config.getBrowserArgs()) {
			options.addArguments(arg);
		}
		options.setAcceptInsecureCerts(config.isAcceptInsecureCerts());
		applyProxy(options, config.getProxy());
		return options;
	}

	/**
	 * Builds configured {@link SafariOptions}.
	 *
	 * @param config scenario configuration
	 * @return configured Safari options
	 */
	public static SafariOptions buildSafariOptions(Config config) {
		SafariOptions options = new SafariOptions();
		options.setAcceptInsecureCerts(config.isAcceptInsecureCerts());
		applyProxy(options, config.getProxy());
		return options;
	}

	/**
	 * Validates and parses a remote Selenium Grid URL.
	 *
	 * @param remoteUrl remote WebDriver endpoint URL
	 * @return parsed {@link URL}
	 * @throws IllegalArgumentException if the URL is blank, malformed, or uses a non-HTTP(S) scheme
	 */
	public static URL parseRemoteUrl(String remoteUrl) {
		if (remoteUrl == null || remoteUrl.isBlank()) {
			throw new IllegalArgumentException("Remote WebDriver URL must not be blank");
		}
		try {
			URI uri = URI.create(remoteUrl.trim());
			String scheme = uri.getScheme();
			if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
				throw new IllegalArgumentException("Remote WebDriver URL must use http or https: " + remoteUrl);
			}
			return uri.toURL();
		} catch (IllegalArgumentException | MalformedURLException e) {
			throw new IllegalArgumentException("Invalid remote WebDriver URL: " + remoteUrl, e);
		}
	}

	private static void applyProxy(org.openqa.selenium.MutableCapabilities options, String proxyAddress) {
		if (proxyAddress != null && !proxyAddress.isBlank()) {
			Proxy proxy = new Proxy();
			proxy.setHttpProxy(proxyAddress);
			proxy.setSslProxy(proxyAddress);
			options.setCapability("proxy", proxy);
		}
	}

	private static void setupDriverSafely(WebDriverManager manager, String driverLabel) {
		synchronized (DRIVER_SETUP_LOCK) {
			if (INITIALIZED_DRIVERS.contains(driverLabel)) {
				return;
			}
			try {
				manager.setup();
				INITIALIZED_DRIVERS.add(driverLabel);
			} catch (RuntimeException e) {
				// Fall back to Selenium Manager (bundled with Selenium 4) if WebDriverManager fails.
				logger.warn("WebDriverManager setup for {} failed ({}); falling back to Selenium Manager.",
						driverLabel, e.getMessage());
			}
		}
	}
}
