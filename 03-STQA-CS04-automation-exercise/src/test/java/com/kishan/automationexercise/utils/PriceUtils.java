package com.kishan.automationexercise.utils;

/** Converts the site's price labels ("Rs. 1200") into numbers. */
public final class PriceUtils {

    private PriceUtils() {
    }

    public static int parseRupees(String label) {
        String digits = label.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("No price found in '" + label + "'");
        }
        return Integer.parseInt(digits);
    }
}
