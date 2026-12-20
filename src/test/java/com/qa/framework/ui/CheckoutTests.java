package com.qa.framework.ui;

import com.qa.framework.base.BaseUiTest;
import com.qa.framework.pages.CheckoutCompletePage;
import com.qa.framework.pages.CheckoutInfoPage;
import com.qa.framework.pages.CheckoutOverviewPage;
import com.qa.framework.utils.Products;
import com.qa.framework.utils.TestDataProvider;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static com.qa.framework.utils.Products.BACKPACK;
import static com.qa.framework.utils.Products.FLEECE_JACKET;
import static com.qa.framework.utils.Products.ONESIE;
import static org.testng.Assert.assertEquals;

@Feature("Checkout")
public class CheckoutTests extends BaseUiTest {

    private static final double CENT = 0.001;

    @Test(groups = {"smoke", "regression"}, description = "UI-11 Checkout happy path")
    @Severity(SeverityLevel.BLOCKER)
    public void checkoutHappyPath() {
        CheckoutCompletePage complete = loginAsStandardUser()
                .addToCart(BACKPACK)
                .header().openCart()
                .checkout()
                .fillInfo("Asha", "Sharma", "110001")
                .continueToOverview()
                .finish();

        assertEquals(complete.headerText(), "Thank you for your order!");
        assertEquals(complete.header().cartCount(), 0, "Cart should be empty after the order");
    }

    @Test(groups = "regression", description = "UI-12 Checkout field validation errors",
            dataProvider = "checkoutValidation", dataProviderClass = TestDataProvider.class)
    public void checkoutFieldValidation(String firstName, String lastName, String postalCode, String expectedError) {
        CheckoutInfoPage info = loginAsStandardUser()
                .addToCart(BACKPACK)
                .header().openCart()
                .checkout()
                .fillInfo(firstName, lastName, postalCode)
                .continueExpectingError();

        assertEquals(info.errorText(), expectedError);
    }

    @Test(groups = "regression", description = "UI-13 Item total + tax = total")
    public void itemTotalPlusTaxEqualsTotal() {
        CheckoutOverviewPage overview = loginAsStandardUser()
                .addToCart(BACKPACK)
                .addToCart(FLEECE_JACKET)
                .addToCart(ONESIE)
                .header().openCart()
                .checkout()
                .fillInfo("Asha", "Sharma", "110001")
                .continueToOverview();

        double expectedItemTotal = Products.CATALOG.get(BACKPACK)
                + Products.CATALOG.get(FLEECE_JACKET)
                + Products.CATALOG.get(ONESIE);
        double sumOfLines = overview.itemPrices().stream().mapToDouble(Double::doubleValue).sum();
        double expectedTax = Math.round(expectedItemTotal * Products.TAX_RATE * 100) / 100.0;

        assertEquals(sumOfLines, expectedItemTotal, CENT, "Sum of line prices");
        assertEquals(overview.itemTotal(), expectedItemTotal, CENT, "Item total");
        assertEquals(overview.tax(), expectedTax, CENT, "Tax is 8% of item total");
        assertEquals(overview.total(), overview.itemTotal() + overview.tax(), CENT, "Total = item total + tax");
    }
}
