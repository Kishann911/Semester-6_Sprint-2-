package com.kishan.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** {@code /account_created} - confirmation shown after successful registration. */
public class AccountCreatedPage extends BasePage {

    private static final By HEADING = By.cssSelector("[data-qa='account-created']");
    private static final By CONTINUE = By.cssSelector("[data-qa='continue-button']");

    public AccountCreatedPage(WebDriver driver) {
        super(driver);
    }

    /** "ACCOUNT CREATED!" (the site upper-cases it with CSS). */
    public String heading() {
        return textOf(HEADING);
    }

    /** Continues to the home page, where the new user is now logged in. */
    public HomePage clickContinue() {
        click(CONTINUE);
        waitForHomePage();
        return new HomePage(driver);
    }
}
