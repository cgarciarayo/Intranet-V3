package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.PLEquipoDeTrabajoDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.exception.IntranetException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.util.List;

public interface VistaPLEquipoDeTrabajoService {

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     * @throws IntranetException
     */
    List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleado(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Boolean filterActive) throws IntranetException;

    /**
     * Método que devuelve un objeto ModelAndView necesario para la construcción de un excel
     * @param equipoTrabajo
     * @param response
     * @return Un objeto ModelAndView
     * @throws IntranetException
     */
    ModelAndView getPLEquipoTrabajoExcel(List<PLEquipoDeTrabajoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException;

    /**
     * Método que tranforma una Lista de Entidades PrEquiposTrabajo en una lista de PLEquipoDeTrabajoDTO
     * @param empleadosEquiposDeTrabajo
     * @return Una lista con los equipos de trabajo
     */
    List<PLEquipoDeTrabajoDTO> PLEquiposDeTrabajoEmpleadoMapper(List<PrEquiposTrabajo> empleadosEquiposDeTrabajo);

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado, la Fecha Inicio y de Fin del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin);

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado y la Fecha Inicio del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(Integer idCiaEmpleado, Date fechaInicio);

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleado(Integer idCiaEmpleado);
}
