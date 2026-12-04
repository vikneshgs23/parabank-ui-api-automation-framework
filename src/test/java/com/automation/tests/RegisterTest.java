package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.NavBar;
import com.automation.pages.RegisterPage;
import com.automation.utils.UserData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class RegisterTest extends BaseTest {

    @Test(groups = {"smoke", "regression"},
            description = "Register with valid data shows the success message")
    public void registerWithValidDataShouldSucceed() {
        RegisterPage page = new RegisterPage(getDriver());
        page.open();
        page.register(UserData.random());
        Assert.assertTrue(page.isRegistrationSuccessful(),
                "Expected the account-created message after registering");
    }

    @Test(groups = {"regression"},
            description = "Submitting an empty form shows required-field errors")
    public void emptyFormShouldShowRequiredFieldErrors() {
        RegisterPage page = new RegisterPage(getDriver());
        page.open();
        page.submit();
        List<String> errors = page.getErrorMessages();
        Assert.assertFalse(errors.isEmpty(), "Expected validation errors for the empty form");
        Assert.assertFalse(page.isRegistrationSuccessful(), "Registration must not succeed with empty data");
    }

    @Test(groups = {"regression"},
            description = "Mismatched password and confirm password is rejected")
    public void mismatchedPasswordsShouldShowError() {
        RegisterPage page = new RegisterPage(getDriver());
        page.open();
        page.fillForm(UserData.random());
        page.setConfirmPassword("DifferentPass999!");
        page.submit();
        List<String> errors = page.getErrorMessages();
        Assert.assertTrue(errors.stream().anyMatch(e -> e.toLowerCase().contains("match")),
                "Expected a password mismatch error, but got: " + errors);
    }
    @Test(groups = {"regression"},
            description = "Registering with an existing username is rejected")
    public void duplicateUsernameShouldShowError() {
        UserData user = UserData.random();

        RegisterPage page = new RegisterPage(getDriver());
        page.open();
        page.register(user);
        Assert.assertTrue(page.isRegistrationSuccessful(), "Precondition: first registration should succeed");
        new NavBar(getDriver()).logOut();

        page.open();
        page.register(user);
        List<String> errors = page.getErrorMessages();
        Assert.assertTrue(errors.stream().anyMatch(e -> e.toLowerCase().contains("exist")),
                "Expected a duplicate username error, but got: " + errors);
    }
}