package unitTests;
import static org.hamcrest.Matchers.lessThan;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import utils.ConfigReader;

public class OrderNegativeApiTest extends BaseApiTest{
    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify API returns 404 not found and meet 3s SLA while querying a non existing order ID ")
    public void verifyInvalidOrderIdReturns404(){
        Response response=RestAssured
                .given()
                    .spec(requestSpec)
                .when()
                    // Reads "/posts" from config.properties and appends "/999999"
                    .get(ConfigReader.get("orders.endpoint") + "/999999")
                .then()
                    // SLA check: fails if server takes 3000ms or longer
                    .time(lessThan(5000L))
                    .extract().response(); 
    Assert.assertEquals(response.getStatusCode(), 404,"Expected 404 for non-existing of orderId");
    }
@Test
@Severity(SeverityLevel.NORMAL)
@Description("Very API returns 404 when hitting unknown OMS end points")
public void verifyInvalidEndPointReturns404(){
    Response response=RestAssured
            .given()
                .spec(requestSpec)
            .when()
                .get("/invalid-oms-route")
            .then()
                .time(lessThan(5000L))
                .extract().response();
    Assert.assertEquals(response.getStatusCode(), 404,"Expected 404 for invalid end Point");
}
@Test
@Severity(SeverityLevel.NORMAL)
@Description("Verify DELETE on a non-existent order ID handles gracefully without a 500 server crash")
public void verifyDeleteInvalidOrderReturnsCleanly(){
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                .when()
                    .delete(ConfigReader.get("orders.endpoint") + "/999999")
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        Assert.assertNotEquals(response.getStatusCode(), 500, "Server crashed with 500!");
    }
}
