package com.hearthstay.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Manages ThreadLocal WebDriver instances using Selenium Manager (built into Selenium 4.27+).
 */
public class DriverFactory {
    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_TL = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver initDriver() {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        options.addArguments("--remote-allow-origins=*");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        log.info("Initializing ChromeDriver (headless={})", headless);
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        DRIVER_TL.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER_TL.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_TL.get();
        if (driver != null) {
            log.info("Closing ChromeDriver session");
            driver.quit();
            DRIVER_TL.remove();
        }
    }
}
