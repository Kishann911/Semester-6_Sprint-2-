package com.kishan.automationexercise.tests;

import com.aventstack.extentreports.ExtentTest;
import com.kishan.automationexercise.api.TestUsers;
import com.kishan.automationexercise.utils.ExtentManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;

/** Shared by UI and API tests: step logging and clean-up of test users. */
public abstract class BaseTest {

    private static final Logger STEP_LOG = LoggerFactory.getLogger("STEP");

    /** Records a readable test step in the console and in the HTML report. */
    protected void step(String description) {
        STEP_LOG.info(description);
        ExtentTest test = ExtentManager.currentTest();
        if (test != null) {
            test.info(description);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void deleteTestUsers() {
        TestUsers.deleteAll();
    }
}
