package com.qa.framework.db;

import com.qa.framework.api.models.Booking;
import com.qa.framework.api.models.BookingDates;
import com.qa.framework.api.models.BookingResponse;
import com.qa.framework.base.BaseApiTest;
import com.qa.framework.base.BaseDbTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;

@Feature("Database: API bookings")
public class BookingDataTests extends BaseApiTest {

    private DbClient db;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "setUpApi")
    public void connectToDb() {
        db = BaseDbTest.requireDb();
    }

    @Test(groups = "db", description = "DB-03 API vs DB: booking stored from the API reads back field by field")
    @Description("Creates a booking through the API, stores the API response in the reference bookings table, "
            + "reads it back with SQL and compares every field with both the request and a fresh GET.")
    public void apiBookingRoundTripThroughDb() {
        Booking request = new Booking("Deepa", "Krishnan", 320, true,
                new BookingDates("2027-07-01", "2027-07-04"), "Sea view");
        BookingResponse created = createBooking(request);
        int apiId = created.getBookingid();
        Booking fromApi = getBooking(apiId).then().statusCode(200).extract().as(Booking.class);

        db.update("INSERT INTO bookings (api_booking_id, firstname, lastname, total_price, deposit_paid, "
                        + "checkin, checkout, additional_needs) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                apiId, fromApi.getFirstname(), fromApi.getLastname(), fromApi.getTotalprice(),
                fromApi.getDepositpaid(), Date.valueOf(fromApi.getBookingdates().getCheckin()),
                Date.valueOf(fromApi.getBookingdates().getCheckout()), fromApi.getAdditionalneeds());

        try {
            List<Map<String, Object>> rows = db.query("SELECT * FROM bookings WHERE api_booking_id = ?", apiId);
            assertEquals(rows.size(), 1, "Exactly one stored row");
            Booking fromDb = toBooking(rows.get(0));

            assertEquals(fromDb, request, "DB row vs original request");
            assertEquals(fromDb, fromApi, "DB row vs API GET");
        } finally {
            db.update("DELETE FROM bookings WHERE api_booking_id = ?", apiId);
        }
    }

    private static Booking toBooking(Map<String, Object> row) {
        LocalDate checkin = ((Date) row.get("checkin")).toLocalDate();
        LocalDate checkout = ((Date) row.get("checkout")).toLocalDate();
        return new Booking(
                (String) row.get("firstname"),
                (String) row.get("lastname"),
                (Integer) row.get("total_price"),
                (Boolean) row.get("deposit_paid"),
                new BookingDates(checkin.toString(), checkout.toString()),
                (String) row.get("additional_needs"));
    }
}
