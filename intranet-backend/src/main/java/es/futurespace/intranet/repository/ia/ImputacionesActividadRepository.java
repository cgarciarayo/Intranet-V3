package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import javafx.util.Pair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface ImputacionesActividadRepository extends JpaRepository<IaImputacionesActividad, Integer> {

    @Query(value = "SELECT DISTINCT ia.idProyecto FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado" +
            " AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<Integer> getImputedProjectsIdsOndateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                  @Param("fechaInicio") Date fechaInicio,
                                                                  @Param("fechaFin")Date fechaFin);

    @Query(value = "SELECT count(ia) FROM IaImputacionesActividad ia WHERE ia.idProyecto = :idProyecto " +
            "AND ia.empleado.idPuesto IN :puestosAnalysts")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);


    /**Consultar todas las imputaciones de un empleado **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado")
    List<IaImputacionesActividad> getIaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**Consultar las imputaciones de un empleado dentro de un rango de fechas **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado AND ia.fechaActividad " +
            "BETWEEN :fechaInicio AND :fechaFin")
    List<IaImputacionesActividad> getIaEmployeeRange(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                     @Param("fechaInicio") Date fechaInicio,
                                                     @Param("fechaFin") Date fechaFin);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas y proyectos **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.idProyecto IN (:idProyecto) AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<IaImputacionesActividad> getIaEmployeeDateAndProject(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                              @Param("idProyecto") List<Integer> idsProyecto,
                                                              @Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas y unidad de ejecuciòn **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion) AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<IaImputacionesActividad> getEmployeeDateAndUnit(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                @Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin,
                                                                @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas, proyecto y unidad de ejecuciòn **/
     @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
             "AND ia.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion) AND ia.idProyecto IN (:idProyecto) " +
             "AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
     List<IaImputacionesActividad> getEmployeeDateUnitAndProject(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                               @Param("fechaInicio") Date fechaInicio,
                                               @Param("fechaFin") Date fechaFin,
                                               @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion,
                                               @Param("idProyecto") List<Integer> idsProyecto);


    /**
     * Query para consultar las imputaciones de los empleados que pertenecen
     * a las unidades de ejecucion espeficidas, en un rango de fechas
     * @param idUnidadEjecucionList lista con los id de las unidades de ejecucion
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList")
    List<IaImputacionesProyectos> getIAsByExecutionUnit(@Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList,
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin")Date fechaFin);

    /**
     * Query para consultar las imputaciones de los empleados de los
     * RT espeficidos, en un rango de fechas
     * @param idRTList lista con los id de los RT
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.proyecto.idCiaRT IN :idRTList")
    List<IaImputacionesProyectos> getIAsByIdsRT(@Param("idRTList") List<Integer> idRTList,
                                                  @Param("fechaInicio") Date fechaInicio,
                                                  @Param("fechaFin")Date fechaFin);

    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE  ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList ORDER BY ia.idProyecto")
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryAdmin(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin")Date fechaFin);

    /**
     * Query para consultar las imputaciones de los empleados de los managers en un rango de fechas
     * @param idManagerList lista con los idCia de los managers
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE  ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.periodoImputacion.empleado.idCiaManager IN :idManagerList ")
    List<IaImputacionesProyectos> getActivityAllocationRequestByIdsManager(@Param("idManagerList") List<Integer> idManagerList,
                                                                         @Param("fechaInicio") Date fechaInicio,
                                                                         @Param("fechaFin")Date fechaFin);


    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE  ih.idImputacionProyecto = :idImputacionProyecto ")
    List<IaImputacionesHoras> getImputacionesHorasByIdImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<IaImputacionesHoras> getHorasImputadas(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);


    @Query(value = "SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto ")
    List<Float> getHorasImputadasByIdImputacionProyecto(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")Date fechaFin, @Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = "SELECT function('date_format', ih.fechaImputacion, '%d/%m/%Y') FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<String> getFechasImputacionByIdImputacionProyecto(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);



    /**
     * Query para consultar las imputaciones de una lista de empleados
     * en un rango de fechas
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     *
     */

    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad ")
    List<IaImputacionesProyectos> getActivityAllocationRequestQuery(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin")Date fechaFin);

    /**
     * Query para consultar las imputaciones de una lista de empleados en una lista de unidades de ejecución
     * en un rango de fechas
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
           "AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList " +
           "ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad")
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryExecutionUnit(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin")Date fechaFin,
                                                                           @Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList);

    /**
     * Query para consultar las imputaciones de una lista de empleados en una lista de proyectos
     * en un rango de fechas
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idProyectoList lista con los proyectos sobre los que se desea realizar la consulta
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.idProyecto IN :idProyectoList " +
            "ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad")
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryProject(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                                  @Param("fechaInicio") Date fechaInicio,
                                                                                  @Param("fechaFin")Date fechaFin,
                                                                                  @Param("idProyectoList") List<Integer> idProyectoList);

    /**
     * Query para consultar las imputaciones de una lista de empleados en una lista de proyectos y unidades de ejecución
     * en un rango de fechas
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin fecha de fin de la consulta
     * @param idProyectoList lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) " +
            "AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.idProyecto IN :idProyectoList " +
            "AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad" +
            "")
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryProjectAndExecutionUnit(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                                                  @Param("fechaInicio") Date fechaInicio,
                                                                                                  @Param("fechaFin")Date fechaFin,
                                                                                                  @Param("idProyectoList") List<Integer> idProyectoList,
                                                                                                  @Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList);

//    @Query(value = "SELECT em.periodoImputacion.empleado.idCiaEmpleado, em.periodoImputacion.empleado.nombre, em.periodoImputacion.empleado.primerApellido, " +
//            "em.periodoImputacion.empleado.segundoApellido, em.periodoImputacion.empleado.puesto, em.periodoImputacion.empleado.oficina.nombre, " +
//            "em.periodoImputacion." +
//            " FROM IaImputacionesProyectos em WHERE em.periodoImputacion.empleado.idCiaEmpleado BETWEEN :fechaInicio AND :fechaFin " +
//            "AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.idProyecto IN :idProyectoList " +
//            "AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList" +
//            "")
//    List<empleadosIaDTO> getEmpleadosIaDTO("fechaInicio") Date fechaInicio,
//                                         @Param("fechaFin")Date fechaFin,
//                                         @Param("idProyectoList") List<Integer> idProyectoList,
//                                         @Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList);
//
}
