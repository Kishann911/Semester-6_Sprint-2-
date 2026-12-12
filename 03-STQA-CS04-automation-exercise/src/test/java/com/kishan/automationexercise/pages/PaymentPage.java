package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.models.PaymentCard;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** {@code /payment} - dummy card form ("Pay and Confirm Order"). No real payment is made. */
public class PaymentPage extends BasePage {

    private static final By NAME_ON_CARD = By.cssSelector("[data-qa='name-on-card']");
    private static final By CARD_NUMBER = By.cssSelector("[data-qa='card-number']");
    private static final By CVC = By.cssSelector("[data-qa='cvc']");
    private static final By EXPIRY_MONTH = By.cssSelector("[data-qa='expiry-month']");
    private static final By EXPIRY_YEAR = By.cssSelector("[data-qa='expiry-year']");
    private static final By PAY_BUTTON = By.cssSelector("[data-qa='pay-button']");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public OrderPlacedPage payWith(PaymentCard card) {
        type(NAME_ON_CARD, card.nameOnCard());
        type(CARD_NUMBER, card.number());
        type(CVC, card.cvc());
        type(EXPIRY_MONTH, card.expiryMonth());
        type(EXPIRY_YEAR, card.expiryYear());
        click(PAY_BUTTON);
        waitForPage("/payment_done");
        return new OrderPlacedPage(driver);
    }
}
