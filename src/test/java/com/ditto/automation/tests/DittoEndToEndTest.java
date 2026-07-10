package com.ditto.automation.tests;

import com.ditto.automation.base.BaseTest;
import com.ditto.automation.utils.ExcelReportGenerator;
import com.ditto.automation.utils.StepRemarksHolder;
import com.ditto.automation.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * End-to-end TestNG flow for the HDFC ERGO Optima Secure buy journey on
 * https://app.joinditto.in/fq
 *
 * Each @Test method corresponds 1:1 to a numbered step in the definitive
 * flow spec:
 *   1. Open Landing Page
 *   2. Select Policy
 *   3. Proceed from Main Benefits
 *   4. Open Waiting Periods Details (Full list - unconditional)
 *   5. Close Waiting Periods Popup
 *   6. Proceed from Waiting Periods (Next)
 *   7. Proceed from What's Not Covered (Next only, never "View full list")
 *   8. Proceed from Extra Benefits (Continue - accordion auto-expands, no
 *      extra click needed on the heading itself)
 *   9. Select Family Members
 *  10. Enter Personal Details (age & pincode)
 *  11. Existing Policy & Sum Insured (No, Cover amount, Calculate Premium)
 *  12. Premium Calculation (verify premium page displayed)
 *  13. Capture Premium Amount
 *
 * Methods are chained with dependsOnMethods so that if a step fails, all
 * downstream steps are reported as SKIPPED rather than silently not run -
 * every method is still captured in the final Excel report either way.
 */
public class DittoEndToEndTest extends BaseTest {

    @Test(priority = 1,
          description = "Step 1: Open Landing Page - navigate to https://app.joinditto.in/fq")
    public void step01_openLandingPage() {
        flowPage.openLandingPage();
        Assert.assertTrue(driver.getCurrentUrl().contains("app.joinditto.in/fq"),
                "Landing page URL did not load as expected");
    }

    @Test(priority = 2, dependsOnMethods = "step01_openLandingPage",
          description = "Step 2: Select Policy - wait for Optima Secure card, click it, verify redirect to policy page")
    public void step02_selectPolicy() {
        Assert.assertTrue(flowPage.isOptimaSecureCardVisible(WaitUtils.DEFAULT_TIMEOUT),
                "'Optima Secure' card did not become visible in time");
        flowPage.clickOptimaSecureCard();
        Assert.assertTrue(driver.getCurrentUrl().contains("optima-secure/policy"),
                "Did not redirect to expected policy page URL");
        StepRemarksHolder.put("step02_selectPolicy", "Redirected to: " + driver.getCurrentUrl());
    }

    @Test(priority = 3, dependsOnMethods = "step02_selectPolicy",
          description = "Step 3: Proceed from Main Benefits - verify section displayed, click Next")
    public void step03_proceedFromMainBenefits() {
        Assert.assertTrue(flowPage.isMainBenefitsVisible(), "'Main Benefits' section not displayed");
        flowPage.clickNext();
    }

    @Test(priority = 4, dependsOnMethods = "step03_proceedFromMainBenefits",
          description = "Step 4: Open Waiting Periods Details - click Full list (unconditional)")
    public void step04_openWaitingPeriodsDetails() {
        Assert.assertTrue(flowPage.isWaitingPeriodsVisible(), "'Waiting Periods' section not displayed");
        flowPage.clickFullList();
    }

    @Test(priority = 5, dependsOnMethods = "step04_openWaitingPeriodsDetails",
          description = "Step 5: Close Waiting Periods Popup - wait for drawer, click Close, verify closed")
    public void step05_closeWaitingPeriodsPopup() {
        Assert.assertTrue(flowPage.isSideDrawerVisible(), "Side drawer/popup did not open after clicking Full list");
        flowPage.closeSideDrawer();
    }

    @Test(priority = 6, dependsOnMethods = "step05_closeWaitingPeriodsPopup",
          description = "Step 6: Proceed from Waiting Periods - click Next")
    public void step06_proceedFromWaitingPeriods() {
        Assert.assertTrue(flowPage.isNextClickable(WaitUtils.DEFAULT_TIMEOUT),
                "'Next' button did not become enabled after closing the popup");
        flowPage.clickNext();
    }

