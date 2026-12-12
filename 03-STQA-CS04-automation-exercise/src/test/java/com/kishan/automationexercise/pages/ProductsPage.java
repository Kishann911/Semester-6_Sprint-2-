package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.components.CartModalComponent;
import com.kishan.automationexercise.components.SidebarComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Product grid page. The same layout is used for {@code /products} ("All Products"),
 * search results ("Searched Products"), {@code /category_products/{id}} and
 * {@code /brand_products/{brand}}, so one page object covers all four.
 */
public class ProductsPage extends BasePage {

    private static final By GRID_TITLE = By.cssSelector(".features_items h2.title");
    private static final By PRODUCT_CARDS = By.cssSelector(".features_items .product-image-wrapper");
    private static final By PRODUCT_NAMES = By.cssSelector(".features_items .productinfo p");
    private static final By SEARCH_INPUT = By.id("search_product");
    private static final By SEARCH_BUTTON = By.id("submit_search");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public ProductsPage open() {
        openPath("/products");
        return this;
    }

    /** E.g. "ALL PRODUCTS", "SEARCHED PRODUCTS", "WOMEN - DRESS PRODUCTS", "BRAND - POLO PRODUCTS". */
    public String gridTitle() {
        return textOf(GRID_TITLE);
    }

    public int productCount() {
        return allVisible(PRODUCT_CARDS).size();
    }

    public List<String> productNames() {
        return textsOf(PRODUCT_NAMES);
    }

    public ProductsPage search(String term) {
        type(SEARCH_INPUT, term);
        click(SEARCH_BUTTON);
        waitForPage("search=");
        return this;
    }

    public ProductDetailsPage viewProduct(int productId) {
        click(By.cssSelector(".features_items a[href='/product_details/" + productId + "']"));
        waitForPage("/product_details/" + productId);
        return new ProductDetailsPage(driver);
    }

    /** Clicks "Add to cart" on a product card and returns the confirmation pop-up. */
    public CartModalComponent addToCart(int productId) {
        click(By.cssSelector(".features_items .productinfo a[data-product-id='" + productId + "']"));
        return new CartModalComponent(driver);
    }

    public SidebarComponent sidebar() {
        return new SidebarComponent(driver);
    }
}
