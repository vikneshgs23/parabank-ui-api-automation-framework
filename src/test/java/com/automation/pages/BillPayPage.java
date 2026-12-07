package com.automation.pages;

import com.automation.utils.PayeeData;
import com.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class BillPayPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    private final By payeeName = By.name("payee.name");
    private final By address = By.name("payee.address.street");
    private final By city = By.name("payee.address.city");
    private final By state = By.name("payee.address.state");
    private final By zipCode = By.name("payee.address.zipCode");
    private final By phone = By.name("payee.phoneNumber");
    private final By accountNumber = By.name("payee.accountNumber");
    private final By verifyAccount = By.name("verifyAccount");
    private final By amount = By.name("amount");
    private final By fromAccount = By.name("fromAccountId");
    private final By sendButton = By.cssSelector("input[value='Send Payment']");
    private final By result = By.id("billpayResult");
    private final By errors = By.cssSelector("span.error");

    public BillPayPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void open() {
        new NavBar(driver).goToBillPay();
        wait.waitForVisible(payeeName);
        wait.waitUntil(d -> new Select(d.findElement(fromAccount)).getOptions().size() > 0);
    }

    public void fillPayee(PayeeData p) {
        type(payeeName, p.name());
        type(address, p.address());
        type(city, p.city());
        type(state, p.state());
        type(zipCode, p.zipCode());
        type(phone, p.phone());
        type(accountNumber, p.accountNumber());
        type(verifyAccount, p.accountNumber());
    }

    public void setVerifyAccount(String value) {
        type(verifyAccount, value);
    }

    public void setAmount(String value) {
        type(amount, value);
    }

    public void selectFromAccount(String accountId) {
        new Select(wait.waitForVisible(fromAccount)).selectByVisibleText(accountId);
    }

    public void send() {
        wait.waitForClickable(sendButton).click();
    }

    public void pay(PayeeData payee, String amountValue, String fromAccountId) {
        fillPayee(payee);
        setAmount(amountValue);
        selectFromAccount(fromAccountId);
        send();
    }

    public boolean isPaymentComplete() {
        try {
            return wait.waitForTextPresent(result, "Bill Payment Complete");
        } catch (TimeoutException e) {
            return false;
        }
    }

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

    private void type(By locator, String value) {
        WebElement el = wait.waitForVisible(locator);
        el.clear();
        el.sendKeys(value);
    }
}