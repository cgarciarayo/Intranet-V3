package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.PLEquipoDeTrabajoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.VistaPLEquipoDeTrabajoExcelView;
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
import java.util.*;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Data
@Service
@Log4j2
public class VistaPLEquipoDeTrabajoServiceImpl implements VistaPLEquipoDeTrabajoService{
    private final ProyectoRepository proyectoRepository;
    private final VistaEquiposDeTrabajoRepository equipoDeTrabajoRepository;
    private final EmpleadosRepository empleadosRepository;

    public VistaPLEquipoDeTrabajoServiceImpl(ProyectoRepository proyectoRepository,VistaEquiposDeTrabajoRepository equipoDeTrabajoRepository,EmpleadosRepository empleadosRepository) {
        this.proyectoRepository = proyectoRepository;
        this.equipoDeTrabajoRepository = equipoDeTrabajoRepository;
        this.empleadosRepository=empleadosRepository;
    }

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     * @throws IntranetException
     */
    @Override
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleado(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if(filterActive){
            if(fechaInicio == null && fechaFin == null ){
                return getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoActive(idCiaEmpleado);
            }
            if(fechaInicio != null && fechaFin == null){
                return getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioActive(idCiaEmpleado,fechaInicio);
            }
            return getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFinActive(idCiaEmpleado,fechaInicio,fechaFin);
        }
        else{
            if(fechaInicio == null && fechaFin == null ){
                return getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleado(idCiaEmpleado);
            }
            if(fechaInicio != null && fechaFin == null){
                return getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(idCiaEmpleado,fechaInicio);
            }
        }
        return getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(idCiaEmpleado,fechaInicio,fechaFin);
    }

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleado(Integer idCiaEmpleado){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findPLEquiposTrabajoByIdCiaRT(idCiaEmpleado);

        return PLEquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado y la Fecha Inicio del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicio(Integer idCiaEmpleado, Date fechaInicio){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findPLEquiposTrabajoByIdCiaRTAndFechaInicio(idCiaEmpleado, fechaInicio);

        return PLEquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado, la Fecha Inicio y de Fin del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFin(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.
                findPLEquiposTrabajoByIdCiaRTAndFechasInicioFin(idCiaEmpleado, fechaInicio, fechaFin);

        return PLEquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }


    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoActive(Integer idCiaEmpleado){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findPLEquiposTrabajoByIdCiaRTActive(idCiaEmpleado);

        return PLEquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado y la Fecha Inicio del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioActive(Integer idCiaEmpleado, Date fechaInicio){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.findPLEquiposTrabajoByIdCiaRTAndFechaInicioActive(idCiaEmpleado, fechaInicio);

        return PLEquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que devuelve los equipos de trabajo que pertenecen a un Project Leader pasando como parámetro
     * el idCiaEmpleado, la Fecha Inicio y de Fin del proyecto
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> getAllPLEquiposDeTrabajoEmpleadoByIdCiaEmpleadoAndFechaInicioFinActive(Integer idCiaEmpleado,Date fechaInicio,Date fechaFin){

        List<PrEquiposTrabajo> empleadosEquiposDeTrabajo = equipoDeTrabajoRepository.
                findPLEquiposTrabajoByIdCiaRTAndFechasInicioFinActive(idCiaEmpleado, fechaInicio, fechaFin);

        return PLEquiposDeTrabajoEmpleadoMapper(empleadosEquiposDeTrabajo);
    }

    /**
     * Método que tranforma una Lista de Entidades PrEquiposTrabajo en una lista de PLEquipoDeTrabajoDTO
     * @param empleadosEquiposDeTrabajo
     * @return Una lista con los equipos de trabajo
     */
    public List<PLEquipoDeTrabajoDTO> PLEquiposDeTrabajoEmpleadoMapper(List<PrEquiposTrabajo> empleadosEquiposDeTrabajo){
        List<PLEquipoDeTrabajoDTO> plEquiposDeTrabajoDTO = new ArrayList<>();

        for (PrEquiposTrabajo equipo : empleadosEquiposDeTrabajo){
            PLEquipoDeTrabajoDTO plEquipoDeTrabajoEmpleadoDTO = new PLEquipoDeTrabajoDTO();
            PrProyectos proyecto = proyectoRepository.getProyectoById(equipo.getIdProyecto());
            Optional<EmEmpleados> empleado = empleadosRepository.findByIdCiaEmpleado(equipo.getIdCiaEmpleado());
            plEquipoDeTrabajoEmpleadoDTO.setIdCiaEmpleado(equipo.getIdCiaEmpleado());
            plEquipoDeTrabajoEmpleadoDTO.setNombreEmpleado(empleado.get().getNombre()+ " " +
                    empleado.get().getPrimerApellido() + " " +
                    empleado.get().getSegundoApellido());
            plEquipoDeTrabajoEmpleadoDTO.setIdProyecto(equipo.getIdProyecto());
            plEquipoDeTrabajoEmpleadoDTO.setNombreProyecto(proyecto.getNombre());
            plEquipoDeTrabajoEmpleadoDTO.setDedicacion(equipo.getDedicacion());
            plEquipoDeTrabajoEmpleadoDTO.setNombreProyecto(proyecto.getNombre());
            plEquipoDeTrabajoEmpleadoDTO.setFechaInicio(proyecto.getFechaInicio());
            plEquipoDeTrabajoEmpleadoDTO.setFechaFin(proyecto.getFechaFin());
            plEquiposDeTrabajoDTO.add(plEquipoDeTrabajoEmpleadoDTO);
        }
        return plEquiposDeTrabajoDTO;
    }

    /**
     * Método que devuelve un objeto ModelAndView necesario para la construcción de un excel
     * @param equipoTrabajo
     * @param response
     * @return Un objeto ModelAndView
     * @throws IntranetException
     */
    public ModelAndView getPLEquipoTrabajoExcel(List<PLEquipoDeTrabajoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EXPORTPROJECTEXCEL, userLoggedIn);

        try
        {
            Map<String, Object> mapaAuxiliar = new HashMap<>();
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, equipoTrabajo);

            response.setHeader("Content-Disposition", "attachment; filename=\"PLEquipoTrabajo.xlsx\"");
            VistaPLEquipoDeTrabajoExcelView equipoTrabajoExcelView = new VistaPLEquipoDeTrabajoExcelView();

            return new ModelAndView(equipoTrabajoExcelView, mapaAuxiliar);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
