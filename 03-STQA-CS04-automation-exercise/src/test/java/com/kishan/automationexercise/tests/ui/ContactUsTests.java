package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.pages.ContactUsPage;
import com.kishan.automationexercise.pages.HomePage;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.testng.annotations.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Module: Contact Us form - text fields, file upload and JavaScript confirm dialog. */
public class ContactUsTests extends BaseUiTest {

    @Test(groups = {"smoke", "regression", "ui"},
            description = "TC_UI_18: Submit Contact Us form with a file attachment and accept the alert")
    public void submitContactFormWithAttachment() throws URISyntaxException {
        ContactUsPage contact = openHomePage().header().goToContactUs();
        assertEquals(contact.heading(), "GET IN TOUCH");

        step("Fill the form and attach a text file");
        contact.fillForm("Kishan QA", TestDataFactory.uniqueEmail(), "Order enquiry", TestDataFactory.sentence())
                .attachFile(attachment());

        step("Submit and accept the browser confirm dialog");
        assertEquals(contact.submitAndReadAlert(), "Press OK to proceed!");
        contact.acceptAlert();

        assertEquals(contact.successMessage(), "Success! Your details have been submitted successfully.");
        HomePage home = contact.clickHome();
        assertTrue(home.isLoaded(), "Home button should lead back to the home page");
    }

    private static Path attachment() throws URISyntaxException {
        return Path.of(Objects.requireNonNull(
                ContactUsTests.class.getResource("/testdata/contact-attachment.txt")).toURI());
    }
}
