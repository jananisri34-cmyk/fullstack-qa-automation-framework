package com.qa.framework.ui;

import com.qa.framework.base.BaseUiTest;
import com.qa.framework.pages.CheckoutInfoPage;
import com.qa.framework.pages.InventoryPage;
import com.qa.framework.pages.InventoryPage.SortOption;
import com.qa.framework.utils.Products;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import static com.qa.framework.utils.Products.BACKPACK;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Tests that describe CORRECT behaviour for SauceDemo's deliberately buggy users.
 * They are expected to FAIL; each failure is a real defect recorded in docs/defect-log.md.
 * Group "known-defect" is excluded from smoke/regression so CI stays green;
 * run them on purpose with: mvn test -Dsuite=testng-known-defects.xml
 */
@Feature("Known defects (buggy users)")
public class KnownDefectTests extends BaseUiTest {

    @Test(groups = "known-defect", description = "UI-KD-01 problem_user: every product has its own image")
    @Issue("DEF-001")
    public void problemUserProductImagesAreUnique() {
        InventoryPage inventory = openLoginPage().loginAs("problem_user", password());

        List<String> sources = inventory.productImageSources();
        assertEquals(new HashSet<>(sources).size(), sources.size(), "Each product should show a different image");
    }

    @Test(groups = "known-defect", description = "UI-KD-02 problem_user: sort Z to A works")
    @Issue("DEF-002")
    public void problemUserSortNameZToA() {
        List<String> names = openLoginPage().loginAs("problem_user", password())
                .sortBy(SortOption.NAME_Z_TO_A).productNames();

        List<String> expected = new ArrayList<>(names);
        expected.sort(Comparator.reverseOrder());
        assertEquals(names, expected);
    }

    @Test(groups = "known-defect", description = "UI-KD-03 problem_user: Last Name field keeps typed text")
    @Issue("DEF-003")
    public void problemUserCanTypeLastName() {
        CheckoutInfoPage info = openLoginPage().loginAs("problem_user", password())
                .addToCart(BACKPACK)
                .header().openCart()
                .checkout()
                .fillInfo("Asha", "Sharma", "110001");

        assertEquals(info.lastNameValue(), "Sharma");
    }

    @Test(groups = "known-defect", description = "UI-KD-04 error_user: every Add to cart button works")
    @Issue("DEF-004")
    public void errorUserCanAddEveryProduct() {
        InventoryPage inventory = openLoginPage().loginAs("error_user", password());
        for (String product : Products.CATALOG.keySet()) {
            inventory.clickAddToCart(product);
        }
        assertEquals(inventory.header().cartCount(), Products.CATALOG.size(), "All 6 products should be in the cart");
    }

    @Test(groups = "known-defect", description = "UI-KD-05 performance_glitch_user: login within 3 seconds")
    @Issue("DEF-005")
    @Description("Measures the time from clicking Login until the product list is visible.")
    public void performanceGlitchUserLoginIsFast() {
        var login = openLoginPage();
        long start = System.nanoTime();
        login.loginAs("performance_glitch_user", password());
        long millis = (System.nanoTime() - start) / 1_000_000;

        assertTrue(millis < 3000, "Login took " + millis + " ms (limit 3000 ms)");
    }

    @Test(groups = "known-defect", description = "UI-KD-06 visual_user: prices match the catalog")
    @Issue("DEF-006")
    public void visualUserPricesMatchCatalog() {
        InventoryPage inventory = openLoginPage().loginAs("visual_user", password());

        assertEquals(inventory.productPrices(), new ArrayList<>(Products.CATALOG.values()));
    }

    @Test(groups = "known-defect", description = "UI-KD-07 standard_user: Reset App State also resets the buttons")
    @Issue("DEF-007")
    public void resetAppStateResetsButtons() {
        InventoryPage inventory = loginAsStandardUser().addToCart(BACKPACK);
        inventory.header().resetAppState();

        assertFalse(inventory.isRemoveButtonShown(BACKPACK), "Button should go back to 'Add to cart'");
    }
}
