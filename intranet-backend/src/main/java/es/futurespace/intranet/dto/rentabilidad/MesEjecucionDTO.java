package es.futurespace.intranet.dto.rentabilidad;

import es.futurespace.intranet.utils.constants.Constants;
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
        DateFormat format = new SimpleDateFormat(Constants.MONTH_FORMAT_MMMMYYYY);
        return format.parse(month);
    }
}