package unitTests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import pojo.OrderRequest;
import utils.ConfigReader;

public class EquityOrderLifecycleTest extends BaseApiTest {

    @Test(priority = 1)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify placing a fresh Equity SELL order returns 201 Created")
    public void freshOrder() {
        OrderRequest sellOrder = new OrderRequest("INFY", "SELL", 35, 1850.25);
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                    .body(sellOrder)
                .when()
                    .post(ConfigReader.get("orders.endpoint"))
                .then()
                    .extract().response();

        Assert.assertEquals(response.getStatusCode(), 201);
        Assert.assertEquals(response.jsonPath().getString("symbol"), "INFY");
    }

    @Test(priority = 2)
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify fetching Equity order details by orderId returns 200 OK")
    public void fetchOrderDetails() {
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                    .pathParam("orderId", 5)
                .when()
                    .get(ConfigReader.get("orders.endpoint") + "/{orderId}")
                .then()
                    .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("id"), 5);
    }

    @Test(priority = 3)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify modifying Equity order quantity and price returns 200 OK")
    public void modifyOrder() {
        OrderRequest modifyOd = new OrderRequest("INFY", "SELL", 70, 1800);
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                    .pathParam("orderId", 5)
                    .body(modifyOd)
                .when()
                    .put(ConfigReader.get("orders.endpoint") + "/{orderId}")
                .then()
                    .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("quantity"), 70);
    }

    @Test(priority = 4)
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify cancelling an Equity order returns 200 OK")
    public void cancelOrder() {
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                    .pathParam("orderId", 5)
                .when()
                    .delete(ConfigReader.get("orders.endpoint") + "/{orderId}")
                .then()
                    .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
    }
}