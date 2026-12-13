package unitTests;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.Assert;
import org.testng.annotations.Test;
import pojo.OrderRequest;
import pojo.OrderResponse;
public class OrderSerializationTest {
    @Test
    public void verifyOrderSerialization() throws Exception {
        OrderRequest order = new OrderRequest("RELIANCE", "BUY", 50, 2950.50);

        ObjectMapper mapper = new ObjectMapper();
        String jsonPayload = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(order);

        System.out.println("Generated Order JSON:\n" + jsonPayload);
        Assert.assertEquals(order.getSymbol(), "RELIANCE");
        Assert.assertTrue(jsonPayload.contains("2950.5"));
    }
    @Test 
    public void OrderDeserilization() throws Exception{
        ObjectMapper mapper=new  ObjectMapper();
        String apiResponseJson = "{\"orderId\":\"ORD-9001\",\"status\":\"OPEN\",\"filledQuantity\":50}";
        OrderResponse response = mapper.readValue(apiResponseJson, OrderResponse.class);
        Assert.assertEquals(response.getOrderId(), "ORD-9001");
        Assert.assertEquals(response.getStatus(), "OPEN");
        Assert.assertEquals(response.getFilledQuantity(), 50);

    }
}

