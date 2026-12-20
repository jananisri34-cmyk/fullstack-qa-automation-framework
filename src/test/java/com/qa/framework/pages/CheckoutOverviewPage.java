package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

/** Checkout step two: items, item total, tax and total. */
public class CheckoutOverviewPage extends BasePage {

    private final By itemPrices = By.cssSelector("[data-test='inventory-item-price']");
    private final By subtotalLabel = By.cssSelector("[data-test='subtotal-label']");
    private final By taxLabel = By.cssSelector("[data-test='tax-label']");
    private final By totalLabel = By.cssSelector("[data-test='total-label']");
    private final By finishButton = By.cssSelector("[data-test='finish']");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
        waitForUrlContains("checkout-step-two.html");
    }

    public List<Double> itemPrices() {
        return allVisible(itemPrices).stream().map(e -> parseMoney(e.getText())).collect(Collectors.toList());
    }

    public double itemTotal() {
        return parseMoney(text(subtotalLabel));
    }

    public double tax() {
        return parseMoney(text(taxLabel));
    }

    public double total() {
        return parseMoney(text(totalLabel));
    }

    @Step("Finish the order")
    public CheckoutCompletePage finish() {
        click(finishButton);
        return new CheckoutCompletePage(driver);
    }
}
