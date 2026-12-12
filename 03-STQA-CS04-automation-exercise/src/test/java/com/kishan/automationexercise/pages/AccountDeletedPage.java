package com.kishan.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** {@code /delete_account} - confirmation shown after the logged-in user deletes the account. */
public class AccountDeletedPage extends BasePage {

    private static final By HEADING = By.cssSelector("[data-qa='account-deleted']");
    private static final By CONTINUE = By.cssSelector("[data-qa='continue-button']");

    public AccountDeletedPage(WebDriver driver) {
        super(driver);
    }

    /** "ACCOUNT DELETED!" (upper-cased with CSS). */
    public String heading() {
        return textOf(HEADING);
    }

    public HomePage clickContinue() {
        click(CONTINUE);
        waitForHomePage();
        return new HomePage(driver);
    }
}
