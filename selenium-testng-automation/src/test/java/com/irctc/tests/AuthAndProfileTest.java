package com.irctc.tests;

import com.irctc.pages.IrctcPage;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AuthAndProfileTest extends BaseTest {
    private IrctcPage page;
    private final String testUser = "rahul_test_" + System.currentTimeMillis();

    @BeforeClass(dependsOnMethods = "setUp")
    public void initPage() {
        page = new IrctcPage(driver);
    }

    @Test(priority = 1, groups = {"smoke", "regression"})
    public void testUserRegistrationPositive() {
        page.register(testUser, "rahul@example.com", "9876543210", "Test@1234", "Test@1234", "New Delhi");
        Assert.assertTrue(page.getRegistrationMessage().contains("Registration successful"),
                "Expected successful registration message");
    }

    @Test(priority = 2, groups = {"regression"})
    public void testUserRegistrationNegativeDuplicateAndInvalidEmail() {
        page.register(testUser, "rahul.example.com", "9876543210", "Test@1234", "Test@1234", "Delhi");
        Assert.assertTrue(page.getRegistrationMessage().contains("valid email"),
                "Expected email validation error");

        page.register(testUser, "new@example.com", "9876543210", "Test@1234", "Test@1234", "Delhi");
        Assert.assertTrue(page.getRegistrationMessage().contains("already exists"),
                "Expected duplicate username error");
    }

    @Test(priority = 3, groups = {"regression"})
    public void testLoginNegativeInvalidCredentials() {
        page.login(testUser, "WrongPass@1");
        Assert.assertTrue(page.getLoginMessage().contains("Invalid username or password"),
                "Expected invalid credentials error");
    }

    @Test(priority = 4, groups = {"smoke", "regression"})
    public void testLoginPositive() {
        page.login(testUser, "Test@1234");
        Assert.assertTrue(page.getSessionStatus().contains(testUser),
                "Expected logged-in session status for user");
    }

    @Test(priority = 5, groups = {"regression"})
    public void testProfileManagementPositiveAndNegative() {
        page.updateProfile("updated@example.com", "98765", "Mumbai");
        Assert.assertTrue(page.getProfileMessage().contains("10 digits"),
                "Expected 10-digit mobile validation error");

        page.updateProfile("updated@example.com", "9988776655", "Mumbai");
        Assert.assertTrue(page.getProfileMessage().contains("Profile updated successfully"),
                "Expected profile update confirmation");
    }

    @Test(priority = 6, groups = {"smoke", "regression"})
    public void testLogoutPositiveAndProtectedPageBlocked() {
        page.clickLogout();
        Assert.assertTrue(page.getSessionStatus().contains("Not Logged In"),
                "Expected guest session status after logout");

        page.openProfile();
        Assert.assertTrue(page.getGlobalMessage().contains("Please login first"),
                "Expected protected module access to be blocked after logout");
    }
}