    @Test(priority = 7, dependsOnMethods = "step06_proceedFromWaitingPeriods",
          description = "Step 7: Proceed from What's Not Covered - verify displayed, click Next only")
    public void step07_proceedFromWhatsNotCovered() {
        Assert.assertTrue(flowPage.isWhatsNotCoveredVisible(), "'Whats Not Covered' section not displayed");
        flowPage.clickNext();
    }

    @Test(priority = 8, dependsOnMethods = "step07_proceedFromWhatsNotCovered",
          description = "Step 8: Proceed from Extra Benefits - verify displayed, click Continue")
    public void step08_proceedFromExtraBenefits() {
        Assert.assertTrue(flowPage.isExtraBenefitsVisible(), "'Extra Benefits' section not displayed");
        flowPage.clickContinue();
    }

    @Test(priority = 9, dependsOnMethods = "step08_proceedFromExtraBenefits",
          description = "Step 9: Select Family Members - Self + gender, plus any others from test data, then Next step")
    public void step09_selectFamilyMembers() {
        StringBuilder selectionSummary = new StringBuilder();

        // Self is selected by default - only set gender, don't toggle it.
        flowPage.selectGenderForMember("Self", testData.getGender());
        selectionSummary.append("Self(").append(testData.getGender()).append(") ");

        if (testData.isYes(testData.getIncludeSpouse())) {
            flowPage.toggleFamilyMember("Spouse");
            if (testData.getSpouseGender() != null && !testData.getSpouseGender().isEmpty()) {
                flowPage.selectGenderForMember("Spouse", testData.getSpouseGender());
            }
            selectionSummary.append("Spouse(").append(testData.getSpouseGender()).append(") ");
        }

        if (testData.getSonCount() > 0) {
            flowPage.setMemberCount("Son", testData.getSonCount());
            selectionSummary.append("Son x").append(testData.getSonCount()).append(" ");
        }

        if (testData.getDaughterCount() > 0) {
            flowPage.setMemberCount("Daughter", testData.getDaughterCount());
            selectionSummary.append("Daughter x").append(testData.getDaughterCount()).append(" ");
        }

        if (testData.isYes(testData.getIncludeFather())) {
            flowPage.toggleFamilyMember("Father");
            selectionSummary.append("Father ");
        }

        if (testData.isYes(testData.getIncludeMother())) {
            flowPage.toggleFamilyMember("Mother");
            selectionSummary.append("Mother ");
        }

        if (testData.isYes(testData.getIncludeFatherInLaw())) {
            flowPage.toggleFamilyMember("Father-in-law");
            selectionSummary.append("Father-in-law ");
        }

        if (testData.isYes(testData.getIncludeMotherInLaw())) {
            flowPage.toggleFamilyMember("Mother-in-law");
            selectionSummary.append("Mother-in-law ");
        }

        Assert.assertTrue(flowPage.isNextStepClickable(WaitUtils.DEFAULT_TIMEOUT),
                "'Next step' button did not become enabled after member + gender selection");
        flowPage.clickNextStep();

        StepRemarksHolder.put("step09_selectFamilyMembers",
                "Family selection: " + selectionSummary.toString().trim());
    }

