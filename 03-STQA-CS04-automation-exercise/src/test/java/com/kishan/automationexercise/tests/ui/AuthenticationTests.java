package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.api.TestUsers;
import com.kishan.automationexercise.models.User;
import com.kishan.automationexercise.pages.AccountCreatedPage;
import com.kishan.automationexercise.pages.AccountDeletedPage;
import com.kishan.automationexercise.pages.HomePage;
import com.kishan.automationexercise.pages.SignupLoginPage;
import com.kishan.automationexercise.pages.SignupPage;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Module: Signup / Login / Logout / Delete account. */
public class AuthenticationTests extends BaseUiTest {

    private static final String LOGIN_ERROR = "Your email or password is incorrect!";

    @Test(groups = {"smoke", "regression", "ui"},
            description = "TC_UI_01: Register a new user through the UI, then delete the account")
    public void registerUserAndDeleteAccount() {
        User user = TestDataFactory.newUser();
        TestUsers.track(user); // safety net: removed via API if the test stops half-way

        SignupLoginPage loginPage = openHomePage().header().goToSignupLogin();
        assertEquals(loginPage.signupHeading(), "New User Signup!");

        step("Start sign-up with name and unique e-mail");
        SignupPage signupPage = loginPage.startSignup(user.name(), user.email());
        assertEquals(signupPage.heading(), "ENTER ACCOUNT INFORMATION");
        assertEquals(signupPage.prefilledEmail(), user.email(), "E-mail should be carried over");

        step("Fill account + address details and create the account");
        AccountCreatedPage created = signupPage.fillAccountInformation(user).fillAddressInformation(user).createAccount();
        assertEquals(created.heading(), "ACCOUNT CREATED!");

        HomePage home = created.clickContinue();
        assertEquals(home.header().loggedInAsText(), "Logged in as " + user.name());

        step("Delete the account");
        AccountDeletedPage deleted = home.header().deleteAccount();
        assertEquals(deleted.heading(), "ACCOUNT DELETED!");
        assertTrue(deleted.clickContinue().header().isLoggedOut(), "User should be logged out after deletion");
    }

    @Test(groups = {"smoke", "regression", "ui"},
            description = "TC_UI_02: Login with a valid e-mail and password")
    public void loginWithValidCredentials() {
        User user = TestUsers.createViaApi();

        SignupLoginPage loginPage = openHomePage().header().goToSignupLogin();
        assertEquals(loginPage.loginHeading(), "Login to your account");

        step("Submit valid credentials");
        HomePage home = loginPage.loginAs(user.email(), user.password());
        assertTrue(home.header().isLoggedInAs(user.name()), "Header should greet " + user.name());
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"unregistered e-mail", TestDataFactory.uniqueEmail(), "Qa@123456"},
                {"SQL injection in password", TestDataFactory.uniqueEmail(), "' OR '1'='1"},
                {"very long password", TestDataFactory.uniqueEmail(), "x".repeat(200)},
        };
    }

    @Test(dataProvider = "invalidCredentials", groups = {"smoke", "regression", "ui"},
            description = "TC_UI_03: Login with invalid credentials shows an error")
    public void loginWithInvalidCredentialsShowsError(String scenario, String email, String password) {
        step("Scenario: " + scenario);
        SignupLoginPage page = new SignupLoginPage(driver()).open().loginExpectingError(email, password);

        assertEquals(page.loginErrorMessage(), LOGIN_ERROR);
        assertTrue(page.header().isLoggedOut(), "Nobody should be logged in");
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_04: Login with a registered e-mail but wrong password shows an error")
    public void loginWithWrongPasswordShowsError() {
        User user = TestUsers.createViaApi();

        SignupLoginPage page = new SignupLoginPage(driver()).open()
                .loginExpectingError(user.email(), user.password() + "x");

        assertEquals(page.loginErrorMessage(), LOGIN_ERROR);
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_05: Logout returns the user to the login page")
    public void logoutUser() {
        User user = TestUsers.createViaApi();
        HomePage home = loginThroughUi(user);
        assertTrue(home.header().isLoggedInAs(user.name()));

        step("Click Logout");
        SignupLoginPage loginPage = home.header().logout();

        assertTrue(loginPage.currentUrl().endsWith("/login"), "Should land on /login");
        assertTrue(loginPage.header().isLoggedOut(), "Logout link should be gone");
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_06: Sign-up with an already registered e-mail shows an error")
    public void registerWithExistingEmailShowsError() {
        User existing = TestUsers.createViaApi();

        SignupLoginPage page = new SignupLoginPage(driver()).open()
                .startSignupExpectingError("Another Name", existing.email());

        assertEquals(page.signupErrorMessage(), "Email Address already exist!");
    }
}
