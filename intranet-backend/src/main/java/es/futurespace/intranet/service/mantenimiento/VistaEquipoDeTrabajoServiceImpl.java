package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.EquipoDeTrabajoEmpleadoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.VistaEquipoDeTrabajoExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.VistaEquiposDeTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Data
@Service
@Log4j2
public class VistaEquipoDeTrabajoServiceImpl implements VistaEquipoDeTrabajoService{

    private final ProyectoRepository proyectoRepository;
    private final VistaEquiposDeTrabajoRepository equipoDeTrabajoRepository;
    private final EmpleadosRepository empleadosRepository;

    public VistaEquipoDeTrabajoServiceImpl(ProyectoRepository proyectoRepository,VistaEquiposDeTrabajoRepository equipoDeTrabajoRepository,EmpleadosRepository empleadosRepository) {
        this.proyectoRepository = proyectoRepository;
        this.equipoDeTrabajoRepository = equipoDeTrabajoRepository;
        this.empleadosRepository=empleadosRepository;
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     * @throws IntranetException
     */
    @Override
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleado(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
    if(filterActive){
        if(fechaInicio == null && fechaFin == null ){
            return getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoActive(idCiaEmpleado);
        }
        if(fechaInicio != null && fechaFin == null){
            return getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioActive(idCiaEmpleado,fechaInicio);
        }
        return getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFinActive(idCiaEmpleado,fechaInicio,fechaFin);
    }
    else{
        if(fechaInicio == null && fechaFin == null ){
            return getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleado(idCiaEmpleado);
        }
        if(fechaInicio != null && fechaFin == null){
            return getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(idCiaEmpleado,fechaInicio);
        }
    }
        return getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(idCiaEmpleado,fechaInicio,fechaFin);
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado pasando como parametro solo el idCiaEmpleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleado(Integer idCiaEmpleado){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findByIdCiaEmpleado(idCiaEmpleado);

        return EquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado pasando como parametro el idCiaEmpleado y la Fecha Inicio del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(Integer idCiaEmpleado, Date fechaInicio){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findEquiposTrabajoByEmpleadoAndFechaInicio(idCiaEmpleado, fechaInicio);

        return EquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado pasando como parametro
     * el idCiaEmpleado, la Fecha Inicio y de Fin del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.
                findEquiposTrabajoByEmpleadoAndFechasInicioFin(idCiaEmpleado, fechaInicio, fechaFin);

        return EquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado cuyos proyectos estén activos pasando como parametro solo el idCiaEmpleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoActive(Integer idCiaEmpleado){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findByIdCiaEmpleadoActive(idCiaEmpleado);

        return EquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado cuyos proyectos estén activos pasando como parametro el idCiaEmpleado y la Fecha Inicio del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioActive(Integer idCiaEmpleado, Date fechaInicio){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findEquiposTrabajoByEmpleadoAndFechaInicioActive(idCiaEmpleado, fechaInicio);

        return EquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo a los que pertenece un empleado cuyos proyectos estén activos pasando como parametro
     * el idCiaEmpleado, la Fecha Inicio y de Fin del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> getAllEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFinActive(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.
                findEquiposTrabajoByEmpleadoAndFechasInicioFinActive(idCiaEmpleado, fechaInicio, fechaFin);

        return EquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que tranforma una Lista de Entidades PrEquiposTrabajo en una lista de EquipoDeTrabajoEmpleadoDTO
     * @param empleadosEquiposDeTrabajo
     * @return Una lista con los equipos de trabajo
     */
    public List<EquipoDeTrabajoEmpleadoDTO> EquiposDeTrabajoEmpleadoMapper(List<PrEquiposTrabajo> empleadosEquiposDeTrabajo){
        List<EquipoDeTrabajoEmpleadoDTO> empleadosEquiposDeTrabajoDTO = new ArrayList<>();

        for (PrEquiposTrabajo equipo : empleadosEquiposDeTrabajo){
            EquipoDeTrabajoEmpleadoDTO equipoDeTrabajoEmpleadoDTO = new EquipoDeTrabajoEmpleadoDTO();
            PrProyectos proyecto = proyectoRepository.getProyectoById(equipo.getIdProyecto());
            Optional<EmEmpleados> proyectLeader = empleadosRepository.findByIdCiaEmpleado(proyecto.getIdCiaRT());
            equipoDeTrabajoEmpleadoDTO.setDedicacion(equipo.getDedicacion());
            equipoDeTrabajoEmpleadoDTO.setIdProyecto(equipo.getIdProyecto());
            equipoDeTrabajoEmpleadoDTO.setNombreProyecto(proyecto.getNombre());
            equipoDeTrabajoEmpleadoDTO.setProyectLeaderProyecto(proyectLeader.get().getNombre()+ " " +
                                                                proyectLeader.get().getPrimerApellido() + " " +
                                                                proyectLeader.get().getSegundoApellido());
            equipoDeTrabajoEmpleadoDTO.setFechaInicio(proyecto.getFechaInicio());
            equipoDeTrabajoEmpleadoDTO.setFechaFin(proyecto.getFechaFin());
            empleadosEquiposDeTrabajoDTO.add(equipoDeTrabajoEmpleadoDTO);
        }
        return empleadosEquiposDeTrabajoDTO;
    }

    /**
     * Método que devuelve un objeto ModelAndView necesario para la construcción de un excel
     * @param equipoTrabajo
     * @param response
     * @return Un objeto ModelAndView
     * @throws IntranetException
     */
    public ModelAndView getEquipoTrabajoExcel(List<EquipoDeTrabajoEmpleadoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EXPORTPROJECTEXCEL, userLoggedIn);

        try
        {
            Map<String, Object> mapaAuxiliar = new HashMap<>();
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, equipoTrabajo);

            response.setHeader("Content-Disposition", "attachment; filename=\"EquipoTrabajo.xlsx\"");
            VistaEquipoDeTrabajoExcelView equipoTrabajoExcelView = new VistaEquipoDeTrabajoExcelView();

            return new ModelAndView(equipoTrabajoExcelView, mapaAuxiliar);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PrEquiposTrabajo> getEquiposTrabajoByFechaAltaOrModiActive(LocalDate fecha) {
        LocalDateTime startOfDay = fecha.atStartOfDay();
        LocalDateTime endOfDay = fecha.atTime(LocalTime.MAX);

        // Convertimos LocalDateTime a java.util.Date usando ZoneId
        java.util.Date start = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        java.util.Date end = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());

        return equipoDeTrabajoRepository.findEquiposTrabajoByFechaAltaOrModi(start, end);
    }






}
