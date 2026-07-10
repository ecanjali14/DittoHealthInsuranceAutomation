package com.ditto.automation.pages;

import com.ditto.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
/*  HDFC ERGO Optima Secure – Policy Page Flow

This page object encapsulates all locators and interactions used throughout the HDFC ERGO Optima Secure purchase journey on https://app.joinditto.in/fq.

Policy Page Navigation

1  Main Benefits

The Next button is enabled by default.
Click Next to proceed.

2 Waiting Periods

Always click View Full List.
A popup appears displaying the complete list of waiting periods.
Close the popup using the Close button.
The Next button becomes enabled after the popup is closed.
Click Next to continue.

3  What's Not Covered

The Next button is already enabled.
Click Next directly.
Do not click View Full List.

4 Extra Benefits

The Extra Benefits section expands automatically after completing the previous step.
Do not click the Extra Benefits header, as it functions as an accordion toggle and clicking it again will collapse the section.
Click Continue to complete the policy page flow.*/

public class DittoFlowPage {

    private final WebDriver driver;
    public static final String LANDING_URL = "https://app.joinditto.in/fq";

    // ---------------- Locators ----------------
    private final By optimaSecureCard = By.xpath("//span[text()='Optima Secure']");

    private final By mainBenefitsSection = By.xpath("//span[contains(text(),'Main Benefits')]");
    private final By nextButton = By.xpath("//span[contains(text(),'Next')]");
    private final By nextButtonAncestor = By.xpath("//span[contains(text(),'Next')]/ancestor::button[1]");

    private final By waitingPeriodsSection = By.xpath("//span[contains(text(),'Waiting Periods')]");
    private final By fullListButton = By.xpath("//span[contains(text(),'Full list')]");
    private final By sideDrawer = By.xpath("//section[contains(@class, \"mantine-Drawer-content\")]");
    private final By closeDrawerButton = By.xpath("//span[contains(text(),'Close')]");

    private final By whatsNotCoveredSection = By.xpath("//span[contains(text(),'Whats Not Covered')]");
    private final By extraBenefitsSection = By.xpath("//span[contains(text(),'Extra Benefits')]");
    private final By continueButton = By.xpath("//span[contains(text(),'Continue')]");

    private final By nextStepButton = By.xpath("//span[contains(text(),'Next step')]");
    private final By nextStepButtonAncestor = By.xpath("//span[contains(text(),'Next step')]/ancestor::button[1]");

    private final By ageInput = By.xpath("//input[@name='Selfage' and @placeholder='Your age']");
    private final By pincodeInput = By.xpath("//input[@name='pincode' and @placeholder='Enter your pin code']");
    private final By existingPolicyQuestion = By.xpath("//span[text()=\"Do you have an existing HDFC ERGO policy? (Loyalty discount applicable)\"]");
    private final By noRadioLabel = By.xpath("//label[normalize-space()='No']");

    private final By coverAmountHeading = By.xpath("//*[normalize-space(text())='Cover amount']");
    private final By coverAmountSlider = By.xpath("//*[normalize-space(text())='Cover amount']/following::div[@role='slider'][1]");
    // Discrete slider steps in order, left (minimum) to right (maximum)
    private static final String[] COVER_AMOUNT_STEPS = {"5 L", "10 L", "15 L", "20 L", "25 L", "50 L", "1 Cr", "2 Cr"};

    private final By calculatePremiumButton = By.xpath("(//span[text()=\"Calculate Premium\"])[1]");
    private final By calculatePremiumButtonAncestor = By.xpath("(//span[text()=\"Calculate Premium\"])[1]/ancestor::button[1]");
    private final By policyPeriodsSection = By.xpath("//*[contains(normalize-space(text()),'Policy Periods')]");
    private final By premiumAmount = By.xpath("//span[normalize-space()='1 Year']/following::span[contains(normalize-space(),'₹')][1]");

    public DittoFlowPage(WebDriver driver) {
        this.driver = driver;
    }

    // ---------------- Step 1-2: Landing page & policy selection ----------------

    public void openLandingPage() {
        driver.get(LANDING_URL);
    }

    public boolean isOptimaSecureCardVisible(int timeoutSec) {
        return WaitUtils.isVisible(driver, optimaSecureCard, timeoutSec);
    }

    public void clickOptimaSecureCard() {
        WaitUtils.waitForVisible(driver, optimaSecureCard, WaitUtils.DEFAULT_TIMEOUT);
        WebElement el = WaitUtils.waitForClickable(driver, optimaSecureCard, WaitUtils.DEFAULT_TIMEOUT);
        el.click();
        WaitUtils.waitForUrlContains(driver, "optima-secure/policy", WaitUtils.DEFAULT_TIMEOUT);
    }

    // ---------------- Step 3: Main Benefits ----------------

