package com.hearthstay.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.hearthstay.utils.DriverFactory;
import com.hearthstay.utils.ExtentReportManager;
import com.hearthstay.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base test class handling WebDriver setup/teardown and dual logging (Logback + ExtentReports).
 */
public abstract class BaseTest {
    protected static final String BASE_URL = "https://www.altapplabs.com/demos/hotel-management-system";
    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.initDriver();
        log.info("Navigating to {}", BASE_URL);
        driver.get(BASE_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected void logStep(String message) {
        log.info("[STEP] {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.info(message);
        }
    }

    protected void logStepWithScreenshot(String message, String screenshotPrefix) {
        log.info("[STEP] {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        String relPath = ScreenshotUtil.capture(driver, screenshotPrefix);
        if (test != null) {
            if (relPath != null) {
                test.info(message, MediaEntityBuilder.createScreenCaptureFromPath(relPath).build());
            } else {
                test.info(message);
            }
        }
    }
}
