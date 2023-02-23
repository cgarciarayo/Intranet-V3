package es.futurespace.intranet.utils;

import es.futurespace.intranet.utils.constants.Constants;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class DateUtil {

    private DateUtil() {}

    /**
     * Format date string.
     *
     * @param fecha the fecha
     * @return the string
     */
    public static String formatDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        return formato.format(fecha);
    }

    /**
     * Format month date string.
     *
     * @param fecha the fecha
     * @return the string
     */
    public static String formatMonthDate(Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat(Constants.MONTH_FORMAT_MMMMYYYY);
        return formato.format(fecha);
    }


    /**
     * Sumar dias a una fecha.
     *
     * @param fecha the fecha
     * @param dias  the dias
     * @return the date
     */
    public static Date sumarDias(Date fecha, Integer dias) {
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        c.add(Calendar.DATE, dias);
        return new Date(c.getTimeInMillis());
    }

}
