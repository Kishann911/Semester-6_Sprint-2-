package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.components.BaseComponent;
import com.kishan.automationexercise.components.FooterComponent;
import com.kishan.automationexercise.components.HeaderComponent;
import com.kishan.automationexercise.config.Config;
import org.openqa.selenium.WebDriver;

/**
 * Parent of every page object: adds direct navigation and access to the header and footer
 * components that every page of the site shares.
 */
public abstract class BasePage extends BaseComponent {

    protected BasePage(WebDriver driver) {
        super(driver);
    }

    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }

    public FooterComponent footer() {
        return new FooterComponent(driver);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Opens {@code baseUrl + path} directly, e.g. {@code "/products"}. */
    protected void openPath(String path) {
        driver.get(Config.baseUrl() + path);
        waitForDocumentReady();
    }
}
