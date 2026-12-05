package com.automation.pages;

import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class AccountsOverviewPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By table = By.id("accountTable");
    private final By accountRows = By.xpath("//table[@id='accountTable']//tr[td/a]");
    private final By totalCell = By.xpath("//table[@id='accountTable']//tr[contains(.,'Total')]/td[2]");

    public AccountsOverviewPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open() {
        new NavBar(driver).goToAccountsOverview();
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        wait.waitForVisible(table);
        wait.waitForAllVisible(accountRows);
    }

    /** Account id -> balance, in the order shown on the page. */
    public Map<String, BigDecimal> getBalancesByAccount() {
        Map<String, BigDecimal> balances = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(accountRows)) {
            String id = row.findElement(By.cssSelector("td a")).getText().trim();
            String balance = row.findElement(By.xpath("./td[2]")).getText();
            balances.put(id, parseMoney(balance));
        }
        return balances;
    }

    public BigDecimal getDisplayedTotal() {
        return parseMoney(wait.waitForVisible(totalCell).getText());
    }

    private BigDecimal parseMoney(String text) {
        return new BigDecimal(text.replaceAll("[^0-9.\\-]", ""));
    }
}