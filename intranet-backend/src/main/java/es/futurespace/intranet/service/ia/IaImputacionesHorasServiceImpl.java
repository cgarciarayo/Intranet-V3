package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.excel.ConsultaIAsEmpleadoExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class IaImputacionesHorasServiceImpl implements IaImputacionesHorasService {

    /* Constantes de clase */
    private static final String CONTENIDO_LITERAL = "contenido";
    private static final String CONTENT_DISPOSITION = "Content-Disposition";

    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final ConsultaIAsEmpleadoExcelView consultaIAsEmpleadoExcelView;
    private final CalendarioService calendarioService;
    private final EmpleadosRepository empleadosRepository;

    @Autowired
    public IaImputacionesHorasServiceImpl(IaImputacionesHorasRepository imputacionesHorasRepository,
                                          ConsultaIAsEmpleadoExcelView consultaIAsEmpleadoExcelView,
                                          CalendarioService calendarioService, EmpleadosRepository empleadosRepository) {
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.consultaIAsEmpleadoExcelView = consultaIAsEmpleadoExcelView;
        this.calendarioService = calendarioService;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * método para devolver todas las IAs, sin implementar en el controller
     **/
    @Override
    public List<IaImputacionesHoras> getAllIas() {
        return imputacionesHorasRepository.findAll();
    }


    /**
     * Método que devolverá una lista de imputaciones del empleado
     **/

    @Override
    public List<ImputacionesEmpleadoDTO> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) {

        List<ImputacionesEmpleadoDTO> listIAsEmployee = new ArrayList<>();
        try {
            List<IaImputacionesHoras> ias = imputacionesHorasRepository.getIAsEmployeeIAs(idCiaEmpleado, fechaInicio, fechaFin, idProyecto, idUnidadEjecucion);
            for (IaImputacionesHoras ia : ias) {
                if (ia.getHorasImputadas() > 0) { //si tiene horas imputadas se crea el objeto
                    ImputacionesEmpleadoDTO iaEmployee = new ImputacionesEmpleadoDTO();

                    iaEmployee.setCodigo(ia.getImputacionProyecto().getIdProyecto());
                    iaEmployee.setNombre(ia.getImputacionProyecto().getProyecto().getNombre());
                    iaEmployee.setUnidad(ia.getImputacionProyecto().getProyecto().getUnidadEjecucion() != null ? ia.getImputacionProyecto().getProyecto().getUnidadEjecucion().getNombre() : "");
                    iaEmployee.setActividad(ia.getImputacionProyecto().getTipoActividad().getNombre());
                    iaEmployee.setFecha(ia.getFechaImputacion());
                    iaEmployee.setHorasImputadas(ia.getHorasImputadas());
                    iaEmployee.setEstado(ia.getImputacionProyecto().getPeriodoImputacion().getEstadoImputacion().getNombre());

                    listIAsEmployee.add(iaEmployee);
                }
            }
            return listIAsEmployee;

        } catch (Exception e) {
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
        mapaAuxiliar.put(CONTENIDO_LITERAL, result);
        mapaAuxiliar.put("fechaInicio", fechaInicio);
        mapaAuxiliar.put("fechaFin", fechaFin);

        List<CaCalendarios> calendarios = calendarioService.getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin);
        mapaAuxiliar.put("calendarios", calendarios);

        String strFInicio = fechaInicio.toString();
        String strFFin = fechaFin.toString();
        response.setHeader(CONTENT_DISPOSITION, "attachment; filename=\"IAsConsultaEmpleado" + strFInicio + "-" + strFFin + ".xlsx\"");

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

    public List<EmEmpleados> getEmpleadosSinImputacion(Integer idProyecto, String fechaInicio, String fechaFin) {

        LocalDate dateFechaInicio = LocalDate.parse(fechaInicio);
        LocalDate dateFechaFin = LocalDate.parse(fechaFin);

        //Empleados período actual
        List<Integer> empleadosPeriodoActual = new ArrayList<>();
        //Empleados último período
        List<Integer> empleadosPeriodoAnterior = new ArrayList<>();
        //Empleados penúltimo período
        List<Integer> empleadosPeriodoAnterior2 = new ArrayList<>();

        Date ultimoPeriodoFechaInicio = Date.valueOf(dateFechaInicio.minusDays(7));
        Date ultimoPeriodoFechaFin = Date.valueOf(dateFechaFin.minusDays(7));
        Date penultimoPeriodoFechaInicio = Date.valueOf(dateFechaInicio.minusDays(14));
        Date penultimoPeriodoFechaFin = Date.valueOf(dateFechaFin.minusDays(14));

        if (idProyecto != 0) {
            //Empleados período actual
            empleadosPeriodoActual = imputacionesHorasRepository.getIdCiaEmpleadosByPeriodAndProject(idProyecto, Date.valueOf(fechaInicio), Date.valueOf(fechaFin));
            //Empleados último período
            empleadosPeriodoAnterior = imputacionesHorasRepository.getIdCiaEmpleadosByPeriodAndProject(idProyecto, ultimoPeriodoFechaInicio, ultimoPeriodoFechaFin);
            //Empleados penúltimo período
            empleadosPeriodoAnterior2 = imputacionesHorasRepository.getIdCiaEmpleadosByPeriodAndProject(idProyecto, penultimoPeriodoFechaInicio, penultimoPeriodoFechaFin);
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
            return null;
        }

    }
}
