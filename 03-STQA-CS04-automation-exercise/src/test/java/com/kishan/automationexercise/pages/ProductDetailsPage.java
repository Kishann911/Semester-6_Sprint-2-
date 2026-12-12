package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.components.CartModalComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * {@code /product_details/{id}} - name, category, price, availability, condition, brand,
 * quantity selector, "Add to cart" button and the "Write Your Review" form.
 */
public class ProductDetailsPage extends BasePage {

    private static final By NAME = By.cssSelector(".product-information h2");
    private static final By CATEGORY = By.xpath("//div[@class='product-information']/p[starts-with(.,'Category')]");
    private static final By PRICE = By.cssSelector(".product-information > span > span");
    private static final By AVAILABILITY = infoLine("Availability:");
    private static final By CONDITION = infoLine("Condition:");
    private static final By BRAND = infoLine("Brand:");
    private static final By QUANTITY = By.id("quantity");
    private static final By ADD_TO_CART = By.cssSelector(".product-information button.cart");

    private static final By REVIEW_TAB = By.cssSelector("a[href='#reviews']");
    private static final By REVIEW_NAME = By.id("name");
    private static final By REVIEW_EMAIL = By.id("email");
    private static final By REVIEW_TEXT = By.id("review");
    private static final By REVIEW_SUBMIT = By.id("button-review");
    private static final By REVIEW_SUCCESS = By.cssSelector("#review-section .alert-success span");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public String name() {
        return textOf(NAME);
    }

    public String category() {
        return textOf(CATEGORY);
    }

    public String price() {
        return textOf(PRICE);
    }

    public String availability() {
        return textOf(AVAILABILITY);
    }

    public String condition() {
        return textOf(CONDITION);
    }

    public String brand() {
        return textOf(BRAND);
    }

    public ProductDetailsPage setQuantity(int quantity) {
        type(QUANTITY, String.valueOf(quantity));
        return this;
    }

    public CartModalComponent addToCart() {
        click(ADD_TO_CART);
        return new CartModalComponent(driver);
    }

    public boolean isReviewTabVisible() {
        return isVisible(REVIEW_TAB);
    }

    /** Submits a product review and returns the confirmation message. */
    public String submitReview(String name, String email, String review) {
        type(REVIEW_NAME, name);
        type(REVIEW_EMAIL, email);
        type(REVIEW_TEXT, review);
        click(REVIEW_SUBMIT);
        return textOf(REVIEW_SUCCESS);
    }

    private static By infoLine(String label) {
        return By.xpath("//div[@class='product-information']/p[b[text()='" + label + "']]");
    }
}
