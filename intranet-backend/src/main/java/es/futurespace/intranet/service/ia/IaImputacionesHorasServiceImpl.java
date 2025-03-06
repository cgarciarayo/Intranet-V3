package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.excel.ConsultaIAsEmpleadoExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;


@Service
@Log4j2
public class IaImputacionesHorasServiceImpl implements IaImputacionesHorasService {

    /* Constantes de clase */

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;
    private final IaImputacionesProyectosRepository iaImputacionesProyectosRepository;
    private final ConsultaIAsEmpleadoExcelView consultaIAsEmpleadoExcelView;
    private final CalendarioService calendarioService;
    private final EmpleadosRepository empleadosRepository;

    public IaImputacionesHorasServiceImpl(IaImputacionesHorasRepository iaImputacionesHorasRepository,
                                          IaImputacionesProyectosRepository iaImputacionesProyectosRepository,
                                          ConsultaIAsEmpleadoExcelView consultaIAsEmpleadoExcelView,
                                          CalendarioService calendarioService, EmpleadosRepository empleadosRepository) {
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
        this.iaImputacionesProyectosRepository = iaImputacionesProyectosRepository;
        this.consultaIAsEmpleadoExcelView = consultaIAsEmpleadoExcelView;
        this.calendarioService = calendarioService;
        this.empleadosRepository = empleadosRepository;
    }


    /**
     * Método que devolverá una lista de imputaciones del empleado
     **/

    @Override
    public List<ImputacionesEmpleadoDTO> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<ImputacionesEmpleadoDTO> listIAsEmployee = new ArrayList<>();
        try {
            List<IaImputacionesHoras> ias = iaImputacionesHorasRepository.obtenerImputacionesEmpleado(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion);
            for (IaImputacionesHoras ia : ias) {

                ImputacionesEmpleadoDTO iaEmployee = new ImputacionesEmpleadoDTO();

                iaEmployee.setCodigo(ia.getImputacionProyecto().getIdProyecto());
                iaEmployee.setNombre(ia.getImputacionProyecto().getProyecto().getNombre());
                iaEmployee.setUnidad(ia.getImputacionProyecto().getProyecto().getUnidadEjecucion() != null ? ia.getImputacionProyecto().getProyecto().getUnidadEjecucion().getNombre() : "");
                iaEmployee.setActividad(ia.getImputacionProyecto().getTipoActividad().getNombre());
                iaEmployee.setFecha(new java.sql.Date(ia.getFechaImputacion().getTime()));
                iaEmployee.setHorasImputadas(ia.getHorasImputadas());
                iaEmployee.setEstado(ia.getImputacionProyecto().getEstadoImputacion().getNombre());

                listIAsEmployee.add(iaEmployee);

            }
            return listIAsEmployee;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    @Override
    public ModelAndView getIAConsultaEmpleadoExcel(Integer idCiaEmpleado,
                                                   Date fechaInicio,
                                                   Date fechaFin,
                                                   List<Integer> idProyecto,
                                                   List<Integer> idUnidadEjecucion,
                                                   HttpServletResponse response,
                                                   String userLogged)
            throws IntranetException {

        List<ImputacionesEmpleadoDTO> result = searchIasEmployee(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion);

        Map<String, Object> mapaAuxiliar = new HashMap<>();
        mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, result);
        mapaAuxiliar.put(Constants.ESTADO_FECHA, fechaInicio);
        mapaAuxiliar.put(Constants.ESTADO_FECHA2, fechaFin);

        List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin);
        mapaAuxiliar.put(Constants.ESTADO_FECHA3, calendarios);

        String strFInicio = fechaInicio.toString();
        String strFFin = fechaFin.toString();
        response.setHeader(Constants.CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaEmpleado" + strFInicio + "-" + strFFin + ".xlsx\"");

