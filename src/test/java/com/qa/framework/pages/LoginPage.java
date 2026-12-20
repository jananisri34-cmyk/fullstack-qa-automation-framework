package com.qa.framework.pages;

import com.qa.framework.config.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By usernameInput = By.cssSelector("[data-test='username']");
    private final By passwordInput = By.cssSelector("[data-test='password']");
    private final By loginButton = By.cssSelector("[data-test='login-button']");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the login page")
    public LoginPage open() {
        driver.get(ConfigReader.get("ui.baseUrl"));
        visible(loginButton);
        return this;
    }

    @Step("Log in as {username}")
    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    /** Use for negative tests: submits the form and stays on the login page. */
    @Step("Try to log in as '{username}'")
    public LoginPage attemptLogin(String username, String password) {
        submit(username, password);
        return this;
    }

    public String errorText() {
        return text(errorMessage);
    }

    public boolean isLoginButtonDisplayed() {
        return visible(loginButton).isDisplayed();
    }

    private void submit(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
    }
}
