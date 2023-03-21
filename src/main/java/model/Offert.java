
package model;

public class Offert extends JavaBeans {
    private int offertId;
    private int offerType;
    private String offertTitle;
    private String offertDesc;
    private String offertPrice;
    private String autorDataTime;
    private int offerTikatQuant;
    private String offerItems;

    public Offert() {
        super();
    }
    
    public Offert(int offertId, int offerType, String offertTitle, String offertDesc, String offertPrice, String autorDataTime, String externalId, String offerItems, int offerTikatQuant) {
        super();
        this.offertId = offertId;
        this.offerType = offerType;
        this.offertTitle = offertTitle;
        this.offertDesc = offertDesc;
        this.offertPrice = offertPrice;
        this.autorDataTime = autorDataTime;
        this.offerItems = offerItems;
        this.offerTikatQuant = offerTikatQuant;
    }

    public int getOffertId() {
        return offertId;
    }

    public void setOffertId(int offertId) {
        this.offertId = offertId;
    }

    public int getOfferType() {
        return offerType;
    }

    public void setOfferType(int offerType) {
        this.offerType = offerType;
    }

    public String getOffertTitle() {
        return offertTitle;
    }

    public void setOffertTitle(String offertTitle) {
        this.offertTitle = offertTitle;
    }

    public String getOffertDesc() {
        return offertDesc;
    }

    public void setOffertDesc(String offertDesc) {
        this.offertDesc = offertDesc;
    }

    public String getOffertPrice() {
        return offertPrice;
    }

    public void setOffertPrice(String offertPrice) {
        this.offertPrice = offertPrice;
    }

    public String getAutorDataTime() {
        return autorDataTime;
    }

    public void setAutorDataTime(String autorDataTime) {
        this.autorDataTime = autorDataTime;
    }

    public int getOfferTikatQuant() {
        return offerTikatQuant;
    }

    public void setOfferTikatQuant(int offerTikatQuant) {
        this.offerTikatQuant = offerTikatQuant;
    }

    public String getOfferItems() {
        return offerItems;
    }

    public void setOfferItems(String offerItems) {
        this.offerItems = offerItems;
    }

}