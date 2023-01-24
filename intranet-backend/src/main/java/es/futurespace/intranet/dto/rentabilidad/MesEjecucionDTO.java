package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Data
public class MesEjecucionDTO {

    private String month;

    private Float earnings;

    private Float progress;

    public Date getFecha() throws ParseException {
        DateFormat format = new SimpleDateFormat("MMMM-yyyy");
        return format.parse(month);
    }
}