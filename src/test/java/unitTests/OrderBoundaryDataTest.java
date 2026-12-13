package unitTests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import pojo.OrderRequest;

public class OrderBoundaryDataTest extends BaseApiTest{
    @DataProvider(name="boundaryOrders")
    public Object[][] getBounderyOrders(){
        return new Object[][]{
           { "NIFTY", "BUY", 75, 24150.00 },
           { "SBIN", "SELL", 1, 825.40 },
           { "TATAMOTORS", "BUY", 5000, 910.75 }
        };
    }
        @Test(dataProvider = "boundaryOrders")
        public void verifyBoundaryOrders(String symbol,String side,int quantity,double price){
OrderRequest order =new OrderRequest(symbol,side,quantity,price);
Response response=RestAssured
                    .given()
                           .spec(requestSpec)
                           .body(order) 
                    .when()
                        .post("/posts")
                    .then()
                        .extract().response();
       SoftAssert softAssert=new  SoftAssert();
     softAssert.assertEquals(response.jsonPath().getDouble("price"), price, "Price mismatch");
     softAssert.assertAll();      
        }
    
}
