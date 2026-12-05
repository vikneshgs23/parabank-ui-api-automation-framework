package com.automation.pages;

import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class OpenAccountPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By accountType = By.id("type");
    private final By fromAccount = By.id("fromAccountId");
    private final By openButton = By.cssSelector("input[value='Open New Account']");
    private final By newAccountId = By.id("newAccountId");
    private final By result = By.id("openAccountResult");

    public OpenAccountPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open() {
        new NavBar(driver).goToOpenNewAccount();
        wait.waitForVisible(accountType);
        // the "from account" list is filled in by AJAX, so wait for it
        wait.waitUntil(d -> new Select(d.findElement(fromAccount)).getOptions().size() > 0);
    }

    public void selectType(String type) {
        new Select(wait.waitForVisible(accountType)).selectByVisibleText(type);
    }

    public void submit() {
        wait.waitForClickable(openButton).click();
    }

    public boolean isAccountOpened() {
        try {
            return wait.waitForTextPresent(result, "Account Opened");
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getNewAccountId() {
        return wait.waitUntil(d -> {
            String text = d.findElement(newAccountId).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }
}