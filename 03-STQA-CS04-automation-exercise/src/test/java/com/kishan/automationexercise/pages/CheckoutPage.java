package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.models.CartItem;
import com.kishan.automationexercise.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * {@code /checkout} - delivery and billing addresses, order review table with the total,
 * an order comment box and "Place Order".
 */
public class CheckoutPage extends BasePage {

    private static final By DELIVERY_ADDRESS = By.cssSelector("#address_delivery li:not(.address_title)");
    private static final By BILLING_ADDRESS = By.cssSelector("#address_invoice li:not(.address_title)");
    private static final By ORDER_ROWS = By.cssSelector("#cart_info tbody tr[id^='product-']");
    private static final By TOTAL_AMOUNT = By.xpath("//tr[.//b[text()='Total Amount']]//p[@class='cart_total_price']");
    private static final By COMMENT = By.cssSelector("#ordermsg textarea");
    private static final By PLACE_ORDER = By.cssSelector("a[href='/payment']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    /** Non-empty lines of the delivery address block, e.g. ["Mr. Asha Rao", "Infosys", ...]. */
    public List<String> deliveryAddress() {
        return nonEmptyLines(DELIVERY_ADDRESS);
    }

    public List<String> billingAddress() {
        return nonEmptyLines(BILLING_ADDRESS);
    }

    public List<CartItem> orderItems() {
        return allVisible(ORDER_ROWS).stream().map(CartPage::toCartItem).toList();
    }

    public int totalAmount() {
        return PriceUtils.parseRupees(textOf(TOTAL_AMOUNT));
    }

    public CheckoutPage enterComment(String comment) {
        type(COMMENT, comment);
        return this;
    }

    public PaymentPage placeOrder() {
        click(PLACE_ORDER);
        waitForPage("/payment");
        return new PaymentPage(driver);
    }

    private List<String> nonEmptyLines(By locator) {
        visible(locator);
        return driver.findElements(locator).stream()
                .map(li -> li.getText().replaceAll("\\s+", " ").trim())
                .filter(text -> !text.isEmpty())
                .toList();
    }
}
