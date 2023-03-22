package model;


public class AtualizaPedido {
    
    DAO dao = new DAO();
    
    public void atualizaPedidoStatus(Order order){
        
        if(!dao.atualizaOrderStatus(order)){
            
            System.out.println("\nFalha na alteracao do status do pedido: "+order.getExternalId());
        } 
    }
    
    
    
    public void entregaPedido(Order order){
        
        if(!dao.getOrder(order)){
        
            System.out.println("\nFalha ao obter dados do pedido no banco MySQL, pedido: "+order.getExternalId());
        }
        
        if(order.getOfferType() == 1){
            
            if(!dao.entregaOrderTikat(order)){
           
                System.out.println("\nFalha ao adcionar Tikats a conta: "+order.getIdAccount()+" Pedido:"+order.getExternalId());
            }
        }// codigo adcional que para conversar com a API do tera ainda não disponivel!
        
        

        
        
        
    }
    
    
}
