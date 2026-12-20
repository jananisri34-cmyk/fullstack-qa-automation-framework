package com.qa.framework.utils;

import org.testng.annotations.DataProvider;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Central place for TestNG data providers.
 * CSV files live in src/test/resources/testdata and the first row is the header.
 */
public final class TestDataProvider {

    private TestDataProvider() {
    }

    /** username, password, expectedError, description */
    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() {
        return readCsv("testdata/users.csv");
    }

    /** firstName, lastName, postalCode, expectedError */
    @DataProvider(name = "checkoutValidation")
    public static Object[][] checkoutValidation() {
        return new Object[][]{
                {"", "Sharma", "110001", "Error: First Name is required"},
                {"Asha", "", "110001", "Error: Last Name is required"},
                {"Asha", "Sharma", "", "Error: Postal Code is required"},
        };
    }

    public static Object[][] readCsv(String resourcePath) {
        List<Object[]> rows = new ArrayList<>();
        try (InputStream in = TestDataProvider.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found: " + resourcePath);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String header = reader.readLine();
            int columns = header.split(",", -1).length;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                // -1 keeps empty values such as an empty username
                String[] values = line.split(",", -1);
                if (values.length != columns) {
                    throw new IllegalStateException("Bad CSV row in " + resourcePath + ": " + line);
                }
                rows.add(values);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resourcePath, e);
        }
        return rows.toArray(new Object[0][]);
    }
}
