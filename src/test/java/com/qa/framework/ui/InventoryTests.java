package com.qa.framework.ui;

import com.qa.framework.base.BaseUiTest;
import com.qa.framework.pages.InventoryPage;
import com.qa.framework.pages.InventoryPage.SortOption;
import com.qa.framework.utils.Products;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Inventory and sorting")
public class InventoryTests extends BaseUiTest {

    @Test(groups = {"smoke", "regression"}, description = "UI-04 Six products shown with name, price and image")
    @Severity(SeverityLevel.CRITICAL)
    public void sixProductsShownWithNamePriceAndImage() {
        InventoryPage inventory = loginAsStandardUser();

        assertEquals(inventory.productCount(), 6, "Product count");
        assertEquals(inventory.productNames(), new ArrayList<>(Products.CATALOG.keySet()), "Names (default A-Z order)");
        assertEquals(inventory.productPrices(), new ArrayList<>(Products.CATALOG.values()), "Prices");
        assertTrue(inventory.allImagesLoaded(), "Every product image should load");
    }

    @Test(groups = "regression", description = "UI-05 Sort by price, low to high")
    public void sortPriceLowToHigh() {
        List<Double> prices = loginAsStandardUser().sortBy(SortOption.PRICE_LOW_TO_HIGH).productPrices();

        List<Double> expected = new ArrayList<>(prices);
        expected.sort(Comparator.naturalOrder());
        assertEquals(prices, expected);
    }

    @Test(groups = "regression", description = "UI-06 Sort by price, high to low")
    public void sortPriceHighToLow() {
        List<Double> prices = loginAsStandardUser().sortBy(SortOption.PRICE_HIGH_TO_LOW).productPrices();

        List<Double> expected = new ArrayList<>(prices);
        expected.sort(Comparator.reverseOrder());
        assertEquals(prices, expected);
    }

    @Test(groups = "regression", description = "UI-07 Sort by name, Z to A")
    public void sortNameZToA() {
        List<String> names = loginAsStandardUser().sortBy(SortOption.NAME_Z_TO_A).productNames();

        List<String> expected = new ArrayList<>(names);
        expected.sort(Comparator.reverseOrder());
        assertEquals(names, expected);
    }
}
