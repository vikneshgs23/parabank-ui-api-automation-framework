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

public class FindTransactionsPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By accountSelect = By.id("accountId");
    private final By amountField = By.cssSelector("#transactionForm #amount");
    private final By findByAmountButton = By.id("findByAmount");
    private final By resultRows = By.xpath("//table[@id='transactionTable']//tbody//tr");

    public FindTransactionsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open() {
        new NavBar(driver).goToFindTransactions();
        wait.waitForVisible(accountSelect);
        wait.waitUntil(d -> new Select(d.findElement(accountSelect)).getOptions().size() > 0);
    }

    public void selectAccount(String accountId) {
        new Select(wait.waitForVisible(accountSelect)).selectByVisibleText(accountId);
    }

    public void findByAmount(String amount) {
        WebElement field = wait.waitForVisible(amountField);
        field.clear();
        field.sendKeys(amount);
        wait.waitForClickable(findByAmountButton).click();
    }

    /** Text of each result row; empty list when nothing is found. */
    public List<String> getResultRows() {
        try {
            wait.waitForAllVisible(resultRows);
        } catch (TimeoutException e) {
            return Collections.emptyList();
        }
        return driver.findElements(resultRows).stream()
                .map(r -> r.getText().trim())
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }
}