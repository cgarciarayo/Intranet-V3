package es.futurespace.intranet.utils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Este servicio se utiliza para contener las validaciones comunes de los metodos
 * del back que reciben peticiones del front.
 * Es recomendable añadir aqui de forma generica aquellos metodos que puedan usarse es mas de una ocasion.
 *
 * */
@Service
public class ValidationService {

    ///////////////////////////////////////////////
    // Validaciones de nulos o parametros vacios//
    /////////////////////////////////////////////

    // Comprueba si una coleccion es nula o esta vacia. Devuelve True si es asi.
    public static boolean isNullOrEmpty( final Collection< ? > c ) {
        return c == null || c.isEmpty();
    }

    // Comprueba si un mapa es nulo o esta vacio.  Devuelve True si es asi.
    public static boolean isNullOrEmpty( final Map< ?, ? > m ) {
        return m == null || m.isEmpty();
    }

    // Comprueba si un array es nulo o esta vacio.  Devuelve True si es asi.
    public static boolean isNullOrEmpty(Object[] array) {
        return (array == null || array.length == 0);
    }

    // Comprueba si un String es nulo o esta vacio. Devuelve True si es asi.
    public static boolean isNullOrEmpty(String str){
        return (str==null || str.trim().isEmpty());
    }

    ///////////////////////////////////////////////
    // Validaciones de Fechas                   //
    /////////////////////////////////////////////

    // Comprueba si una fecha esta dentro del rango correcto,
    // es decir no puedes introducir como fecha el 32 de enero
    public static boolean isDateRangeValid(Date date){
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        cal.setTime(date);
        try {
            cal.getTime();
            return true;
        }
        catch (Exception e) {
            System.out.println("Invalid date Range");
            return false;
        }
    }

    // comprueba si una fecha esta antes que otra
    public static boolean isDate1BeforeDate2(Date date1,Date date2){
       return date1.before(date2);
    }

    // comprueba si una fecha esta despues de otra
    public static boolean isDate1AfterDate2(Date date1,Date date2){
        return date1.after(date2);
    }


    // comprueba si una fecha esta despues de otra o es igual
    public static boolean isDate1AfterDate2OrEquals(Date date1,Date date2){
        return (date1.after(date2) || date1.equals(date2));
    }

    // comprueba si una fecha esta antes que otra o es igual
    public static boolean isDate1BeforeDate2OrEquals(Date date1,Date date2){
        return (date1.before(date2) || date1.equals(date2));
    }

    // comprueba si una fecha es mayor o igual al dia actual
    public static boolean isDateAfterOrEqualToday(Date date){
        Date today = new Date();
        return (date.after(today)|| DateUtils.isSameDay(date,today));
    }

    ///////////////////////////////////////////////
    // Validaciones de Strings                   //
    /////////////////////////////////////////////

    // Validar si un string tiene caracteres especialies. Devuelve true si contiene caracteres especiales.
    public static boolean containsSpecialCharacters(String cadena){

//       return !Pattern.matches("^[a-zA-Z-_]*$", cadena);
//       return !(Pattern.matches("^[\\p{L}\\s.’\\-,_()+]+$", cadena));
//        Pattern pattern = Pattern.compile(
//                "# Match a valid Windows filename (unspecified file system).          \n" +
//                        "^                                # Anchor to start of string.        \n" +
//                        "(?!                              # Assert filename is not: CON, PRN, \n" +
//                        "  (?:                            # AUX, NUL, COM1, COM2, COM3, COM4, \n" +
//                        "    CON|PRN|AUX|NUL|             # COM5, COM6, COM7, COM8, COM9,     \n" +
//                        "    COM[1-9]|LPT[1-9]            # LPT1, LPT2, LPT3, LPT4, LPT5,     \n" +
//                        "  )                              # LPT6, LPT7, LPT8, and LPT9...     \n" +
//                        "  (?:\\.[^.]*)?                  # followed by optional extension    \n" +
//                        "  $                              # and end of string                 \n" +
//                        ")                                # End negative lookahead assertion. \n" +
//                        "[^<>:\"/\\\\|?*\\x00-\\x1F]*     # Zero or more valid filename chars.\n" +
//                        "[^<>:\"/\\\\|?*\\x00-\\x1F\\ .]  # Last char is not a space or dot.  \n" +
//                        "$                                # Anchor to end of string.            ",
//                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.COMMENTS);

        Pattern pattern = Pattern.compile(
                "[^<>\"/\\\\|?*\\x00-\\x1F]*");
        Matcher matcher = pattern.matcher(cadena);
        boolean isMatch = matcher.matches();
        return !isMatch;
    }

    public static <T> boolean hasRepeatedElements(List<T> elemList){
        final HashSet<T> elementsOfList = new HashSet<>();
        for(T element : elemList){
            if(!elementsOfList.add(element)) // If add returns false, it means it already was there
                return true;
        }
        return false;
    }




















}
