package com.kishan.automationexercise.components;

import com.kishan.automationexercise.pages.AccountDeletedPage;
import com.kishan.automationexercise.pages.CartPage;
import com.kishan.automationexercise.pages.ContactUsPage;
import com.kishan.automationexercise.pages.ProductsPage;
import com.kishan.automationexercise.pages.SignupLoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Top navigation bar shared by every page (Products, Cart, Signup/Login, Logout,
 * Delete Account, Contact us and the "Logged in as" label).
 */
public class HeaderComponent extends BaseComponent {

    private static final By PRODUCTS = By.cssSelector("#header a[href='/products']");
    private static final By CART = By.cssSelector("#header a[href='/view_cart']");
    private static final By SIGNUP_LOGIN = By.cssSelector("#header a[href='/login']");
    private static final By LOGOUT = By.cssSelector("#header a[href='/logout']");
    private static final By DELETE_ACCOUNT = By.cssSelector("#header a[href='/delete_account']");
    private static final By CONTACT_US = By.cssSelector("#header a[href='/contact_us']");
    private static final By LOGGED_IN_AS = By.xpath("//header//a[contains(.,'Logged in as')]");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public ProductsPage goToProducts() {
        click(PRODUCTS);
        waitForPage("/products");
        return new ProductsPage(driver);
    }

    public CartPage goToCart() {
        click(CART);
        waitForPage("/view_cart");
        return new CartPage(driver);
    }

    public SignupLoginPage goToSignupLogin() {
        click(SIGNUP_LOGIN);
        waitForPage("/login");
        return new SignupLoginPage(driver);
    }

    public ContactUsPage goToContactUs() {
        click(CONTACT_US);
        waitForPage("/contact_us");
        return new ContactUsPage(driver);
    }

    public SignupLoginPage logout() {
        click(LOGOUT);
        waitForPage("/login");
        return new SignupLoginPage(driver);
    }

    public AccountDeletedPage deleteAccount() {
        click(DELETE_ACCOUNT);
        waitForPage("/delete_account");
        return new AccountDeletedPage(driver);
    }

    /** Text such as "Logged in as Asha Rao". */
    public String loggedInAsText() {
        return textOf(LOGGED_IN_AS);
    }

    public boolean isLoggedInAs(String name) {
        return isVisible(LOGGED_IN_AS) && loggedInAsText().equals("Logged in as " + name);
    }

    /** True when the "Signup / Login" link is shown, i.e. nobody is logged in. */
    public boolean isLoggedOut() {
        return isVisible(SIGNUP_LOGIN) && driver.findElements(LOGOUT).isEmpty();
    }
}
