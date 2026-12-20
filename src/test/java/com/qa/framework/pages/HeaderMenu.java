package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Header shared by all logged-in pages: cart icon, badge and the burger menu.
 */
public class HeaderMenu extends BasePage {

    private final By cartLink = By.cssSelector("[data-test='shopping-cart-link']");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By resetLink = By.id("reset_sidebar_link");
    private final By closeMenuButton = By.id("react-burger-cross-btn");

    public HeaderMenu(WebDriver driver) {
        super(driver);
    }

    /** Number shown on the cart badge, 0 when the badge is hidden. */
    public int cartCount() {
        if (!isPresent(cartBadge)) {
            return 0;
        }
        return Integer.parseInt(driver.findElement(cartBadge).getText().trim());
    }

    @Step("Open the cart")
    public CartPage openCart() {
        click(cartLink);
        return new CartPage(driver);
    }

    @Step("Log out from the menu")
    public LoginPage logout() {
        openMenu();
        click(logoutLink);
        return new LoginPage(driver);
    }

    @Step("Reset app state from the menu")
    public void resetAppState() {
        openMenu();
        click(resetLink);
        click(closeMenuButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(resetLink));
    }

    private void openMenu() {
        click(menuButton);
        // menu slides in with an animation
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink));
    }
}
