package com.kishan.automationexercise.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.kishan.automationexercise.driver.DriverFactory;
import com.kishan.automationexercise.utils.ExtentManager;
import com.kishan.automationexercise.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/**
 * One listener for everything that should happen around a test:
 * <ul>
 *     <li>console logging of start / pass / fail / skip,</li>
 *     <li>an ExtentReports entry per test (groups shown as categories),</li>
 *     <li>a screenshot on failure, embedded in the HTML report and saved to {@code target/screenshots}.</li>
 * </ul>
 * The screenshot is taken in {@link #afterInvocation} - i.e. right after the test method and
 * <em>before</em> {@code @AfterMethod} closes the browser.
 */
public class TestListener implements ITestListener, IInvokedMethodListener, ISuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger("TEST");
    private static final String SCREENSHOT = "screenshot";
    private static final int MAX_PARAMS_LENGTH = 80;

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START  {}", displayName(result));
        ExtentTest test = ExtentManager.startTest(displayName(result), result.getMethod().getDescription());
        test.assignCategory(result.getMethod().getGroups());
        test.assignAuthor("Kishan Ojha");
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        WebDriver driver = DriverFactory.getDriver();
        if (method.isTestMethod() && result.getThrowable() != null && driver != null) {
            try {
                result.setAttribute(SCREENSHOT, ScreenshotUtils.capture(driver, result.getName()));
            } catch (RuntimeException e) {
                LOG.warn("Could not capture screenshot: {}", e.getMessage());
            }
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS   {} ({} ms)", displayName(result), duration(result));
        ExtentManager.currentTest().pass("Passed in " + duration(result) + " ms");
        ExtentManager.endTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL   {} -> {}", displayName(result), result.getThrowable().toString());
        ExtentTest test = ExtentManager.currentTest();
        test.fail(result.getThrowable());
        attachScreenshot(test, result);
        ExtentManager.endTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // A test skipped because @BeforeMethod failed never reached onTestStart - create its node here.
        ExtentTest test = ExtentManager.currentTest() != null
                ? ExtentManager.currentTest()
                : ExtentManager.startTest(displayName(result), result.getMethod().getDescription());
        if (result.wasRetried()) {
            LOG.warn("RETRY  {} -> {}", displayName(result), String.valueOf(result.getThrowable()));
            test.skip("Attempt failed and was retried (see the next entry): " + result.getThrowable());
            attachScreenshot(test, result);
        } else {
            LOG.warn("SKIP   {}", displayName(result));
            test.skip(result.getThrowable() == null ? "Skipped" : result.getThrowable().toString());
        }
        ExtentManager.endTest();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.flush();
        LOG.info("HTML report written to {}", ExtentManager.REPORT_PATH);
    }

    private static void attachScreenshot(ExtentTest test, ITestResult result) {
        Object screenshot = result.getAttribute(SCREENSHOT);
        if (screenshot != null) {
            test.info("Screenshot at failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String((String) screenshot).build());
        }
    }

    private static String displayName(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName();
        Object[] params = result.getParameters();
        if (params.length == 0) {
            return name;
        }
        String args = Arrays.toString(params);
        return name + (args.length() <= MAX_PARAMS_LENGTH ? args : args.substring(0, MAX_PARAMS_LENGTH) + "...]");
    }

    private static long duration(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }
}
