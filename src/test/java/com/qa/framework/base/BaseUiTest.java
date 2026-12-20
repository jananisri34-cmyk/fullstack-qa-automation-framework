package com.qa.framework.base;

import com.qa.framework.config.ConfigReader;
import com.qa.framework.listeners.ScreenshotListener;
import com.qa.framework.pages.InventoryPage;
import com.qa.framework.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/**
 * Parent of every UI test class.
 * A fresh browser is opened before each test and closed after it,
 * so tests never depend on each other's state.
 */
@Listeners(ScreenshotListener.class)
public abstract class BaseUiTest {

    protected static final String STANDARD_USER = "standard_user";
    protected static final String LOCKED_OUT_USER = "locked_out_user";

    @BeforeMethod(alwaysRun = true)
    public void setUpBrowser() {
        DriverManager.startDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser() {
        DriverManager.quitDriver();
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    protected String password() {
        return ConfigReader.get("ui.password");
    }

    protected LoginPage openLoginPage() {
        return new LoginPage(driver()).open();
    }

    /** Shortcut used by most tests: log in as standard_user and land on the inventory page. */
    protected InventoryPage loginAsStandardUser() {
        return openLoginPage().loginAs(STANDARD_USER, password());
    }
}
