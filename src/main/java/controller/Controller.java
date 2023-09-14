package controller;

import jakarta.servlet.RequestDispatcher;
import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigInteger;
import java.util.ArrayList;
import model.DAO;
import model.JavaBeans;
import java.security.MessageDigest;
import model.Autor;
import model.Character;
import com.google.gson.Gson;
import com.google.common.util.concurrent.RateLimiter;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import jakarta.servlet.ServletException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DataHora;
import model.Offert;
import model.Order;
import model.Pay;

@WebServlet(name = "Controller", urlPatterns = {
    "/api/getOffer","/shop","/trade","/api/eventsList","/event","/api/events",
    "/hall","/api/dgrank", "/api/valuser", "/register", "/logout", "/login",
    "/main","/pay","/end/pay"
})
public class Controller extends HttpServlet {

    private final RateLimiter rateLimiter = RateLimiter.create(3);
    
    DAO dao = new DAO();
    JavaBeans user = new JavaBeans();
    Autor autor = new Autor();
    Character character = new Character();
    DataHora data = new DataHora();
    Offert offert = new Offert();
    Pay pay = new Pay();
    Order order = new Order();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();
        
        if(action.equals("/main")){
            main(request, response);
         
            
        }else if(action.equals("/pay")){

       
            try {
                payOffert(request, response);
            } catch (Exception e) {
                System.out.println(e);
            }   
            
        }else if(action.equals("/event")){
            event(request, response);
            
        }else if(action.equals("/logout")){
            logOut(request, response);
        
        }else if(action.equals("/trade")){
            trade(request, response);
            
        }else if(action.equals("/hall")){
            innerHall(request, response);
 
        }else if(action.equals("/shop")){
            shop(request, response);
         
        }else if(action.equals("/api/getOffer")){
            
           if (rateLimiter.tryAcquire()) {
                getOffer(request, response);  
            } else {
                response.sendError(429, "Too many requests, please try again later");
            }
      
        }else if(action.equals("/api/eventsList")){
            if (rateLimiter.tryAcquire()) {
                eventsList(request, response);
            } else {
                response.sendError(429, "Too many requests, please try again later");
            }
            
        }else if(action.equals("/api/dgrank")){
            if (rateLimiter.tryAcquire()) {
                dgRankFind(request,response);
            } else {
                response.sendError(429, "Too many requests, please try again later");
            }
            
        }else if(action.equals("/api/valuser")){  
            
            try {            
                if (rateLimiter.tryAcquire()) {
                    validaUser(request, response);
                } else {
                    response.sendError(429, "Too many requests, please try again later");
                }
            } catch (Exception e) {
                System.out.println(e);
            }
              
        }else{
            response.sendRedirect("index.jsp");
        }
    }
    
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();
        
        if(action.equals("/login")){
            login(request, response);
        
            
        }else if(action.equals("/register")){
            register(request,response);
            
            
        }else if(action.equals("/end/pay")){
            try {
                validaPay(request, response);
                
            } catch (MPException ex) {
                System.out.println(ex);
            } catch (MPApiException ex) {
                System.out.println(ex);;
            }
            
            
        }else{
            response.sendRedirect("index.jsp");
        }
    }

    //redirecionamento ===================================================================================================

    
    protected void validaPay (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, MPException, MPApiException{
        
        pay.validaPedido(request, response);
        
    }
    
    protected void payOffert (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, MPException, MPApiException{
        
        if(request.getSession().getAttribute("userid") == null){
            request.setAttribute("erro","Você precisa estar logado!");
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
            return;
        }
        
        String idPedido = request.getParameter("id");
        
        
        if(idPedido == null){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
            return;
        }
        
        try{
            order.setOffertId(Integer.valueOf(idPedido));
            
        }catch(Exception e){
            System.out.println(e);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
            return;
        }
        
        order.setIdAccount(request.getSession().getAttribute("userid").toString());
        
        request.setAttribute("erro","Sistema de pagamento desligado!");
        RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
        rd.forward(request, response);
        
        
        
        //habilita o pagamento com mercado pago
        //pay.geraPedido(request, response, order);
        
    }

    protected void getOffer (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        
        String type = request.getParameter("type");
        
        if(type == null){
          response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
          return;   
        }
        if(type.equals("")){
            type = "0";
        }
        
        try{
            offert.setOfferType(Integer.parseInt(type));
        }catch(Exception e){
            return;
        }
            
        ArrayList<Offert> result = new ArrayList<Offert>();
       
        result = dao.listOffer(offert);
        
        Gson gson = new Gson();
        String json = gson.toJson(result);
        
        request.setAttribute("listoffert", json);
        request.setAttribute("type", type);
 
        
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/buylist.jsp");
        rd.forward(request, response);
    }
    
    
    
    
    
    protected void shop (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        
        if(request.getSession().getAttribute("userid") != null){
        
            String id = request.getParameter("id");

            if(id == null){
              response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
              return;
            }

            if(id.equals("")){
                id = "1";
            }

            try{
                offert.setOffertId(Integer.parseInt(id));

            }catch(Exception e){
                return;
            }

            if(dao.getOffert(offert)){
                
                String price = offert.getOffertPrice();  
                price = price.replace(price.substring(price.length()-3, price.length()-2), ",");
                
                request.setAttribute("id", offert.getOffertId());
                request.setAttribute("title", offert.getOffertTitle());
                request.setAttribute("desc", offert.getOffertDesc());
                request.setAttribute("price", price);
                request.setAttribute("type", offert.getOfferType());


                RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/shop.jsp");
                rd.forward(request, response);


            }else{
                request.setAttribute("erro","Oferta não encontrada!");

                if(request.getSession().getAttribute("userid") != null){
                    RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/hall.jsp");
                    rd.forward(request, response);

                }else{
                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                    rd.forward(request, response);
                }
            }
        }else{
            request.setAttribute("erro","Você precisa entar logado!");
            
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
            
        }
        
        
        
        
    }
    
    protected void trade (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
    
                if(request.getSession().getAttribute("userid") != null){
                    request.setAttribute("erro","Trade ainda não disponível!");

                    RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/hall.jsp");
                    rd.forward(request, response);
                }else{
                    request.setAttribute("erro","Você precisa estar logado!");

                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                    rd.forward(request, response);    
                }
        
        
    }
    
    protected void eventsList (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        String type = request.getParameter("type");
        
        if(type == null){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
            return;
        }
        else{
            autor.setAutorType(type);
        }
        
        ArrayList<Autor> result = dao.findEvent(autor);
        
        if(result == null){
            return;
        }
        
        Gson gson = new Gson();
        String json = gson.toJson(result);

        request.setAttribute("listatt",json);
        request.setAttribute("type", type);

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/events.jsp");
        rd.forward(request, response);
        
        
    }
    

    protected void event (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        String autorId = request.getParameter("id");

        if(autorId != null){
            
            autor.setAutorId(autorId);
                      
            if(dao.event(autor)){

                request.setAttribute("title",autor.getAutorTitle());
                request.setAttribute("autorname",autor.getAutorName());
                request.setAttribute("date",autor.getAutorDataTime());
                request.setAttribute("text",autor.getAutorText());
                request.setAttribute("type",autor.getAutorType());
                
                ArrayList<Autor> result = dao.findEvent(autor);

                Gson gson = new Gson();
                String json = gson.toJson(result);

                request.setAttribute("listatt",json);


                RequestDispatcher rd = request.getRequestDispatcher("patch.jsp");
                rd.forward(request, response);
                
                
                
            }else{
                if(request.getSession().getAttribute("userid") != null){
                    request.setAttribute("erro","Esse evento não existe!");

                    RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/hall.jsp");
                    rd.forward(request, response);
                }else{
                    request.setAttribute("erro","Esse evento não existe!");

                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                    rd.forward(request, response);    
                }
            }
        }else{
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
        }
    }
    
    
    protected void innerHall(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        if(request.getSession().getAttribute("userid") != null){
            RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/hall.jsp");
            rd.forward(request, response);
        }else{
            request.setAttribute("erro", "Você precisa estar logado!");
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
        }
    }
    
    protected void dgRankFind(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        
        String charNome = request.getParameter("user");
        String dgNome = request.getParameter("dungeon");
        
        character.setUserName(charNome);
        character.setDgId(dgNome);
        
       
        if(charNome == null || dgNome == null){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
        }else{
            if(charNome.equals("")){
                if(dgNome.equals("9027") || dgNome.equals("9916") || dgNome.equals("3203") || dgNome.equals("3126") || dgNome.equals("ALL")){

                    character.setDgId(dgNome);

                    ArrayList<Character> result = dao.findAllPlayesRank(character);

                    for(int i = 0; i < result.size(); i++){
                        dao.findIdPlayerInfoDb(result.get(i));
                        result.get(i).setIdChar(null);

                        if(!result.get(i).getDgId().equals("ALL")){
                            if(Integer.parseInt(result.get(i).getDgCount()) >= 10){
                                result.get(i).setDgStatus("Skilled");
                            }else{
                                result.get(i).setDgStatus("Rokkie");
                            }
                        }else{
                            character.setDgStatus(null); 
                        }
                    }
                    saidaJson(result, response);
                }else{
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
                }     
            }else{
                if(dgNome.equals("9027") || dgNome.equals("9916") || dgNome.equals("3203") || dgNome.equals("3126") || dgNome.equals("ALL")){

                    character.setUserName(charNome);
                    character.setDgId(dgNome);

                    if(!dao.findNamePlayerInfoDb(character)){
                        return;
                    }
                    ArrayList<Character> result = dao.findPlayerClearDgCount(character);
                    
                    if(result.isEmpty()){
                        return;
                    }

                    if(!character.getDgId().equals("ALL")){
                        if(Integer.parseInt(character.getDgCount()) >= 10){
                            character.setDgStatus("Skilled");
                        }else{
                            character.setDgStatus("Rokkie");
                        }
                    }else{
                       character.setDgStatus(null); 
                    }
                    
                    character.setIdChar(null);
                    saidaJson(result, response);

                }else{
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
                } 

            }
        }
    }
    
    protected void login (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String lNome = request.getParameter("nome");
        String lSenha = gerarHash(request.getParameter("senha"));
        
        
        if(validarNome(lNome,4,15)){
            
            request.setAttribute("erro","Falha no login, dados inválidos" );
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
            
        }else{
            user.setUserAccName(lNome);
            user.setUserSenha(lSenha);

            if(dao.login(user)){
                request.getSession().setAttribute("usernome", user.getUserAccName());
                request.getSession().setAttribute("userid", user.getIdAccount());
                request.getSession().setMaxInactiveInterval(60 * 60);

                request.setAttribute("alert","Login efetuado com sucesso!" );
                RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                rd.forward(request, response);
            }else{
                request.setAttribute("erro","Falha no login!" );
                RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                rd.forward(request, response);
            }

        }

    }
   
    protected void validaUser(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, InterruptedException {
        String nome = request.getParameter("user");
        
        if(validarNome(nome,4,15)){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
        }else{
            
            user.setUserName(nome);
            
            if(dao.checkUser(user)){
                outText(response,"1");
            }else{
                outText(response,"0");
            }
            
        }
        
    }
     
    
    
    protected void logOut (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        request.getSession().invalidate();
        request.setAttribute("alert","Logout efetuado com sucesso!" );
        RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
        rd.forward(request, response);

    }
  
    
    protected void main (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { 
        
        response.sendRedirect("index.jsp");
    
    }
    
    
    protected void register (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { 
        
        String rNome = request.getParameter("nome");
        String rSenha = request.getParameter("senha");
        String rCSenha = request.getParameter("cSenha");
        String rEmail = request.getParameter("email");
        
        if(validarNome(rNome, 4, 15) || validaSenha(rSenha,rCSenha, 8) || validarEmail(rEmail,50)){
            
            request.setAttribute("erro","Falha no registro, dados inválidos!" );
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
        }else{
            
            user.setUserName(rNome);
            user.setUserEmail(rEmail);
            user.setUserSenha(gerarHash(rSenha));
            
            if(dao.register(user)){
                request.setAttribute("alert","Usuário registrado com sucesso!" );
                RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                rd.forward(request, response);
                
            }else{
                request.setAttribute("erro","Falha ao registrar usuário!" );
                RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                rd.forward(request, response);
            }
            
            
        }
        
    
    }
    
    
    
    
    
    
    //funções ==============================================================================================================
    
    private boolean validarNome(String input, int tamanhoMim, int tamanhiMax) {
        if(input == null){
            return true; 
            
        }else if(input.length() == 0 ){
            return true;
        }
        else if( input.length() > tamanhiMax) {
            return true;
        }else if(input.length() < tamanhoMim){
            return true;

        }else if(!input.matches("^[a-zA-Z0-9._]+$")){

            return true;
        }else{
            return false;
        }
    
    }

    private boolean validaSenha(String senha, String cSenha, int tamanho){
        if(senha == null || cSenha == null){
            return true;     
            
        }else if((senha.length() == 0) || (cSenha.length() == 0)){
            return true;

        }
        else if(senha.length() < tamanho) {
            return true;
        }
        else if(!senha.equals(cSenha)){
            return true;
        }
        else{
            return false;
        }
    }


    private boolean validarEmail(String input, int tamanho) {
        if(input == null){
            return true; 
            
        }else if(input.length() == 0 ){
            return true;
        }
        else if( input.length() > tamanho) {
            return true;
            
        }else if(!(input.contains("@")) || !(input.contains("."))){
            return true;
            
        }else if(!input.matches("^[a-zA-Z0-9@._]+$")){

            return true;
        }
        return false;
    }
    
    private static String gerarHash(String input){

	String toReturn = null;
	try {
	    MessageDigest digest = MessageDigest.getInstance("SHA-512");
	    digest.reset();
	    digest.update(input.getBytes("utf8"));
	    toReturn = String.format("%0128x", new BigInteger(1, digest.digest()));
	} catch (Exception e) {
	    e.printStackTrace();
	}
	
	return toReturn;
    } 
    
    private void outText(HttpServletResponse response, String text) throws ServletException, IOException{
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();
        out.print(text);
    }
   
    
    private void saidaJson(JavaBeans result, HttpServletResponse response){
        Gson gson = new Gson();
        String json = gson.toJson(result);
        
        try{
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
        }catch(Exception e){
            System.out.println(e);
        }
    }

    private void saidaJson(ArrayList<? extends JavaBeans> result, HttpServletResponse response){
        Gson gson = new Gson();
        String json = gson.toJson(result);
        
        try{
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
        }catch(Exception e){
            System.out.println(e);
        }
    }
    
}   
 