package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.LoginPage;
import com.automation.pages.NavBar;
import com.automation.pages.RegisterPage;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private UserData user;

    @BeforeMethod
    public void createUserAndLogOut() {
        user = UserData.random();
        RegisterPage register = new RegisterPage(getDriver());
        register.open();
        register.register(user);
        Assert.assertTrue(register.isRegistrationSuccessful(), "Setup failed: could not register a test user");
        new NavBar(getDriver()).logOut();
    }

    @Test(groups = {"smoke", "regression"}, description = "Valid credentials log the user in")
    public void validLoginShouldSucceed() {
        LoginPage login = new LoginPage(getDriver());
        Assert.assertTrue(login.isLoginFormDisplayed(), "Login form should be visible after logout");
        login.login(user.username, user.password);
        Assert.assertTrue(new NavBar(getDriver()).isLoggedIn(), "Log Out link should be visible after login");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("overview"),
                "User should land on the accounts overview page");
    }

    @Test(groups = {"regression"}, description = "Wrong password is rejected")
    public void wrongPasswordShouldShowError() {
        LoginPage login = new LoginPage(getDriver());
        login.login(user.username, "WrongPass123!");
        Assert.assertFalse(login.getErrorMessage().isEmpty(), "Expected an error message for a wrong password");
        Assert.assertFalse(new NavBar(getDriver()).isLoggedIn(), "User must not be logged in");
    }

    @Test(groups = {"regression"}, description = "Empty credentials are rejected")
    public void emptyCredentialsShouldShowError() {
        LoginPage login = new LoginPage(getDriver());
        login.login("", "");
        Assert.assertFalse(login.getErrorMessage().isEmpty(), "Expected an error message for empty credentials");
        Assert.assertFalse(new NavBar(getDriver()).isLoggedIn(), "User must not be logged in");
    }

    @Test(groups = {"regression"}, description = "Logging out returns to the login form")
    public void logoutShouldReturnToLoginForm() {
        LoginPage login = new LoginPage(getDriver());
        login.login(user.username, user.password);
        NavBar nav = new NavBar(getDriver());
        Assert.assertTrue(nav.isLoggedIn(), "Precondition: user should be logged in");
        nav.logOut();
        Assert.assertTrue(login.isLoginFormDisplayed(), "Login form should be visible after logging out");
    }
}