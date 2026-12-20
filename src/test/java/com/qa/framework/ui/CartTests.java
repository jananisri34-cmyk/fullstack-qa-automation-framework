package com.qa.framework.ui;

import com.qa.framework.base.BaseUiTest;
import com.qa.framework.pages.CartPage;
import com.qa.framework.pages.InventoryPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import java.util.List;

import static com.qa.framework.utils.Products.BACKPACK;
import static com.qa.framework.utils.Products.BIKE_LIGHT;
import static com.qa.framework.utils.Products.BOLT_TSHIRT;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Feature("Cart")
public class CartTests extends BaseUiTest {

    @Test(groups = {"smoke", "regression"}, description = "UI-08 Add one item, badge shows 1")
    @Severity(SeverityLevel.CRITICAL)
    public void addOneItemBadgeShowsOne() {
        InventoryPage inventory = loginAsStandardUser().addToCart(BACKPACK);

        assertEquals(inventory.header().cartCount(), 1);
        assertEquals(inventory.header().openCart().itemNames(), List.of(BACKPACK));
    }

    @Test(groups = "regression", description = "UI-09 Add three, remove one: badge and cart update")
    public void addThreeRemoveOne() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(BACKPACK)
                .addToCart(BIKE_LIGHT)
                .addToCart(BOLT_TSHIRT);
        assertEquals(inventory.header().cartCount(), 3, "Badge after adding 3");

        inventory.removeFromCart(BIKE_LIGHT);
        assertEquals(inventory.header().cartCount(), 2, "Badge after removing 1");

        CartPage cart = inventory.header().openCart();
        assertEquals(cart.itemNames(), List.of(BACKPACK, BOLT_TSHIRT));
    }

    @Test(groups = "regression", description = "UI-10 Cart keeps items after navigation")
    public void cartKeepsItemsAfterNavigation() {
        InventoryPage inventory = loginAsStandardUser().addToCart(BACKPACK).addToCart(BOLT_TSHIRT);

        CartPage cart = inventory.header().openCart();
        InventoryPage back = cart.continueShopping();
        driver().navigate().refresh();
        back.waitUntilLoaded();

        assertEquals(back.header().cartCount(), 2, "Badge after navigating away and refreshing");
        assertEquals(back.header().openCart().itemNames(), List.of(BACKPACK, BOLT_TSHIRT));
    }

    @Test(groups = "regression", description = "UI-15 Reset App State clears the cart")
    @Description("Reset empties the cart and the badge. Note: SauceDemo leaves the 'Remove' buttons "
            + "on the page until a reload (logged as a defect), so the cart is checked after a refresh.")
    public void resetAppStateClearsCart() {
        InventoryPage inventory = loginAsStandardUser().addToCart(BACKPACK).addToCart(BIKE_LIGHT);
        assertEquals(inventory.header().cartCount(), 2);

        inventory.header().resetAppState();
        assertEquals(inventory.header().cartCount(), 0, "Badge should disappear");

        driver().navigate().refresh();
        inventory.waitUntilLoaded();
        assertTrue(inventory.header().openCart().itemNames().isEmpty(), "Cart should be empty");
    }
}
