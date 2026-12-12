package com.kishan.automationexercise.listeners;

import com.kishan.automationexercise.config.Config;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Retries a failed test at most {@code maxRetries} times (default 1).
 *
 * <p>Only <b>infrastructure</b> failures are retried - time-outs, connection resets,
 * WebDriver errors - because the application under test is a busy public demo site.
 * An {@link AssertionError} means the application behaved wrongly; that is a real defect
 * and is never hidden by a retry.</p>
 *
 * <p>Retry counts are tracked per invocation key (method + parameters) so data-driven
 * {@code @DataProvider} rows do not consume each other's retry allowance.</p>
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private final ConcurrentHashMap<String, AtomicInteger> attemptsByKey = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        boolean infrastructureProblem = !(result.getThrowable() instanceof AssertionError);
        if (!infrastructureProblem) {
            return false;
        }
        String key = result.getMethod().getQualifiedName() + Arrays.deepToString(result.getParameters());
        int currentAttempt = attemptsByKey.computeIfAbsent(key, k -> new AtomicInteger()).incrementAndGet();
        return currentAttempt <= Config.maxRetries();
    }
}
