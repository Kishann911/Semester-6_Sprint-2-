package com.kishan.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * {@code /login} - holds two forms side by side: "Login to your account" and "New User Signup!".
 */
public class SignupLoginPage extends BasePage {

    private static final By LOGIN_HEADING = By.cssSelector(".login-form h2");
    private static final By LOGIN_EMAIL = By.cssSelector("[data-qa='login-email']");
    private static final By LOGIN_PASSWORD = By.cssSelector("[data-qa='login-password']");
    private static final By LOGIN_BUTTON = By.cssSelector("[data-qa='login-button']");
    private static final By LOGIN_ERROR = By.xpath("//form[@action='/login']/p");

    private static final By SIGNUP_HEADING = By.cssSelector(".signup-form h2");
    private static final By SIGNUP_NAME = By.cssSelector("[data-qa='signup-name']");
    private static final By SIGNUP_EMAIL = By.cssSelector("[data-qa='signup-email']");
    private static final By SIGNUP_BUTTON = By.cssSelector("[data-qa='signup-button']");
    private static final By SIGNUP_ERROR = By.xpath("//form[@action='/signup']/p");

    public SignupLoginPage(WebDriver driver) {
        super(driver);
    }

    public SignupLoginPage open() {
        openPath("/login");
        return this;
    }

    public String loginHeading() {
        return textOf(LOGIN_HEADING);
    }

    public String signupHeading() {
        return textOf(SIGNUP_HEADING);
    }

    /** Logs in with valid credentials and lands on the home page. */
    public HomePage loginAs(String email, String password) {
        submitLogin(email, password);
        waitToLeave("/login");
        return new HomePage(driver);
    }

    /** Submits credentials that are expected to be rejected; stays on this page. */
    public SignupLoginPage loginExpectingError(String email, String password) {
        submitLogin(email, password);
        return this;
    }

    public String loginErrorMessage() {
        return textOf(LOGIN_ERROR);
    }

    /** Starts sign-up for a new e-mail and continues to the account information form. */
    public SignupPage startSignup(String name, String email) {
        submitSignup(name, email);
        waitForPage("/signup");
        return new SignupPage(driver);
    }

    /** Starts sign-up with an e-mail that is already registered; stays on this page. */
    public SignupLoginPage startSignupExpectingError(String name, String email) {
        submitSignup(name, email);
        return this;
    }

    public String signupErrorMessage() {
        return textOf(SIGNUP_ERROR);
    }

    private void submitLogin(String email, String password) {
        type(LOGIN_EMAIL, email);
        type(LOGIN_PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    private void submitSignup(String name, String email) {
        type(SIGNUP_NAME, name);
        type(SIGNUP_EMAIL, email);
        click(SIGNUP_BUTTON);
    }
}
