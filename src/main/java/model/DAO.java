package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;


public class DAO {
    
    DataHora data = new DataHora();
    
    private final String driver = "com.mysql.cj.jdbc.Driver";
    private final String url = "jdbc:mysql://192.168.15.201:3306/";
    private final String urlFinal = "?useTimezone=true&serverTimezone=UTC";
    private final String user = "root";
    private final String password = "123456";

    private final String driverSql = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private final String urlSql = "jdbc:sqlserver://192.168.15.201:1433;encrypt=false;databaseName=";
    private final String userSql = "sa";
    private final String passwordSql = "U6SjJk3ZyQhrv5tq";

    private Connection conectarMysql(String db) {
        Connection con = null;
        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url+db+urlFinal, user, password);
            return con;
        } catch (Exception e) {
            System.out.println(e);
            return null;
        }
    }

    private Connection conectarSqlServer(String db) {
        Connection con = null;
        try {
            Class.forName(driverSql);
            con = DriverManager.getConnection(urlSql + db, userSql, passwordSql);
            return con;
        } catch (Exception e) {
            System.out.println(e);
            return null;
        }
    }

    public boolean login(JavaBeans user) {
        String login = "select * from account_info where userName = ? and passWord = ?";

        try {

            Connection con = conectarMysql("teraapi");
            PreparedStatement pst = con.prepareStatement(login);

            pst.setString(1, user.getUserAccName());
            pst.setString(2, user.getUserSenha());

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                user.setUserAccName(rs.getString("userName"));
                user.setUserEmail(rs.getString("email"));
                user.setIdAccount(rs.getString("accountDBID"));

                con.close();
                return true;

            } else {
                user.setIdAccount(null);
                user.setUserEmail(null);
                user.setUserName(null);

                con.close();
                return false;
            }

        } catch (Exception e) {
            user.setIdAccount(null);
            user.setUserEmail(null);
            user.setUserName(null);
            System.out.println(e);

            return false;
        }

    }

    public boolean register(JavaBeans user) {

        String reg = "insert into account_info (userName, passWord, email) values(?,?,?)";

        try {
            Connection con = conectarMysql("teraapi");

            PreparedStatement pst = con.prepareStatement(reg);
            pst.setString(1, user.getUserName());
            pst.setString(2, user.getUserSenha());
            pst.setString(3, user.getUserEmail());

            pst.executeUpdate();

            con.close();
            return true;

        } catch (Exception e) {
            System.out.println(e);

            return false;
        }

    }

    public boolean checkUser(JavaBeans user) {
        String che = "select * from account_info where userName = ?";

        try {

            Connection con = conectarMysql("teraapi");

            PreparedStatement pst = con.prepareStatement(che);
            pst.setString(1, user.getUserName());

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                
                con.close();
                return true;
            }
            
            con.close();
            return false;

        } catch (Exception e) {
            System.out.println(e);
            return false;
        }

    }

    public boolean findNamePlayerInfoDb(Character user) {
        String nam = "SELECT userDBID,class FROM Users WHERE UserName = ?";

        try {

            Connection con = conectarSqlServer("PlanetDB_2800");

            PreparedStatement pst = con.prepareStatement(nam);

            pst.setString(1, user.getUserName());

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                user.setIdChar(rs.getString("userDBID"));
                user.setUserClass(rs.getString("class"));
                
                con.close();
                return true;
            }
            
            con.close();
            return false;


        } catch (Exception e) {
            System.out.println(e);
            return false;
        }

    }
    
    
    public boolean findIdPlayerInfoDb(Character user) {
        String nam = "SELECT UserName,class FROM Users WHERE userDBID = ?";

        try {

            Connection con = conectarSqlServer("PlanetDB_2800");

            PreparedStatement pst = con.prepareStatement(nam);

            pst.setString(1, user.getIdChar());

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                user.setUserName(rs.getString("UserName"));

                user.setUserClass(rs.getString("class"));
                
                con.close();
                return true;
            }
            
            con.close();
            return false;

        } catch (Exception e) {
            System.out.println(e);
            return false;
        }

    }

    public ArrayList<Character> findPlayerClearDgCount(Character user) {

        String fidDg;
        ArrayList<Character> result = new ArrayList<>();
        
        if (user.getDgId().equals("ALL")) {
            fidDg = "SELECT SUM(clearCount) FROM DungeonClearCount WHERE userDbid = ? AND (continentid = 9027 OR continentid = 9916 OR continentid = 3203 OR continentid = 3126)";
        } else {
            fidDg = "SELECT clearCount FROM DungeonClearCount WHERE userDbid = ? AND continentid = ?";
        }

        try {

            Connection con = conectarSqlServer("PlanetDB_2800");

            PreparedStatement pst = con.prepareStatement(fidDg);

            pst.setString(1, user.getIdChar());

            if (!user.getDgId().equals("ALL")) {
                pst.setString(2, user.getDgId());
            }

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                if(rs.getString(1) == null){
                    user.setDgCount("0");
                }else{
                    user.setDgCount(rs.getString(1));
                }
                
                result.add(user);
                
                con.close();
                return result;
            } else {
                
                result.add(user);
                
                con.close();
                return result;
            }

        } catch (SQLException ex) {
            Logger.getLogger(DAO.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }

    }

    public ArrayList<Character> findAllPlayesRank(Character user) {

        String fin;
        
        if (user.getDgId().equals("ALL")) {
            fin = "SELECT TOP 5 userDbId, SUM(clearCount) AS total FROM DungeonClearCount WHERE continentId = 9027 OR continentId = 9916 OR continentId = 3203 OR continentId = 3126 GROUP BY userDbId ORDER BY total DESC";
        }else{
            fin = "SELECT TOP 5 userDbId, clearCount AS total FROM DungeonClearCount WHERE continentId = ? ORDER BY clearCount DESC"; 
        }

        try {
            Connection con = conectarSqlServer("PlanetDB_2800");
            
            PreparedStatement pst = con.prepareStatement(fin);
           
            if(!user.getDgId().equals("ALL")){
                pst.setString(1, user.getDgId());
            }
            
            ResultSet rs = pst.executeQuery();
            

            
            ArrayList<Character> result = new ArrayList<Character>();
            
            while(rs.next()){
                
                Character users = new Character();
                
                users.setUserName(user.getUserName());
                users.setUserClass(user.getUserClass());
                users.setDgId(user.getDgId());
                users.setIdChar(rs.getString(1));
                users.setDgCount(rs.getString(2));
                
                result.add(users);
            }
            
            con.close();
            return result;
            
        } catch (SQLException e) {
            System.out.println(e);
            return null;
        }

    }
    
        
    public boolean event(Autor user){
        String eve = "SELECT * FROM evntsinfo WHERE id = ?";
        
        try{
            Connection con = conectarMysql("weblatera");
            
            PreparedStatement pst = con.prepareStatement(eve);
            pst.setString(1, user.getAutorId());
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()){
               
                user.setAutorId(rs.getString("id"));
                user.setAutorType(rs.getString("eventType"));
                user.setAutorTitle(rs.getString("eventTitle"));
                user.setAutorText(rs.getString("eventText"));
                user.setAutorName(rs.getString("eventAutor"));
                user.setAutorDataTime(data.dataHora(rs.getString("eventTime")));

                
                con.close();
                return true;
            }
            
            con.close();
            return false;
        }catch (Exception e){
            System.out.println(e);
            return false;
        }
    }
    
    
    
    public ArrayList<Autor> findEvent(Autor user){
        String fin;
       
        if(user.getAutorType().equals("0")){
            fin = "SELECT * FROM evntsinfo ORDER BY eventTime DESC";
        }else{
            fin = "SELECT * FROM evntsinfo WHERE eventType = ? ORDER BY eventTime DESC";
        }
        
        try{
            Connection con = conectarMysql("weblatera");

            PreparedStatement pst = con.prepareStatement(fin);
            
            if(!user.getAutorType().equals("0")){
                pst.setString(1, user.getAutorType());
                
            }
            
            ResultSet rs = pst.executeQuery();
                
            ArrayList<Autor> result = new ArrayList<Autor>();
            
            while(rs.next()){
                
                Autor aut = new Autor();
                
                aut.setAutorId(rs.getString("id"));
                aut.setAutorType(rs.getString("eventType"));
                aut.setAutorTitle(rs.getString("eventTitle"));
                aut.setAutorDataTime(data.dataDia(rs.getString("eventTime")));
                
                result.add(aut);
                
            }
                
            con.close();
            return result;
            
        }catch (Exception e){
            System.out.println(e);
            return null;
        }

    }
   
    
    public boolean getOffert(Offert offert){
        
        String off = "SELECT id,offerType,offerTitle,offerDisc, FORMAT(CAST(offerPrice AS DECIMAL(10,2)), 2) AS offerPrice ,offerItems, offerTikatQuant FROM offerlist WHERE id = ?";
        
        try{
        
            Connection con = conectarMysql("weblatera");
        
            PreparedStatement pst = con.prepareStatement(off);
            pst.setInt(1, offert.getOffertId());
            
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()){
                offert.setOfferType(rs.getInt("offerType"));
                offert.setOffertId(rs.getInt("id"));
                offert.setOffertTitle(rs.getString("offerTitle"));
                offert.setOffertDesc(rs.getString("offerDisc"));
                offert.setOffertPrice(rs.getString("offerPrice"));
                offert.setOfferTikatQuant(rs.getInt("offerTikatQuant"));
                offert.setOfferItems(rs.getString("offerItems"));
                
                
                
                con.close();
                return true;
                
            }else{
                con.close();
                return false;
                
            }
            
        }catch(Exception e){
                System.out.println(e);
                return false;
        }
    }
    
    
    public ArrayList<Offert> listOffer(Offert offert){
        
        int type = offert.getOfferType();
        String lit = "";
        
        if(type == 0){
            lit = "SELECT offerTitle, id FROM offerlist ORDER BY id DESC";
        
        }else{
            lit = "SELECT offerTitle, id FROM offerlist WHERE offerType = ? ORDER BY id DESC";
            
        }
        
        try{
            
            Connection con = conectarMysql("weblatera");
        
            PreparedStatement pst = con.prepareStatement(lit);
            
            if(type != 0){
                pst.setInt(1, type);
            }

            ResultSet rs = pst.executeQuery();
            
            ArrayList<Offert> result = new ArrayList<>();
            
            while(rs.next()){              
                Offert newOffert = new Offert();
                
                newOffert.setOffertTitle(rs.getString("offerTitle"));
                newOffert.setOffertId(rs.getInt("id"));
                
                result.add(newOffert);
            }
            
            con.close();
            return result; 
            
        }catch(Exception e){
            System.out.println(e);
            return null;
        }
        
        
        
    }
  
    public boolean gravaOrder(Order order){
        String gra = "INSERT INTO orders (idUser, externalId, orderType, orderQuant, orderDate, status, orderTikatQuant, orderItems, orderPrice) VALUES(?,?,?,?,now(),?,?,?,?)";
        
        try{
            Connection con = conectarMysql("weblatera");
            
            PreparedStatement pst = con.prepareStatement(gra);
            
            pst.setInt(1, Integer.parseInt(order.getIdAccount()));
            pst.setString(2, order.getExternalId());
            pst.setInt(3, order.getOfferType());
            pst.setInt(4, order.getOderQuant());
            pst.setString(5, order.getOrderStatus());
            pst.setInt(6, order.getOfferTikatQuant());
            pst.setString(7, order.getOfferItems());  
            pst.setString(8, order.getOffertPrice());  
            
           pst.executeUpdate();
           
           con.close();
           return true;
            
            
            
        }catch(SQLException e){
            System.out.println(e);
            return false;
        }
        
    }
    
    public boolean getOrder(Order order){
        String geo = "Select * from orders where externalId = ?";
        
        try{
            Connection con = conectarMysql("weblatera");
            
            PreparedStatement pst = con.prepareStatement(geo);
            
            pst.setString(1, order.getExternalId());
            
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()){
                
                order.setOderQuant(rs.getInt("orderQuant"));
                order.setIdAccount(rs.getString("idUser"));
                order.setOfferType(rs.getInt("orderType"));
                order.setOrderDate(rs.getTimestamp("orderDate"));
                order.setOrderStatus(rs.getString("status"));
                order.setOfferTikatQuant(rs.getInt("orderTikatQuant"));
                order.setOfferItems(rs.getString("orderItems"));
                order.setOffertPrice(rs.getString("orderPrice"));
                
                
                con.close();
                return true;
                
            }
            
            con.close();
            return false;
            
        }catch(Exception e){
            System.out.println(e);
            return false;
            
        }
        
        
        
    }
    
    
    public boolean atualizaOrderStatus(Order order){
        String aos = "UPDATE orders SET status = ?,mpId = ? WHERE externalId = ?";
        
        try{
            
            Connection con = conectarMysql("weblatera");
            
            PreparedStatement pst = con.prepareStatement(aos);
            
            pst.setString(1, order.getOrderStatus());
            pst.setString(2, order.getMpId());
            pst.setString(3, order.getExternalId());
            
            pst.executeUpdate();

            con.close();
            return true;
            
            
        }catch(Exception e){
            
            System.out.println(e);
            return false;
        }
        
        
    }
    
    public boolean validaPrimeiroLogin(JavaBeans javabeans){
        
        String vpl = "SELECT * FROM dbo.sharedTCat WHERE ownerAccountDbId = ?";
        
        try{
            
            Connection con = conectarSqlServer("sharedDB");
            
            PreparedStatement pst = con.prepareStatement(vpl);
            
            pst.setString(1, javabeans.getIdAccount());
            
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()){
                
                con.close();
                return true;
            }
            
            con.close();
            return false;
            
        }catch(Exception e){
            
            System.out.println(e);
            return false;
            
        }

    }
    
    public boolean entregaOrderTikat(Order order){
        
        String eto = "UPDATE dbo.sharedTCat SET TCatAmount = TCatAmount + ? WHERE ownerAccountDbId = ?";
        
        try{
            Connection con = conectarSqlServer("sharedDB");
            
            PreparedStatement pst = con.prepareStatement(eto);
            
            pst.setInt(1, order.getOfferTikatQuant());
            pst.setString(2, order.getIdAccount());
            
            pst.executeUpdate();
         
            con.close();
            return true;
            
        }catch(Exception e){
            
            System.out.println(e);
            return false;
        }
        
        
    }
    
    

}

