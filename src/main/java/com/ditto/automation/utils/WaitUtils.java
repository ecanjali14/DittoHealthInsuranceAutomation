package com.ditto.automation.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WaitUtils {

    public static final int DEFAULT_TIMEOUT = 20;

    public static WebElement waitForVisible(WebDriver driver, By locator, int timeoutSec) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator, int timeoutSec) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Returns true if the element becomes clickable within the timeout, false otherwise.
     * Never throws - used to branch flow logic (e.g. Next vs Full list buttons).
     */
    public static boolean isClickable(WebDriver driver, By locator, int timeoutSec) {
        try {
            waitForClickable(driver, locator, timeoutSec);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

   
    public static boolean isVisible(WebDriver driver, By locator, int timeoutSec) {
        try {
            waitForVisible(driver, locator, timeoutSec);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void waitForUrlContains(WebDriver driver, String fragment, int timeoutSec) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    public static void waitForInvisibility(WebDriver driver, By locator, int timeoutSec) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
