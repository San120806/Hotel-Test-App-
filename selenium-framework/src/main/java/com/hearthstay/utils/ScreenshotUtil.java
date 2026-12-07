package com.hearthstay.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures PNG screenshots into reports/screenshots and returns paths relative to ExtentReport.html.
 */
public class ScreenshotUtil {
    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    public static String capture(WebDriver driver, String namePrefix) {
        if (driver == null) {
            return null;
        }
        String sanitized = namePrefix.replaceAll("[^a-zA-Z0-9_-]", "_");
        String fileName = sanitized + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
        Path screenshotDir = Paths.get("reports", "screenshots");
        File dirFile = screenshotDir.toFile();
        if (!dirFile.exists() && !dirFile.mkdirs()) {
            log.warn("Could not create screenshot directory: {}", screenshotDir);
        }

        File dest = screenshotDir.resolve(fileName).toFile();
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, dest);
            log.info("Captured screenshot: {}", dest.getPath());
            // ExtentReport.html lives in reports/, so screenshots/<fileName> resolves cleanly.
            return "screenshots/" + fileName;
        } catch (IOException e) {
            log.error("Failed to save screenshot {}", fileName, e);
            return null;
        }
    }
}
