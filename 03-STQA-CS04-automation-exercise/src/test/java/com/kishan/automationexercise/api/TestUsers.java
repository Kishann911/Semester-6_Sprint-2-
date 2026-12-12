package com.kishan.automationexercise.api;

import com.kishan.automationexercise.models.User;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates throw-away accounts through the API and deletes them after each test.
 *
 * <p>Creating a user over HTTP takes about a second, versus ~15 s through the sign-up UI,
 * and keeps tests independent: every test owns its data and leaves nothing behind.
 * Users are tracked per thread so parallel tests never delete each other's accounts.</p>
 */
public final class TestUsers {

    private static final Logger LOG = LoggerFactory.getLogger(TestUsers.class);
    private static final ThreadLocal<List<User>> CREATED = ThreadLocal.withInitial(ArrayList::new);

    private TestUsers() {
    }

    /** Registers a fresh random user via {@code POST /api/createAccount} and tracks it for clean-up. */
    public static User createViaApi() {
        User user = TestDataFactory.newUser();
        ApiResponse response = AutomationExerciseApi.createAccount(user);
        if (response.responseCode() != 201) {
            throw new IllegalStateException("Test data set-up failed - could not create user: " + response);
        }
        track(user);
        return user;
    }

    /** Remember a user created some other way (e.g. through the sign-up UI) so it is deleted later. */
    public static void track(User user) {
        CREATED.get().add(user);
    }

    /** Deletes every user created by the current thread. "Not found" is fine - the test may have deleted it. */
    public static void deleteAll() {
        try {
            for (User user : CREATED.get()) {
                try {
                    ApiResponse response = AutomationExerciseApi.deleteAccount(user.email(), user.password());
                    LOG.info("Clean-up {}: {}", user.email(), response.message());
                } catch (Exception e) {
                    LOG.warn("Clean-up of {} failed: {}", user.email(), e.getMessage());
                }
            }
        } finally {
            CREATED.remove();
        }
    }
}
