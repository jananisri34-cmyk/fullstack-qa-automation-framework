package com.qa.framework.db;

import com.qa.framework.base.BaseDbTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

@Feature("Database: data quality")
public class DataQualityTests extends BaseDbTest {

    private Map<String, String> checks;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "connectToDb")
    public void loadChecks() {
        checks = DbClient.loadNamedQueries(Paths.get("sql", "04_data_quality_checks.sql"));
    }

    /** check name -> order ids it must find (the defects planted in 02_seed.sql) */
    @DataProvider(name = "dataQualityChecks")
    public Object[][] dataQualityChecks() {
        return new Object[][]{
                {"total_mismatch", List.of(5)},
                // order 11 shows up too: its wrong unit price makes the line sum differ from item_total
                {"item_total_mismatch", List.of(8, 11)},
                {"unit_price_mismatch", List.of(11)},
                {"locked_user_orders", List.of(16)},
                {"orders_without_items", List.of(18)},
                {"duplicate_orders", List.of(14)},
        };
    }

    @Test(groups = "db", dataProvider = "dataQualityChecks",
            description = "DB-04 Each data-quality query finds the expected seeded defects")
    @Description("Runs each query from sql/04_data_quality_checks.sql and checks it returns exactly the planted bad rows.")
    public void dataQualityCheckFindsSeededDefects(String checkName, List<Integer> expectedOrderIds) {
        String sql = checks.get(checkName);
        assertNotNull(sql, "Query '" + checkName + "' not found in the SQL file");

        List<Integer> found = db.query(sql).stream()
                .map(row -> ((Number) row.get("order_id")).intValue())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        assertEquals(found, expectedOrderIds, checkName);
    }

    @Test(groups = "db", description = "DB-05 Every order item has a matching order")
    public void everyOrderItemHasAnOrder() {
        List<Map<String, Object>> orphans = db.query(
                "SELECT oi.id, oi.order_id FROM order_items oi "
                        + "LEFT JOIN orders o ON o.id = oi.order_id WHERE o.id IS NULL");

        assertTrue(orphans.isEmpty(), "Order items without an order: " + orphans);
    }
}