        return new ModelAndView(consultaIAsEmpleadoExcelView, mapaAuxiliar);
    }

    /**
     * Método que devuelve los empleados que no han imputado a un proyecto en un período, pero sí en los dos anteriores
     *
     * @param idProyecto  id del proyecto
     * @param fechaInicio fecha de inicio del período de imputación
     * @param fechaFin    fecha de fin del período de imputación
     * @return devuelve el idCia, nombre y apellidos de los empleados
     */
    @Override
    public List<EmEmpleados> getEmpleadosSinImputacion(Integer idProyecto, String fechaInicio, String fechaFin) {

        LocalDate dateFechaInicio = LocalDate.parse(fechaInicio);
        LocalDate dateFechaFin = LocalDate.parse(fechaFin);

        //Empleados período actual
        List<Integer> empleadosPeriodoActual;
        //Empleados último período
        List<Integer> empleadosPeriodoAnterior;
        //Empleados penúltimo período
        List<Integer> empleadosPeriodoAnterior2;

        Date ultimoPeriodoFechaInicio = Date.valueOf(dateFechaInicio.minusDays(7));
        Date ultimoPeriodoFechaFin = Date.valueOf(dateFechaFin.minusDays(7));
        Date penultimoPeriodoFechaInicio = Date.valueOf(dateFechaInicio.minusDays(14));
        Date penultimoPeriodoFechaFin = Date.valueOf(dateFechaFin.minusDays(14));

        if (idProyecto != 0) {
            //Empleados período actual
            empleadosPeriodoActual = iaImputacionesHorasRepository.obtenerIdEmpleadosPorFechasProyecto(idProyecto, Date.valueOf(fechaInicio), Date.valueOf(fechaFin));
            //Empleados último período
            empleadosPeriodoAnterior = iaImputacionesHorasRepository.obtenerIdEmpleadosPorFechasProyecto(idProyecto, ultimoPeriodoFechaInicio, ultimoPeriodoFechaFin);
            //Empleados penúltimo período
            empleadosPeriodoAnterior2 = iaImputacionesHorasRepository.obtenerIdEmpleadosPorFechasProyecto(idProyecto, penultimoPeriodoFechaInicio, penultimoPeriodoFechaFin);
            // Me quedo con los empleados que aparecen en el ultimo período y en el anterior
            empleadosPeriodoAnterior.retainAll(empleadosPeriodoAnterior2);

            //Elimino los empleados que sí que han imputado en el período actual
            empleadosPeriodoAnterior.removeAll(empleadosPeriodoActual);

            List<EmEmpleados> empleadosSinIA = new ArrayList<>();

            for (Integer idCia : empleadosPeriodoAnterior) {
                EmEmpleados empleado = empleadosRepository.getEmployeeNameByidCia(idCia);
                empleado.setIdCiaEmpleado(idCia);

                empleadosSinIA.add(empleado);
            }

            return empleadosSinIA;
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * Calcula el total de horas imputadas para un proyecto específico y todos sus subproyectos.
     * Este método utiliza una consulta en el repositorio para sumar todas las horas imputadas que están
     * directamente relacionadas con el id del proyecto principal y sus subproyectos.
     *
     * @param idProyectoPadre El identificador del proyecto padre para el cual se desean calcular las horas imputadas.
     * @return La suma de todas las horas imputadas a este proyecto y sus subproyectos.
     * @throws IntranetException Si ocurre un error durante la consulta de la base de datos, se lanza una excepción con detalles del error.
     */
    @Override
    public double getTotalHorasImputadasByProyectoPadre(Integer idProyectoPadre) throws IntranetException {
        try {
            // Intenta obtener la suma de todas las horas imputadas a los subproyectos del proyecto padre especificado.
            return iaImputacionesHorasRepository.sumHorasByProyectoPadre(idProyectoPadre).orElse(0.0);
        } catch (Exception e) {
            // Registra el error y lanza una excepción personalizada con detalles del error.
            log.error("Error al calcular el total de horas imputadas para el proyecto padre con ID: {}", idProyectoPadre, e);
            throw new IntranetException("Error al calcular el total de horas imputadas para el proyecto padre. Causa: " + e.getMessage());
        }
    }

    @Override
    public double getTotalHorasImputadasByProyectoPadreActividad21(Integer idProyectoPadre) throws IntranetException {
        try {
            // Intenta obtener la suma de todas las horas imputadas a los subproyectos del proyecto padre especificado.
            return iaImputacionesHorasRepository.sumHorasByProyectoPadreActividad21(idProyectoPadre).orElse(0.0);
        } catch (Exception e) {
            // Registra el error y lanza una excepción personalizada con detalles del error.
            log.error("Error al calcular el total de horas imputadas para el proyecto padre con ID: {}", idProyectoPadre, e);
            throw new IntranetException("Error al calcular el total de horas imputadas para el proyecto padre. Causa: " + e.getMessage());
        }
    }
}
