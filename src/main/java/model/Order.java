package model;


public class Order extends Offert {
    private String externalId;
    private String orderStatus;
    private int oderQuant;
    
    public Order() {
        super();
    }
    public Order(String externalId, String orderStatus, int oderQuant) {
        super();
        this.externalId = externalId;
        this.orderStatus = orderStatus;
        this.oderQuant = oderQuant;
    }

 
    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public int getOderQuant() {
        return oderQuant;
    }

    public void setOderQuant(int oderQuant) {
        this.oderQuant = oderQuant;
    }
}
