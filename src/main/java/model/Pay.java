package model;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Pay {
    
    DAO dao = new DAO();
    
    public void geraPedido(HttpServletRequest request, HttpServletResponse response,Order order) throws ServletException, IOException, MPException, MPApiException{
        MercadoPagoConfig.setAccessToken("TEST-4820"); // Colocar Api Key MP =============================================================

        if(!dao.validaPrimeiroLogin(order)){
            
            request.setAttribute("erro","Você precisa ter logado no jogo pelo menos 1 vez!");
            RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/hall.jsp");
            rd.forward(request, response);
            return;
            
        }
        
        if(dao.getOffert(order)){
            
            order.setExternalId("ID_"+gerarHash(LocalTime.now().toString()).substring(0, 15).toUpperCase());
            order.setOrderStatus("pending");
            order.setIdAccount(request.getSession().getAttribute("userid").toString());
            order.setOderQuant(1);
            
            // Cria um item na preferência
            List items = new ArrayList<>();
            PreferenceItemRequest item = PreferenceItemRequest.builder()
                    .title(order.getOffertTitle())
                    .quantity(order.getOderQuant())
                    .unitPrice(new BigDecimal(order.getOffertPrice()))
                    .build();
            items.add(item);
            
            //Alternativa para receber notificação
//            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
//                    .success("http://piscina-play.ddns.net:8089/latera/end/pay")
//                    .failure("http://piscina-play.ddns.net:8089/latera/end/pay")
//                    .build();
    
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .notificationUrl("http://piscina-play.ddns.net:8089/latera/end/pay")
                    //.backUrls(backUrls)
                    .dateOfExpiration(OffsetDateTime.now().plusDays(3))
                    .externalReference(order.getExternalId())
                    .items(items)
                    .build();

            // Cria um objeto de preferência
            PreferenceClient client = new PreferenceClient();
            client.create(preferenceRequest);

            Preference preference = client.create(preferenceRequest);

            
            if(!dao.gravaOrder(order)){
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
                return;
            }

            response.sendRedirect(preference.getInitPoint());
        }
 
    }
    
    
    
    public void validaPedido (HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, MPException, MPApiException{
        Gson gson = new Gson();
        Order order = new Order();
        AtualizaPedido atualizapedido = new AtualizaPedido();            

        String requestBody = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));

        JsonObject jsonObject1 = gson.fromJson(requestBody, JsonObject.class);

        
        if (jsonObject1.has("type") && jsonObject1.get("type").getAsString().equals("payment")) {

            MercadoPagoConfig.setAccessToken("TEST-4820"); // Colocar Api Key MP =============================================================

            // Obter o valor do atributo "id"
            String id = jsonObject1.getAsJsonObject("data").get("id").getAsString();

            Long orderId = Long.valueOf(id);

            PaymentClient client = new PaymentClient();
            Payment p = client.get(orderId);
            
            order.setMpId(id);
            order.setExternalId(p.getExternalReference());
            order.setOrderStatus(p.getStatus());            
            
            
            if(p.getStatus().equals("approved")){
                
                //classe "AtualizaPedido" lida com a entrega e status de todo tipo de pedido
                atualizapedido.atualizaPedidoStatus(order);
                
                //classe "AtualizaPedido" lida com a entrega e status de todo tipo de pedido
                atualizapedido.entregaPedido(order);
            }    
//            else if(p.getStatus().equals("expired")){
//                System.out.println("\n\n\n ==================================Expirou===================================\n\n\n");
//            
//            }else if(p.getStatus().equals("rejected")){
//                System.out.println("\n\n\n ==================================Regeitada===================================\n\n\n");
//            }
            
       
            
        }else{
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido");
        }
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
    
    

}