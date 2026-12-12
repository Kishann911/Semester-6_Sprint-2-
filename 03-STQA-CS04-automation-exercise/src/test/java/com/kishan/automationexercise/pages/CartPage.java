package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.models.CartItem;
import com.kishan.automationexercise.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * {@code /view_cart} - cart table (one row per product), remove buttons, empty-cart message
 * and "Proceed To Checkout" (which shows a Register/Login pop-up for guests).
 */
public class CartPage extends BasePage {

    private static final By ROWS = By.cssSelector("#cart_info_table tbody tr[id^='product-']");
    private static final By EMPTY_CART = By.id("empty_cart");
    private static final By PROCEED_TO_CHECKOUT = By.xpath("//a[contains(@class,'check_out') and text()='Proceed To Checkout']");
    private static final By CHECKOUT_MODAL_TEXT = By.cssSelector("#checkoutModal .modal-body p");
    private static final By CHECKOUT_MODAL_LOGIN = By.cssSelector("#checkoutModal a[href='/login']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        openPath("/view_cart");
        return this;
    }

    /** Reads every row of the cart table into {@link CartItem}s. */
    public List<CartItem> items() {
        return allVisible(ROWS).stream().map(CartPage::toCartItem).toList();
    }

    public CartPage removeProduct(int productId) {
        click(By.cssSelector("a.cart_quantity_delete[data-product-id='" + productId + "']"));
        waitUntilGone(By.id("product-" + productId));
        return this;
    }

    public boolean isEmpty() {
        return isVisible(EMPTY_CART) && driver.findElements(ROWS).isEmpty();
    }

    public String emptyCartMessage() {
        return textOf(EMPTY_CART);
    }

    /** For a logged-in user: goes straight to the checkout page. */
    public CheckoutPage proceedToCheckout() {
        click(PROCEED_TO_CHECKOUT);
        waitForPage("/checkout");
        return new CheckoutPage(driver);
    }

    /** For a guest: clicks checkout and returns the text of the "Register / Login" pop-up. */
    public String proceedToCheckoutAsGuest() {
        click(PROCEED_TO_CHECKOUT);
        return textOf(CHECKOUT_MODAL_TEXT);
    }

    /** Follows the "Register / Login" link inside the checkout pop-up. */
    public SignupLoginPage registerOrLoginFromCheckoutModal() {
        click(CHECKOUT_MODAL_LOGIN);
        waitForPage("/login");
        return new SignupLoginPage(driver);
    }

    static CartItem toCartItem(WebElement row) {
        return new CartItem(
                row.findElement(By.cssSelector(".cart_description h4 a")).getText().trim(),
                PriceUtils.parseRupees(row.findElement(By.cssSelector(".cart_price p")).getText()),
                Integer.parseInt(row.findElement(By.cssSelector(".cart_quantity button")).getText().trim()),
                PriceUtils.parseRupees(row.findElement(By.cssSelector(".cart_total_price")).getText()));
    }
}
