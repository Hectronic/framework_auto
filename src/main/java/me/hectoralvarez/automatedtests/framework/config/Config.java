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

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scenario-scoped runtime configuration and {@link WebDriver} lifecycle manager.
 *
 * <p>Instantiated once per Cucumber scenario by PicoContainer via the single public
 * no-argument constructor. Values are loaded from {@code config.properties} on the
 * classpath (or {@code -Dconfig.file}) and may be overridden via JVM system properties:
 * {@code -Dbrowser}, {@code -Ddevice}, {@code -Denv}, {@code -Dheadless}, {@code -Dos},
 * {@code -Durl}, {@code -Dremote.url}, {@code -Dscreenshots.mode}, {@code -Dscreenshots.dir},
 * {@code -Dbrowser.accept_insecure_certs}, {@code -Dbrowser.proxy}, {@code -Dbrowser.user_agent},
 * {@code -Dbrowser.download_dir}, {@code -Dbrowser.args}, {@code -Dclick.js_fallback}, and
 * {@code -Dwait.extra_short}..{@code -Dwait.extra_long}.</p>
 */
public class Config {

	private static final Logger logger = LoggerFactory.getLogger(Config.class);

	/** Operating system identifier for Windows. */
	public static final String WINDOWS = "windows";
	/** Operating system identifier for Linux. */
	public static final String LINUX = "linux";
	/** Operating system identifier for macOS. */
	public static final String MACOS = "macos";

	/** Browser identifier for Google Chrome. */
	public static final String CHROME = "chrome";
	/** Browser identifier for Mozilla Firefox. */
	public static final String FIREFOX = "firefox";
	/** Browser identifier for Microsoft Edge. */
	public static final String EDGE = "edge";
	/** Browser identifier for Apple Safari. */
	public static final String SAFARI = "safari";

	private static final int DESKTOP_HEADLESS_WIDTH = 1920;
	private static final int DESKTOP_HEADLESS_HEIGHT = 1080;
	private static final int MOBILE_HEIGHT = 640;
	private static final int MOBILE_WIDTH = 500;
	private static final int TABLET_HEIGHT = 1024;
	private static final int TABLET_WIDTH = 768;

	/** Viewport preset for desktop displays. */
	public static final String DESKTOP = "desktop";
	/** Viewport preset for portrait mobile screens (500x640). */
	public static final String MOBILE = "mobile";
	/** Viewport preset for landscape mobile screens (640x500). */
	public static final String MOBILE_LANDSCAPE = "mobile_landscape";
	/** Viewport preset for portrait tablet screens (768x1024). */
	public static final String TABLET = "tablet";
	/** Viewport preset for landscape tablet screens (1024x768). */
	public static final String TABLET_LANDSCAPE = "tablet_landscape";

	private static final String DEFAULT_CONFIG_RESOURCE = "config.properties";
	private static final String FALLBACK_CONFIG_PATH = "src/test/resources/config.properties";
	private static final String DEFAULT_SCREENSHOTS_DIR = "console/public/screenshots";

	private String os;
	private String browser;
	private String url;
	private String internalUrl;
	private String env;
	private String device;
	private boolean headless;
	private ScreenshotMode screenshotMode;
	private String screenshotsDir;
	private String remoteUrl;
	private boolean acceptInsecureCerts;
	private String proxy;
	private String userAgent;
	private String downloadDir;
	private List<String> browserArgs;
	private boolean jsClickFallback;

	private Duration extraShortWait;
	private Duration shortWait;
	private Duration mediumWait;
	private Duration longWait;
	private Duration extraLongWait;

	private WebDriver driver;
	private boolean cookiesAccepted = false;

	/**
	 * Creates a new configuration instance from {@code config.properties} and JVM
	 * system property overrides. This is the sole public constructor so Cucumber
	 * PicoContainer wires it unambiguously.
	 */
	public Config() {
		this(ResourceLoader.loadProperties(
				System.getProperty("config.file"),
				DEFAULT_CONFIG_RESOURCE,
				FALLBACK_CONFIG_PATH));
	}

