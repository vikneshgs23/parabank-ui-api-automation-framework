package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AccountsOverviewPage;
import com.automation.pages.BillPayPage;
import com.automation.pages.RegisterPage;
import com.automation.utils.PayeeData;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

public class BillPayTest extends BaseTest {

    @BeforeMethod
    public void registerUser() {
        RegisterPage register = new RegisterPage(getDriver());
        register.open();
        register.register(UserData.random());
        Assert.assertTrue(register.isRegistrationSuccessful(), "Setup failed: could not register a test user");
    }

    @Test(groups = {"smoke", "regression"},
            description = "A valid bill payment completes and reduces the account balance")
    public void validBillPaymentShouldReduceBalance() {
        AccountsOverviewPage overview = new AccountsOverviewPage(getDriver());
        overview.open();
        String fromId = overview.getBalancesByAccount().keySet().iterator().next();
        BigDecimal balanceBefore = overview.getBalancesByAccount().get(fromId);

        BigDecimal amount = new BigDecimal("25.00");
        BillPayPage billPay = new BillPayPage(getDriver());
        billPay.open();
        billPay.pay(PayeeData.random(), amount.toPlainString(), fromId);
        Assert.assertTrue(billPay.isPaymentComplete(), "Expected the 'Bill Payment Complete' confirmation");

        overview.open();
        BigDecimal balanceAfter = overview.getBalancesByAccount().get(fromId);
        Assert.assertEquals(balanceAfter.compareTo(balanceBefore.subtract(amount)), 0,
                "Balance should drop by " + amount + " (before " + balanceBefore + ", after " + balanceAfter + ")");
    }

    @Test(groups = {"regression"}, description = "Submitting an empty bill pay form shows errors")
    public void emptyFormShouldShowErrors() {
        BillPayPage billPay = new BillPayPage(getDriver());
        billPay.open();
        billPay.send();
        List<String> errors = billPay.getErrors();
        Assert.assertFalse(errors.isEmpty(), "Expected validation errors for the empty form");
        Assert.assertFalse(billPay.isPaymentComplete(), "Payment must not complete with empty data");
    }

    @Test(groups = {"regression"}, description = "Mismatched verify account number is rejected")
    public void mismatchedAccountNumbersShouldShowError() {
        BillPayPage billPay = new BillPayPage(getDriver());
        billPay.open();
        billPay.fillPayee(PayeeData.random());
        billPay.setVerifyAccount("99999999");
        billPay.setAmount("10.00");
        billPay.send();
        List<String> errors = billPay.getErrors();
        Assert.assertTrue(errors.stream().anyMatch(e -> e.toLowerCase().contains("match")),
                "Expected an account number mismatch error, but got: " + errors);
        Assert.assertFalse(billPay.isPaymentComplete(), "Payment must not complete when account numbers differ");
    }
}