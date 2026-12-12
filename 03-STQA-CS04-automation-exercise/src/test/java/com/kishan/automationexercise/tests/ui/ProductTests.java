package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.api.AutomationExerciseApi;
import com.kishan.automationexercise.pages.HomePage;
import com.kishan.automationexercise.pages.ProductDetailsPage;
import com.kishan.automationexercise.pages.ProductsPage;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Module: product catalogue - listing, details, search, category/brand filters, reviews. */
public class ProductTests extends BaseUiTest {

    @Test(groups = {"smoke", "regression", "ui"},
            description = "TC_UI_07: All products page lists products and the first product's details are shown")
    public void allProductsAndProductDetails() {
        ProductsPage products = openHomePage().header().goToProducts();
        assertEquals(products.gridTitle(), "ALL PRODUCTS");
        assertTrue(products.productCount() > 0, "Product grid should not be empty");

        step("Open details of product #1");
        ProductDetailsPage details = products.viewProduct(1);
        assertTrue(details.currentUrl().endsWith("/product_details/1"));
        assertEquals(details.name(), "Blue Top");
        assertEquals(details.category(), "Category: Women > Tops");
        assertEquals(details.price(), "Rs. 500");
        assertEquals(details.availability(), "Availability: In Stock");
        assertEquals(details.condition(), "Condition: New");
        assertEquals(details.brand(), "Brand: Polo");
    }

    @DataProvider(name = "searchTerms")
    public Object[][] searchTerms() {
        return new Object[][]{{"Top"}, {"Jeans"}, {"Saree"}};
    }

    /**
     * Cross-layer check: the UI must show exactly the products the search API returns.
     * (The site also matches on category, so "Top" legitimately returns some shirts.)
     */
    @Test(dataProvider = "searchTerms", groups = {"smoke", "regression", "ui"},
            description = "TC_UI_08: Search shows the same products as the search API")
    public void searchProduct(String term) {
        List<String> expected = AutomationExerciseApi.searchProduct(term).json().getList("products.name");

        ProductsPage results = new ProductsPage(driver()).open().search(term);

        assertEquals(results.gridTitle(), "SEARCHED PRODUCTS");
        assertFalse(expected.isEmpty(), "API should find products for '" + term + "'");
        assertEquals(results.productNames().stream().sorted().toList(),
                expected.stream().sorted().toList(), "UI results vs API results for '" + term + "'");
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_09: Category sidebar filters products (Women > Dress, Men > Tshirts)")
    public void browseByCategory() {
        HomePage home = openHomePage();
        assertTrue(home.sidebar().isCategoryListVisible());

        step("Open Women > Dress");
        ProductsPage women = home.sidebar().openCategory("Women", "Dress");
        assertEquals(women.gridTitle(), "WOMEN - DRESS PRODUCTS");
        assertTrue(women.productCount() > 0);

        step("Open Men > Tshirts");
        ProductsPage men = women.sidebar().openCategory("Men", "Tshirts");
        assertEquals(men.gridTitle(), "MEN - TSHIRTS PRODUCTS");
        assertTrue(men.productCount() > 0);
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_10: Brand sidebar filters products (Polo, then H&M)")
    public void browseByBrand() {
        ProductsPage products = new ProductsPage(driver()).open();
        assertTrue(products.sidebar().brandNames().contains("Polo"));

        step("Open brand Polo");
        ProductsPage polo = products.sidebar().openBrand("Polo");
        assertEquals(polo.gridTitle(), "BRAND - POLO PRODUCTS");
        assertTrue(polo.productCount() > 0);

        step("Open brand H&M");
        ProductsPage hm = polo.sidebar().openBrand("H&M");
        assertEquals(hm.gridTitle(), "BRAND - H&M PRODUCTS");
        assertTrue(hm.productCount() > 0);
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_11: Write a review on a product")
    public void writeProductReview() {
        ProductDetailsPage details = new ProductsPage(driver()).open().viewProduct(2);
        assertTrue(details.isReviewTabVisible(), "'Write Your Review' should be visible");

        String confirmation = details.submitReview("Kishan QA", TestDataFactory.uniqueEmail(),
                TestDataFactory.sentence());

        assertEquals(confirmation, "Thank you for your review.");
    }
}
