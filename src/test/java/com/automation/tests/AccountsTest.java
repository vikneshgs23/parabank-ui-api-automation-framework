package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AccountsOverviewPage;
import com.automation.pages.OpenAccountPage;
import com.automation.pages.RegisterPage;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Map;

public class AccountsTest extends BaseTest {

    @BeforeMethod
    public void registerUser() {
        RegisterPage register = new RegisterPage(getDriver());
        register.open();
        register.register(UserData.random());
        Assert.assertTrue(register.isRegistrationSuccessful(), "Setup failed: could not register a test user");
    }

    @Test(groups = {"smoke", "regression"}, description = "A new checking account appears in the overview")
    public void openCheckingAccountShouldAppearInOverview() {
        openAccountAndVerify("CHECKING");
    }

    @Test(groups = {"regression"}, description = "A new savings account appears in the overview")
    public void openSavingsAccountShouldAppearInOverview() {
        openAccountAndVerify("SAVINGS");
    }

    @Test(groups = {"regression"}, description = "The displayed total equals the sum of all account balances")
    public void overviewTotalShouldEqualSumOfBalances() {
        AccountsOverviewPage overview = new AccountsOverviewPage(getDriver());
        overview.open();

        BigDecimal sum = overview.getBalancesByAccount().values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Assert.assertEquals(overview.getDisplayedTotal().compareTo(sum), 0,
                "Displayed total " + overview.getDisplayedTotal() + " should equal the sum " + sum);
    }

    private void openAccountAndVerify(String type) {
        AccountsOverviewPage overview = new AccountsOverviewPage(getDriver());
        overview.open();
        Map<String, BigDecimal> before = overview.getBalancesByAccount();
        BigDecimal totalBefore = overview.getDisplayedTotal();

        OpenAccountPage openAccount = new OpenAccountPage(getDriver());
        openAccount.open();
        openAccount.selectType(type);
        openAccount.submit();
        Assert.assertTrue(openAccount.isAccountOpened(), "Expected the 'Account Opened' confirmation");
        String newId = openAccount.getNewAccountId();

        overview.open();
        Map<String, BigDecimal> after = overview.getBalancesByAccount();
        Assert.assertTrue(after.containsKey(newId), "New account " + newId + " should be listed in the overview");
        Assert.assertEquals(after.size(), before.size() + 1, "Exactly one account should have been added");
        Assert.assertEquals(overview.getDisplayedTotal().compareTo(totalBefore), 0,
                "Opening an account moves money between accounts, so the total should not change");
    }
}