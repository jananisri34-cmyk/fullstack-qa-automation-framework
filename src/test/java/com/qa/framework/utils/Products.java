package com.qa.framework.utils;

import java.util.LinkedHashMap;
import java.util.Map;

/** The six SauceDemo products and their prices, used as expected data. */
public final class Products {

    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    public static final String BOLT_TSHIRT = "Sauce Labs Bolt T-Shirt";
    public static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
    public static final String ONESIE = "Sauce Labs Onesie";
    public static final String RED_TSHIRT = "Test.allTheThings() T-Shirt (Red)";

    /** name -> price, in SauceDemo's default (A to Z) order */
    public static final Map<String, Double> CATALOG = new LinkedHashMap<>();

    static {
        CATALOG.put(BACKPACK, 29.99);
        CATALOG.put(BIKE_LIGHT, 9.99);
        CATALOG.put(BOLT_TSHIRT, 15.99);
        CATALOG.put(FLEECE_JACKET, 49.99);
        CATALOG.put(ONESIE, 7.99);
        CATALOG.put(RED_TSHIRT, 15.99);
    }

    /** SauceDemo charges 8% tax on the item total. */
    public static final double TAX_RATE = 0.08;

    private Products() {
    }
}
