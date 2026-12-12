package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.components.SidebarComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Landing page {@code /}: hero slider, category/brand sidebar, "Features Items" grid,
 * "recommended items" carousel and the scroll-up arrow.
 */
public class HomePage extends BasePage {

    private static final By SLIDER = By.id("slider-carousel");
    private static final By SLIDER_HEADLINE = By.cssSelector("#slider-carousel .item.active h2");
    private static final By FEATURES_HEADING = By.cssSelector(".features_items h2.title");
    private static final By RECOMMENDED_HEADING = By.cssSelector(".recommended_items h2.title");
    private static final By SCROLL_UP_ARROW = By.id("scrollUp");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        openPath("/");
        return this;
    }

    /** Home page is considered loaded when the hero slider and the product grid are visible. */
    public boolean isLoaded() {
        return isVisible(SLIDER) && isVisible(FEATURES_HEADING);
    }

    public String sliderHeadline() {
        return textOf(SLIDER_HEADLINE);
    }

    public SidebarComponent sidebar() {
        return new SidebarComponent(driver);
    }

    public HomePage scrollToBottom() {
        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");
        return this;
    }

    public boolean isRecommendedItemsVisible() {
        return isVisible(RECOMMENDED_HEADING);
    }

    /** Clicks the orange arrow in the bottom-right corner and waits for the page to reach the top. */
    public HomePage clickScrollUpArrow() {
        click(SCROLL_UP_ARROW);
        waitUntilScrolledToTop();
        return this;
    }

    public boolean isSliderHeadlineInViewport() {
        return (Boolean) js().executeScript(
                "const r = arguments[0].getBoundingClientRect();"
                        + "return r.top >= 0 && r.bottom <= window.innerHeight;",
                visible(SLIDER_HEADLINE));
    }

    private void waitUntilScrolledToTop() {
        wait.until(d -> ((Number) js().executeScript("return window.pageYOffset;")).longValue() == 0);
    }
}
