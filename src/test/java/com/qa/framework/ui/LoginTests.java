package com.qa.framework.ui;

import com.qa.framework.base.BaseUiTest;
import com.qa.framework.pages.InventoryPage;
import com.qa.framework.pages.LoginPage;
import com.qa.framework.utils.TestDataProvider;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Feature("Login")
public class LoginTests extends BaseUiTest {

    @Test(groups = {"smoke", "regression"}, description = "UI-01 Valid login lands on inventory")
    @Severity(SeverityLevel.BLOCKER)
    public void validLoginLandsOnInventory() {
        InventoryPage inventory = loginAsStandardUser();

        assertTrue(inventory.currentUrl().endsWith("/inventory.html"), "URL after login");
        assertEquals(inventory.titleText(), "Products");
        assertTrue(inventory.isInventoryDisplayed(), "Product list should be visible");
    }

    @Test(groups = {"smoke", "regression"}, description = "UI-02 Locked-out user sees an error")
    @Severity(SeverityLevel.CRITICAL)
    public void lockedOutUserSeesError() {
        LoginPage login = openLoginPage().attemptLogin(LOCKED_OUT_USER, password());

        assertEquals(login.errorText(), "Epic sadface: Sorry, this user has been locked out.");
        assertFalse(login.currentUrl().contains("inventory"), "Locked user must stay on the login page");
    }

    @Test(groups = "regression", description = "UI-03 Invalid logins show the right error (data-driven)",
            dataProvider = "invalidLogins", dataProviderClass = TestDataProvider.class)
    @Description("Each row of testdata/users.csv is one negative login case")
    public void invalidLoginShowsError(String username, String password, String expectedError, String caseName) {
        LoginPage login = openLoginPage().attemptLogin(username, password);

        assertEquals(login.errorText(), expectedError, "Case: " + caseName);
        assertFalse(login.currentUrl().contains("inventory"), "Case: " + caseName);
    }

    @Test(groups = "regression", description = "UI-14 After logout, Back does not show the inventory")
    @Description("SauceDemo protects /inventory.html on the client side: going Back after logout "
            + "shows the login page with an access error instead of the product list.")
    public void logoutThenBackDoesNotShowInventory() {
        LoginPage login = loginAsStandardUser().header().logout();
        assertTrue(login.isLoginButtonDisplayed(), "Login page after logout");

        driver().navigate().back();

        LoginPage afterBack = new LoginPage(driver());
        assertTrue(afterBack.isLoginButtonDisplayed(), "Login form should still be shown");
        assertEquals(afterBack.errorText(),
                "Epic sadface: You can only access '/inventory.html' when you are logged in.");
        assertFalse(new InventoryPage(driver()).isInventoryDisplayed(), "Inventory must not be visible");
    }
}
