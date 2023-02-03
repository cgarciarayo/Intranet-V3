package es.futurespace.intranet.utils;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.commons.lang3.time.DateUtils;
import org.codehaus.plexus.util.StringUtils;

import java.util.Date;
import java.util.HashSet;
import java.util.List;

/**
 * Este servicio se utiliza para contener las validaciones comunes de los metodos
 * del back que reciben peticiones del front.
 * Es recomendable añadir aqui de forma generica aquellos metodos que puedan usarse es mas de una ocasion.
 */
public class ValidationUtils {

    private ValidationUtils() {}

    // comprueba si una fecha esta despues de otra
    public static boolean isDate1AfterDate2(Date date1, Date date2) {
        return date1.after(date2);
    }

    // comprueba si una fecha es mayor o igual al dia actual
    public static boolean isDateAfterOrEqualToday(Date date) {
        Date today = new Date();
        return (date.after(today) || DateUtils.isSameDay(date, today));
    }

    public static <T> boolean hasRepeatedElements(List<T> elemList) {
        final HashSet<T> elementsOfList = new HashSet<>();
        for (T element : elemList) {
            if (!elementsOfList.add(element)) // If add returns false, it means it already was there
                return true;
        }
        return false;
    }

    /**
     * Comprueba que el usuario esta logado.
     *
     * @param userLoggedIn the user logged in
     * @throws IntranetException the intranet exception
     */
    public static void comprobarLoginUsuario(String userLoggedIn) throws IntranetException {
        if (StringUtils.isBlank(userLoggedIn)) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

    /**
     * Comprueba que el usuario esta logado.
     *
     * @param idCiaUsuarioAlta the id cia usuario alta
     * @throws IntranetException the intranet exception
     */
    public static void comprobarLoginUsuario(Integer idCiaUsuarioAlta) throws IntranetException {
        if (idCiaUsuarioAlta == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

}
