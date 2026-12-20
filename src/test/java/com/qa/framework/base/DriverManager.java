package com.qa.framework.base;

import com.qa.framework.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates and holds one WebDriver per thread (ThreadLocal),
 * so tests can run in parallel without sharing a browser.
 * Selenium Manager (built into Selenium 4) downloads the matching chromedriver.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void startDriver() {
        String browser = ConfigReader.get("ui.browser");
        if (!"chrome".equalsIgnoreCase(browser)) {
            throw new IllegalArgumentException("Only chrome is supported for now, got: " + browser);
        }
        WebDriver driver = new ChromeDriver(chromeOptions());
        driver.manage().window().setSize(new Dimension(
                ConfigReader.getInt("ui.windowWidth"), ConfigReader.getInt("ui.windowHeight")));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("ui.pageLoadTimeout")));
        DRIVER.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (ConfigReader.getBoolean("ui.headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=" + ConfigReader.get("ui.windowWidth") + "," + ConfigReader.get("ui.windowHeight"),
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-notifications",
                "--incognito",
                // Stops Chrome's "Change your password" / data-breach popup that blocks SauceDemo
                "--disable-features=PasswordLeakDetection,PasswordCheck,PasswordManagerOnboarding");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        return options;
    }
}
