package com.kishan.automationexercise.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.kishan.automationexercise.config.Config;

/**
 * Owns the single {@link ExtentReports} instance and the current thread's {@link ExtentTest}.
 * Report file: {@code target/extent-report/AutomationExercise-Report.html}.
 */
public final class ExtentManager {

    public static final String REPORT_PATH = "target/extent-report/AutomationExercise-Report.html";

    private static final ExtentReports REPORTS = createReports();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static ExtentTest startTest(String name, String description) {
        ExtentTest test = REPORTS.createTest(name, description);
        CURRENT_TEST.set(test);
        return test;
    }

    /** Test node of the running thread, or {@code null} outside a test. */
    public static ExtentTest currentTest() {
        return CURRENT_TEST.get();
    }

    public static void endTest() {
        CURRENT_TEST.remove();
    }

    /** Writes the HTML file. Safe to call more than once. */
    public static void flush() {
        REPORTS.flush();
    }

    private static ExtentReports createReports() {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("STQA CS04 - Automation Exercise");
        spark.config().setReportName("Automation Exercise E-commerce - Test Execution Report");
        spark.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        reports.setSystemInfo("Student", "Kishan Ojha (150096724160)");
        reports.setSystemInfo("Application", Config.baseUrl());
        reports.setSystemInfo("Browser", Config.browser() + (Config.headless() ? " (headless)" : ""));
        reports.setSystemInfo("Java", System.getProperty("java.version"));
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        return reports;
    }
}
