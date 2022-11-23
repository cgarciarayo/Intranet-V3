package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;

@Service
public class VacacionesAuxServiceImpl implements VacacionesAuxService {


    private static final Logger log = FsLogManager.getLogger(VacacionesAuxServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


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
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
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
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

    @Override
    public CaCalendarios getCalendarByDate(Date fecha, Integer idOficina) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            return calendarioService.getCalendarByDate(fecha, idOficina);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }

    }

}