	private Config(Properties properties) {
		this.os = resolveProperty("os", properties, LINUX);
		this.browser = resolveProperty("browser", properties, CHROME).toLowerCase();
		this.env = resolveProperty("env", properties, "dev").toLowerCase();
		this.device = resolveProperty("device", properties, DESKTOP).toLowerCase();
		this.headless = Boolean.parseBoolean(resolveProperty("headless", properties, "false"));
		this.screenshotMode = ScreenshotMode.fromString(
				resolveProperty("screenshots.mode", properties, "on_failure"));
		this.screenshotsDir = resolveProperty("screenshots.dir", properties, DEFAULT_SCREENSHOTS_DIR);
		this.remoteUrl = resolveProperty("remote.url", properties, "");
		this.acceptInsecureCerts = Boolean.parseBoolean(
				resolveProperty("browser.accept_insecure_certs", properties, "false"));
		this.proxy = resolveProperty("browser.proxy", properties, "");
		this.userAgent = resolveProperty("browser.user_agent", properties, "");
		this.downloadDir = resolveProperty("browser.download_dir", properties, "");
		this.browserArgs = parseCsv(resolveProperty("browser.args", properties, ""));
		this.jsClickFallback = Boolean.parseBoolean(
				resolveProperty("click.js_fallback", properties, "false"));
		this.extraShortWait = parseDurationSeconds(resolveProperty("wait.extra_short", properties, "1"), 1);
		this.shortWait = parseDurationSeconds(resolveProperty("wait.short", properties, "3"), 3);
		this.mediumWait = parseDurationSeconds(resolveProperty("wait.medium", properties, "6"), 6);
		this.longWait = parseDurationSeconds(resolveProperty("wait.long", properties, "12"), 12);
		this.extraLongWait = parseDurationSeconds(resolveProperty("wait.extra_long", properties, "24"), 24);
		this.url = resolveBaseUrl(properties);
		this.internalUrl = trimOrEmpty(properties.getProperty("url_internal_dev"));
	}

	/**
	 * Factory method for constructing a {@link Config} from in-memory properties
	 * (primarily intended for unit tests).
	 *
	 * @param properties base properties; if {@code null}, defaults are applied
	 * @return configured {@link Config} instance
	 */
	public static Config fromProperties(Properties properties) {
		return new Config(properties == null ? new Properties() : properties);
	}

	private String resolveProperty(String key, Properties properties, String defaultValue) {
		String sysValue = System.getProperty(key);
		if (sysValue != null && !sysValue.isBlank()) {
			return sysValue.trim();
		}
		String propValue = properties.getProperty(key);
		if (propValue != null && !propValue.isBlank()) {
			return propValue.trim();
		}
		return defaultValue;
	}

	private String resolveBaseUrl(Properties properties) {
		String explicitUrl = System.getProperty("url");
		if (explicitUrl != null && !explicitUrl.isBlank()) {
			return explicitUrl.trim();
		}
		String envKey = "url_" + this.env;
		String resolved = properties.getProperty(envKey);
		if (resolved == null || resolved.isBlank()) {
			resolved = properties.getProperty("url_dev");
		}
		return trimOrEmpty(resolved);
	}

