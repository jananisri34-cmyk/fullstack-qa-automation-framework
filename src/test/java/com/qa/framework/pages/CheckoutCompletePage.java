package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private final By completeHeader = By.cssSelector("[data-test='complete-header']");
    private final By backHomeButton = By.cssSelector("[data-test='back-to-products']");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
        waitForUrlContains("checkout-complete.html");
    }

    public String headerText() {
        return text(completeHeader);
    }

    public HeaderMenu header() {
        return new HeaderMenu(driver);
    }

    @Step("Back to products")
    public InventoryPage backHome() {
        click(backHomeButton);
        return new InventoryPage(driver).waitUntilLoaded();
    }
}
