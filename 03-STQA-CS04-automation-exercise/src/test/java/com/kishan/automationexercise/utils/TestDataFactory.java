package com.kishan.automationexercise.utils;

import com.kishan.automationexercise.models.PaymentCard;
import com.kishan.automationexercise.models.User;
import net.datafaker.Faker;

import java.util.Locale;
import java.util.UUID;

/**
 * Generates realistic, unique test data with Datafaker so every test is independent
 * and can run in parallel without clashing on e-mail addresses.
 */
public final class TestDataFactory {

    private static final Faker FAKER = new Faker(new Locale("en", "IND"));
    private static final String[] MONTHS = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    private TestDataFactory() {
    }

    /** A brand-new user with a unique e-mail on the reserved example.com domain. */
    public static User newUser() {
        String firstName = FAKER.name().firstName();
        String lastName = FAKER.name().lastName();
        return new User(
                firstName + " " + lastName,
                uniqueEmail(),
                "Qa@" + FAKER.number().digits(6),
                FAKER.options().option("Mr", "Mrs"),
                String.valueOf(FAKER.number().numberBetween(1, 28)),
                MONTHS[FAKER.number().numberBetween(0, 12)],
                String.valueOf(FAKER.number().numberBetween(1970, 2004)),
                firstName,
                lastName,
                FAKER.company().name(),
                FAKER.address().streetAddress(),
                FAKER.address().secondaryAddress(),
                "India",
                FAKER.address().state(),
                FAKER.address().city(),
                FAKER.number().digits(6),
                "9" + FAKER.number().digits(9));
    }

    public static String uniqueEmail() {
        return "stqa.cs04." + UUID.randomUUID().toString().substring(0, 12) + "@example.com";
    }

    public static PaymentCard newCard(User owner) {
        return new PaymentCard(owner.fullName(), "4111111111111111", FAKER.number().digits(3),
                String.format("%02d", FAKER.number().numberBetween(1, 13)), "2030");
    }

    public static String sentence() {
        return FAKER.lorem().sentence(12);
    }
}
