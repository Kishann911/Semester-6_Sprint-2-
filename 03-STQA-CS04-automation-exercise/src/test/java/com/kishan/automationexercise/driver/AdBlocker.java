package com.kishan.automationexercise.driver;

import com.kishan.automationexercise.config.Config;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Keeps Google ads away from the tests.
 *
 * <p>automationexercise.com serves Google AdSense banners and full-screen "vignette" ads
 * (the URL gets a {@code #google_vignette} suffix). They cover buttons and cause
 * {@code ElementClickInterceptedException}. Two layers of defence:</p>
 * <ol>
 *     <li><b>Prevent</b> - ad hosts are resolved to 127.0.0.1 inside the browser
 *     ({@code --host-resolver-rules} for Chromium, {@code network.dns.localDomains} for Firefox),
 *     so ad scripts never load.</li>
 *     <li><b>Clean up</b> - {@link #removeAdOverlays(WebDriver)} deletes any ad iframe that
 *     slipped through and leaves a vignette page if one is showing.</li>
 * </ol>
 */
public final class AdBlocker {

    private static final Logger LOG = LoggerFactory.getLogger(AdBlocker.class);
    private static final String VIGNETTE_HASH = "#google_vignette";

    /** Ad / tracking hosts used by the site. Wildcards are supported by Chromium only. */
    private static final List<String> AD_HOSTS = List.of(
            "pagead2.googlesyndication.com",
            "tpc.googlesyndication.com",
            "googleads.g.doubleclick.net",
            "static.doubleclick.net",
            "securepubads.g.doubleclick.net",
            "adservice.google.com",
            "fundingchoicesmessages.google.com",
            "ep1.adtrafficquality.google",
            "ep2.adtrafficquality.google",
            "www.googletagservices.com",
            "www.googletagmanager.com",
            "*.doubleclick.net",
            "*.googlesyndication.com",
            "*.adtrafficquality.google");

    private static final String REMOVE_ADS_SCRIPT = """
            document.querySelectorAll(
              "ins.adsbygoogle, iframe[id^='aswift'], iframe[id^='google_ads_iframe'], \
            iframe[src*='googlesyndication'], iframe[src*='doubleclick'], #ad_position_box, \
            div[id^='google_ads']").forEach(e => e.remove());
            """;

    private AdBlocker() {
    }

    /**
     * Chromium flag value: {@code MAP host 127.0.0.1, ...}, plus dynamic IPv4 pinning for the AUT
     * host when IPv4 resolution succeeds so Chromium never stalls on blackholed IPv6 routes.
     */
    public static String chromiumHostResolverRules() {
        String rules = AD_HOSTS.stream()
                .map(host -> "MAP " + host + " 127.0.0.1")
                .collect(Collectors.joining(", "));
        String autIpv4Rule = resolveAutIpv4Rule();
        return autIpv4Rule.isEmpty() ? rules : rules + ", " + autIpv4Rule;
    }

    private static String resolveAutIpv4Rule() {
        try {
            String host = URI.create(Config.baseUrl()).getHost();
            if (host == null || host.isBlank()) {
                return "";
            }
            for (InetAddress addr : InetAddress.getAllByName(host)) {
                if (addr instanceof Inet4Address ipv4) {
                    LOG.debug("Pinning {} to IPv4 {} for Chromium", host, ipv4.getHostAddress());
                    return "MAP " + host + " " + ipv4.getHostAddress();
                }
            }
        } catch (UnknownHostException e) {
            LOG.debug("Could not pre-resolve AUT IPv4 address: {}", e.getMessage());
        }
        return "";
    }

    /** Firefox pref value: comma separated host names (no wildcards) resolved to localhost. */
    public static String firefoxLocalDomains() {
        return AD_HOSTS.stream()
                .filter(host -> !host.startsWith("*"))
                .collect(Collectors.joining(","));
    }

    /** Removes leftover ad iframes and skips a Google vignette page if one is displayed. */
    public static void removeAdOverlays(WebDriver driver) {
        String url = driver.getCurrentUrl();
        if (url != null && url.contains(VIGNETTE_HASH)) {
            LOG.warn("Google vignette detected - reloading target page without it");
            driver.get(url.replace(VIGNETTE_HASH, ""));
        }
        ((JavascriptExecutor) driver).executeScript(REMOVE_ADS_SCRIPT);
    }
}
