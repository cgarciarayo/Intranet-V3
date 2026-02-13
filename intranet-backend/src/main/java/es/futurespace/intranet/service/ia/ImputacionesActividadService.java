package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public interface ImputacionesActividadService {

    List<InformesProductividadDTO> getProductivityReportOnDateRange(Date fechaInicio, Date fechaFina,
                                                                    List<Integer> idsCiaEmpleados,
                                                                    List<Integer> idsProyectos,
                                                                    List<Integer> idsUnidadesEjecucion,
                                                                    List<Integer> lineasNegocio,
                                                                    boolean conActividad,
                                                                    List<Integer> idsTiposActividad);

    IAPorSemanaDTO getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idsCiaEmpleado) throws IntranetException;

    IAPorSemanaDTO getIARechazada(Integer idsCiaEmpleado, Date fechaFin, Date fechaInicio);

    Boolean saveIA(ImputacionActividadDTO imputacionActividadDTO, Integer controlVista) throws IntranetException;

    Boolean saveIALargoPlazo(ImputacionLargoPlazoDTO imputacionLargoPlazo) throws IntranetException;

    Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQuery(String originView,
                                                                                 List<Integer> idEmpleadoList,
                                                                                 Date fechaInicio,
                                                                                 Date fechaFin,
                                                                                 List<Integer> idManagerList,
                                                                                 List<Integer> idRTList,
                                                                                 List<Integer> idProyectoList,
                                                                                 List<Integer> idUnidadEjecucionList) throws IntranetException;
    List<EstadoValidacionManagerDTO> getValidationsManagers(Date fechaInicio, Date fechaFin, List<Integer> idsManagers) throws IntranetException;

    LinkedHashSet<String> getPeriodosValidaciones(Date fechaInicio, Date fechaFin);

    List<EstadoValidacionRTDTO> getValidationsRT(Date fechaInicio, Date fechaFin, List<Integer> idRT) throws IntranetException;

    List<ConsultaEstadoDTO> getEstadosImputacionesEmpleados(Date fechaInicio, Date fechaFin, Integer estado, List<Integer> empleados);

    ModelAndView getConsultaExcel(String originView,
                                  List<Integer> idEmpleadoList,
                                  Date fechaInicio,
                                  Date fechaFin,
                                  List<Integer> idManagerList,
                                  List<Integer> idRTList,
                                  List<Integer> idProyectoList,
                                  List<Integer> idUnidadEjecucionList,
                                  List<String> managerAndRTNames,
                                  HttpServletResponse response,
                                  String userLogged) throws IntranetException;

    ModelAndView exportInformesProductividad(List<InformesProductividadDTO> informes,
                                             Date fechaInicio,
                                             Date fechaFin,
                                             boolean conActividad,
                                             HttpServletResponse response);

    ModelAndView exportConsultaEstado(List<ConsultaEstadoDTO> consultaEstado,
                                      Date fechaInicio, Date fechaFin,
                                      List<Integer> idsCiaEmpleados,
                                      List<String> nombreEmpleados,
                                      String estado,
                                      HttpServletResponse response) throws IntranetException;

    ModelAndView getStatusValidationsExcel(Date fechaInicio,
                                           Date fechaFin,
                                           List<Integer> idManager,
                                           List<Integer> idRT,
                                           HttpServletResponse response,
                                           String userLogged) throws IntranetException;
    List<IAPorSemanaDTO> getIAVacacionesPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado);
    List<IAPorSemanaDTO> getIAPermisosPorSemana(Date fechaInicio, Date fechaFin, Integer idCiaEmpleado);

    void checkAndNotifyMissingIAs(List<EmEmpleados> empleados, Date start, Date end);
}
