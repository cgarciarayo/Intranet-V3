package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.sql.Date;
import java.util.List;
import java.util.Set;

public interface EquiposTrabajoService {

    void saveEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosList, Integer idProyecto) throws IntranetException, MessagingException;

    void updateEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosList, Integer idProyecto) throws IntranetException, MessagingException;

    void nuevoPeriodoEmpleadoEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosNuevos, List<EmpleadoEquipoDTO> empleadosRepetidos, Integer idProyecto) throws IntranetException, MessagingException;

    ModelAndView getEquipoTrabajoExcel(List<EmpleadoEquipoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException;

    List<PrEquiposTrabajo> findByIds(List<Integer> idsProyectos, String currentUserLogin) throws IntranetException;

    List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date date) throws IntranetException;

    void validateEquiposTrabajo(List<EmpleadoEquipoDTO> empleadosList, @NotNull PrProyectos proyecto) throws IntranetException;
}
