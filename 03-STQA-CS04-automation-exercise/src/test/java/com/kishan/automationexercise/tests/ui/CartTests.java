package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.components.CartModalComponent;
import com.kishan.automationexercise.models.CartItem;
import com.kishan.automationexercise.pages.CartPage;
import com.kishan.automationexercise.pages.ProductsPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Module: shopping cart. Guests have a cart too, so no login is needed here. */
public class CartTests extends BaseUiTest {

    @Test(groups = {"smoke", "regression", "ui"},
            description = "TC_UI_12: Add two products to the cart and verify price, quantity and total")
    public void addProductsToCart() {
        ProductsPage products = new ProductsPage(driver()).open();

        step("Add product #1 (Blue Top) and continue shopping");
        CartModalComponent modal = products.addToCart(1);
        assertEquals(modal.title(), "Added!");
        modal.continueShopping();

        step("Add product #2 (Men Tshirt) and view the cart");
        CartPage cart = products.addToCart(2).viewCart();

        List<CartItem> items = cart.items();
        assertEquals(items.size(), 2);
        assertEquals(items.get(0), new CartItem("Blue Top", 500, 1, 500));
        assertEquals(items.get(1), new CartItem("Men Tshirt", 400, 1, 400));
        items.forEach(item -> assertEquals(item.total(), item.price() * item.quantity(),
                "Row total must equal price x quantity for " + item.name()));
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_13: Quantity chosen on the product page is kept in the cart")
    public void productQuantityInCart() {
        step("Open product #3, set quantity 4 and add to cart");
        CartPage cart = new ProductsPage(driver()).open().viewProduct(3)
                .setQuantity(4)
                .addToCart()
                .viewCart();

        CartItem item = cart.items().get(0);
        assertEquals(item.quantity(), 4);
        assertEquals(item.total(), item.price() * 4);
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_14: Remove a product from the cart; removing the last one empties the cart")
    public void removeProductFromCart() {
        ProductsPage products = new ProductsPage(driver()).open();
        products.addToCart(1).continueShopping();
        CartPage cart = products.addToCart(2).viewCart();
        assertEquals(cart.items().size(), 2);

        step("Remove Blue Top");
        cart.removeProduct(1);
        assertEquals(cart.items().size(), 1);
        assertEquals(cart.items().get(0).name(), "Men Tshirt");

        step("Remove Men Tshirt");
        cart.removeProduct(2);
        assertTrue(cart.isEmpty(), "Cart should be empty");
        assertTrue(cart.emptyCartMessage().startsWith("Cart is empty!"));
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_15: Guest checkout asks the user to register or log in")
    public void guestCheckoutRequiresLogin() {
        CartPage cart = new ProductsPage(driver()).open().addToCart(1).viewCart();

        String modalText = cart.proceedToCheckoutAsGuest();

        assertEquals(modalText, "Register / Login account to proceed on checkout.");
        assertTrue(cart.registerOrLoginFromCheckoutModal().currentUrl().endsWith("/login"));
    }
}
