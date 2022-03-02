package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ConsultaEstadoDTO;
import es.futurespace.intranet.dto.ia.ImputacionActividadDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.dto.ia.InformesProductividadDTO;
import es.futurespace.intranet.dto.ia.ValidadorDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import es.futurespace.intranet.entity.ia.IaImputacionesDia;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;

import java.sql.Date;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

public interface ImputacionesActividadService {

    List<InformesProductividadDTO> getProductivityReportOnDateRange(Date fechaInicio, Date fechaFina,
                                                                    List<Integer> idsCiaEmpleados,
                                                                    List<Integer> idsProyectos,
                                                                    List<Integer> idsUnidadesEjecucion,
                                                                    boolean conActividad,
                                                                    List<Integer> idsTiposActividad);

    List<List<IaImputacionesHoras>> getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idsCiaEmpleado);

    /*List<List<IaImputacionesDia>> getIAPorSemana(Date fechaInicio, Date fechaFin, Integer idsCiaEmpleado);*/

    List<List<IaImputacionesHoras>> getIARechazada(Integer idsCiaEmpleado, Date fechaFin, Date fechaInicio);

/*    List<List<IaImputacionesDia>> getIARechazada(Integer idsCiaEmpleado, Date fechaFin, Date fechaInicio);*/

    Boolean saveIA(ImputacionActividadDTO imputacionActividadDTO);

/*    Boolean saveIA(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<BigDecimal> idProyecto,
                   List<BigDecimal> tipoActividad, List<BigDecimal> idEstadoImputacion, List<BigDecimal> idImputacionProyecto, List<BigDecimal> L, List<BigDecimal> M, List<BigDecimal> X,
                   List<BigDecimal> J, List<BigDecimal> V, List<BigDecimal> S, List<BigDecimal> D);*/


    Boolean saveIALargoPlazo(/*Integer idCiaEmpleado, *//*Date fechaInicio, Date fechaFin,*/ImputacionLargoPlazoDTO imputacionLargoPlazo/*, ImputacionActividadDTO imputacionActividadDTOPrimeraSemana, ImputacionActividadDTO imputacionActividadDTOUltimaSemana*//*, List<Float> idProyecto,
                             List<Float> tipoActividad, List<Float> idImputacionProyecto, List<Float> horas*//*, List<Float> M, List<Float> X,
                             List<Float> J, List<Float> V, List<Float> S, List<Float> D*/);

/*    Boolean saveIALargoPlazoPorSemanas(*//*Integer idCiaEmpleado, *//*Date fechaInicio, Date fechaFin, ImputacionActividadDTO imputacionActividadDTO, ImputacionActividadDTO imputacionActividadDTOPrimeraSemana, ImputacionActividadDTO imputacionActividadDTOUltimaSemana*//*, List<Float> idProyecto,
                                                                  List<Float> tipoActividad, List<Float> idImputacionProyecto, List<Float> horas*//**//*, List<Float> M, List<Float> X,
                             List<Float> J, List<Float> V, List<Float> S, List<Float> D*//*);*/

/*    Boolean saveIALargoPlazo(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstado, List<BigDecimal> idProyecto,
                   List<BigDecimal> tipoActividad, List<BigDecimal> idEstadoImputacion, List<BigDecimal> idImputacionProyecto, List<BigDecimal> L, List<BigDecimal> M, List<BigDecimal> X,
                   List<BigDecimal> J, List<BigDecimal> V);*/

    Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryManager(List<Integer> idEmpleadoList,
                                                                                         Date fechaInicio,
                                                                                         Date fechaFin,
                                                                                         List<Integer> idProyectoList,
                                                                                         List<Integer> idUnidadEjecucionList) throws IntranetException, ParseException;

    Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryRT(List<Integer> idEmpleadoList,
                                                                                        Date fechaInicio,
                                                                                        Date fechaFin,
                                                                                        List<Integer> idProyectoList,
                                                                                        List<Integer> idUnidadEjecucionList) throws IntranetException, ParseException;

    Map<String, List<ImputacionesProyectoDTO>> getActivityAllocationRequestQueryAdmin(List<Integer> idEmpleadoList,
                                                                                       Date fechaInicio,
                                                                                       Date fechaFin,
                                                                                       List<Integer> idManagerList,
                                                                                       List<Integer> idRTList,
                                                                                       List<Integer> idUnidadEjecucionList) throws IntranetException;

    List<ValidadorDTO> getValidations(Date fechaInicio, Date fechaFin, List<Integer> idManager, List<Integer> idRT );

    Integer migrarDatosV2() throws IntranetException;

    List<ConsultaEstadoDTO> getEstadosImputacionesEmpleados(Date fechaInicio, Date fechaFin, Integer estado, List<Integer> empleados);

}
