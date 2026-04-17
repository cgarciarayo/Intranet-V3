package es.futurespace.intranet.utils;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Objects;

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
     * Format year date.
     *
     * @param fecha the fecha
     * @return the string
     */
    public static Integer getYear(java.util.Date fecha) {
        SimpleDateFormat formato = new SimpleDateFormat(Constants.YEAR_FORMAT);
        return Integer.valueOf(formato.format(fecha));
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

    /**
     * Validar que la fecha de inicio no sea posterior a la fecha fin.
     *
     * @param fechaInicio the fechaInicio
     * @param fechaFin the fechaFin
     * @throws IntranetException the intranet exception
     */
    public static void validarInicioAnteriorFin(Date fechaInicio, Date fechaFin) throws IntranetException {
        // Comprueba que la fecha de inicio es menor a la fecha final
        if (fechaInicio.after(fechaFin)) {
            throw new IntranetException(SecurityUtils.getCurrentUserLogin() + LogConstants.LOG_ERROR_VALIDAR_FECHAS +
                    LogConstants.LOG_FECHA_INICIO + fechaInicio +
                    LogConstants.LOG_FECHA_FIN + fechaFin.toString());
        }
    }

    public static LocalDate convertToLocalDate(Date dateToConvert) {
        return new java.util.Date(dateToConvert.getTime()).toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    public static Date convertToDate(LocalDate dateToConvert) {
        return Date.valueOf(dateToConvert);
    }

    public static boolean isSameMonth(Date firstDate, Date secondDate) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy MMMM");
        return Objects.equals(formatter.format(firstDate), formatter.format(secondDate));
    }

    public static Date parseDate(String date) {
        if (date == null || date.isEmpty()) {
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd"); // Cambia el formato según tus necesidades
        try {
            return (Date) formatter.parse(date);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + date, e);
        }
    }
}
