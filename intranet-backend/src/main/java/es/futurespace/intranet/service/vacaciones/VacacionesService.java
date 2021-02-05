package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.EmSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestParam;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.util.List;

public interface VacacionesService {

    /*
    METODOS USUADOS EN PETICIONES
     */
    //Metodo que devuelve todas las peticiones de vacaciones del año en curso
    List<EmSolicitudesVacaciones> getAllRequestHollidayCurrentYear(String userLoggedIn);

    //Obtiene el calendario de vacaciones del usuario dado por su idCia
    CalendarioDTO getUserVacationCalendar(Integer idCiaempleado, Integer idOficina) throws IntranetException;

    //Metodo que almacena las solicitudes de vacaciones
    List<EmSolicitudesVacaciones> saveHollidayRequests(List<EmSolicitudesVacaciones> peticionesVacacionesList);

    //Metodo que devuelve las todas solicitudes de vacaciones del empleado seleccionado por su idCia
    List<EmSolicitudesVacaciones> getUserHollidayRequests(Integer idCiaEmpleado);

    //Metodo que elimina una solicitud de vacaciones dada por su idPeticionesVacaciones
    EmSolicitudesVacaciones deleteHollidayRequest(Integer idPeticionesVacaciones);

    List<EmSolicitudesVacaciones> findPeticionesByDateAndByEmployees(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn);

    List<EmSolicitudesVacaciones> findAllPeticionesOfAllEmployeesByDate(Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn);
    /*
    METODOS USANDOS EN CONSULTAS
     */
     List<EmSolicitudesVacaciones> getPeticionesVacaciones(@RequestParam String periodo,
                                                           @RequestParam List<Integer> idsEmpleados,
                                                           @RequestParam List<Integer> idsEmpleadosManager,
                                                           @RequestParam char estadoAbrev) throws IntranetException;
     List<EmSolicitudesVacaciones> getPeticionesVacacionesPL(@RequestParam String periodo,
                                                             @RequestParam List<Integer> idsEmpleados,
                                                             @RequestParam List<Integer> idsProyectos,
                                                             @RequestParam char estadoAbrev);

     List<EmSolicitudesVacaciones> getPeticionesVacacionesManager(@RequestParam String periodo,
                                                                  @RequestParam List<Integer> idsEmpleados,
                                                                  @RequestParam char estadoAbrev) ;

    List<EmEmpleados> getEmpleadosManager(List<Integer> idsEmpleados, Date fIni, Date fFin);

    JSONObject serializaPeticionVacaciones(List<EmSolicitudesVacaciones> peticiones, Date fInicio, Date fFin);

    ModelAndView RetornarModelAndView(String periodo, List<EmSolicitudesVacaciones> peticiones, char estadoAbrev) ;

    JSONObject serializaDiasVacacionesManager(List<EmEmpleados> empleados) throws IntranetException;

    JSONObject serializaPeticionVacacionesPL(List<EmSolicitudesVacaciones> peticiones, List<PrEquiposTrabajo> proyectosEmpleados, java.sql.Date fInicio, java.sql.Date fFin);

    JSONObject serializaPeticionVacacionesManager(List<EmSolicitudesVacaciones> peticiones, java.sql.Date fInicio, java.sql.Date fFin);

    List<Long> getIdsEstadosDeVacaciones(char estadoDevacacionesAbreviado);


    /*
    Metodos Validacion de vacaciones
    */

    //Metodo que devuelve las todas solicitudes de vacaciones del PL seleccionado por su idCia
    List<EmSolicitudesVacaciones> getValidateByPL(Integer idCiaPL);

    //Metodo que devuelve las todas solicitudes de vacaciones del manager seleccionado por su idCia
    List<EmSolicitudesVacaciones> getValidateByManager(List<Integer> empleados);

    //Metodo que devuelve las todas solicitudes de vacaciones de RRHH seleccionado por su idCia
    List<EmSolicitudesVacaciones> getValidateByRRHH();

    //Metodo que actualiza el estado de la solicitud Aceptada
    boolean setHollidaysValidated(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi);

    //Metodo que actualiza el estado de la solicitud Rechazada
    boolean setHollidaysRejected(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi, String descripcion);

    EmSolicitudesVacaciones getSolicitudesVacaciones(Integer idSolicitudesVacaciones);

    boolean todoValidadoPL(Integer idSolicitudesVacaciones);
}
