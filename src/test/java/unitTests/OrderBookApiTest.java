package unitTests;
import static org.hamcrest.Matchers.lessThan;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.List;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pojo.OrderBookEntry;
import utils.ConfigReader;

public class OrderBookApiTest extends BaseApiTest {

    @Test(priority = 1)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify Order Book GET endpoint deserializes into OrderBookEntry POJOs within SLA")
    public void verifyFetchFullOrderBook() {
        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                .when()
                    .get(ConfigReader.get("orders.endpoint"))
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        List<OrderBookEntry> orderBook = response.jsonPath().getList("", OrderBookEntry.class);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(response.getStatusCode(), 200, "Expected 200 OK for Order Book fetch");
        softAssert.assertFalse(orderBook.isEmpty(), "Order Book list should not be empty");
        softAssert.assertTrue(orderBook.get(0).getId() > 0, "First order ID should be positive");
        softAssert.assertNotNull(orderBook.get(0).getTitle(), "First order title/symbol should not be null");
        softAssert.assertAll();
    }

    @Test(priority = 2)
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify filtering Order Book by client/userId returns only matching OrderBookEntry records")
    public void verifyFilterOrderBookByClientId() {
        int targetClientId = 1;

        Response response = RestAssured
                .given()
                    .spec(requestSpec)
                    .queryParam("userId", targetClientId)
                .when()
                    .get(ConfigReader.get("orders.endpoint"))
                .then()
                    .time(lessThan(5000L))
                    .extract().response();

        List<OrderBookEntry> filteredOrders = response.jsonPath().getList("", OrderBookEntry.class);

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(response.getStatusCode(), 200, "Expected 200 OK for filtered Order Book");
        softAssert.assertFalse(filteredOrders.isEmpty(), "Filtered Order Book should contain records");

        for (OrderBookEntry entry : filteredOrders) {
            softAssert.assertEquals(entry.getUserId(), targetClientId, "Order Book returned record for wrong client ID");
        }
        softAssert.assertAll();
    }
}