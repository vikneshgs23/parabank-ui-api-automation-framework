package com.automation.pages;

import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class TransferPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By amount = By.id("amount");
    private final By fromAccount = By.id("fromAccountId");
    private final By toAccount = By.id("toAccountId");
    private final By transferButton = By.cssSelector("input[value='Transfer']");
    private final By rightPanel = By.id("rightPanel");
    private final By errors = By.cssSelector("#showError, span.error, p.error");

    public TransferPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open() {
        new NavBar(driver).goToTransferFunds();
        wait.waitForVisible(amount);
        // both dropdowns are filled in by AJAX
        wait.waitUntil(d -> new Select(d.findElement(fromAccount)).getOptions().size() > 0
                && new Select(d.findElement(toAccount)).getOptions().size() > 0);
    }

    /** Transfers using whichever accounts the dropdowns select by default. */
    public void transfer(String amountValue) {
        enterAmount(amountValue);
        wait.waitForClickable(transferButton).click();
    }

    public void transfer(String amountValue, String fromId, String toId) {
        new Select(wait.waitForVisible(fromAccount)).selectByVisibleText(fromId);
        new Select(wait.waitForVisible(toAccount)).selectByVisibleText(toId);
        transfer(amountValue);
    }

    public boolean isTransferComplete() {
        try {
            return wait.waitForTextPresent(rightPanel, "Transfer Complete");
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getPanelText() {
        return driver.findElement(rightPanel).getText();
    }

    /** Visible error messages; empty list if none appear. */
    public List<String> getErrors() {
        try {
            return wait.waitUntil(d -> {
                List<String> texts = d.findElements(errors).stream()
                        .filter(WebElement::isDisplayed)
                        .map(e -> e.getText().trim())
                        .filter(t -> !t.isEmpty())
                        .collect(Collectors.toList());
                return texts.isEmpty() ? null : texts;
            });
        } catch (TimeoutException e) {
            return Collections.emptyList();
        }
    }

    private void enterAmount(String value) {
        WebElement field = wait.waitForVisible(amount);
        field.clear();
        field.sendKeys(value);
    }
}