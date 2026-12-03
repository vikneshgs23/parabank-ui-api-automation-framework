package com.automation.pages;

import com.automation.utils.UserData;
import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class RegisterPage {

    private final WaitUtils wait;

    private final By registerLink = By.linkText("Register");
    private final By firstName = By.id("customer.firstName");
    private final By lastName = By.id("customer.lastName");
    private final By address = By.id("customer.address.street");
    private final By city = By.id("customer.address.city");
    private final By state = By.id("customer.address.state");
    private final By zipCode = By.id("customer.address.zipCode");
    private final By phone = By.id("customer.phoneNumber");
    private final By ssn = By.id("customer.ssn");
    private final By username = By.id("customer.username");
    private final By password = By.id("customer.password");
    private final By confirmPassword = By.id("repeatedPassword");
    private final By registerButton = By.cssSelector("input[value='Register']");
    private final By fieldErrors = By.cssSelector("span.error");
    private final By rightPanel = By.id("rightPanel");

    public RegisterPage(WebDriver driver) {
        this.wait = new WaitUtils(driver);
    }

    public void open() {
        wait.waitForClickable(registerLink).click();
        wait.waitForVisible(firstName);
    }

    public void fillForm(UserData u) {
        type(firstName, u.firstName);
        type(lastName, u.lastName);
        type(address, u.address);
        type(city, u.city);
        type(state, u.state);
        type(zipCode, u.zipCode);
        type(phone, u.phone);
        type(ssn, u.ssn);
        type(username, u.username);
        type(password, u.password);
        type(confirmPassword, u.password);
    }

    public void setConfirmPassword(String value) {
        type(confirmPassword, value);
    }

    public void submit() {
        wait.waitForClickable(registerButton).click();
    }

    public void register(UserData u) {
        fillForm(u);
        submit();
    }

    public boolean isRegistrationSuccessful() {
        try {
            return wait.waitForTextPresent(rightPanel, "Your account was created successfully");
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> getErrorMessages() {
        return wait.waitForAllVisible(fieldErrors).stream()
                .map(WebElement::getText)
                .filter(t -> !t.isBlank())
                .collect(Collectors.toList());
    }

    private void type(By locator, String value) {
        WebElement el = wait.waitForVisible(locator);
        el.clear();
        el.sendKeys(value);
    }
}