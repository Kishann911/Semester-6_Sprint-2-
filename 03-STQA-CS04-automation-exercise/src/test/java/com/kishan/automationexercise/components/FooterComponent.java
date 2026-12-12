package com.kishan.automationexercise.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Footer with the newsletter "Subscription" box (present on every page). */
public class FooterComponent extends BaseComponent {

    private static final By SUBSCRIPTION_HEADING = By.cssSelector("#footer .single-widget h2");
    private static final By EMAIL = By.id("susbscribe_email"); // sic - the site's own spelling
    private static final By SUBSCRIBE_BUTTON = By.id("subscribe");
    private static final By SUCCESS_ALERT = By.cssSelector("#success-subscribe .alert-success");

    public FooterComponent(WebDriver driver) {
        super(driver);
    }

    public String subscriptionHeading() {
        return textOf(SUBSCRIPTION_HEADING);
    }

    public boolean isSubscriptionHeadingVisible() {
        return isVisible(SUBSCRIPTION_HEADING);
    }

    /**
     * Subscribes and returns the confirmation text. The site hides the message again after
     * 1.5 s, so this uses a short, fast-polling wait instead of the default one.
     */
    public String subscribe(String email) {
        type(EMAIL, email);
        click(SUBSCRIBE_BUTTON);
        return new WebDriverWait(driver, Duration.ofSeconds(5), Duration.ofMillis(100))
                .until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_ALERT))
                .getText().trim();
    }
}
