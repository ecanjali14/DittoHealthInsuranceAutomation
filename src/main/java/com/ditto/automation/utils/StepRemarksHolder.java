package com.ditto.automation.utils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Allows a @Test method to attach a custom remark (e.g. a captured premium
 * value) that the TestNG listener will pick up when writing the Excel report,
 * instead of just the generic "Executed successfully" message.
 */
public class StepRemarksHolder {

    private static final Map<String, String> REMARKS = new ConcurrentHashMap<>();

    public static void put(String methodName, String remark) {
        REMARKS.put(methodName, remark);
    }

    public static String get(String methodName) {
        return REMARKS.get(methodName);
    }
}
