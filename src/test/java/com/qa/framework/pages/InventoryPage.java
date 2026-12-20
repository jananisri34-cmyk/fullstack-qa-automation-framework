package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

public class InventoryPage extends BasePage {

    private final By title = By.cssSelector("[data-test='title']");
    private final By inventoryList = By.cssSelector("[data-test='inventory-list']");
    private final By itemCards = By.cssSelector("[data-test='inventory-item']");
    private final By itemNames = By.cssSelector("[data-test='inventory-item-name']");
    private final By itemPrices = By.cssSelector("[data-test='inventory-item-price']");
    private final By itemImages = By.cssSelector(".inventory_item_img img");
    private final By sortDropdown = By.cssSelector("[data-test='product-sort-container']");

    private final HeaderMenu header;

    public InventoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderMenu(driver);
    }

    public InventoryPage waitUntilLoaded() {
        waitForUrlContains("inventory.html");
        visible(inventoryList);
        return this;
    }

    public HeaderMenu header() {
        return header;
    }

    public String titleText() {
        return text(title);
    }

    public boolean isInventoryDisplayed() {
        return isPresent(inventoryList) && driver.findElement(inventoryList).isDisplayed();
    }

    public int productCount() {
        return allVisible(itemCards).size();
    }

    public List<String> productNames() {
        return allVisible(itemNames).stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    public List<Double> productPrices() {
        return allVisible(itemPrices).stream().map(e -> parseMoney(e.getText())).collect(Collectors.toList());
    }

    public List<String> productImageSources() {
        return allVisible(itemImages).stream().map(e -> e.getAttribute("src")).collect(Collectors.toList());
    }

    public boolean allImagesLoaded() {
        return allVisible(itemImages).stream().allMatch(this::isImageLoaded);
    }

    /** value: az, za, lohi, hilo */
    @Step("Sort products by '{option}'")
    public InventoryPage sortBy(SortOption option) {
        new Select(visible(sortDropdown)).selectByValue(option.value);
        return this;
    }

    @Step("Add '{productName}' to the cart")
    public InventoryPage addToCart(String productName) {
        click(By.cssSelector("[data-test='add-to-cart-" + slug(productName) + "']"));
        wait.until(ExpectedConditions.presenceOfElementLocated(removeButton(productName)));
        return this;
    }

    /** Clicks Add without waiting for the button to change. Used for buggy-user tests. */
    public InventoryPage clickAddToCart(String productName) {
        click(By.cssSelector("[data-test='add-to-cart-" + slug(productName) + "']"));
        return this;
    }

    @Step("Remove '{productName}' from the cart")
    public InventoryPage removeFromCart(String productName) {
        click(removeButton(productName));
        return this;
    }

    public boolean isRemoveButtonShown(String productName) {
        return isPresent(removeButton(productName));
    }

    private By removeButton(String productName) {
        return By.cssSelector("[data-test='remove-" + slug(productName) + "']");
    }

    private boolean isImageLoaded(WebElement img) {
        Object ok = ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return arguments[0].complete && arguments[0].naturalWidth > 0;", img);
        return Boolean.TRUE.equals(ok);
    }

    /** "Sauce Labs Backpack" -> "sauce-labs-backpack" (matches SauceDemo's data-test ids) */
    static String slug(String productName) {
        return productName.toLowerCase().replace(" ", "-");
    }

    public enum SortOption {
        NAME_A_TO_Z("az"), NAME_Z_TO_A("za"), PRICE_LOW_TO_HIGH("lohi"), PRICE_HIGH_TO_LOW("hilo");

        private final String value;

        SortOption(String value) {
            this.value = value;
        }
    }
}
