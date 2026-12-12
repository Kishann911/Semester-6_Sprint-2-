package com.kishan.automationexercise.tests.api;

import com.kishan.automationexercise.api.ApiResponse;
import com.kishan.automationexercise.api.AutomationExerciseApi;
import com.kishan.automationexercise.api.TestUsers;
import com.kishan.automationexercise.models.User;
import com.kishan.automationexercise.tests.BaseTest;
import com.kishan.automationexercise.utils.TestDataFactory;
import io.restassured.path.json.JsonPath;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/** API 11-14 of https://automationexercise.com/api_list - account create / read / update / delete. */
public class AccountApiTests extends BaseTest {

    @Test(groups = {"smoke", "regression", "api"},
            description = "TC_API_11: POST /createAccount registers a new user (201 'User created!')")
    public void createAccount() {
        User user = TestDataFactory.newUser();
        TestUsers.track(user);

        ApiResponse response = AutomationExerciseApi.createAccount(user);

        assertEquals(response.responseCode(), 201);
        assertEquals(response.message(), "User created!");
        assertEquals(AutomationExerciseApi.verifyLogin(user.email(), user.password()).responseCode(), 200,
                "New user should be able to log in");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_12: DELETE /deleteAccount removes the user (200 'Account deleted!')")
    public void deleteAccount() {
        User user = TestUsers.createViaApi();

        ApiResponse response = AutomationExerciseApi.deleteAccount(user.email(), user.password());

        assertEquals(response.responseCode(), 200);
        assertEquals(response.message(), "Account deleted!");
        assertEquals(AutomationExerciseApi.verifyLogin(user.email(), user.password()).responseCode(), 404,
                "Deleted user must no longer log in");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_13: PUT /updateAccount changes user details (200 'User updated!')")
    public void updateAccount() {
        User original = TestUsers.createViaApi();
        User updated = original.withNameAndCity("Updated " + original.firstName(), "Pune");

        ApiResponse response = AutomationExerciseApi.updateAccount(updated);

        assertEquals(response.responseCode(), 200);
        assertEquals(response.message(), "User updated!");
        JsonPath stored = AutomationExerciseApi.getUserDetailByEmail(original.email()).json();
        assertEquals(stored.getString("user.name"), updated.name());
        assertEquals(stored.getString("user.city"), "Pune");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_14: GET /getUserDetailByEmail returns the stored user details")
    public void getUserDetailByEmail() {
        User user = TestUsers.createViaApi();

        ApiResponse response = AutomationExerciseApi.getUserDetailByEmail(user.email());

        assertEquals(response.responseCode(), 200);
        JsonPath json = response.json();
        assertEquals(json.getString("user.email"), user.email());
        assertEquals(json.getString("user.name"), user.name());
        assertEquals(json.getString("user.first_name"), user.firstName());
        assertEquals(json.getString("user.last_name"), user.lastName());
        assertEquals(json.getString("user.country"), user.country());
        assertEquals(json.getString("user.city"), user.city());
        assertEquals(json.getString("user.zipcode"), user.zipcode());
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_15: POST /createAccount with an existing e-mail returns 400")
    public void createAccountWithExistingEmail() {
        User existing = TestUsers.createViaApi();

        ApiResponse response = AutomationExerciseApi.createAccount(existing);

        assertEquals(response.responseCode(), 400);
        assertEquals(response.message(), "Email already exists!");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_16: GET /getUserDetailByEmail for an unknown e-mail returns 404")
    public void getUserDetailForUnknownEmail() {
        ApiResponse response = AutomationExerciseApi.getUserDetailByEmail(TestDataFactory.uniqueEmail());

        assertEquals(response.responseCode(), 404);
        assertEquals(response.message(), "Account not found with this email, try another email!");
    }
}
