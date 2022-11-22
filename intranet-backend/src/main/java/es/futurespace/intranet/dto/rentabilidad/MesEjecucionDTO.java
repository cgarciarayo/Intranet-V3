package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Data
public class MesEjecucionDTO {

    DateFormat format = new SimpleDateFormat("MMMM-yyyy");

    private String month;

    private Float earnings;

    private Float progress;

    public Date getFecha() throws ParseException {
        return format.parse(month);
    }
}