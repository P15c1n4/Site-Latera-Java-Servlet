package model;

import java.sql.Timestamp;



public class Order extends Offert {


    private String externalId;
    private String orderStatus;
    private int oderQuant;
    private Timestamp orderDate;
    private String mpId;
    
    public Order() {
        super();
    }
    public Order(String externalId, String orderStatus, int oderQuant, Timestamp orderDate, String mpId) {
        super();
        this.externalId = externalId;
        this.orderStatus = orderStatus;
        this.oderQuant = oderQuant;
        this.orderDate = orderDate;
        this.mpId = mpId;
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

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public String getMpId() {
        return mpId;
    }

    public void setMpId(String mpId) {
        this.mpId = mpId;
    }
}
