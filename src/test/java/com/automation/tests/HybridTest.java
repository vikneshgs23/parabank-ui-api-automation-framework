package com.automation.tests;

import com.automation.api.Account;
import com.automation.api.AccountApi;
import com.automation.api.Transaction;
import com.automation.base.BaseTest;
import com.automation.pages.AccountsOverviewPage;
import com.automation.pages.BillPayPage;
import com.automation.pages.RegisterPage;
import com.automation.pages.TransferPage;
import com.automation.utils.PayeeData;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class HybridTest extends BaseTest {

    private final AccountApi api = new AccountApi();
    private AccountsOverviewPage overview;
    private String firstAccountId;

    @BeforeMethod
    public void registerUser() {
        RegisterPage register = new RegisterPage(getDriver());
        register.open();
        register.register(UserData.random());
        Assert.assertTrue(register.isRegistrationSuccessful(), "Setup failed: could not register a test user");

        overview = new AccountsOverviewPage(getDriver());
        overview.open();
        firstAccountId = overview.getBalancesByAccount().keySet().iterator().next();
    }

    @Test(groups = {"smoke", "hybrid"}, description = "Balances shown in the UI match the API")
    public void uiBalancesShouldMatchApi() {
        for (Map.Entry<String, BigDecimal> entry : overview.getBalancesByAccount().entrySet()) {
            Account apiAccount = api.getAccount(entry.getKey());
            Assert.assertEquals(apiAccount.balance().compareTo(entry.getValue()), 0,
                    "UI and API balance differ for account " + entry.getKey());
        }
    }

    @Test(groups = {"hybrid"}, description = "An account created through the API appears in the UI")
    public void apiCreatedAccountShouldAppearInUi() {
        int customerId = api.getAccount(firstAccountId).customerId();
        Account created = api.createAccount(customerId, 1, firstAccountId);
        Assert.assertEquals(created.type(), "SAVINGS", "Account type 1 should create a SAVINGS account");

        overview.open();
        Map<String, BigDecimal> uiBalances = overview.getBalancesByAccount();
        String newId = String.valueOf(created.id());
        Assert.assertTrue(uiBalances.containsKey(newId), "New account " + newId + " should be listed in the UI");

        BigDecimal apiBalance = api.getAccount(newId).balance();
        Assert.assertEquals(uiBalances.get(newId).compareTo(apiBalance), 0,
                "UI balance " + uiBalances.get(newId) + " should match API balance " + apiBalance);
    }

    @Test(groups = {"hybrid"}, description = "A transfer made in the UI is reflected in the API")
    public void uiTransferShouldBeReflectedInApi() {
        int customerId = api.getAccount(firstAccountId).customerId();
        String secondId = String.valueOf(api.createAccount(customerId, 1, firstAccountId).id());

        BigDecimal fromBefore = api.getAccount(firstAccountId).balance();
        BigDecimal toBefore = api.getAccount(secondId).balance();
        BigDecimal amount = new BigDecimal("40.00");

        TransferPage transfer = new TransferPage(getDriver());
        transfer.open();
        transfer.transfer(amount.toPlainString(), firstAccountId, secondId);
        Assert.assertTrue(transfer.isTransferComplete(), "Expected the 'Transfer Complete' confirmation");

        Assert.assertEquals(api.getAccount(firstAccountId).balance().compareTo(fromBefore.subtract(amount)), 0,
                "API should show the source balance reduced by " + amount);
        Assert.assertEquals(api.getAccount(secondId).balance().compareTo(toBefore.add(amount)), 0,
                "API should show the destination balance increased by " + amount);
    }

    @Test(groups = {"hybrid"}, description = "A bill payment made in the UI appears as a transaction in the API")
    public void uiBillPaymentShouldAppearInApiTransactions() {
        PayeeData payee = PayeeData.random();
        BigDecimal amount = new BigDecimal("25.00");

        BillPayPage billPay = new BillPayPage(getDriver());
        billPay.open();
        billPay.pay(payee, amount.toPlainString(), firstAccountId);
        Assert.assertTrue(billPay.isPaymentComplete(), "Expected the 'Bill Payment Complete' confirmation");

        List<Transaction> transactions = api.getTransactions(firstAccountId);
        boolean found = transactions.stream().anyMatch(t ->
                t.amount().compareTo(amount) == 0
                        && t.description() != null
                        && t.description().contains(payee.name()));
        Assert.assertTrue(found, "Expected a " + amount + " transaction for " + payee.name() + ", got: " + transactions);
    }
}