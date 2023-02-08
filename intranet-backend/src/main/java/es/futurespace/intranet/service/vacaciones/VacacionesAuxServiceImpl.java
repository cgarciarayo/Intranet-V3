package es.futurespace.intranet.service.vacaciones;


import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.SecurityUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class VacacionesAuxServiceImpl implements VacacionesAuxService {

    private final CalendarioService calendarioService;

    @Autowired
    public VacacionesAuxServiceImpl(CalendarioService calendarioService) {
        this.calendarioService = calendarioService;
    }

    @Override
    public CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOficina, Integer periodo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            return calendarioService.getVacationDataByIdOfficeAndYear(idOficina, periodo);
        } catch (IntranetException e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

}
