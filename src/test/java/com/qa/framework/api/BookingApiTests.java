package com.qa.framework.api;

import com.qa.framework.api.models.Booking;
import com.qa.framework.api.models.BookingDates;
import com.qa.framework.api.models.BookingResponse;
import com.qa.framework.base.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * CRUD tests for /booking. Every test creates its own booking (no fixed IDs),
 * and BaseApiTest deletes them after the class.
 */
@Feature("API: bookings")
public class BookingApiTests extends BaseApiTest {

    @Test(groups = {"api", "smoke"}, description = "API-04 Create booking: response equals request")
    public void createBookingResponseEqualsRequest() {
        Booking request = Booking.sample();

        BookingResponse response = createBooking(request);

        assertTrue(response.getBookingid() > 0, "A new booking id is returned");
        assertEquals(response.getBooking(), request);
    }

    @Test(groups = "api", description = "API-05 Get by ID returns the same data")
    public void getByIdReturnsSameData() {
        Booking request = Booking.sample();
        int id = createBooking(request).getBookingid();

        Booking fetched = getBooking(id).then().statusCode(200).extract().as(Booking.class);

        assertEquals(fetched, request);
    }

    @Test(groups = "api", description = "API-06 Booking JSON matches the schema")
    public void bookingMatchesJsonSchema() {
        int id = createBooking(Booking.sample()).getBookingid();

        getBooking(id).then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
    }

    @Test(groups = "api", description = "API-07 Full update with token")
    public void updateWithToken() {
        int id = createBooking(Booking.sample()).getBookingid();
        Booking updated = new Booking("Ravi", "Kumar", 420, false,
                new BookingDates("2027-02-01", "2027-02-03"), "Late checkout");

        Booking body = given().spec(spec).cookie("token", token)
                .body(updated)
                .put("/booking/{id}", id)
                .then().statusCode(200)
                .extract().as(Booking.class);

        assertEquals(body, updated, "PUT response");
        assertEquals(getBooking(id).as(Booking.class), updated, "Stored booking after PUT");
    }

    @Test(groups = "api", description = "API-08 Update without token returns 403")
    @Issue("DEF-010")
    @Description("A missing token gives 403 Forbidden; 401 Unauthorized would be the usual code.")
    public void updateWithoutTokenReturns403() {
        Booking original = Booking.sample();
        int id = createBooking(original).getBookingid();
        Booking change = Booking.sample();
        change.setFirstname("Hacker");

        given().spec(spec)
                .body(change)
                .put("/booking/{id}", id)
                .then().statusCode(403);

        assertEquals(getBooking(id).as(Booking.class), original, "Booking must not change");
    }

    @Test(groups = "api", description = "API-09 Partial update changes only the sent fields")
    public void partialUpdateChangesOnlySentFields() {
        Booking original = Booking.sample();
        int id = createBooking(original).getBookingid();

        given().spec(spec).cookie("token", token)
                .body("{\"firstname\":\"Meera\",\"totalprice\":999}")
                .patch("/booking/{id}", id)
                .then().statusCode(200)
                .body("firstname", equalTo("Meera"))
                .body("totalprice", equalTo(999));

        Booking expected = Booking.sample();
        expected.setFirstname("Meera");
        expected.setTotalprice(999);
        assertEquals(getBooking(id).as(Booking.class), expected, "Other fields unchanged");
    }

    @Test(groups = "api", description = "API-10 Delete, then Get returns 404")
    @Issue("DEF-011")
    @Description("DELETE answers 201 Created; 200 OK or 204 No Content would be the usual code.")
    public void deleteThenGetReturns404() {
        int id = createBooking(Booking.sample()).getBookingid();

        given().spec(spec).cookie("token", token)
                .delete("/booking/{id}", id)
                .then().statusCode(201);
        forgetBooking(id);

        getBooking(id).then().statusCode(404);
    }

    @Test(groups = "api", description = "API-11 Non-existent ID returns 404")
    public void nonExistentIdReturns404() {
        getBooking(999_999_999).then().statusCode(404);
    }

    @DataProvider(name = "bookings")
    public Object[][] bookings() {
        return new Object[][]{
                {new Booking("Arjun", "Mehta", 100, true, new BookingDates("2027-03-01", "2027-03-02"), "Breakfast")},
                {new Booking("Priya", "Nair", 2500, false, new BookingDates("2027-04-10", "2027-04-20"), "Airport pickup")},
                {new Booking("Karan", "Singh", 0, true, new BookingDates("2027-05-05", "2027-05-06"), "None")},
                {new Booking("Neha", "Iyer", 75, false, new BookingDates("2027-06-15", "2027-06-18"), "Extra pillow")},
        };
    }

    @Test(groups = "api", description = "API-12 Data-driven create", dataProvider = "bookings")
    public void dataDrivenCreate(Booking booking) {
        BookingResponse response = createBooking(booking);

        assertEquals(response.getBooking(), booking);
        assertEquals(getBooking(response.getBookingid()).as(Booking.class), booking);
    }

    @Test(groups = "api", description = "API-13 Response time is under the limit")
    @Description("Limit comes from api.maxResponseTimeMs (generous, because the host is a free public service).")
    public void responseTimeUnderLimit() {
        int id = createBooking(Booking.sample()).getBookingid();

        getBooking(id).then()
                .statusCode(200)
                .time(lessThan(maxResponseTimeMs()));
    }

    @Test(groups = "known-defect", description = "API-KD-01 Invalid body returns 400, not 500")
    @Issue("DEF-012")
    @Description("Sending a booking with missing required fields crashes the server (500). "
            + "Expected 400 Bad Request. Excluded from CI; documented in the defect log.")
    public void invalidBodyReturns400() {
        given().spec(spec)
                .body("{\"firstname\":\"OnlyName\"}")
                .post("/booking")
                .then().statusCode(400);
    }
}
