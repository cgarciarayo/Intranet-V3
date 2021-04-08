package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.vacaciones.VcVacacionesDatosGenerales;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public interface CalendarioService {
    //Obtiene todas las jornadas del calendario
    CalendarioDTO getCalendario(Integer idOficina, String userLoggedIn) throws IntranetException;
    //Obtiene todos los dias del calendario
//    List<ClCalendario> getDaysCalendario(String userLoggedIn, Integer idOficina) throws IntranetException;
    //Da de alta un dia en el calendario
    List<ClCalendario> createDia(List<ClCalendario> dias, String userLoggedIn) throws IntranetException;
    //Da de alta un dia en el calendario
    ClCalendario createJornada(ClCalendario calendario, String userLoggedIn) throws IntranetException;
    //Da de alta la fecha de caducidad de vacaciones
    VcVacacionesDatosGenerales createCaducidad(VcVacacionesDatosGenerales fechaCaducidad, String userLoggedIn) throws IntranetException;
    //Modifica una jornada ya existente
    ClCalendario updateJornada(List<ClCalendario> jornadasPrevias, String userLoggedIn) throws IntranetException;
    //Da de baja días especiales
    List<Integer> eliminarDias(List<Integer> dias, String userLoggedIn) throws IntranetException;
    //Dias future en un intervalo
    Integer getDiasFutureEnIntervalo(Date fechaInicio, Date fechaFin, Integer procedencia);
    //Devuelve la fecha de caducidad de vacaciones de la oficina dada
    java.sql.Date getFechaCaducidad(Integer idOficina) throws IntranetException;
    //Devuelve los dias laborables que hay entre dos fechas en la oficina dada
    List<LocalDate> getWorkdaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException;
}
