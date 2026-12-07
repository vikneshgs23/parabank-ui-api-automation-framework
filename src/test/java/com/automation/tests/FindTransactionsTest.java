package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AccountsOverviewPage;
import com.automation.pages.BillPayPage;
import com.automation.pages.FindTransactionsPage;
import com.automation.pages.RegisterPage;
import com.automation.utils.PayeeData;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

public class FindTransactionsTest extends BaseTest {

    @BeforeMethod
    public void registerUser() {
        RegisterPage register = new RegisterPage(getDriver());
        register.open();
        register.register(UserData.random());
        Assert.assertTrue(register.isRegistrationSuccessful(), "Setup failed: could not register a test user");
    }

    @Test(groups = {"smoke", "regression"},
            description = "A bill payment can be found by its amount")
    public void billPaymentShouldBeFoundByAmount() {
        AccountsOverviewPage overview = new AccountsOverviewPage(getDriver());
        overview.open();
        String accountId = overview.getBalancesByAccount().keySet().iterator().next();

        PayeeData payee = PayeeData.random();
        BillPayPage billPay = new BillPayPage(getDriver());
        billPay.open();
        billPay.pay(payee, "37.00", accountId);
        Assert.assertTrue(billPay.isPaymentComplete(), "Setup failed: bill payment did not complete");

        FindTransactionsPage find = new FindTransactionsPage(getDriver());
        find.open();
        find.selectAccount(accountId);
        find.findByAmount("37.00");

        List<String> rows = find.getResultRows();
        Assert.assertTrue(rows.stream().anyMatch(r -> r.contains(payee.name())),
                "Expected a transaction for payee " + payee.name() + ", but got rows: " + rows);
    }
}