package com.ditto.automation.utils;

/**
 * Captures the outcome of a single @Test method (one flow step) so it can be
 * written into the Excel execution report.
 */
public class TestStepResult {

    private int stepNo;
    private String methodName;
    private String description;
    private String status;      // PASS / FAIL / SKIP
    private long durationMs;
    private String startTime;
    private String endTime;
    private String remarks;     // error message / captured value / notes
    private String screenshotPath; // absolute path to captured PNG, or null if none

    public TestStepResult(int stepNo, String methodName, String description, String status,
                           long durationMs, String startTime, String endTime, String remarks) {
        this.stepNo = stepNo;
        this.methodName = methodName;
        this.description = description;
        this.status = status;
        this.durationMs = durationMs;
        this.startTime = startTime;
        this.endTime = endTime;
        this.remarks = remarks;
    }

    public String getScreenshotPath() {
        return screenshotPath;
    }

    public void setScreenshotPath(String screenshotPath) {
        this.screenshotPath = screenshotPath;
    }

    public int getStepNo() {
        return stepNo;
    }

    public String getMethodName() {
        return methodName;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getRemarks() {
        return remarks;
    }
}
