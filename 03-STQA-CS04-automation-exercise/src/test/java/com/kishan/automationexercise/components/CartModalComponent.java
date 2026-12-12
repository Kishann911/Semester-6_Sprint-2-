package com.kishan.automationexercise.components;

import com.kishan.automationexercise.pages.CartPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The "Added!" pop-up shown after clicking "Add to cart" on a product list or detail page. */
public class CartModalComponent extends BaseComponent {

    private static final By TITLE = By.cssSelector("#cartModal .modal-title");
    private static final By CONTINUE_SHOPPING = By.cssSelector("#cartModal .close-modal");
    private static final By VIEW_CART = By.cssSelector("#cartModal a[href='/view_cart']");

    public CartModalComponent(WebDriver driver) {
        super(driver);
    }

    /** Waits for the modal and returns its title ("Added!"). */
    public String title() {
        return textOf(TITLE);
    }

    public void continueShopping() {
        click(CONTINUE_SHOPPING);
        waitUntilGone(CONTINUE_SHOPPING);
    }

    public CartPage viewCart() {
        click(VIEW_CART);
        waitForPage("/view_cart");
        return new CartPage(driver);
    }
}
