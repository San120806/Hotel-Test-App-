package com.hearthstay.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.hearthstay.utils.DriverFactory;
import com.hearthstay.utils.ExtentReportManager;
import com.hearthstay.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener integrating ExtentReports, SLF4J logging, and automatic screenshots.
 */
public class ExtentTestListener implements ITestListener {
    private static final Logger log = LoggerFactory.getLogger(ExtentTestListener.class);

    @Override
    public void onStart(ITestContext context) {
        ExtentReportManager.getExtent();
        log.info("=== Starting Test Suite: {} ===", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentReportManager.getExtent().createTest(testName, description);
        ExtentReportManager.setTest(test);
        log.info("--- START TEST: {} ({}) ---", testName, description);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info("--- PASS TEST: {} ---", testName);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            attachScreenshot(test, Status.PASS, testName + "_PASS", "Test passed successfully");
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable error = result.getThrowable();
        log.error("--- FAIL TEST: {} ---", testName, error);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.fail(error);
            attachScreenshot(test, Status.FAIL, testName + "_FAIL", "Failure screenshot");
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.warn("--- SKIP TEST: {} ---", testName);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.skip(result.getThrowable());
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentReportManager.flush();
        log.info("=== Finished Test Suite: {} ===", context.getName());
    }

    private void attachScreenshot(ExtentTest test, Status status, String prefix, String message) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            String relPath = ScreenshotUtil.capture(driver, prefix);
            if (relPath != null) {
                test.log(status, message, MediaEntityBuilder.createScreenCaptureFromPath(relPath).build());
                return;
            }
        }
        test.log(status, message);
    }
}
