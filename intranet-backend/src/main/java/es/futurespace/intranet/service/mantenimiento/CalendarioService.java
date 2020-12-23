package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.exception.IntranetException;

import java.util.List;

public interface CalendarioService {
    //Obtiene todas las jornadas del calendario
    CalendarioDTO getCalendario(String userLoggedIn, Integer idOficina) throws IntranetException;
    //Obtiene todos los dias del calendario
//    List<ClCalendario> getDaysCalendario(String userLoggedIn, Integer idOficina) throws IntranetException;
    //Da de alta un dia en el calendario
    List<ClCalendario> createDia(List<ClCalendario> dias, String userLoggedIn) throws Exception;
    //Da de alta un dia en el calendario
    ClCalendario createJornada(ClCalendario calendario, String userLoggedIn) throws Exception;
    //Modifica una jornada ya existente
    ClCalendario updateDay(ClCalendario clCalendario, String userLoggedIn) throws Exception;
    //Da de baja una jornada
    ClCalendario eliminarDia(Integer idCalendario, Integer idOficina, String userLoggedIn) throws Exception;
}
