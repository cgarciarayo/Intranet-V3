package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface CalendarioService {
    //Obtiene todos los dias del calendario
    List<ClCalendario> getDaysCalendar(String userLoggedIn, Integer idOficina) throws IntranetException;
    //Da de alta un dia en el calendario
    ClCalendario createDay(ClCalendario clCalendario, String userLoggedIn) throws Exception;
    //Modifica una jornada ya existente
    ClCalendario updateDay(ClCalendario clCalendario, String userLoggedIn) throws Exception;
    //Da de baja una jornada
    ClCalendario dischargeDay(ClCalendario clCalendario, String userLoggedIn) throws Exception;
}