	private static List<String> parseCsv(String raw) {
		if (raw == null || raw.isBlank()) {
			return Collections.emptyList();
		}
		return Arrays.stream(raw.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
	}

	private static Duration parseDurationSeconds(String raw, long fallbackSeconds) {
		try {
			long seconds = Long.parseLong(raw.trim());
			return Duration.ofSeconds(seconds > 0 ? seconds : fallbackSeconds);
		} catch (NumberFormatException e) {
			logger.warn("Invalid wait duration '{}'; falling back to {}s.", raw, fallbackSeconds);
			return Duration.ofSeconds(fallbackSeconds);
		}
	}

	private String trimOrEmpty(String value) {
		return value == null ? "" : value.trim();
	}

	/**
	 * Lazily creates and configures the {@link WebDriver} via {@link WebDriverFactory}
	 * for the selected browser, remote Grid (if configured), and viewport preset.
	 * Subsequent calls return the existing active session.
	 *
	 * @return active {@link WebDriver} instance
	 * @throws IllegalArgumentException if {@link #getBrowser()} or {@link #getRemoteUrl()} is invalid
	 */
	public WebDriver openBrowser() {
		if (this.driver == null) {
			this.driver = WebDriverFactory.createDriver(this);
			applyDeviceViewport();
		}
		return this.driver;
	}

	private void applyDeviceViewport() {
		switch (this.device) {
			case MOBILE -> setBrowserSize(MOBILE_WIDTH, MOBILE_HEIGHT);
			case MOBILE_LANDSCAPE -> setBrowserSize(MOBILE_HEIGHT, MOBILE_WIDTH);
			case TABLET -> setBrowserSize(TABLET_WIDTH, TABLET_HEIGHT);
			case TABLET_LANDSCAPE -> setBrowserSize(TABLET_HEIGHT, TABLET_WIDTH);
			default -> {
				if (this.headless || isRemote()) {
					setBrowserSize(DESKTOP_HEADLESS_WIDTH, DESKTOP_HEADLESS_HEIGHT);
				} else {
					this.driver.manage().window().maximize();
				}
			}
		}
	}

	/**
	 * Resizes the active browser window to the requested dimensions.
	 *
	 * @param width  window width in pixels
	 * @param height window height in pixels
	 */
	public void setBrowserSize(int width, int height) {
		this.driver.manage().window().setSize(new Dimension(width, height));
	}

	/**
	 * Returns the active {@link WebDriver}, launching the browser first if needed.
	 *
	 * @return active {@link WebDriver} instance
	 */
	public WebDriver getDriver() {
		return openBrowser();
	}

	/**
	 * Checks whether a {@link WebDriver} session is currently open without triggering
	 * browser initialization.
	 *
	 * @return {@code true} if a driver instance is active
	 */
	public boolean isDriverActive() {
		return this.driver != null;
	}

	/**
	 * Safely terminates the active {@link WebDriver} session and resets session flags.
	 * Safe to call multiple times or when no browser is open.
	 */
	public void closeBrowser() {
		if (this.driver != null) {
			try {
				this.driver.quit();
			} catch (WebDriverException e) {
				logger.warn("Error while closing WebDriver: {}", e.getMessage());
			} finally {
				this.driver = null;
			}
		}
		this.cookiesAccepted = false;
	}

	/**
	 * Waits explicitly for a second browser window/tab to open and switches focus to it.
	 */
	public void changeWindow() {
		WebDriver activeDriver = getDriver();
		String originalWindow = activeDriver.getWindowHandle();

		new WebDriverWait(activeDriver, this.mediumWait)
				.until(d -> d.getWindowHandles().size() > 1);

		for (String windowHandle : activeDriver.getWindowHandles()) {
			if (!originalWindow.contentEquals(windowHandle)) {
				activeDriver.switchTo().window(windowHandle);
				break;
			}
		}
	}

	/**
	 * Switches WebDriver context into an iframe located by a Selenium {@link By} selector.
	 *
	 * @param iframeSelector Selenium {@link By} locating the iframe element
	 */
	public void switchToIframe(By iframeSelector) {
		getDriver().switchTo().frame(getDriver().findElement(iframeSelector));
	}

	/**
	 * Switches WebDriver context into an iframe identified by a raw XPath expression.
	 * Prefer {@link me.hectoralvarez.automatedtests.framework.pom.BasicPOM#switchToIframe(String)}
	 * when passing locator keys.
	 *
	 * @param iframeXpath raw XPath expression locating the iframe element
	 */
	public void switchToIframe(String iframeXpath) {
		switchToIframe(By.xpath(iframeXpath));
	}

	/**
	 * Switches WebDriver context back to the top-level document.
	 */
	public void switchToDefaultContent() {
		getDriver().switchTo().defaultContent();
	}

	/**
	 * Checks whether execution targets a remote Selenium Grid / WebDriver endpoint.
	 *
	 * @return {@code true} if {@link #getRemoteUrl()} is configured
	 */
	public boolean isRemote() {
		return this.remoteUrl != null && !this.remoteUrl.isBlank();
	}

	/**
	 * Checks whether the configured device preset is desktop.
	 *
	 * @return {@code true} if the configured device preset is desktop
	 */
	public boolean isDesktop() {
		return DESKTOP.equalsIgnoreCase(this.device);
	}

	/**
	 * Checks whether the configured device preset is portrait mobile.
	 *
	 * @return {@code true} if the configured device preset is portrait mobile
	 */
	public boolean isMobile() {
		return MOBILE.equalsIgnoreCase(this.device);
	}

	/**
	 * Checks whether the configured device preset is landscape mobile.
	 *
	 * @return {@code true} if the configured device preset is landscape mobile
	 */
	public boolean isMobileLandscape() {
		return MOBILE_LANDSCAPE.equalsIgnoreCase(this.device);
	}

	/**
	 * Checks whether the configured device preset is portrait tablet.
	 *
	 * @return {@code true} if the configured device preset is portrait tablet
	 */
	public boolean isTablet() {
		return TABLET.equalsIgnoreCase(this.device);
	}

	/**
	 * Checks whether the configured device preset is landscape tablet.
	 *
	 * @return {@code true} if the configured device preset is landscape tablet
	 */
	public boolean isTabletLandscape() {
		return TABLET_LANDSCAPE.equalsIgnoreCase(this.device);
	}

	/**
	 * Returns the configured browser name.
	 *
	 * @return configured browser name ({@code chrome}, {@code firefox}, {@code edge}, or {@code safari})
	 */
	public String getBrowser() {
		return browser;
	}

	/**
	 * Sets the browser name to use when opening the driver.
	 *
	 * @param browser browser name to use when opening the driver
	 */
	public void setBrowser(String browser) {
		this.browser = browser;
	}

	/**
	 * Returns the configured operating system metadata label.
	 *
	 * @return configured OS metadata label
	 */
	public String getOs() {
		return os;
	}

	/**
	 * Sets the operating system metadata label.
	 *
	 * @param os OS metadata label
	 */
	public void setOs(String os) {
		this.os = os;
	}

	/**
	 * Returns the resolved base URL for the active environment.
	 *
	 * @return resolved base URL for the active environment
	 */
	public String getUrl() {
		return url;
	}

	/**
	 * Overrides the resolved base URL.
	 *
	 * @param url base URL override
	 */
	public void setUrl(String url) {
		this.url = url;
	}

	/**
	 * Returns the active environment key.
	 *
	 * @return active environment key
	 */
	public String getEnv() {
		return env;
	}

	/**
	 * Sets the active environment key.
	 *
	 * @param env environment key
	 */
	public void setEnv(String env) {
		this.env = env;
	}

	/**
	 * Returns the configured viewport preset name.
	 *
	 * @return configured viewport preset name
	 */
	public String getDevice() {
		return device;
	}

	/**
	 * Sets the viewport preset name.
	 *
	 * @param device viewport preset name
	 */
	public void setDevice(String device) {
		this.device = device;
	}

	/**
	 * Returns the optional internal/secondary URL from configuration.
	 *
	 * @return optional internal/secondary URL from configuration
	 */
	public String getInternalUrl() {
		return internalUrl;
	}

	/**
	 * Sets the internal/secondary URL.
	 *
	 * @param internalUrl internal/secondary URL
	 */
	public void setInternalUrl(String internalUrl) {
		this.internalUrl = internalUrl;
	}

	/**
	 * Checks whether a browser session is currently open.
	 *
	 * @return {@code true} if a browser session is currently open
	 */
	public boolean isBrowserOpen() {
		return isDriverActive();
	}

	/**
	 * Checks whether cookies have already been accepted in this scenario.
	 *
	 * @return {@code true} if cookies have already been accepted in this scenario
	 */
	public boolean isCookiesAccepted() {
		return cookiesAccepted;
	}

	/**
	 * Marks whether the cookie consent banner has been accepted in this scenario.
	 *
	 * @param cookiesAccepted whether the cookie consent banner has been accepted
	 */
	public void setCookiesAccepted(boolean cookiesAccepted) {
		this.cookiesAccepted = cookiesAccepted;
	}

	/**
	 * Checks whether headless browser mode is enabled.
	 *
	 * @return {@code true} if headless mode is enabled
	 */
	public boolean isHeadless() {
		return headless;
	}

	/**
	 * Configures whether to launch the browser in headless mode.
	 *
	 * @param headless whether to launch the browser in headless mode
	 */
	public void setHeadless(boolean headless) {
		this.headless = headless;
	}

	/**
	 * Returns the active screenshot capture policy.
	 *
	 * @return active screenshot capture policy
	 */
	public ScreenshotMode getScreenshotMode() {
		return screenshotMode;
	}

	/**
	 * Sets the screenshot capture policy.
	 *
	 * @param screenshotMode screenshot capture policy
	 */
	public void setScreenshotMode(ScreenshotMode screenshotMode) {
		this.screenshotMode = screenshotMode;
	}

	/**
	 * Returns the output directory where live PNG screenshots are saved.
	 *
	 * @return output directory where live PNG screenshots are saved
	 */
	public String getScreenshotsDir() {
		return screenshotsDir;
	}

	/**
	 * Sets the output directory for live PNG screenshots.
	 *
	 * @param screenshotsDir output directory for live PNG screenshots
	 */
	public void setScreenshotsDir(String screenshotsDir) {
		this.screenshotsDir = screenshotsDir;
	}

	/**
	 * Returns the configured remote Selenium Grid URL, or empty string for local execution.
	 *
	 * @return remote WebDriver URL or empty string
	 */
	public String getRemoteUrl() {
		return remoteUrl;
	}

	/**
	 * Sets the remote Selenium Grid URL.
	 *
	 * @param remoteUrl remote WebDriver endpoint URL
	 */
	public void setRemoteUrl(String remoteUrl) {
		this.remoteUrl = trimOrEmpty(remoteUrl);
	}

	/**
	 * Checks whether browsers should accept insecure/self-signed TLS certificates.
	 *
	 * @return {@code true} to accept insecure certificates
	 */
	public boolean isAcceptInsecureCerts() {
		return acceptInsecureCerts;
	}

	/**
	 * Returns the configured HTTP/SSL proxy address ({@code host:port}), or empty string.
	 *
	 * @return proxy address or empty string
	 */
	public String getProxy() {
		return proxy;
	}

	/**
	 * Returns the custom browser User-Agent override, or empty string.
	 *
	 * @return custom User-Agent string or empty string
	 */
	public String getUserAgent() {
		return userAgent;
	}

	/**
	 * Returns the configured browser download directory, or empty string.
	 *
	 * @return download directory path or empty string
	 */
	public String getDownloadDir() {
		return downloadDir;
	}

	/**
	 * Returns additional browser CLI arguments parsed from {@code browser.args}.
	 *
	 * @return unmodifiable list of extra browser arguments
	 */
	public List<String> getBrowserArgs() {
		return Collections.unmodifiableList(browserArgs);
	}

	/**
	 * Checks whether opt-in JavaScript click fallback is enabled after scroll-and-retry fails.
	 *
	 * @return {@code true} if JavaScript click fallback is enabled
	 */
	public boolean isJsClickFallback() {
		return jsClickFallback;
	}

	/**
	 * Returns the configured extra-short explicit wait duration.
	 *
	 * @return extra-short wait duration (default 1s)
	 */
	public Duration getExtraShortWait() {
		return extraShortWait;
	}

	/**
	 * Returns the configured short explicit wait duration.
	 *
	 * @return short wait duration (default 3s)
	 */
	public Duration getShortWait() {
		return shortWait;
	}

	/**
	 * Returns the configured medium explicit wait duration.
	 *
	 * @return medium wait duration (default 6s)
	 */
	public Duration getMediumWait() {
		return mediumWait;
	}

	/**
	 * Returns the configured long explicit wait duration.
	 *
	 * @return long wait duration (default 12s)
	 */
	public Duration getLongWait() {
		return longWait;
	}

	/**
	 * Returns the configured extra-long explicit wait duration.
	 *
	 * @return extra-long wait duration (default 24s)
	 */
	public Duration getExtraLongWait() {
		return extraLongWait;
	}
}
