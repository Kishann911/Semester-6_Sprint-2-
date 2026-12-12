package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.driver.DriverFactory;
import com.kishan.automationexercise.models.User;
import com.kishan.automationexercise.pages.HomePage;
import com.kishan.automationexercise.pages.SignupLoginPage;
import com.kishan.automationexercise.tests.BaseTest;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Parent of all browser tests: a fresh browser per test method (full isolation, parallel-safe).
 * The driver is always fetched from {@link DriverFactory} - never stored in a field - because with
 * {@code parallel="methods"} several threads share one test-class instance.
 */
public abstract class BaseUiTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    protected HomePage openHomePage() {
        step("Open home page");
        return new HomePage(driver()).open();
    }

    /** Logs in through the UI with an existing user and returns the home page. */
    protected HomePage loginThroughUi(User user) {
        step("Log in as " + user.email());
        return new SignupLoginPage(driver()).open().loginAs(user.email(), user.password());
    }
}
