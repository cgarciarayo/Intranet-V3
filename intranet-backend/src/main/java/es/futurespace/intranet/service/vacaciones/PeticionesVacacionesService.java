package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.util.List;

public interface PeticionesVacacionesService {

    //Metodo que devuelve todas las peticiones de vacaciones del año en curso
    List<EmPeticionesVacaciones> getAllRequestHollidayCurrentYear(String userLoggedIn);

    //Obtiene el calendario de vacaciones del usuario dado por su idCia
    CalendarioDTO getUserVacationCalendar(Integer idCiaempleado, Integer idOficina) throws IntranetException;

    //Metodo que almacena las solicitudes de vacaciones
    List<EmPeticionesVacaciones> saveHollidayRequests(List<EmPeticionesVacaciones> peticionesVacacionesList);

    //Metodo que devuelve las todas solicitudes de vacaciones del empleado seleccionado por su idCia
    List<EmPeticionesVacaciones> getUserHollidayRequests(Integer idCiaEmpleado);

    //Metodo que elimina una solicitud de vacaciones dada por su idPeticionesVacaciones
    EmPeticionesVacaciones deleteHollidayRequest(Integer idPeticionesVacaciones);

    List<EmPeticionesVacaciones> findPeticionesByDateAndByEmployees(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn);

    List<EmPeticionesVacaciones> findAllPeticionesOfAllEmployeesByDate(Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn);
}
