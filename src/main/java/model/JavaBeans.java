package model;

public class JavaBeans {
    private String idAccount;
 
    private String userName;
    private String userEmail;
    private String userSenha;
    private String userCoin;
    private String userAccName;

    
    public JavaBeans() {
        super();
        
    }

    public JavaBeans(String userName, String userSenha, String userCoin, String userEmail, String idChar, String idAccount) {
        super();
        this.idAccount = idAccount;
        this.idAccount = idChar;
        this.userName = userName;
        this.userSenha = userSenha;
        this.userCoin = userCoin;
        this.userEmail = userEmail;
    }

    


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserSenha() {
        return userSenha;
    }

    public void setUserSenha(String userSenha) {
        this.userSenha = userSenha;
    }

    public String getUserCoin() {
        return userCoin;
    }

    public void setUserCoin(String userCoin) {
        this.userCoin = userCoin;
    }


    public String getIdAccount() {
        return idAccount;
    }
    
    public void setIdAccount(String idAccount) {
        this.idAccount = idAccount;
    }

    public String getUserAccName() {
        return userAccName;
    }

    public void setUserAccName(String userAccName) {
        this.userAccName = userAccName;
    }
    
    
}   