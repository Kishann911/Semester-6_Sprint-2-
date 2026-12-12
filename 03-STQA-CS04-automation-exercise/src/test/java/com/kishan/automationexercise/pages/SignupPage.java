package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.models.User;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * {@code /signup} - "Enter Account Information" and "Address Information" form shown after
 * the first sign-up step. Name and e-mail are pre-filled from the previous page.
 */
public class SignupPage extends BasePage {

    private static final By HEADING = By.xpath("//h2[.//b[text()='Enter Account Information']]");
    private static final By TITLE_MR = By.id("id_gender1");
    private static final By TITLE_MRS = By.id("id_gender2");
    private static final By NAME = By.cssSelector("[data-qa='name']");
    private static final By EMAIL = By.cssSelector("[data-qa='email']");
    private static final By PASSWORD = By.cssSelector("[data-qa='password']");
    private static final By DAY = By.cssSelector("[data-qa='days']");
    private static final By MONTH = By.cssSelector("[data-qa='months']");
    private static final By YEAR = By.cssSelector("[data-qa='years']");
    private static final By NEWSLETTER = By.id("newsletter");
    private static final By SPECIAL_OFFERS = By.id("optin");
    private static final By FIRST_NAME = By.cssSelector("[data-qa='first_name']");
    private static final By LAST_NAME = By.cssSelector("[data-qa='last_name']");
    private static final By COMPANY = By.cssSelector("[data-qa='company']");
    private static final By ADDRESS1 = By.cssSelector("[data-qa='address']");
    private static final By ADDRESS2 = By.cssSelector("[data-qa='address2']");
    private static final By COUNTRY = By.cssSelector("[data-qa='country']");
    private static final By STATE = By.cssSelector("[data-qa='state']");
    private static final By CITY = By.cssSelector("[data-qa='city']");
    private static final By ZIPCODE = By.cssSelector("[data-qa='zipcode']");
    private static final By MOBILE = By.cssSelector("[data-qa='mobile_number']");
    private static final By CREATE_ACCOUNT = By.cssSelector("[data-qa='create-account']");

    public SignupPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return textOf(HEADING);
    }

    /** E-mail carried over from the first sign-up step (read-only field). */
    public String prefilledEmail() {
        return visible(EMAIL).getDomProperty("value");
    }

    public SignupPage fillAccountInformation(User user) {
        click("Mrs".equals(user.title()) ? TITLE_MRS : TITLE_MR);
        type(NAME, user.name());
        type(PASSWORD, user.password());
        selectByValue(DAY, user.birthDay());
        selectByVisibleText(MONTH, user.birthMonth());
        selectByValue(YEAR, user.birthYear());
        click(NEWSLETTER);
        click(SPECIAL_OFFERS);
        return this;
    }

    public SignupPage fillAddressInformation(User user) {
        type(FIRST_NAME, user.firstName());
        type(LAST_NAME, user.lastName());
        type(COMPANY, user.company());
        type(ADDRESS1, user.address1());
        type(ADDRESS2, user.address2());
        selectByVisibleText(COUNTRY, user.country());
        type(STATE, user.state());
        type(CITY, user.city());
        type(ZIPCODE, user.zipcode());
        type(MOBILE, user.mobileNumber());
        return this;
    }

    public AccountCreatedPage createAccount() {
        click(CREATE_ACCOUNT);
        waitForPage("/account_created");
        return new AccountCreatedPage(driver);
    }
}
