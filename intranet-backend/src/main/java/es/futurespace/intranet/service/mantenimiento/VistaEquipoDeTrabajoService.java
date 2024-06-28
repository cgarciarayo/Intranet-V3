package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.dto.mantenimiento.EquipoDeTrabajoEmpleadoDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.exception.IntranetException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.util.List;

/**
 * Interfaz con los métodos para la vista de equipos de trabajo de un empleado
 */
public interface VistaEquipoDeTrabajoService {
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleado(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin) throws IntranetException;
    ModelAndView getEquipoTrabajoExcel(List<EquipoDeTrabajoEmpleadoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException;
    List<EquipoDeTrabajoEmpleadoDTO> EquiposDeTrabajoEmpleadoMapper(List<PrEquiposTrabajo> empleadosEquiposDeTrabajo);
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin);
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(Integer idCiaEmpleado, Date fechaInicio);
    List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleado(Integer idCiaEmpleado);
}
