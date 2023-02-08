package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.exception.IntranetException;

public interface VacacionesAuxService {

    // Obtiene fecha de caducidad y dias de vacaciones en una oficina para un año concreto
    CaCalendariosVacaciones getVacationDataByIdOfficeAndYear(Integer idOficina, Integer periodo) throws IntranetException;

}
