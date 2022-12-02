package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.util.Pair;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.ModelAndView;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.sql.Date;
import java.util.List;

public interface VacacionesService {

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que almacena las solicitudes de vacaciones
    List<VcPeriodosVacaciones> saveUserVacationPeriods(@NonNull List<Date> diasSolicitados, Integer idCiaEmpleado) throws IntranetException, MessagingException;

    //Metodo que devuelve las todas solicitudes de vacaciones del empleado seleccionado por su idCia
    List<ValidacionesVacacionesDTO> getUserVacationPeriods(Integer idCiaEmpleado) throws IntranetException;

    // Metodo que devuelve los validadores pendientes correspondientes a la solicitud dada por su id
    List<EmEmpleados> getPendingValidatorsOfVacationPeriod(Integer idSolicitudVacaciones);

    //Metodo que cancela una solicitud de vacaciones dada por su idPeticionesVacaciones
    VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException;
    //Gestor de envio de correos de vacaciones, envia correos de vacaciones para las operaicones de guardado, cancelacion, recordatorio y validacion


    ////////////////////////////////////////////////// Validacion \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que cambia el estado de una solicitud a disfrutada
    void enjoyVacationPeriod(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException;

    //Método que devuelve una lista con los empleados y sus solicitudes sin validar por el RT
    List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarPL(Integer userUidCia);

    //Método que devuelve una lista con los empleados pertenecientes a un proyecto y sus solicitudes
    List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesTeamWork();

    //Método que devuelve una lista de solicitudes de vacaciones pendientes de validar por el PL y el Manager
    List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarPLManager();

    //Método que devuelve una lista de solicitudes de vacaciones pendientes de validar por RRHH
    List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarRRHH();

    //Método que devuelve una lista de solicitudes de vacaciones según el estado de la solicitud
    List<ValidacionesVacacionesDTO> findByIdEstadoVacaciones(Integer idEstadoVacaciones);

    List<ValidacionesVacacionesConflictoDTO> findConflictos(@NotNull Integer idSolicitud);

    ValidacionesVacacionesDTO updateValidationDTOByRRHH(ValidacionesVacacionesDTO validacionesVacacionesDTO) throws IntranetException, MessagingException;
    List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQuery(String originView, List<Integer> idEmpleadosList, List<Integer> idProyectos, List<Integer> idManagersList, Date fechaInicio, Date fechaFin, String estado) throws IntranetException;
//    List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryAdmin(List<Integer> idEmpleadosList, List<Integer> idRTsList, Date fechaInicio, Date fechaFin, String estado) throws IntranetException;
//
//    List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryDirector(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin, String estado) throws IntranetException;
//
//    List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryManager(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin, String estado) throws IntranetException;

    List<VacacionesPasadasDTO> getPastVacationDays(List<Integer> idEmpleadosList, List<Integer> idRTsList) throws IntranetException;

//    List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQueryRT(List<Integer> idEmpleadosList, List<Integer> idProyectos, Date fechaInicio, Date fechaFin, String estado) throws IntranetException;

    List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarByManager() throws IntranetException;

    Integer checkResponseValidationSolicitudByPL(Integer idSolicitud, boolean isValidates, String comentario) throws IntranetException, MessagingException;

    void checkResponseValidationSolicitudByManager(Integer idSolicitud, boolean isValidates, String comentario) throws IntranetException;
    ModelAndView getConsultaExcel(String originView, List<Integer> idEmpleadosList, List<Integer> idProyectos, List<Integer> idManagersList, Date fechaInicio, Date fechaFin, String estado, List<String> proyectos, HttpServletResponse response, String userLogged) throws IntranetException;

//    ModelAndView getConsultaAdminExcel(List<Integer> idEmpleadosList, List<Integer> idRTsList, Date fechaInicio, Date fechaFin, String estado, HttpServletResponse response, String userLogged) throws IntranetException;
//
//    ModelAndView getConsultaDirectorExcel(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin, String estado, HttpServletResponse response, String userLogged) throws IntranetException;
//
//    ModelAndView getConsultaManagerExcel(List<Integer> idEmpleadosList, Date fechaInicio, Date fechaFin, String estado, HttpServletResponse response, String userLogged) throws IntranetException;
//
//    ModelAndView getConsultaRTExcel(List<Integer> idEmpleadosList, List<Integer> idProyectos, Date fechaInicio, Date fechaFin, String estado, List<String> proyectos, HttpServletResponse response, String userLogged) throws IntranetException;

    ModelAndView getConsultaDiasVacacionesPasadasExcel(List<Integer> idEmpleadosList, List<Integer> idRTsList, HttpServletResponse response, String userLogged) throws IntranetException;
}
