package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.SolicitudesVacacionesDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestParam;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.web.servlet.ModelAndView;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.List;

public interface VacacionesService {

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que almacena las solicitudes de vacaciones
    List<VcSolicitudesVacaciones> saveUserVacationRequests(Integer idCiaEmpleado, List<VcSolicitudesVacaciones> peticionesVacacionesList) throws IntranetException, MessagingException;

    //Metodo que devuelve las todas solicitudes de vacaciones del empleado seleccionado por su idCia
    List<SolicitudesVacacionesDTO> getUserVacationRequests(Integer idCiaEmpleado) throws IntranetException;

    //Metodo que cancela una solicitud de vacaciones dada por su idPeticionesVacaciones
    VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException;

    //Gestor de envio de correos de vacaciones, envia correos de vacaciones para las operaicones de guardado, cancelacion, recordatorio y validacion
    void vacationRequestMailSender(VcSolicitudesVacaciones solicitudVacaciones, String tipoOperacion, Integer userUidCia) throws IntranetException, MessagingException;

    ////////////////////////////////////////////////// Validacion \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    //Metodo que cambia el estado de una solicitud a disfrutada
    void enjoyVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException;


    ////////////////////////////////////////////////// SIN REVISAR \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    ////////////////////////////////////////////////// Consulta \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    List<VcSolicitudesVacaciones> findPeticionesByDateAndByEmployees(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn);

    List<VcSolicitudesVacaciones> findAllPeticionesOfAllEmployeesByDate(Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn);

     List<VcSolicitudesVacaciones> getPeticionesVacaciones(@RequestParam String periodo,
                                                           @RequestParam List<Integer> idsEmpleados,
                                                           @RequestParam List<Integer> idsEmpleadosManager,
                                                           @RequestParam char estadoAbrev) throws IntranetException;
     List<VcSolicitudesVacaciones> getPeticionesVacacionesPL(@RequestParam String periodo,
                                                             @RequestParam List<Integer> idsEmpleados,
                                                             @RequestParam List<Integer> idsProyectos,
                                                             @RequestParam char estadoAbrev);

     List<VcSolicitudesVacaciones> getPeticionesVacacionesManager(@RequestParam String periodo,
                                                                  @RequestParam List<Integer> idsEmpleados,
                                                                  @RequestParam char estadoAbrev)  throws IntranetException;

    List<EmEmpleados> getEmpleadosManager(List<Integer> idsEmpleados, Date fIni, Date fFin);

    JSONObject serializaPeticionVacaciones(List<VcSolicitudesVacaciones> peticiones, Date fInicio, Date fFin);

    ModelAndView RetornarModelAndView(String periodo, List<VcSolicitudesVacaciones> peticiones, char estadoAbrev) ;

    JSONObject serializaDiasVacacionesManager(List<EmEmpleados> empleados) throws IntranetException;

    JSONObject serializaPeticionVacacionesPL(List<VcSolicitudesVacaciones> peticiones, List<PrEquiposTrabajo> proyectosEmpleados, java.sql.Date fInicio, java.sql.Date fFin);

    JSONObject serializaPeticionVacacionesManager(List<VcSolicitudesVacaciones> peticiones, java.sql.Date fInicio, java.sql.Date fFin);

    List<Long> getIdsEstadosDeVacaciones(char estadoDevacacionesAbreviado);

    /*Consutla generica usada por Project Lider, usada en consutlas por projectLider*/
    List<VcSolicitudesVacaciones> findPeticionesByProjectID(Date fechaInicio, Date fechaFin, List<Integer> idsProyecto, List<Long> idsEstados, String userLoggedIn);


    ////////////////////////////////////////////////// Validacion \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    //Metodo que devuelve las todas solicitudes de vacaciones del PL seleccionado por su idCia
    List<VcSolicitudesVacaciones> getValidateByPL(Integer idCiaPL);

    //Metodo que devuelve las todas solicitudes de vacaciones del manager seleccionado por su idCia
    List<VcSolicitudesVacaciones> getValidateByManager(List<Integer> empleados);

    //Metodo que devuelve las todas solicitudes de vacaciones de RRHH seleccionado por su idCia
    List<VcSolicitudesVacaciones> getValidateByRRHH();

    //Metodo que actualiza el estado de la solicitud Aceptada
    boolean setHollidaysValidated(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi);

    //Metodo que actualiza el estado de la solicitud Rechazada
    boolean setHollidaysRejected(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi, String descripcion);

    VcSolicitudesVacaciones getSolicitudesVacaciones(Integer idSolicitudesVacaciones);

    boolean todoValidadoPL(Integer idSolicitudesVacaciones, Integer idProyecto);
}
