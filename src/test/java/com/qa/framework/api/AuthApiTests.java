package com.qa.framework.api;

import com.qa.framework.base.BaseApiTest;
import com.qa.framework.config.ConfigReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

@Feature("API: health and auth")
public class AuthApiTests extends BaseApiTest {

    @Test(groups = {"api", "smoke"}, description = "API-01 Ping returns 201")
    @Issue("DEF-008")
    @Description("Restful-Booker returns 201 Created for a health check; 200 OK would be the usual code. "
            + "The test checks the documented behaviour and the quirk is in the defect log.")
    public void pingReturns201() {
        given().spec(spec)
                .get("/ping")
                .then().statusCode(201);
    }

    @Test(groups = {"api", "smoke"}, description = "API-02 Valid credentials return a token")
    public void validAuthReturnsToken() {
        given().spec(spec)
                .body("{\"username\":\"" + ConfigReader.get("api.username")
                        + "\",\"password\":\"" + ConfigReader.get("api.password") + "\"}")
                .post("/auth")
                .then()
                .statusCode(200)
                .time(lessThan(maxResponseTimeMs()))
                .body("token", not(emptyOrNullString()));
    }

    @Test(groups = "api", description = "API-03 Wrong password returns no token")
    @Issue("DEF-009")
    @Description("API answers 200 OK with reason 'Bad credentials' instead of 401 Unauthorized.")
    public void wrongPasswordReturnsNoToken() {
        given().spec(spec)
                .body("{\"username\":\"admin\",\"password\":\"wrong\"}")
                .post("/auth")
                .then()
                .statusCode(200)
                .body("token", nullValue())
                .body("reason", equalTo("Bad credentials"));
    }
}
