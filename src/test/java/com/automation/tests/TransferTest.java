package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AccountsOverviewPage;
import com.automation.pages.OpenAccountPage;
import com.automation.pages.RegisterPage;
import com.automation.pages.TransferPage;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class TransferTest extends BaseTest {

    @BeforeMethod
    public void registerUser() {
        RegisterPage register = new RegisterPage(getDriver());
        register.open();
        register.register(UserData.random());
        Assert.assertTrue(register.isRegistrationSuccessful(), "Setup failed: could not register a test user");
    }

    @Test(groups = {"smoke", "regression"},
            description = "Transfer between own accounts moves the money and keeps the total unchanged")
    public void transferBetweenOwnAccountsShouldUpdateBalances() {
        AccountsOverviewPage overview = new AccountsOverviewPage(getDriver());
        overview.open();
        String fromId = overview.getBalancesByAccount().keySet().iterator().next();

        OpenAccountPage openAccount = new OpenAccountPage(getDriver());
        openAccount.open();
        openAccount.selectType("SAVINGS");
        openAccount.submit();
        Assert.assertTrue(openAccount.isAccountOpened(), "Setup failed: second account was not opened");
        String toId = openAccount.getNewAccountId();

        overview.open();
        Map<String, BigDecimal> before = overview.getBalancesByAccount();
        BigDecimal fromBefore = before.get(fromId);
        BigDecimal toBefore = before.get(toId);
        BigDecimal totalBefore = overview.getDisplayedTotal();

        BigDecimal amount = new BigDecimal("50.00");
        TransferPage transfer = new TransferPage(getDriver());
        transfer.open();
        transfer.transfer(amount.toPlainString(), fromId, toId);
        Assert.assertTrue(transfer.isTransferComplete(), "Expected the 'Transfer Complete' confirmation");

        overview.open();
        Map<String, BigDecimal> after = overview.getBalancesByAccount();
        Assert.assertEquals(after.get(fromId).compareTo(fromBefore.subtract(amount)), 0,
                "Source balance should drop by " + amount);
        Assert.assertEquals(after.get(toId).compareTo(toBefore.add(amount)), 0,
                "Destination balance should rise by " + amount);
        Assert.assertEquals(overview.getDisplayedTotal().compareTo(totalBefore), 0,
                "Total across accounts should not change");
    }

    @DataProvider(name = "invalidAmounts")
    public Object[][] invalidAmounts() {
        return new Object[][]{
                {""},
                {"abc"}
        };
    }

    @Test(groups = {"regression"}, dataProvider = "invalidAmounts",
            description = "Empty and non-numeric amounts are rejected")
    public void invalidAmountShouldShowError(String amount) {
        TransferPage transfer = new TransferPage(getDriver());
        transfer.open();
        transfer.transfer(amount);

        List<String> errors = transfer.getErrors();
        Assert.assertFalse(errors.isEmpty(), "Expected an error for amount '" + amount + "'");
        Assert.assertFalse(transfer.getPanelText().contains("Transfer Complete"),
                "Transfer must not complete for amount '" + amount + "'");
    }
}