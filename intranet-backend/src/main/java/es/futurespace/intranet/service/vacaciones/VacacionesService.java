package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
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
    /*
    METODOS USANDOS EN CONSULTAS
     */
     List<EmPeticionesVacaciones> getPeticionesVacaciones(@RequestParam String periodo,
                                                                 @RequestParam List<Integer> idsEmpleados,
                                                                 @RequestParam List<Integer> idsEmpleadosManager,
                                                                 @RequestParam char estadoAbrev) throws IntranetException;
     List<EmPeticionesVacaciones> getPeticionesVacacionesPL(@RequestParam String periodo,
                                                                 @RequestParam List<Integer> idsEmpleados,
                                                                 @RequestParam List<Integer> idsProyectos,
                                                                 @RequestParam char estadoAbrev);

     List<EmPeticionesVacaciones> getPeticionesVacacionesManager(@RequestParam String periodo,
                                                                      @RequestParam List<Integer> idsEmpleados,
                                                                      @RequestParam char estadoAbrev) ;

    List<EmEmpleados> getEmpleadosManager(List<Integer> idsEmpleados, Date fIni, Date fFin);

    JSONObject serializaPeticionVacaciones(List<EmPeticionesVacaciones> peticiones, Date fInicio, Date fFin);

    ModelAndView RetornarModelAndView(String periodo, List<EmPeticionesVacaciones> peticiones, char estadoAbrev) ;

    JSONObject serializaDiasVacacionesManager(List<EmEmpleados> empleados) throws IntranetException;

    JSONObject serializaPeticionVacacionesPL(List<EmPeticionesVacaciones> peticiones, List<PrEquiposTrabajo> proyectosEmpleados, java.sql.Date fInicio, java.sql.Date fFin);

    JSONObject serializaPeticionVacacionesManager(List<EmPeticionesVacaciones> peticiones, java.sql.Date fInicio, java.sql.Date fFin);

    List<Long> getIdsEstadosDeVacaciones(char estadoDevacacionesAbreviado);


    /*
    Metodos Validacion de vacaciones
    */


    //Metodo que devuelve las todas solicitudes de vacaciones del manager seleccionado por su idCia
    List<EmPeticionesVacaciones> getHollidaysToValidate(Integer idCiaManager);

    //Metodo que devuelve las todas solicitudes de vacaciones del manager seleccionado por su idCia
    void setHollidaysToAcept(Integer idEstadoVacaciones, String descripcion, Integer idCiaUsuarioModi, Integer idPeticionesVacaciones);
}
