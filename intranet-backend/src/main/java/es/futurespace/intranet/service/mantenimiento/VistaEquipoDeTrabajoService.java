package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.dto.mantenimiento.EquipoDeTrabajoEmpleadoDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.exception.IntranetException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaz con los métodos para la vista de equipos de trabajo de un empleado
 */
public interface VistaEquipoDeTrabajoService {
    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     * @throws IntranetException
     */
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleado(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Boolean filterActive) throws IntranetException;

    /**
     * Método que devuelve un objeto ModelAndView necesario para la construcción de un excel
     * @param equipoTrabajo
     * @param response
     * @return Un objeto ModelAndView
     * @throws IntranetException
     */
    ModelAndView getEquipoTrabajoExcel(List<EquipoDeTrabajoEmpleadoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException;

    /**
     * Método que tranforma una Lista de Entidades PrEquiposTrabajo en una lista de EquipoDeTrabajoEmpleadoDTO
     * @param empleadosEquiposDeTrabajo
     * @return Una lista con los equipos de trabajo
     */
    List<EquipoDeTrabajoEmpleadoDTO> EquiposDeTrabajoEmpleadoMapper(List<PrEquiposTrabajo> empleadosEquiposDeTrabajo);

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado pasando como parametro
     * el idCiaEmpleado, la Fecha Inicio y de Fin del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin);

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado pasando como parametro el idCiaEmpleado y la Fecha Inicio del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(Integer idCiaEmpleado, Date fechaInicio);

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado pasando como parametro solo el idCiaEmpleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleado(Integer idCiaEmpleado);

    List<PrEquiposTrabajo> getEquiposTrabajoByFechaAltaOrModiActive(LocalDate fecha);

}
