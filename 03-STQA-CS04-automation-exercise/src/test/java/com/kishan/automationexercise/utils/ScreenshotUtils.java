package com.kishan.automationexercise.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

/** Captures browser screenshots into {@code target/screenshots}. */
public final class ScreenshotUtils {

    private static final Path FOLDER = Path.of("target", "screenshots");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ScreenshotUtils() {
    }

    /**
     * Saves a PNG named after the test and returns it Base64-encoded,
     * ready to be embedded in the HTML report (keeps the report a single portable file).
     */
    public static String capture(WebDriver driver, String testName) {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        try {
            Files.createDirectories(FOLDER);
            Files.write(FOLDER.resolve(testName + "_" + LocalDateTime.now().format(STAMP) + ".png"), png);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save screenshot", e);
        }
        return Base64.getEncoder().encodeToString(png);
    }
}
