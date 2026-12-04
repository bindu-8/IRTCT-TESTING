package com.irctc.tests;

import com.irctc.pages.IrctcPage;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BookingFlowTest extends BaseTest {
    private IrctcPage page;
    private String bookedPnr;
    private final String futureDate = LocalDate.now().plusDays(2).toString();
    private final String pastDate = LocalDate.now().minusDays(2).toString();

    @BeforeClass(dependsOnMethods = "setUp")
    public void initAndLogin() {
        page = new IrctcPage(driver);
        page.login("demo_user", "Demo@123");
    }

    @Test(priority = 1, groups = {"regression"})
    public void testMyBookingsEmptyForFreshUser() {
        String freshUser = "fresh_" + System.currentTimeMillis();
        page.register(freshUser, "fresh@example.com", "9123456789", "Pass@123", "Pass@123", "Pune");
        page.login(freshUser, "Pass@123");
        page.openMyBookings();
        Assert.assertEquals(page.getNoBookingsMessage(), "No bookings found.");
        page.login("demo_user", "Demo@123");
    }

    @Test(priority = 2, groups = {"regression"})
    public void testTrainSearchNegativeSameStationAndPastDate() {
        page.searchTrains("NDLS", "NDLS", futureDate, "3A", "General");
        Assert.assertTrue(page.getSearchMessage().contains("cannot be the same"),
                "Expected same source/destination validation error");

        page.searchTrains("NDLS", "BCT", pastDate, "3A", "General");
        Assert.assertTrue(page.getSearchMessage().contains("cannot be in the past"),
                "Expected past date validation error");
    }

    @Test(priority = 3, groups = {"smoke", "regression"})
    public void testTrainSearchAndSeatAvailability() {
        page.searchTrains("NDLS", "BCT", futureDate, "3A", "General");
        Assert.assertEquals(page.getAvailabilityForTrain("12952"), "AVAILABLE-42");

        page.searchTrains("NDLS", "BCT", futureDate, "SL", "General");
        Assert.assertTrue(page.getAvailabilityForTrain("12954").startsWith("WL-"),
                "Expected Waiting List status for sold-out class");
    }

    @Test(priority = 4, groups = {"regression"})
    public void testTicketBookingPassengerValidationAndMaxLimit() {
        page.searchTrains("NDLS", "BCT", futureDate, "3A", "General");
        page.clickBookNow("12952");

        page.fillFirstPassengerAndProceed("", "0", "Male", "Lower");
        Assert.assertTrue(page.getBookingMessage().contains("valid passenger name and age"),
                "Expected invalid passenger details error");

        for (int i = 0; i < 6; i++) {
            page.clickAddPassenger();
        }
        Assert.assertTrue(page.getBookingMessage().contains("Maximum 6 passengers"),
                "Expected max 6 passengers warning");
    }

    @Test(priority = 5, groups = {"smoke", "regression"})
    public void testTicketBookingAndPaymentFlow() {
        page.searchTrains("NDLS", "BCT", futureDate, "3A", "General");
        page.clickBookNow("12952");
        page.fillFirstPassengerAndProceed("Rahul Sharma", "28", "Male", "Lower");

        // Negative payment check
        page.payByCard("1234");
        Assert.assertTrue(page.getPaymentMessage().contains("Invalid payment details"),
                "Expected invalid card error");

        // Positive payment check
        page.payByUpi("rahul@upi");
        String payMsg = page.getPaymentMessage();
        Assert.assertTrue(payMsg.contains("Payment successful"), "Expected payment success");

        Matcher matcher = Pattern.compile("PNR: (\\d{10})").matcher(payMsg);
        Assert.assertTrue(matcher.find(), "Expected 10-digit PNR in confirmation message");
        bookedPnr = matcher.group(1);
    }

    @Test(priority = 6, dependsOnMethods = "testTicketBookingAndPaymentFlow", groups = {"smoke", "regression"})
    public void testMyBookingsAndPnrStatus() {
        page.openMyBookings();
        Assert.assertEquals(page.getBookingStatusByPnr(bookedPnr), "CNF");

        // Negative PNR check
        page.checkPnrStatus("123ABC");
        Assert.assertTrue(page.getPnrErrorMessage().contains("10-digit numeric PNR"),
                "Expected invalid PNR format message");

        // Positive PNR check
        page.checkPnrStatus(bookedPnr);
        Assert.assertEquals(page.getPnrBadgeStatus(), "CNF");
    }

    @Test(priority = 7, dependsOnMethods = "testMyBookingsAndPnrStatus", groups = {"smoke", "regression"})
    public void testTicketCancellation() {
        page.openMyBookings();
        page.cancelTicketByPnr(bookedPnr);
        Assert.assertTrue(page.getBookingsMessage().contains("cancelled successfully"),
                "Expected cancellation confirmation");
        Assert.assertEquals(page.getBookingStatusByPnr(bookedPnr), "CANCELLED");

        page.checkPnrStatus(bookedPnr);
        Assert.assertEquals(page.getPnrBadgeStatus(), "CANCELLED");
    }
}
