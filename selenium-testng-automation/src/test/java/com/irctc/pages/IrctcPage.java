package com.irctc.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class IrctcPage {
    private final WebDriver driver;

    public IrctcPage(WebDriver driver) {
        this.driver = driver;
    }

    public void openRegistration() { driver.findElement(By.id("nav-register")).click(); }
    public void openLogin() { driver.findElement(By.id("nav-login")).click(); }
    public void openTrainSearch() { driver.findElement(By.id("nav-search")).click(); }
    public void openMyBookings() { driver.findElement(By.id("nav-bookings")).click(); }
    public void openPnrStatus() { driver.findElement(By.id("nav-pnr")).click(); }
    public void openProfile() { driver.findElement(By.id("nav-profile")).click(); }
    public void clickLogout() { driver.findElement(By.id("nav-logout")).click(); }

    public String getGlobalMessage() {
        return driver.findElement(By.id("globalMessage")).getText();
    }

    
    public void register(String username, String email, String mobile, String password, String confirm, String address) {
        openRegistration();
        clearAndType(By.id("reg-username"), username);
        clearAndType(By.id("reg-email"), email);
        clearAndType(By.id("reg-mobile"), mobile);
        clearAndType(By.id("reg-password"), password);
        clearAndType(By.id("reg-confirm"), confirm);
        clearAndType(By.id("reg-address"), address);
        driver.findElement(By.id("btn-register")).click();
    }

    public String getRegistrationMessage() {
        return driver.findElement(By.id("reg-msg")).getText();
    }

    public void login(String username, String password) {
        openLogin();
        clearAndType(By.id("login-username"), username);
        clearAndType(By.id("login-password"), password);
        driver.findElement(By.id("btn-login")).click();
    }

    public String getLoginMessage() {
        return driver.findElement(By.id("login-msg")).getText();
    }

    public String getSessionStatus() {
        return driver.findElement(By.id("sessionStatus")).getText();
    }

    public void searchTrains(String from, String to, String date, String travelClass, String quota) {
        openTrainSearch();
        new Select(driver.findElement(By.id("search-from"))).selectByValue(from);
        new Select(driver.findElement(By.id("search-to"))).selectByValue(to);
        if (date != null) {
            ((JavascriptExecutor) driver).executeScript(
                "document.getElementById('search-date').value = arguments[0];", date);
        }
        new Select(driver.findElement(By.id("search-class"))).selectByValue(travelClass);
        new Select(driver.findElement(By.id("search-quota"))).selectByValue(quota);
        driver.findElement(By.id("btn-search-trains")).click();
    }

    public String getSearchMessage() {
        return driver.findElement(By.id("search-msg")).getText();
    }

    public String getAvailabilityForTrain(String trainNo) {
        return driver.findElement(By.id("avail-" + trainNo)).getText();
    }

    public void clickBookNow(String trainNo) {
        driver.findElement(By.id("book-btn-" + trainNo)).click();
    }

    public void fillFirstPassengerAndProceed(String name, String age, String gender, String berth) {
        List<WebElement> names = driver.findElements(By.cssSelector(".p-name"));
        List<WebElement> ages = driver.findElements(By.cssSelector(".p-age"));
        List<WebElement> genders = driver.findElements(By.cssSelector(".p-gender"));
        List<WebElement> berths = driver.findElements(By.cssSelector(".p-berth"));

        names.get(0).clear();
        names.get(0).sendKeys(name);
        ages.get(0).clear();
        ages.get(0).sendKeys(age);
        new Select(genders.get(0)).selectByVisibleText(gender);
        new Select(berths.get(0)).selectByVisibleText(berth);

        driver.findElement(By.id("btn-proceed-payment")).click();
    }

    public void clickAddPassenger() {
        driver.findElement(By.id("btn-add-passenger")).click();
    }

    public String getBookingMessage() {
        return driver.findElement(By.id("booking-msg")).getText();
    }

    public void payByUpi(String upiId) {
        new Select(driver.findElement(By.id("pay-method"))).selectByValue("UPI");
        clearAndType(By.id("pay-upi"), upiId);
        driver.findElement(By.id("btn-pay-now")).click();
    }

    public void payByCard(String cardNo) {
        new Select(driver.findElement(By.id("pay-method"))).selectByValue("CARD");
        clearAndType(By.id("pay-card"), cardNo);
        driver.findElement(By.id("btn-pay-now")).click();
    }

    public String getPaymentMessage() {
        return driver.findElement(By.id("payment-msg")).getText();
    }

    public String getNoBookingsMessage() {
        return driver.findElement(By.id("no-bookings-msg")).getText();
    }

    public String getBookingStatusByPnr(String pnr) {
        return driver.findElement(By.id("status-pnr-" + pnr)).getText();
    }

    public void cancelTicketByPnr(String pnr) {
        driver.findElement(By.id("cancel-pnr-" + pnr)).click();
    }

    public String getBookingsMessage() {
        return driver.findElement(By.id("bookings-msg")).getText();
    }

    public void checkPnrStatus(String pnr) {
        openPnrStatus();
        clearAndType(By.id("pnr-input"), pnr);
        driver.findElement(By.id("btn-check-pnr")).click();
    }

    public String getPnrErrorMessage() {
        return driver.findElement(By.id("pnr-msg")).getText();
    }

    public String getPnrBadgeStatus() {
        return driver.findElement(By.id("pnr-status-badge")).getText();
    }

    public void updateProfile(String email, String mobile, String address) {
        openProfile();
        clearAndType(By.id("prof-email"), email);
        clearAndType(By.id("prof-mobile"), mobile);
        clearAndType(By.id("prof-address"), address);
        driver.findElement(By.id("btn-save-profile")).click();
    }

    public String getProfileMessage() {
        return driver.findElement(By.id("profile-msg")).getText();
    }

    private void clearAndType(By locator, String value) {
        WebElement el = driver.findElement(locator);
        el.clear();
        el.sendKeys(value);
    }
}

