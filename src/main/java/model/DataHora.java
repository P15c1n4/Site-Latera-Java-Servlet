package model;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataHora {

    
    public String dataHora(String time){
        try {
            String inputDateStr = String.valueOf(time);
            DateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date inputDate;
            inputDate = inputDateFormat.parse(inputDateStr);
            DateFormat outputDateFormat1 = new SimpleDateFormat("dd/MM/YYYY");
            DateFormat outputDateFormat2 = new SimpleDateFormat("HH:mm");
            String outputDateStr = outputDateFormat1.format(inputDate)+" as "+outputDateFormat2.format(inputDate);
            
            return outputDateStr;
        } catch (ParseException ex) {
            System.out.println(ex);
            return "";
        }

    }
    
    
    public String dataDia(String time){
        try {
            String inputDateStr = String.valueOf(time);
            DateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date inputDate;
            inputDate = inputDateFormat.parse(inputDateStr);
            DateFormat outputDateFormat = new SimpleDateFormat("dd/MM/YYYY");
            String outputDateStr = outputDateFormat.format(inputDate);

            return outputDateStr;
        } catch (ParseException ex) {
            System.out.println(ex);
            return "";
        }

    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}
