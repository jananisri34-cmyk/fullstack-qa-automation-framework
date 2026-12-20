package com.qa.framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step one: first name, last name, postal code. */
public class CheckoutInfoPage extends BasePage {

    private final By firstNameInput = By.cssSelector("[data-test='firstName']");
    private final By lastNameInput = By.cssSelector("[data-test='lastName']");
    private final By postalCodeInput = By.cssSelector("[data-test='postalCode']");
    private final By continueButton = By.cssSelector("[data-test='continue']");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
        waitForUrlContains("checkout-step-one.html");
    }

    @Step("Fill checkout info: {firstName} {lastName}, {postalCode}")
    public CheckoutInfoPage fillInfo(String firstName, String lastName, String postalCode) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(postalCodeInput, postalCode);
        return this;
    }

    @Step("Continue to overview")
    public CheckoutOverviewPage continueToOverview() {
        click(continueButton);
        return new CheckoutOverviewPage(driver);
    }

    /** Use for validation tests: clicks Continue and stays on this page. */
    public CheckoutInfoPage continueExpectingError() {
        click(continueButton);
        return this;
    }

    public String errorText() {
        return text(errorMessage);
    }

    public String lastNameValue() {
        return visible(lastNameInput).getAttribute("value");
    }
}
