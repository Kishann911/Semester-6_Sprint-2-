package com.kishan.automationexercise.tests.ui;

import com.kishan.automationexercise.pages.HomePage;
import com.kishan.automationexercise.utils.TestDataFactory;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Module: home page - footer subscription and scroll-up arrow. */
public class HomePageTests extends BaseUiTest {

    private static final String HEADLINE = "Full-Fledged practice website for Automation Engineers";

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_19: Subscribe to the newsletter from the home page footer")
    public void subscribeFromFooter() {
        HomePage home = openHomePage();
        assertTrue(home.isLoaded());

        step("Scroll to footer and subscribe");
        home.scrollToBottom();
        assertEquals(home.footer().subscriptionHeading(), "SUBSCRIPTION");
        assertEquals(home.footer().subscribe(TestDataFactory.uniqueEmail()),
                "You have been successfully subscribed!");
    }

    @Test(groups = {"regression", "ui"},
            description = "TC_UI_20: Scroll-up arrow brings the user back to the top of the page")
    public void scrollUpWithArrow() {
        HomePage home = openHomePage();

        step("Scroll to the bottom");
        home.scrollToBottom();
        assertTrue(home.footer().isSubscriptionHeadingVisible());
        assertTrue(home.isRecommendedItemsVisible());

        step("Click the scroll-up arrow");
        home.clickScrollUpArrow();
        assertTrue(home.isSliderHeadlineInViewport(), "Hero headline should be visible again");
        assertEquals(home.sliderHeadline(), HEADLINE);
    }
}
