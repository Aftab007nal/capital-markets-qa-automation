package unitTests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import pojo.OrderRequest;
public class DataDrivenOrderApiTest extends BaseApiTest{
    @DataProvider(name = "orderPlayloads")
    public Object[][]getOrderPlayloads(){
            return new Object[][] {
            { "RELIANCE", "BUY",  50,  2950.50 },
            { "TCS",      "SELL", 25,  4100.00 },
            { "HDFCBANK", "BUY",  120, 1745.80 }
            };     
    }
@Test(dataProvider = "orderPlayloads")
public void verifyMultipleOrderPlacement(String symbol,String side,int quantity ,double price){
    OrderRequest order=new OrderRequest(symbol, side, quantity, price);
Response response=RestAssured
                .given()
                       .spec(requestSpec)
                       .body(order) 
                .when()
                        .post("/posts")
                .then()
                        .extract().response();


        SoftAssert softAssert=new SoftAssert();
        softAssert.assertEquals(response.jsonPath().getString("symbol"), symbol, "Symbol mismatch");
        softAssert.assertEquals(response.jsonPath().getString("side"), side, "Side mismatch");
        softAssert.assertEquals(response.jsonPath().getInt("quantity"), quantity, "Quantity mismatch");
        softAssert.assertAll();
    
}
}