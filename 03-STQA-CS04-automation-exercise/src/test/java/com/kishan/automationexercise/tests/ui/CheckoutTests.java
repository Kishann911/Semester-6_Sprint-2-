package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.api.TestUsers;
import com.kishan.automationexercise.driver.DriverFactory;
import com.kishan.automationexercise.models.CartItem;
import com.kishan.automationexercise.models.User;
import com.kishan.automationexercise.pages.CartPage;
import com.kishan.automationexercise.pages.CheckoutPage;
import com.kishan.automationexercise.pages.HomePage;
import com.kishan.automationexercise.pages.OrderPlacedPage;
import com.kishan.automationexercise.pages.ProductsPage;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Module: checkout and payment - complete end-to-end purchase journeys. */
public class CheckoutTests extends BaseUiTest {

    @Test(groups = {"regression", "ui", "e2e"},
            description = "TC_UI_16: Place order - register during checkout, pay, then delete the account")
    public void placeOrderRegisteringWhileCheckout() {
        User user = TestDataFactory.newUser();
        TestUsers.track(user);

        step("Guest adds a product and starts checkout");
        CartPage cart = new ProductsPage(driver()).open().addToCart(1).viewCart();
        cart.proceedToCheckoutAsGuest();

        step("Register from the checkout pop-up");
        HomePage home = cart.registerOrLoginFromCheckoutModal()
                .startSignup(user.name(), user.email())
                .fillAccountInformation(user)
                .fillAddressInformation(user)
                .createAccount()
                .clickContinue();
        assertTrue(home.header().isLoggedInAs(user.name()));

        step("Cart is kept after registration - continue to checkout");
        CheckoutPage checkout = home.header().goToCart().proceedToCheckout();
        assertEquals(checkout.orderItems().get(0).name(), "Blue Top");

        OrderPlacedPage placed = payForOrder(checkout, user);
        assertEquals(placed.heading(), "ORDER PLACED!");

        step("Delete the account");
        assertEquals(placed.header().deleteAccount().heading(), "ACCOUNT DELETED!");
    }

    @Test(groups = {"smoke", "regression", "ui", "e2e"},
            description = "TC_UI_17: Place order - login first, verify address and total, download invoice")
    public void placeOrderLoggedInAndDownloadInvoice() throws IOException {
        User user = TestUsers.createViaApi();
        loginThroughUi(user);

        step("Add Blue Top x1 and Men Tshirt x1");
        ProductsPage products = new ProductsPage(driver()).open();
        products.addToCart(1).continueShopping();
        CheckoutPage checkout = products.addToCart(2).viewCart().proceedToCheckout();

        step("Verify delivery and billing address match the registered user");
        List<String> delivery = checkout.deliveryAddress();
        assertEquals(delivery.get(0), user.title() + ". " + user.fullName());
        assertTrue(delivery.contains(user.address1()), "Delivery address should contain " + user.address1());
        assertTrue(delivery.contains(user.country()));
        assertTrue(delivery.contains(user.mobileNumber()));
        assertEquals(checkout.billingAddress(), delivery, "Billing address should equal delivery address");

        step("Verify order total = sum of line totals");
        int sumOfLines = checkout.orderItems().stream().mapToInt(CartItem::total).sum();
        assertEquals(checkout.totalAmount(), sumOfLines);
        assertEquals(sumOfLines, 900);

        OrderPlacedPage placed = payForOrder(checkout, user);
        assertEquals(placed.heading(), "ORDER PLACED!");
        assertEquals(placed.confirmationMessage(), "Congratulations! Your order has been confirmed!");
        assertEquals(placed.invoiceAmount(), sumOfLines, "Invoice link should carry the order total");

        step("Download the invoice");
        Path invoice = placed.downloadInvoice(DriverFactory.getDownloadDir());
        String content = Files.readString(invoice); // "Hi <name>, Your total purchase amount is 900. Thank you"
        assertTrue(content.contains(user.firstName()), "Invoice should greet the customer: " + content);
        assertTrue(content.contains("amount is " + sumOfLines), "Invoice should state the amount: " + content);
    }

    private OrderPlacedPage payForOrder(CheckoutPage checkout, User user) {
        step("Place order and pay with a test card");
        return checkout.enterComment("Please deliver between 9 am and 6 pm.")
                .placeOrder()
                .payWith(TestDataFactory.newCard(user));
    }
}
