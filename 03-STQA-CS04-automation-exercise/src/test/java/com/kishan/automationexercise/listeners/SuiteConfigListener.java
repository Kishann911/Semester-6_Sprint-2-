package com.kishan.automationexercise.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import java.util.Arrays;
import java.util.List;

/**
 * Lets the command line tune any suite XML without editing it:
 * <pre>
 *   -Dthreads=4             thread-count
 *   -Dparallel=classes      parallel mode (methods | classes | tests | none)
 *   -Dgroups=smoke          run only these TestNG groups (comma separated)
 * </pre>
 * Needed because Maven Surefire ignores its own {@code groups}/{@code threadCount}
 * settings when a {@code testng.xml} is used.
 */
public class SuiteConfigListener implements IAlterSuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger(SuiteConfigListener.class);

    @Override
    public void alter(List<XmlSuite> suites) {
        for (XmlSuite suite : suites) {
            applyThreads(suite);
            applyParallelMode(suite);
            applyGroups(suite);
            LOG.info("Suite '{}': parallel={}, threads={}", suite.getName(), suite.getParallel(), suite.getThreadCount());
        }
    }

    private static void applyThreads(XmlSuite suite) {
        String threads = System.getProperty("threads");
        if (isSet(threads)) {
            suite.setThreadCount(Integer.parseInt(threads.trim()));
        }
    }

    private static void applyParallelMode(XmlSuite suite) {
        String parallel = System.getProperty("parallel");
        if (isSet(parallel)) {
            suite.setParallel(XmlSuite.ParallelMode.getValidParallel(parallel.trim()));
        }
    }

    private static void applyGroups(XmlSuite suite) {
        String groups = System.getProperty("groups");
        if (isSet(groups)) {
            List<String> include = Arrays.stream(groups.split(",")).map(String::trim).toList();
            for (XmlTest test : suite.getTests()) {
                test.setIncludedGroups(include);
            }
            LOG.info("Running only groups {}", include);
        }
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
