package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class CartPage extends BasePage {

    private final By cartList = By.cssSelector("[data-test='cart-list']");
    private final By cartItemNames = By.cssSelector("[data-test='cart-list'] [data-test='inventory-item-name']");
    private final By checkoutButton = By.cssSelector("[data-test='checkout']");
    private final By continueShoppingButton = By.cssSelector("[data-test='continue-shopping']");

    public CartPage(WebDriver driver) {
        super(driver);
        waitForUrlContains("cart.html");
        visible(cartList);
    }

    public HeaderMenu header() {
        return new HeaderMenu(driver);
    }

    public List<String> itemNames() {
        // An empty cart is valid, so do not wait for items to appear
        List<WebElement> items = driver.findElements(cartItemNames);
        return items.stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    @Step("Remove '{productName}' on the cart page")
    public CartPage removeItem(String productName) {
        click(By.cssSelector("[data-test='remove-" + InventoryPage.slug(productName) + "']"));
        return this;
    }

    @Step("Continue shopping")
    public InventoryPage continueShopping() {
        click(continueShoppingButton);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    @Step("Go to checkout")
    public CheckoutInfoPage checkout() {
        click(checkoutButton);
        return new CheckoutInfoPage(driver);
    }
}
