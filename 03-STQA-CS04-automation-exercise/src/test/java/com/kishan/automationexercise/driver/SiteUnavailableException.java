package com.kishan.automationexercise.driver;

/**
 * Thrown when the browser shows a server error page instead of the application, e.g.
 * "This website is under heavy load (queue full)" (HTTP 503) or a Cloudflare 52x page.
 *
 * <p>It is deliberately <em>not</em> an {@link AssertionError}: it signals an environment problem,
 * so {@code RetryAnalyzer} retries the test instead of reporting a product defect.</p>
 */
public class SiteUnavailableException extends RuntimeException {

    public SiteUnavailableException(String message) {
        super(message);
    }
}
