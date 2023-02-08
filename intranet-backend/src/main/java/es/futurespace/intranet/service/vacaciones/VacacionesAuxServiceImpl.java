package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.SecurityUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class VacacionesAuxServiceImpl implements VacacionesAuxService {

    private final VacacionesService vacacionesService;
    private final CalendarioService calendarioService;

    @Autowired
    public VacacionesAuxServiceImpl(VacacionesService vacacionesService, CalendarioService calendarioService) {
        this.vacacionesService = vacacionesService;
        this.calendarioService = calendarioService;
    }

    @Override
    public VcSolicitudesVacaciones cancelHolidaysWhenSavingSpecialDays(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            return vacacionesService.cancelVacationRequest(idSolicitudVacaciones, userUidCia);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @Override
    public List<Date> getWorkdaysBetweenDates(java.sql.Date fechaInicio, java.sql.Date fechaFin, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            return calendarioService.getWorkdaysBetweenDates(fechaInicio, fechaFin, idOficina);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @Override
    public CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOficina, Integer periodo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            return calendarioService.getVacationDataByIdOfficeAndYear(idOficina, periodo);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @Override
    public CaCalendarios getCalendarByDate(Date fecha, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            return calendarioService.getCalendarByDate(fecha, idOficina);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }
}
