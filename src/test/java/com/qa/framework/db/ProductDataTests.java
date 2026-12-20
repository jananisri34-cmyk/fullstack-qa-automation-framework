package com.qa.framework.db;

import com.qa.framework.base.BaseDbTest;
import com.qa.framework.base.BaseUiTest;
import com.qa.framework.pages.InventoryPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.testng.Assert.assertEquals;

@Feature("Database: products")
public class ProductDataTests extends BaseUiTest {

    private DbClient db;

    @BeforeClass(alwaysRun = true)
    public void connectToDb() {
        db = BaseDbTest.requireDb();
    }

    @Test(groups = "db", description = "DB-01 Exactly 6 active products")
    public void exactlySixActiveProducts() {
        Object count = db.queryForValue("SELECT COUNT(*) FROM products WHERE active = ?", true);

        assertEquals(((Number) count).intValue(), 6);
    }

    @Test(groups = "db", description = "DB-02 UI vs DB: inventory names and prices match the products table")
    @Description("Reads all 6 products from the SauceDemo page and compares name -> price with the products table.")
    public void uiInventoryMatchesProductsTable() {
        InventoryPage inventory = loginAsStandardUser();
        List<String> names = inventory.productNames();
        List<Double> prices = inventory.productPrices();
        Map<String, BigDecimal> fromUi = new TreeMap<>();
        for (int i = 0; i < names.size(); i++) {
            fromUi.put(names.get(i), BigDecimal.valueOf(prices.get(i)).setScale(2));
        }

        Map<String, BigDecimal> fromDb = new TreeMap<>();
        for (Map<String, Object> row : db.query("SELECT name, price FROM products WHERE active = ? ORDER BY name", true)) {
            fromDb.put((String) row.get("name"), (BigDecimal) row.get("price"));
        }

        assertEquals(fromUi, fromDb, "UI product list vs products table");
    }
}
