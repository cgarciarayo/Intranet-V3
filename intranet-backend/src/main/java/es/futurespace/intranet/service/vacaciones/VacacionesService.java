package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.sql.Date;
import java.util.List;

public interface VacacionesService {

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que almacena las solicitudes de vacaciones
    List<VcPeriodosVacaciones> saveUserVacationPeriods(@NonNull List<Date> diasSolicitados, Integer idCiaEmpleado,String vista) throws IntranetException, MessagingException;

    //Metodo que devuelve las todas solicitudes de vacaciones del empleado seleccionado por su idCia
    List<ValidacionesVacacionesDTO> getUserVacationPeriods(Integer idCiaEmpleado) throws IntranetException;
    List<ValidacionesVacacionesDTO> getUserVacationPeriodsEstado(Integer idCiaEmpleado,Integer idEstadoVacaciones) throws IntranetException;

    List<ValidacionesVacacionesDTO> getVacacionesValidadasEmpleado() throws IntranetException;

    //Metodo que cancela una solicitud de vacaciones dada por su idPeticionesVacaciones
    VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException;
    void cancelAllRequestVacaciones(Integer userUidCia) throws IntranetException, MessagingException;

    //Gestor de envio de correos de vacaciones, envia correos de vacaciones para las operaicones de guardado, cancelacion, recordatorio y validacion

    ////////////////////////////////////////////////// Validacion \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que cambia el estado de una solicitud a disfrutada
    void enjoyVacationPeriod(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException;

    //Método que devuelve una lista con los empleados y sus solicitudes sin validar por el RT
    List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarPL(Integer userUidCia) throws IntranetException;

    //Método que devuelve una lista con los empleados pertenecientes a un proyecto y sus solicitudes
    List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesTeamWork() throws IntranetException;

    //Método que devuelve una lista de solicitudes de vacaciones pendientes de validar por el PL y el Manager
    List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarPLManager() throws IntranetException;

    //Método que devuelve una lista de solicitudes de vacaciones pendientes de validar por RRHH
    List<ValidacionesVacacionesDTO> getSolicitudesVacacionesPendienteValidarRRHH() throws IntranetException;

    //Método que devuelve una lista de solicitudes de vacaciones según el estado de la solicitud
    List<ValidacionesVacacionesDTO> findByIdEstadoVacaciones(Integer idEstadoVacaciones) throws IntranetException;

    Page<ValidacionesVacacionesDTO> findByIdEstadoVacacionesPageable(Pageable pageable, Integer idEstadoVacaciones, String filter) throws IntranetException ;

    List<ValidacionesVacacionesConflictoDTO> findConflictos(@NotNull Integer idSolicitud) throws IntranetException;
    //Método que devuelve una lista con los  proyectos
    List<Integer> findProyectos(@NotNull Integer idSolicitud) throws IntranetException;

    List<PrProyectos> comprobarFechaFinEquipoDeTrabajoEmpleado(Integer idCiaEmpleado, List<PrProyectos> projects, List<Date> diasSolicitados) throws IntranetException;

    ValidacionesVacacionesDTO updateValidationDTOByRRHH(ValidacionesVacacionesDTO validacionesVacacionesDTO) throws IntranetException, MessagingException;
    List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> getVacationRequestQuery(String originView, List<Integer> idEmpleadosList, List<Integer> idProyectos, List<Integer> idManagersList, Date fechaInicio, Date fechaFin, String estado) throws IntranetException;
    List<VacacionesPasadasDTO> getPastVacationDays(List<Integer> idEmpleadosList, List<Integer> idRTsList) throws IntranetException;

    List<ValidacionesVacacionesGroupByEmpleadoDTO> getSolicitudesVacacionesPendienteValidarByManager() throws IntranetException;
    List<PeriodosVacacionesDTO> getSolicitudesVacacionesEmpleadosPorManager() throws IntranetException;

    Integer checkResponseValidationSolicitudByPL(Integer idSolicitud, boolean isValidates, String comentario) throws IntranetException, MessagingException;

    void checkResponseValidationSolicitudByManager(Integer idSolicitud, boolean isValidates, String comentario) throws IntranetException;
    ModelAndView getConsultaExcel(String originView, List<Integer> idEmpleadosList, List<Integer> idProyectos, List<Integer> idManagersList, Date fechaInicio, Date fechaFin, String estado, List<String> proyectos, HttpServletResponse response, String userLogged) throws IntranetException;

    ModelAndView getConsultaExcelVacacionesRestantes(List<VacacionesRestantesDTO> listaVacacionesRestantes, HttpServletResponse response, String userLogged) throws IntranetException;

    ModelAndView getConsultaDiasVacacionesPasadasExcel(List<Integer> idEmpleadosList, List<Integer> idRTsList, HttpServletResponse response, String userLogged) throws IntranetException;
}
