package com.kishan.automationexercise.pages;

import com.kishan.automationexercise.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.stream.Stream;

/** {@code /payment_done/{amount}} - "Order Placed!" confirmation with "Download Invoice". */
public class OrderPlacedPage extends BasePage {

    private static final By HEADING = By.cssSelector("[data-qa='order-placed']");
    private static final By CONFIRMATION = By.xpath("//p[contains(.,'Congratulations')]");
    private static final By DOWNLOAD_INVOICE = By.cssSelector("a[href^='/download_invoice/']");
    private static final By CONTINUE = By.cssSelector("[data-qa='continue-button']");

    public OrderPlacedPage(WebDriver driver) {
        super(driver);
    }

    /** "ORDER PLACED!" (upper-cased with CSS). */
    public String heading() {
        return textOf(HEADING);
    }

    public String confirmationMessage() {
        return textOf(CONFIRMATION);
    }

    /** Amount encoded in the invoice link, e.g. {@code /download_invoice/1400} returns 1400. */
    public int invoiceAmount() {
        return PriceUtils.parseRupees(visible(DOWNLOAD_INVOICE).getDomAttribute("href"));
    }

    /**
     * Clicks "Download Invoice" and waits until the browser has finished writing the file.
     *
     * @param downloadDir folder configured for this browser (see DriverFactory)
     * @return path of the downloaded invoice
     */
    public Path downloadInvoice(Path downloadDir) {
        click(DOWNLOAD_INVOICE);
        return new FluentWait<>(downloadDir)
                .withTimeout(Duration.ofSeconds(20))
                .pollingEvery(Duration.ofMillis(250))
                .withMessage("invoice file to appear in " + downloadDir)
                .until(OrderPlacedPage::finishedInvoice);
    }

    public HomePage clickContinue() {
        click(CONTINUE);
        waitForHomePage();
        return new HomePage(driver);
    }

    private static Path finishedInvoice(Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(f -> f.getFileName().toString().startsWith("invoice"))
                    .filter(f -> !f.getFileName().toString().endsWith(".crdownload"))
                    .findFirst()
                    .orElse(null);
        } catch (IOException e) {
            return null;
        }
    }
}
