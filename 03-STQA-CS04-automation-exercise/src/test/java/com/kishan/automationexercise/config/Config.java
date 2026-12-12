package com.kishan.automationexercise.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Central, read-only access to run configuration.
 *
 * <p>Values come from {@code src/test/resources/config.properties}; any key can be overridden
 * with a JVM system property, e.g. {@code -Dheadless=true -Dbrowser=firefox}.
 * Priority: system property &gt; config.properties.</p>
 */
public final class Config {

    static {
        // Prefer IPv4 so broken/blackholed IPv6 routes do not stall HTTP or browser connections
        System.setProperty("java.net.preferIPv4Stack", "true");
    }

    private static final String FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private Config() {
    }

    public static String baseUrl() {
        return get("baseUrl");
    }

    public static String apiBaseUrl() {
        return get("apiBaseUrl");
    }

    public static String browser() {
        return get("browser");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static int windowWidth() {
        return getInt("windowWidth");
    }

    public static int windowHeight() {
        return getInt("windowHeight");
    }

    public static int explicitWaitSeconds() {
        return getInt("explicitWait");
    }

    public static int pageLoadTimeoutSeconds() {
        return getInt("pageLoadTimeout");
    }

    public static int apiTimeoutSeconds() {
        return getInt("apiTimeout");
    }

    public static int maxRetries() {
        return getInt("maxRetries");
    }

    /** Returns the value for {@code key}; a {@code -Dkey=value} system property wins over the file. */
    public static String get(String key) {
        String override = System.getProperty(key);
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Missing configuration key '" + key + "' in " + FILE);
        }
        return value.trim();
    }

    private static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " not found on the test classpath");
            }
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
    }
}
