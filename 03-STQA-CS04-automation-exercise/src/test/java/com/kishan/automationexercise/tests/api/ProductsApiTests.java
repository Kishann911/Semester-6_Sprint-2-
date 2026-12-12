package com.kishan.automationexercise.tests.api;

import com.kishan.automationexercise.api.ApiResponse;
import com.kishan.automationexercise.api.AutomationExerciseApi;
import com.kishan.automationexercise.tests.BaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/** API 1-6 of https://automationexercise.com/api_list - products, brands and search. */
public class ProductsApiTests extends BaseTest {

    private static final String METHOD_NOT_SUPPORTED = "This request method is not supported.";

    @Test(groups = {"smoke", "regression", "api"},
            description = "TC_API_01: GET /productsList returns all products with complete fields")
    public void getAllProducts() {
        ApiResponse response = AutomationExerciseApi.getProductsList();

        assertEquals(response.httpStatus(), 200);
        assertEquals(response.responseCode(), 200);
        List<Map<String, Object>> products = response.json().getList("products");
        assertFalse(products.isEmpty(), "Product list should not be empty");
        for (Map<String, Object> product : products) {
            assertNotNull(product.get("id"), "id missing in " + product);
            assertNotNull(product.get("name"), "name missing in " + product);
            assertTrue(String.valueOf(product.get("price")).startsWith("Rs. "), "price format in " + product);
            assertNotNull(product.get("brand"), "brand missing in " + product);
            assertNotNull(product.get("category"), "category missing in " + product);
        }
        assertTrue(response.timeMillis() < 10_000, "Response took " + response.timeMillis() + " ms");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_02: POST /productsList is rejected with 405")
    public void postToProductsListNotAllowed() {
        ApiResponse response = AutomationExerciseApi.postProductsList();

        assertEquals(response.responseCode(), 405);
        assertEquals(response.message(), METHOD_NOT_SUPPORTED);
    }

    @Test(groups = {"smoke", "regression", "api"},
            description = "TC_API_03: GET /brandsList returns the brands, including Polo and H&M")
    public void getAllBrands() {
        ApiResponse response = AutomationExerciseApi.getBrandsList();

        assertEquals(response.responseCode(), 200);
        List<String> brands = response.json().getList("brands.brand");
        assertTrue(brands.containsAll(List.of("Polo", "H&M", "Madame", "Biba")), "Brands: " + brands);
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_04: PUT /brandsList is rejected with 405")
    public void putToBrandsListNotAllowed() {
        ApiResponse response = AutomationExerciseApi.putBrandsList();

        assertEquals(response.responseCode(), 405);
        assertEquals(response.message(), METHOD_NOT_SUPPORTED);
    }

    @DataProvider(name = "searchTerms")
    public Object[][] searchTerms() {
        return new Object[][]{{"top"}, {"tshirt"}, {"jean"}};
    }

    @Test(dataProvider = "searchTerms", groups = {"smoke", "regression", "api"},
            description = "TC_API_05: POST /searchProduct returns only matching products")
    public void searchProduct(String term) {
        ApiResponse response = AutomationExerciseApi.searchProduct(term);

        assertEquals(response.responseCode(), 200);
        List<Map<String, Object>> products = response.json().getList("products");
        assertFalse(products.isEmpty(), "No products found for '" + term + "'");
        for (Map<String, Object> product : products) {
            assertTrue(matches(product, term), "'" + term + "' not found in name or category of " + product);
        }
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_06: POST /searchProduct without search_product returns 400")
    public void searchProductWithoutParameter() {
        ApiResponse response = AutomationExerciseApi.searchProductWithoutParameter();

        assertEquals(response.responseCode(), 400);
        assertEquals(response.message(), "Bad request, search_product parameter is missing in POST request.");
    }

    /** The site matches the term against the product name or its category, ignoring case, spaces and hyphens. */
    private static boolean matches(Map<String, Object> product, String term) {
        String haystack = (product.get("name") + " " + product.get("category")).toLowerCase(Locale.ROOT)
                .replaceAll("[\\s-]", "");
        return haystack.contains(term.toLowerCase(Locale.ROOT));
    }
}
