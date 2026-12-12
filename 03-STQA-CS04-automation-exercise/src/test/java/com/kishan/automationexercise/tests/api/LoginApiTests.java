package com.kishan.automationexercise.tests.api;

import com.kishan.automationexercise.api.ApiResponse;
import com.kishan.automationexercise.api.AutomationExerciseApi;
import com.kishan.automationexercise.api.TestUsers;
import com.kishan.automationexercise.models.User;
import com.kishan.automationexercise.tests.BaseTest;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/** API 7-10 of https://automationexercise.com/api_list - /verifyLogin. */
public class LoginApiTests extends BaseTest {

    @Test(groups = {"smoke", "regression", "api"},
            description = "TC_API_07: POST /verifyLogin with valid details returns 'User exists!'")
    public void verifyLoginWithValidDetails() {
        User user = TestUsers.createViaApi();

        ApiResponse response = AutomationExerciseApi.verifyLogin(user.email(), user.password());

        assertEquals(response.responseCode(), 200);
        assertEquals(response.message(), "User exists!");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_08: POST /verifyLogin without e-mail returns 400")
    public void verifyLoginWithoutEmail() {
        ApiResponse response = AutomationExerciseApi.verifyLoginWithoutEmail("Qa@123456");

        assertEquals(response.responseCode(), 400);
        assertEquals(response.message(), "Bad request, email or password parameter is missing in POST request.");
    }

    @Test(groups = {"regression", "api"},
            description = "TC_API_09: DELETE /verifyLogin is rejected with 405")
    public void deleteToVerifyLoginNotAllowed() {
        ApiResponse response = AutomationExerciseApi.deleteVerifyLogin();

        assertEquals(response.responseCode(), 405);
        assertEquals(response.message(), "This request method is not supported.");
    }

    @Test(groups = {"smoke", "regression", "api"},
            description = "TC_API_10: POST /verifyLogin with invalid details returns 404 'User not found!'")
    public void verifyLoginWithInvalidDetails() {
        ApiResponse response = AutomationExerciseApi.verifyLogin(TestDataFactory.uniqueEmail(), "wrong-password");

        assertEquals(response.responseCode(), 404);
        assertEquals(response.message(), "User not found!");
    }
}
