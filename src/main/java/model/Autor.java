
package model;

public class Autor extends JavaBeans {
    private String autorName;
    private String autorTitle;
    private String autorText;
    private String autorId;
    private String autorType;
    private String autorDataTime;
    

    public Autor() {
        super();
        
    }
    
    public Autor(String autorName, String autorTitle, String autorText, String autorId, String autorType, String autorDataTime) {
        super();
        this.autorName = autorName;
        this.autorTitle = autorTitle;
        this.autorText = autorText;
        this.autorId = autorId;
        this.autorType = autorType;
        this.autorDataTime = autorDataTime;
    }

    public String getAutorName() {
        return autorName;
    }

    public void setAutorName(String autorName) {
        this.autorName = autorName;
    }

    public String getAutorTitle() {
        return autorTitle;
    }

    public void setAutorTitle(String autorTitle) {
        this.autorTitle = autorTitle;
    }

    public String getAutorText() {
        return autorText;
    }

    public void setAutorText(String autorText) {
        this.autorText = autorText;
    }

    public String getAutorId() {
        return autorId;
    }

    public void setAutorId(String autorId) {
        this.autorId = autorId;
    }

    public String getAutorType() {
        return autorType;
    }

    public void setAutorType(String autorType) {
        this.autorType = autorType;
    }

    public String getAutorDataTime() {
        return autorDataTime;
    }

    public void setAutorDataTime(String autorDataTime) {
        this.autorDataTime = autorDataTime;
    }

    
}