    public boolean isMainBenefitsVisible() {
        return WaitUtils.isVisible(driver, mainBenefitsSection, WaitUtils.DEFAULT_TIMEOUT);
    }

    /* 
     * Button State Validation
   1Locate the parent <button> element of the text <span>.
   2Check the button's disabled, aria-disabled, and data-disabled attributes.
   3Determine whether the button is enabled or disabled based on these attributes.
   4Ensure visually disabled (greyed-out) buttons are correctly identified before interaction.
   */
    private boolean isAncestorButtonEnabled(By ancestorButtonLocator, int timeoutSec) {
        try {
            WebElement btn = WaitUtils.waitForVisible(driver, ancestorButtonLocator, timeoutSec);
            if (!btn.isEnabled()) {
                return false;
            }
            String ariaDisabled = btn.getAttribute("aria-disabled");
            if (ariaDisabled != null && ariaDisabled.equalsIgnoreCase("true")) {
                return false;
            }
            String dataDisabled = btn.getAttribute("data-disabled");
            if (dataDisabled != null && dataDisabled.equalsIgnoreCase("true")) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isNextClickable(int timeoutSec) {
        return isAncestorButtonEnabled(nextButtonAncestor, timeoutSec);
    }

    public void clickNext() {
        WebElement el = WaitUtils.waitForClickable(driver, nextButton, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    // ---------------- Step 4-6: Waiting Periods (Full list -> popup -> Close -> Next) ----------------

    public boolean isWaitingPeriodsVisible() {
        return WaitUtils.isVisible(driver, waitingPeriodsSection, WaitUtils.DEFAULT_TIMEOUT);
    }

    public void clickFullList() {
        WebElement el = WaitUtils.waitForClickable(driver, fullListButton, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    public boolean isSideDrawerVisible() {
        return WaitUtils.isVisible(driver, sideDrawer, WaitUtils.DEFAULT_TIMEOUT);
    }

    public void closeSideDrawer() {
        WebElement el = WaitUtils.waitForClickable(driver, closeDrawerButton, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
        WaitUtils.waitForInvisibility(driver, sideDrawer, WaitUtils.DEFAULT_TIMEOUT);
    }

    // ---------------- Step 7: Whats Not Covered ----------------

    public boolean isWhatsNotCoveredVisible() {
        return WaitUtils.isVisible(driver, whatsNotCoveredSection, WaitUtils.DEFAULT_TIMEOUT);
    }

    // ---------------- Step 8: Extra Benefits ----------------

    public boolean isExtraBenefitsVisible() {
        return WaitUtils.isVisible(driver, extraBenefitsSection, WaitUtils.DEFAULT_TIMEOUT);
    }

    public void clickContinue() {
        try {
            WebElement el = WaitUtils.waitForClickable(driver, continueButton, 5);
            clickWithJsFallback(el);
        } catch (Exception firstAttemptFailed) {
            // Not visible/clickable within short timeout - scroll it into view and retry.
            WebElement el = WaitUtils.waitForVisible(driver, continueButton, WaitUtils.DEFAULT_TIMEOUT);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            WaitUtils.sleep(500);
            el = WaitUtils.waitForClickable(driver, continueButton, WaitUtils.DEFAULT_TIMEOUT);
            clickWithJsFallback(el);
        }
    }

    // ---------------- Step 9: Family member selection ----------------

    /*
     *Family Member Selection

     1. Select the required family member (eg: Spouse, Father, Mother, Father-in-law, or mother-in-law).
     2. Do not use this method for Self, as it is selected by default.
*/
    public void toggleFamilyMember(String memberLabel) {
        By locator = By.xpath("//span[normalize-space()='" + memberLabel + "']");
        WebElement el = WaitUtils.waitForClickable(driver, locator, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

 /*  Gender Selection

1. Locate the row corresponding to the specified family member (eg: Self or Spouse).
2. Select the required gender option (Male or Female) for that member.
*/
    public void selectGenderForMember(String memberLabel, String gender) {
        By locator = By.xpath("//label[.//span[normalize-space()='" + memberLabel
                + "']]//div[normalize-space()='" + gender + "']");
        WebElement el = WaitUtils.waitForVisible(driver, locator, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    /* Clicks the "+" (increase) counter button for a member row (Son or Daughter).*/
    public void increaseMemberCount(String memberLabel) {
        By locator = By.xpath("//span[normalize-space()='" + memberLabel + "']/following::button[2]");
        WebElement el = WaitUtils.waitForClickable(driver, locator, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    /* Clicks the "-" (decrease) counter button for a member row. Only call when count > 0. */
    public void decreaseMemberCount(String memberLabel) {
        By locator = By.xpath("//span[normalize-space()='" + memberLabel + "']/following::button[1]");
        WebElement el = WaitUtils.waitForClickable(driver, locator, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    /* Clicks "+" repeatedly targetCount times. Son/Daughter always start at 0 on a fresh journey.*/
    public void setMemberCount(String memberLabel, int targetCount) {
        for (int i = 0; i < targetCount; i++) {
            increaseMemberCount(memberLabel);
        }
    }

    public boolean isNextStepClickable(int timeoutSec) {
        return isAncestorButtonEnabled(nextStepButtonAncestor, timeoutSec);
    }

    public void clickNextStep() {
        WebElement el = WaitUtils.waitForClickable(driver, nextStepButton, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    // ---------------- Step 10: Age & Pincode(6 digits only ) ----------------

    public void enterAge(String age) {
        WebElement el = WaitUtils.waitForVisible(driver, ageInput, WaitUtils.DEFAULT_TIMEOUT);
        el.clear();
        el.sendKeys(age);
    }

    /* 
     Age Entry
1 Locate the age field using the member's exact `name` attribute (e.g., Spouseage, Fatherage, Son0age, Daughter1age).
2 Wait until the age field is visible.
3 Enter the required age for the selected family member.
*/
    public void enterAgeForField(String fieldName, String age) {
        if (age == null || age.trim().isEmpty()) {
            return;
        }
        By locator = By.xpath("//input[@name='" + fieldName + "']");
        WebElement el = WaitUtils.waitForVisible(driver, locator, WaitUtils.DEFAULT_TIMEOUT);
        el.clear();
        el.sendKeys(age.trim());
    }

    public void enterPincode(String pincode) {
        WebElement el = WaitUtils.waitForVisible(driver, pincodeInput, WaitUtils.DEFAULT_TIMEOUT);
        el.clear();
        el.sendKeys(pincode);
    }

    // ---------------- Step 11: Existing policy, Cover amount, Calculate Premium ----------------

    public boolean isExistingPolicyQuestionVisible() {
        return WaitUtils.isVisible(driver, existingPolicyQuestion, WaitUtils.DEFAULT_TIMEOUT);
    }

    public void selectNoForExistingPolicy() {
        WebElement el = WaitUtils.waitForClickable(driver, noRadioLabel, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    public boolean isCoverAmountSectionVisible() {
        return WaitUtils.isVisible(driver, coverAmountHeading, WaitUtils.DEFAULT_TIMEOUT);
    }

    public void increaseCoverAmount() {
        WebElement slider = WaitUtils.waitForVisible(driver, coverAmountSlider, WaitUtils.DEFAULT_TIMEOUT);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", slider);
        slider.sendKeys(Keys.ARROW_RIGHT);
    }

    public void decreaseCoverAmount() {
        WebElement slider = WaitUtils.waitForVisible(driver, coverAmountSlider, WaitUtils.DEFAULT_TIMEOUT);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", slider);
        slider.sendKeys(Keys.ARROW_LEFT);
    }

    /*
      Cover Amount Selection
1. Set the cover amount slider to the required value (e.g., 5 L, 10 L, 15 L, 20 L, 25 L, 50 L, 1 Cr, or 2 Cr).
2. Move the slider to the target cover amount.
3. If no valid cover amount is provided, no action is performed.
*/
    public void setCoverAmount(String targetLabel) {
        if (targetLabel == null || targetLabel.trim().isEmpty()) {
            return;
        }
        String normalized = targetLabel.trim();
        int targetIndex = -1;
        for (int i = 0; i < COVER_AMOUNT_STEPS.length; i++) {
            if (COVER_AMOUNT_STEPS[i].equalsIgnoreCase(normalized)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            return; // label not recognized
        }

        WebElement slider = WaitUtils.waitForVisible(driver, coverAmountSlider, WaitUtils.DEFAULT_TIMEOUT);
        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", slider);
        slider.sendKeys(Keys.HOME); // jump to minimum (5 L, index 0) as a known baseline
        for (int i = 0; i < targetIndex; i++) {
            slider.sendKeys(Keys.ARROW_RIGHT);
        }
    }

    public boolean isCalculatePremiumClickable(int timeoutSec) {
        return isAncestorButtonEnabled(calculatePremiumButtonAncestor, timeoutSec);
    }

    public void clickCalculatePremium() {
        WebElement el = WaitUtils.waitForClickable(driver, calculatePremiumButton, WaitUtils.DEFAULT_TIMEOUT);
        clickWithJsFallback(el);
    }

    // ---------------- Step 12-13: Premium display & capture ----------------

    public boolean isPremiumPageDisplayed() {
        return WaitUtils.isVisible(driver, policyPeriodsSection, 5)
                || WaitUtils.isVisible(driver, premiumAmount, WaitUtils.DEFAULT_TIMEOUT);
    }

    public String capturePremiumAmount() {
        WebElement el = WaitUtils.waitForVisible(driver, premiumAmount, WaitUtils.DEFAULT_TIMEOUT);
        return el.getText().trim();
    }

    // ---------------- helpers ----------------

    private void clickWithJsFallback(WebElement element) {
        try {
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}
