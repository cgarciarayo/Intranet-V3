package es.futurespace.intranet.service.mantenimiento.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.lang.NonNull;

import jakarta.mail.MessagingException;
import java.sql.Date;
import java.util.List;

public interface CalendarioService {

    // Obtiene el calendario de una oficina en un año determinado
    List<CaCalendarios> getCalendarByIdOfficeAndYear(Integer idOficina, Integer year) throws IntranetException;

    // Obtiene los tipos de jornada asignados a una oficina durante un año
    List<CaTiposJornadas> getWorkdayTypesByIdOfficeAndYear(Integer idOficina, Integer year) throws IntranetException;

    // Obtiene fecha de caducidad y dias de vacaciones en una oficina para un año concreto
    CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOficina, Integer periodo) throws IntranetException;

    // Devuelve los dias laborables (jornadas sin dias especiales ni fines de semana) entre 2 fechas
    List<java.sql.Date> getWorkdaysBetweenDates(java.sql.Date fechaInicio, java.sql.Date fechaFin, Integer idOficina) throws IntranetException;

    // Devuelve los dias Future que hay entre 2 fechas
    List<java.sql.Date> getFutureDaysBetweenDates(java.sql.Date fechaInicio, java.sql.Date fechaFin, Integer idOficina) throws IntranetException;

    // Guarda o actualiza el tipo de jornada que se le pasa como parámetro
    List<CaTiposJornadas> saveOrUpdateWorkdayTypes(@NonNull List<CaTiposJornadas> tipoJornada) throws IntranetException;

    // Guarda o actualiza los datos de vacaciones que se le pasa como parámetro
    CaCalendariosVacaciones saveOrUpdateVacationData(@NonNull CaCalendariosVacaciones datosVacacaiones) throws IntranetException;

    // Guarda o actualiza los dias del calendario según la lista de entrada
    List<CaCalendarios> saveOrUpdateCalendar(@NonNull List<CaCalendarios> calendariosList) throws IntranetException, MessagingException;

    // Elimina los eventos de los dias del calendario según la lista de entrada
    List<CaCalendarios> deleteCalendar(List<CaCalendarios> calendariosList) throws IntranetException;

    //Devuelve los dias laborables de una oficina entre dos fechas
    Integer findWorkingDaysBetweenDates(Date fechaInicio, Date fechaFin, Integer idOficina) throws IntranetException;

    // Devuelve la fecha de caducidad de dias de vacaciones que esta activa ahora
    java.sql.Date getActiveExpirationDate();

    // Devuelve el bojeto calendario asociado a la fecha de entrada
    CaCalendarios getCalendarByDate(@NonNull Date fecha, Integer idOficina);

    // Obtiene los calendarios de un empleado en un rango de fechas
    List<CaCalendarios> getCalendarsByEmployeeAndDates(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) throws IntranetException;

    // Devuelve el año más reciente según el tipo de oficina
    public Integer getMaxAplicacionPeriodo(Integer idOficina);

    //Elimina una fecha de caducidad con un año en numero

    void  deleteCalendariosVacacionesPorAnio(Integer periodoAplicacion) throws IntranetException;

    //Activa el calendario del año y oficina correspondiente
    Integer activarCalendario(Integer idOficina, Integer periodoAplicacion);

    //Desactiva el calendario del año y oficina correspondiente
    Integer desactivarCalendario(Integer idOficina, Integer periodoAplicacion);

    List<Date> getWorkdaysBetweenDatesCron(Date fechaInicio, Date fechaFin, Integer idOficina);
}
