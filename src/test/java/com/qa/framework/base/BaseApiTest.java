package com.qa.framework.base;

import com.qa.framework.api.models.Booking;
import com.qa.framework.api.models.BookingResponse;
import com.qa.framework.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * Parent of every API test class.
 * - Checks that the API is awake (free host may sleep) before any test runs
 * - Builds one request spec: base URL, JSON, Allure filter, logs only on failure
 * - Gets the auth token once per class
 * - Remembers every booking a test creates and deletes them in @AfterClass
 */
public abstract class BaseApiTest {

    protected RequestSpecification spec;
    protected String token;
    private final List<Integer> createdBookingIds = new ArrayList<>();

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        RestAssured.baseURI = ConfigReader.get("api.baseUrl");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);

        waitUntilApiIsUp();

        spec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.baseUrl"))
                .setContentType(ContentType.JSON)
                // Restful-Booker answers 418 to RestAssured's default multi-value JSON Accept header
                .setAccept("application/json")
                .addFilter(new AllureRestAssured())
                .build();

        token = createToken(ConfigReader.get("api.username"), ConfigReader.get("api.password"));
    }

    @AfterClass(alwaysRun = true)
    public void cleanUpBookings() {
        for (Integer id : createdBookingIds) {
            given().spec(spec).cookie("token", token).delete("/booking/{id}", id);
        }
        createdBookingIds.clear();
    }

    protected String createToken(String username, String password) {
        return given().spec(spec)
                .body("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .post("/auth")
                .then().statusCode(200)
                .extract().path("token");
    }

    /** Creates a booking, registers it for cleanup and returns the full response. */
    protected BookingResponse createBooking(Booking booking) {
        BookingResponse response = given().spec(spec)
                .body(booking)
                .post("/booking")
                .then().statusCode(200)
                .extract().as(BookingResponse.class);
        createdBookingIds.add(response.getBookingid());
        return response;
    }

    /** Use when a test deletes the booking itself, so cleanup does not try again. */
    protected void forgetBooking(int id) {
        createdBookingIds.remove(Integer.valueOf(id));
    }

    protected Response getBooking(int id) {
        return given().spec(spec).get("/booking/{id}", id);
    }

    protected long maxResponseTimeMs() {
        return Long.parseLong(ConfigReader.get("api.maxResponseTimeMs"));
    }

    /** Pings the API a few times so a sleeping free-tier host does not fail the first test. */
    private void waitUntilApiIsUp() {
        int retries = ConfigReader.getInt("api.healthCheckRetries");
        long delay = Long.parseLong(ConfigReader.get("api.healthCheckDelayMs"));
        for (int attempt = 1; attempt <= retries; attempt++) {
            try {
                int status = given().get("/ping").statusCode();
                if (status == 201 || status == 200) {
                    return;
                }
            } catch (RuntimeException e) {
                System.err.println("Ping attempt " + attempt + " failed: " + e.getMessage());
            }
            sleep(delay);
        }
        throw new SkipException("Restful-Booker is not reachable, skipping API tests");
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
