package com.automation.pages;

import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

public class NavBar {

    private final WaitUtils wait;

    private final By logOutLink = By.linkText("Log Out");
    private final By accountsOverviewLink = By.linkText("Accounts Overview");
    private final By openNewAccountLink = By.linkText("Open New Account");
    private final By transferFundsLink = By.linkText("Transfer Funds");
    private final By billPayLink = By.linkText("Bill Pay");
    private final By findTransactionsLink = By.linkText("Find Transactions");

    public NavBar(WebDriver driver) {
        this.wait = new WaitUtils(driver);
    }

    public boolean isLoggedIn() {
        try {
            return wait.waitForVisible(logOutLink).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void logOut() {
        wait.waitForClickable(logOutLink).click();
    }

    public void goToAccountsOverview() {
        wait.waitForClickable(accountsOverviewLink).click();
    }

    public void goToOpenNewAccount() {
        wait.waitForClickable(openNewAccountLink).click();
    }


    public void goToTransferFunds() {
        wait.waitForClickable(transferFundsLink).click();
    }
    public void goToBillPay() {
        wait.waitForClickable(billPayLink).click();
    }

    public void goToFindTransactions() {
        wait.waitForClickable(findTransactionsLink).click();
    }
}