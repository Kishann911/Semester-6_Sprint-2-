package com.kishan.automationexercise.components;

import com.kishan.automationexercise.config.Config;
import com.kishan.automationexercise.driver.AdBlocker;
import com.kishan.automationexercise.driver.SiteUnavailableException;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Common Selenium helpers for page objects <em>and</em> reusable components.
 *
 * <p>Every helper uses an <b>explicit wait</b> (there is no implicit wait and no
 * {@code Thread.sleep} anywhere in the framework) and ad overlays are removed before each
 * click, so page classes read like the manual test steps.</p>
 *
 * <p>If a wait times out because the shared demo server answered with an error page
 * ("queue full", Cloudflare 52x), a {@link SiteUnavailableException} is thrown instead, so the
 * failure is reported - and retried - as an environment problem, not as a product defect.</p>
 */
public abstract class BaseComponent {

    private static final Pattern SERVER_ERROR_PAGE = Pattern.compile(
            "under heavy load|Web server is returning an unknown error|Error code 5\\d\\d"
                    + "|Bad gateway|Gateway time-?out|Service Unavailable"
                    + "|This site can.?t be reached|ERR_TIMED_OUT|ERR_SOCKET_NOT_CONNECTED|ERR_CONNECTION_",
            Pattern.CASE_INSENSITIVE);

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BaseComponent(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.explicitWaitSeconds()));
    }

    // ---------- navigation waits (used after a click that loads another page) ----------

    /** Waits until the URL contains {@code fragment} and the new page has run its scripts. */
    protected void waitForPage(String fragment) {
        waitFor(ExpectedConditions.urlContains(fragment));
        waitForDocumentReady();
    }

    /** Waits until the browser has left a page whose URL contains {@code fragment} (e.g. after login). */
    protected void waitToLeave(String fragment) {
        waitFor(ExpectedConditions.not(ExpectedConditions.urlContains(fragment)));
        waitForDocumentReady();
    }

    /** Waits until the home page {@code baseUrl/} is loaded. */
    protected void waitForHomePage() {
        waitFor(ExpectedConditions.urlToBe(Config.baseUrl() + "/"));
        waitForDocumentReady();
    }

    /**
     * "interactive" means the HTML is parsed and the site's jQuery handlers (add-to-cart,
     * remove, confirm dialog ...) are attached - clicking earlier could silently do nothing.
     */
    protected void waitForDocumentReady() {
        waitFor(d -> !"loading".equals(js().executeScript("return document.readyState;")));
        failIfServerErrorPage();
        AdBlocker.removeAdOverlays(driver);
    }

    // ---------- element helpers ----------

    protected WebElement visible(By locator) {
        return waitFor(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> allVisible(By locator) {
        return waitFor(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected void waitUntilGone(By locator) {
        waitFor(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Clicks after scrolling the element to the centre; falls back to a JS click if something overlaps it. */
    protected void click(By locator) {
        AdBlocker.removeAdOverlays(driver);
        WebElement element = waitFor(ExpectedConditions.elementToBeClickable(locator));
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click on {} was intercepted by an overlay - using JavaScript click", locator);
            js().executeScript("arguments[0].click();", element);
        }
    }

    protected void type(By locator, String text) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String textOf(By locator) {
        return visible(locator).getText().trim();
    }

    protected List<String> textsOf(By locator) {
        return allVisible(locator).stream().map(e -> e.getText().trim()).toList();
    }

    /** Waits up to the explicit timeout for the element; returns {@code false} instead of throwing. */
    protected boolean isVisible(By locator) {
        try {
            visible(locator);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(visible(locator)).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        new Select(visible(locator)).selectByValue(value);
    }

    protected void scrollIntoView(WebElement element) {
        js().executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    // ---------- server error detection ----------

    /** Runs an explicit wait; on time-out first checks whether the server sent an error page. */
    private <T> T waitFor(ExpectedCondition<T> condition) {
        try {
            return wait.until(condition);
        } catch (TimeoutException e) {
            failIfServerErrorPage();
            throw e;
        }
    }

    private void failIfServerErrorPage() {
        String pageStart = (String) js().executeScript(
                "return document.title + ' ' + (document.body ? document.body.innerText.substring(0, 300) : '');");
        if (pageStart != null && SERVER_ERROR_PAGE.matcher(pageStart).find()) {
            throw new SiteUnavailableException("Server error page at " + driver.getCurrentUrl() + ": "
                    + pageStart.strip().lines().findFirst().orElse(""));
        }
    }
}
