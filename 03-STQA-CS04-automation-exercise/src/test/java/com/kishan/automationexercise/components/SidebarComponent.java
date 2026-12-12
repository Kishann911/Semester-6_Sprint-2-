package com.kishan.automationexercise.components;

import com.kishan.automationexercise.pages.ProductsPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** Left sidebar with the Category accordion (Women / Men / Kids) and the Brands list. */
public class SidebarComponent extends BaseComponent {

    private static final By CATEGORY_HEADING = By.xpath("//div[@class='left-sidebar']/h2[text()='Category']");
    private static final By BRAND_NAMES = By.cssSelector(".brands-name li a");

    public SidebarComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isCategoryListVisible() {
        return isVisible(CATEGORY_HEADING);
    }

    /**
     * Expands a top-level category and opens one of its sub-categories.
     *
     * @param category    "Women", "Men" or "Kids"
     * @param subCategory e.g. "Dress", "Tshirts"
     */
    public ProductsPage openCategory(String category, String subCategory) {
        click(By.cssSelector("#accordian a[href='#" + category + "']"));
        click(By.xpath("//div[@id='" + category + "']//a[normalize-space()='" + subCategory + "']"));
        waitForPage("/category_products/");
        return new ProductsPage(driver);
    }

    /**
     * Brand names as written in the HTML, e.g. "Polo", "H&amp;M". Uses {@code textContent} because
     * {@code getText()} returns the CSS upper-cased form ("POLO"); the "(6)" count badge is removed.
     */
    public List<String> brandNames() {
        return allVisible(BRAND_NAMES).stream()
                .map(link -> link.getDomProperty("textContent").replaceAll("\\(\\d+\\)", "").trim())
                .toList();
    }

    public ProductsPage openBrand(String brand) {
        click(By.cssSelector(".brands-name a[href='/brand_products/" + brand + "']"));
        waitForPage("/brand_products/");
        return new ProductsPage(driver);
    }
}
