package com.ditto.automation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

/*
  Captures a PNG screenshot of the current browser state and saves it under
  reports/screenshots/. Never throws - returns null on any failure so a
  screenshot problem can never break the test run itself.
 */
public class ScreenshotUtils {

    private static final String SCREENSHOT_DIR = "reports" + File.separator + "screenshots";

    public static String captureScreenshot(WebDriver driver, String methodName, String status) {
        if (driver == null) {
            System.err.println("Cannot capture screenshot for " + methodName + " - driver is null.");
            return null;
        }
        try {
            File screenshotDir = new File(SCREENSHOT_DIR).getAbsoluteFile();
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String fileName = status + "_" + methodName + "_" + timestamp + ".png";
            File destFile = new File(screenshotDir, fileName);

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            return destFile.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Failed to capture screenshot for " + methodName + ": " + e.getMessage());
            return null;
        }
    }
}
