package com.kishan.automationexercise.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.nio.file.Path;

/**
 * {@code /contact_us} - "Get In Touch" form with a file upload. Submitting opens a JavaScript
 * {@code confirm()} dialog ("Press OK to proceed!") that must be accepted.
 */
public class ContactUsPage extends BasePage {

    private static final By HEADING = By.cssSelector(".contact-form h2.title");
    private static final By NAME = By.cssSelector("[data-qa='name']");
    private static final By EMAIL = By.cssSelector("[data-qa='email']");
    private static final By SUBJECT = By.cssSelector("[data-qa='subject']");
    private static final By MESSAGE = By.cssSelector("[data-qa='message']");
    private static final By FILE_UPLOAD = By.name("upload_file");
    private static final By SUBMIT = By.cssSelector("[data-qa='submit-button']");
    private static final By SUCCESS = By.cssSelector(".contact-form .status.alert-success");
    private static final By HOME_BUTTON = By.cssSelector("#form-section a.btn-success");

    public ContactUsPage(WebDriver driver) {
        super(driver);
    }

    public ContactUsPage open() {
        openPath("/contact_us");
        return this;
    }

    public String heading() {
        return textOf(HEADING);
    }

    public ContactUsPage fillForm(String name, String email, String subject, String message) {
        type(NAME, name);
        type(EMAIL, email);
        type(SUBJECT, subject);
        type(MESSAGE, message);
        return this;
    }

    /** Selenium uploads by typing the absolute file path into the {@code <input type=file>}. */
    public ContactUsPage attachFile(Path file) {
        driver.findElement(FILE_UPLOAD).sendKeys(file.toAbsolutePath().toString());
        return this;
    }

    /** Clicks Submit and returns the text of the browser confirm dialog without answering it. */
    public String submitAndReadAlert() {
        click(SUBMIT);
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    public ContactUsPage acceptAlert() {
        Alert alert = driver.switchTo().alert();
        alert.accept();
        return this;
    }

    public String successMessage() {
        return textOf(SUCCESS);
    }

    public HomePage clickHome() {
        click(HOME_BUTTON);
        waitForHomePage();
        return new HomePage(driver);
    }
}
