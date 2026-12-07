package com.hearthstay.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

/**
 * Configures and provides the singleton ExtentReports instance and ThreadLocal ExtentTest tracker.
 */
public class ExtentReportManager {
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST_TL = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportsDir = new File("reports");
            if (!reportsDir.exists()) {
                reportsDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/ExtentReport.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Hearthstay HMS - Automation Report");
            spark.config().setReportName("Hotel Management System Selenium POM Execution");
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "Hearthstay Hotel Management System");
            extent.setSystemInfo("Target URL", "https://www.altapplabs.com/demos/hotel-management-system");
            extent.setSystemInfo("Framework", "Selenium 4 POM + TestNG + Logback");
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    public static void setTest(ExtentTest test) {
        TEST_TL.set(test);
    }

    public static ExtentTest getTest() {
        return TEST_TL.get();
    }

    public static void removeTest() {
        TEST_TL.remove();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
