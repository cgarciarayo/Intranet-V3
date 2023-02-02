package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.lang.NonNull;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.List;

public interface VacacionesAuxService {

    VcSolicitudesVacaciones cancelHolidaysWhenSavingSpecialDays(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException;

    // Devuelve los dias laborables (jornadas sin dias especiales ni fines de semana) entre 2 fechas
    List<Date> getWorkdaysBetweenDates(java.sql.Date fechaInicio, java.sql.Date fechaFin, Integer idOficina) throws IntranetException;

    // Obtiene fecha de caducidad y dias de vacaciones en una oficina para un año concreto
    CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOficina, Integer periodo) throws IntranetException;

    // Devuelve el bojeto calendario asociado a la fecha de entrada
    CaCalendarios getCalendarByDate(@NonNull Date fecha, Integer idOficina) throws IntranetException;
}
