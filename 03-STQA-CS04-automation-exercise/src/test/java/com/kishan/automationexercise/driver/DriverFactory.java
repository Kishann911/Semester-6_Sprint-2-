package com.kishan.automationexercise.driver;

import com.kishan.automationexercise.config.Config;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/**
 * Creates and holds one {@link WebDriver} per test thread.
 *
 * <p>A {@link ThreadLocal} makes parallel execution safe: every TestNG worker thread gets its
 * own browser and its own download folder. Browser drivers are resolved automatically by
 * Selenium Manager, so no chromedriver/geckodriver setup is needed.</p>
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<Path> DOWNLOAD_DIR = new ThreadLocal<>();

    private DriverFactory() {
    }

    /** Starts the browser configured by {@code -Dbrowser} (default chrome) for the current thread. */
    public static WebDriver initDriver() {
        BrowserType browser = BrowserType.from(Config.browser());
        Path downloadDir = createDownloadDir();
        WebDriver driver = switch (browser) {
            case CHROME -> new ChromeDriver(chromiumOptions(new ChromeOptions(), downloadDir));
            case EDGE -> new EdgeDriver(chromiumOptions(new EdgeOptions(), downloadDir));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(downloadDir));
        };
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.pageLoadTimeoutSeconds()));
        driver.manage().window().setSize(new Dimension(Config.windowWidth(), Config.windowHeight()));
        DRIVER.set(driver);
        DOWNLOAD_DIR.set(downloadDir);
        LOG.info("Started {} (headless={})", browser, Config.headless());
        return driver;
    }

    /** Driver of the current thread, or {@code null} when no browser is running (e.g. API tests). */
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    /** Folder where the current thread's browser saves downloads. */
    public static Path getDownloadDir() {
        return DOWNLOAD_DIR.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (RuntimeException e) {
            LOG.debug("Ignoring driver quit error: {}", e.getMessage());
        } finally {
            Path downloadDir = DOWNLOAD_DIR.get();
            if (downloadDir != null) {
                deleteIfEmpty(downloadDir);
            }
            DRIVER.remove();
            DOWNLOAD_DIR.remove();
        }
    }

    /** Keeps target/downloads tidy: only folders that really received a file survive. */
    private static void deleteIfEmpty(Path folder) {
        try (var entries = Files.list(folder)) {
            if (entries.findAny().isEmpty()) {
                Files.delete(folder);
            }
        } catch (IOException e) {
            LOG.debug("Could not tidy {}: {}", folder, e.getMessage());
        }
    }

    private static <T extends ChromiumOptions<T>> T chromiumOptions(T options, Path downloadDir) {
        if (Config.headless()) {
            options.addArguments("--headless=new", "--blink-settings=imagesEnabled=false");
        }
        options.addArguments(
                "--host-resolver-rules=" + AdBlocker.chromiumHostResolverRules(),
                "--disable-notifications",
                "--disable-search-engine-choice-screen",
                "--no-first-run",
                "--no-default-browser-check",
                "--disable-background-networking",
                "--disable-sync",
                "--disable-extensions",
                "--disable-dev-shm-usage",
                "--disable-features=Translate,OptimizationHints,MediaRouter",
                "--remote-allow-origins=*");
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", downloadDir.toString(),
                "download.prompt_for_download", false,
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        return options;
    }

    private static FirefoxOptions firefoxOptions(Path downloadDir) {
        FirefoxOptions options = new FirefoxOptions();
        if (Config.headless()) {
            options.addArguments("-headless");
        }
        options.addPreference("network.dns.localDomains", AdBlocker.firefoxLocalDomains());
        options.addPreference("network.dns.disableIPv6", true);
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.dir", downloadDir.toString());
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", "text/plain,application/octet-stream");
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        return options;
    }

    private static Path createDownloadDir() {
        try {
            return Files.createDirectories(
                    Path.of("target", "downloads", UUID.randomUUID().toString()).toAbsolutePath());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create download folder", e);
        }
    }
}
