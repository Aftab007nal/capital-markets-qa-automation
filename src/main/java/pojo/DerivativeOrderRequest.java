package pojo;

public class DerivativeOrderRequest {

    private String symbol;
    private String instrumentType; // FUTIDX, OPTIDX, FUTSTK, OPTSTK
    private String expiryDate;
    private double strikePrice;
    private String optionType;     // CE, PE, or XX for Futures
    private String side;           // BUY or SELL
    private int lots;
    private int lotSize;
    private double price;
    private String orderStatus;

    // Default constructor required by Jackson for deserialization
    public DerivativeOrderRequest() {
    }

    public DerivativeOrderRequest(String symbol, String instrumentType, String expiryDate,
                                  double strikePrice, String optionType, String side,
                                  int lots, int lotSize, double price, String orderStatus) {
        this.symbol = symbol;
        this.instrumentType = instrumentType;
        this.expiryDate = expiryDate;
        this.strikePrice = strikePrice;
        this.optionType = optionType;
        this.side = side;
        this.lots = lots;
        this.lotSize = lotSize;
        this.price = price;
        this.orderStatus = orderStatus;
    }

    public int getTotalQuantity() {
        return this.lots * this.lotSize;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getInstrumentType() { return instrumentType; }
    public void setInstrumentType(String instrumentType) { this.instrumentType = instrumentType; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public double getStrikePrice() { return strikePrice; }
    public void setStrikePrice(double strikePrice) { this.strikePrice = strikePrice; }

    public String getOptionType() { return optionType; }
    public void setOptionType(String optionType) { this.optionType = optionType; }

    public String getSide() { return side; }
    public void setSide(String side) { this.side = side; }

    public int getLots() { return lots; }
    public void setLots(int lots) { this.lots = lots; }

    public int getLotSize() { return lotSize; }
    public void setLotSize(int lotSize) { this.lotSize = lotSize; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus;
        
     }
}