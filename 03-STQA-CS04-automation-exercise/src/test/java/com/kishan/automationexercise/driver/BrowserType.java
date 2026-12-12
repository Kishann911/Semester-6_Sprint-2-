package com.kishan.automationexercise.driver;

import java.util.Locale;

/** Browsers supported by {@link DriverFactory}. */
public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unsupported browser '" + name + "'. Use chrome, firefox or edge.", e);
        }
    }
}
