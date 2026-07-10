package com.ditto.automation.listeners;

import com.ditto.automation.base.BaseTest;
import com.ditto.automation.utils.ExcelReportGenerator;
import com.ditto.automation.utils.ScreenshotUtils;
import com.ditto.automation.utils.StepRemarksHolder;
import com.ditto.automation.utils.TestStepResult;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Registered via testng.xml <listeners>. Captures EVERY @Test method that
 * executes (pass, fail, or skip) and feeds it to ExcelReportGenerator so the
 * final report reflects the true step-by-step run, regardless of outcome.
 * Also captures a screenshot for every outcome so failures/skips can be
 * visually inspected without re-running the suite.
 */
public class TestResultListener implements ITestListener {

    private static final AtomicInteger STEP_COUNTER = new AtomicInteger(0);
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public void onTestSuccess(ITestResult result) {
        record(result, "PASS", remarksFor(result, "Executed successfully."));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String error = result.getThrowable() != null
                ? shorten(result.getThrowable().getMessage())
                : "Test failed.";
        record(result, "FAIL", error);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() != null
                ? "Skipped - dependency step failed: " + shorten(result.getThrowable().getMessage())
                : "Skipped - preceding step in flow did not pass.";
        record(result, "SKIP", reason);
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("========================================");
        System.out.println("Suite finished: " + context.getName());
        System.out.println("Passed  : " + context.getPassedTests().size());
        System.out.println("Failed  : " + context.getFailedTests().size());
        System.out.println("Skipped : " + context.getSkippedTests().size());
        System.out.println("========================================");
    }

    private void record(ITestResult result, String status, String remarks) {
        String methodName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription() != null
                ? result.getMethod().getDescription()
                : methodName;
        long duration = result.getEndMillis() - result.getStartMillis();

        TestStepResult stepResult = new TestStepResult(
                STEP_COUNTER.incrementAndGet(),
                methodName,
                description,
                status,
                duration,
                TIME_FMT.format(new Date(result.getStartMillis())),
                TIME_FMT.format(new Date(result.getEndMillis())),
                remarks
        );

        String screenshotPath = ScreenshotUtils.captureScreenshot(BaseTest.getDriver(), methodName, status);
        stepResult.setScreenshotPath(screenshotPath);

        ExcelReportGenerator.addResult(stepResult);
    }

    private String remarksFor(ITestResult result, String defaultMsg) {
        String custom = StepRemarksHolder.get(result.getMethod().getMethodName());
        return custom != null ? custom : defaultMsg;
    }

    private String shorten(String message) {
        if (message == null) return "Unknown error";
        return message.length() > 300 ? message.substring(0, 300) + "..." : message;
    }
}
