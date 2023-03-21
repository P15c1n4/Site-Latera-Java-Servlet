
package model;
   
public class Character extends JavaBeans {

    private String dgStatus;
    private String userClass;
    private String dgId;
    private String dgCount;
    private String idChar;  


    public Character() {
        super();
        
    }

    public Character(String dgStatus, String userClass, String dgId, String dgCount, String idChar) {
        super();
        this.dgStatus = dgStatus;
        this.userClass = userClass;
        this.dgId = dgId;
        this.dgCount = dgCount;
        this.idChar = idChar;
        
    }

    public String getDgStatus() {
        return dgStatus;
    }

    public void setDgStatus(String dgStatus) {
        this.dgStatus = dgStatus;
    }

    public String getUserClass() {
        return userClass;
    }

    public void setUserClass(String userClass) {
        this.userClass = userClass;
    }

    public String getDgId() {
        return dgId;
    }

    public void setDgId(String dgId) {
        this.dgId = dgId;
    }

    public String getDgCount() {
        return dgCount;
    }

    public void setDgCount(String dgCount) {
        this.dgCount = dgCount;
    }

    public String getIdChar() {
        return idChar;
    }

    public void setIdChar(String idChar) {
        this.idChar = idChar;
    }

}