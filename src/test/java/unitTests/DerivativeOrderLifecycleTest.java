package unitTests;

import static org.hamcrest.Matchers.lessThan;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pojo.DerivativeOrderRequest;
import utils.ConfigReader;

public class DerivativeOrderLifecycleTest extends BaseApiTest {

    @Test(priority = 1)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify NIFTY FUTIDX full lifecycle: Place Futures order (POST), Modify price (PUT), and Cancel (DELETE)")
    public void verifyIndexFuturesOrderLifecycle() {
        DerivativeOrderRequest futOrder = new DerivativeOrderRequest(
                "NIFTY", "FUTIDX", "28-JAN-2027", 0.0, "XX",
                "BUY", 2, 75, 24350.00, "OPEN"
        );

        // 1. POST: Place FUTIDX Order
        Response postResponse = RestAssured
                .given()
                    .spec(requestSpec)
                    .body(futOrder)
                .when()
                    .post(ConfigReader.get("orders.endpoint"))
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(postResponse.getStatusCode(), 201, "Expected 201 for FUTIDX order placement");
        softAssert.assertEquals(postResponse.jsonPath().getString("instrumentType"), "FUTIDX", "Instrument type mismatch");
        softAssert.assertEquals(postResponse.jsonPath().getInt("totalQuantity"), 150, "Lot multiplier (2 * 75) mismatch");
        softAssert.assertEquals(postResponse.jsonPath().getString("expiryDate"), "28-JAN-2027", "Expiry date mismatch");

        // 2. PUT: Modify Limit Price on Open Futures Order (using mock ID 1)
        futOrder.setPrice(24380.50);
        futOrder.setOrderStatus("MODIFIED");

        Response putResponse = RestAssured
                .given()
                    .spec(requestSpec)
                    .body(futOrder)
                .when()
                    .put(ConfigReader.get("orders.endpoint") + "/1")
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        softAssert.assertEquals(putResponse.getStatusCode(), 200, "Expected 200 for FUTIDX modification");
        softAssert.assertEquals(putResponse.jsonPath().getDouble("price"), 24380.50, "Modified price mismatch");

        // 3. DELETE: Cancel Futures Order
        int deleteStatus = RestAssured
                .given()
                    .spec(requestSpec)
                .when()
                    .delete(ConfigReader.get("orders.endpoint") + "/1")
                .then()
                    .extract().statusCode();

        softAssert.assertEquals(deleteStatus, 200, "Expected 200 for FUTIDX cancellation");
        softAssert.assertAll();
    }

    @Test(priority = 2)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify NIFTY OPTIDX Call/Put order placement with strike price, optionType (PE), and lot size calculation")
    public void verifyIndexOptionsOrderPlacement() {
        DerivativeOrderRequest optOrder = new DerivativeOrderRequest(
                "NIFTY", "OPTIDX", "31-DEC-2026", 24500.00, "PE",
                "SELL", 4, 75, 185.25, "OPEN"
        );

        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                    .body(optOrder)
                .when()
                    .post(ConfigReader.get("orders.endpoint"))
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(response.getStatusCode(), 201, "Expected 201 for OPTIDX order placement");
        softAssert.assertEquals(response.jsonPath().getString("instrumentType"), "OPTIDX", "Instrument type mismatch");
        softAssert.assertEquals(response.jsonPath().getDouble("strikePrice"), 24500.00, "Strike price mismatch");
        softAssert.assertEquals(response.jsonPath().getString("optionType"), "PE", "Option type mismatch");
        softAssert.assertEquals(response.jsonPath().getInt("totalQuantity"), 300, "Lot multiplier (4 * 75) mismatch");
        softAssert.assertAll();
    }

    @Test(priority = 3)
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify querying a non-existent or expired derivative contract ID returns 404 cleanly")
    public void verifyNonExistentDerivativeContractReturns404() {
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                .when()
                    .get(ConfigReader.get("orders.endpoint") + "/888888")
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        Assert.assertEquals(response.getStatusCode(), 404, "Expected 404 for expired/unknown derivative contract ID");
    }
}