    @Test(priority = 10, dependsOnMethods = "step09_selectFamilyMembers",
          description = "Step 10: Enter Personal Details - age for Self and every other selected member, plus pincode")
    public void step10_enterPersonalDetails() {
        StringBuilder ageSummary = new StringBuilder();

        flowPage.enterAge(testData.getAge());
        ageSummary.append("Self=").append(testData.getAge()).append(" ");

        if (testData.isYes(testData.getIncludeSpouse())) {
            flowPage.enterAgeForField("Spouseage", testData.getSpouseAge());
            ageSummary.append("Spouse=").append(testData.getSpouseAge()).append(" ");
        }

        for (int i = 0; i < testData.getSonCount(); i++) {
            flowPage.enterAgeForField("Son" + i + "age", testData.getSonAge());
        }
        if (testData.getSonCount() > 0) {
            ageSummary.append("Son(x").append(testData.getSonCount()).append(")=").append(testData.getSonAge()).append(" ");
        }

        for (int i = 0; i < testData.getDaughterCount(); i++) {
            flowPage.enterAgeForField("Daughter" + i + "age", testData.getDaughterAge());
        }
        if (testData.getDaughterCount() > 0) {
            ageSummary.append("Daughter(x").append(testData.getDaughterCount()).append(")=").append(testData.getDaughterAge()).append(" ");
        }

        if (testData.isYes(testData.getIncludeFather())) {
            flowPage.enterAgeForField("Fatherage", testData.getFatherAge());
            ageSummary.append("Father=").append(testData.getFatherAge()).append(" ");
        }

        if (testData.isYes(testData.getIncludeMother())) {
            flowPage.enterAgeForField("Motherage", testData.getMotherAge());
            ageSummary.append("Mother=").append(testData.getMotherAge()).append(" ");
        }

        if (testData.isYes(testData.getIncludeFatherInLaw())) {
            flowPage.enterAgeForField("FatherInLawage", testData.getFatherInLawAge());
            ageSummary.append("FatherInLaw=").append(testData.getFatherInLawAge()).append(" ");
        }

        if (testData.isYes(testData.getIncludeMotherInLaw())) {
            flowPage.enterAgeForField("MotherInLawage", testData.getMotherInLawAge());
            ageSummary.append("MotherInLaw=").append(testData.getMotherInLawAge()).append(" ");
        }

        flowPage.enterPincode(testData.getPincode());

        StepRemarksHolder.put("step10_enterPersonalDetails",
                "Ages: " + ageSummary.toString().trim() + " | Pincode=" + testData.getPincode());
    }

    @Test(priority = 11, dependsOnMethods = "step10_enterPersonalDetails",
          description = "Step 11: Existing Policy & Sum Insured - select No, adjust Cover amount, click Calculate Premium")
    public void step11_existingPolicyAndSumInsured() {
        Assert.assertTrue(flowPage.isExistingPolicyQuestionVisible(),
                "Existing HDFC ERGO policy question not visible");
        flowPage.selectNoForExistingPolicy();

        if (testData.getCoverAmount() != null && !testData.getCoverAmount().trim().isEmpty()) {
            try {
                flowPage.setCoverAmount(testData.getCoverAmount());
            } catch (Exception coverAmountAdjustFailed) {
                System.out.println("WARNING: could not adjust Cover amount to '" + testData.getCoverAmount()
                        + "' - proceeding with default. " + coverAmountAdjustFailed.getMessage());
            }
        }

        Assert.assertTrue(flowPage.isCalculatePremiumClickable(WaitUtils.DEFAULT_TIMEOUT),
                "'Calculate Premium' button not clickable");
        flowPage.clickCalculatePremium();

        StepRemarksHolder.put("step11_existingPolicyAndSumInsured",
                "Existing policy=No, CoverAmount=" + testData.getCoverAmount());
    }

    @Test(priority = 12, dependsOnMethods = "step11_existingPolicyAndSumInsured",
          description = "Step 12: Premium Calculation - wait for and verify the premium details page is displayed")
    public void step12_premiumCalculation() {
        Assert.assertTrue(flowPage.isPremiumPageDisplayed(), "Premium details page was not displayed");
    }

    @Test(priority = 13, dependsOnMethods = "step12_premiumCalculation",
          description = "Step 13: Capture Premium Amount - capture, store, and log the 1-Year premium")
    public void step13_capturePremiumAmount() {
        String premium = flowPage.capturePremiumAmount();
        Assert.assertFalse(premium.isEmpty(), "Captured premium amount is empty");
        ExcelReportGenerator.setCapturedPremium(premium);
        StepRemarksHolder.put("step13_capturePremiumAmount", "Captured 1 Year Premium: " + premium);
        System.out.println("CAPTURED PREMIUM (1 Year): " + premium);
    }
}
