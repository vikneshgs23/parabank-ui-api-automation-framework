package com.automation.pages;

import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginPage {

    private final WaitUtils wait;

    private final By usernameField = By.cssSelector("#loginPanel input[name='username']");
    private final By passwordField = By.cssSelector("#loginPanel input[name='password']");
    private final By loginButton = By.cssSelector("#loginPanel input[value='Log In']");
    private final By errorMessage = By.cssSelector("p.error");

    public LoginPage(WebDriver driver) {
        this.wait = new WaitUtils(driver);
    }

    public boolean isLoginFormDisplayed() {
        try {
            return wait.waitForVisible(loginButton).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void login(String username, String password) {
        type(usernameField, username);
        type(passwordField, password);
        wait.waitForClickable(loginButton).click();
    }

    public String getErrorMessage() {
        try {
            return wait.waitForVisible(errorMessage).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    private void type(By locator, String value) {
        WebElement el = wait.waitForVisible(locator);
        el.clear();
        el.sendKeys(value);
    }
}