package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;

import java.sql.Date;
import java.util.List;

public interface ImputacionesActividadService {

    List<Object> getProductivityReportOnDateRange(Date fechaInicio, Date fechaFina,
                                                             List<Integer> idsCiaEmpleados,
                                                             List<Integer> idsProyectos,
                                                             List<Integer> idsUnidadesEjecucion,
                                                             boolean conActividad,
                                                             List<Integer> idsTiposActividad);

    List<IaImputacionesActividad> getIaEmployee(Integer idCiaEmpleado, Date fechaInicio,
                                                Date fechaFin, List<Integer> idsProyectos,
                                                List<Integer> idsUnidadesEjecucion);
}
