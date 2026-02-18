package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.dto.ia.ValidacionIAsProyectosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.utils.constants.IasConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;

@Repository
@Transactional
public interface IaImputacionesProyectosRepository extends JpaRepository<IaImputacionesProyectos, Integer> {

    /**
     * Query para consultar las imputaciones de los empleados que pertenecen
     * a las unidades de ejecucion espeficidas, en un rango de fechas
     *
     * @param idUnidadEjecucionList lista con los id de las unidades de ejecucion
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList\
            """)
    List<IaImputacionesProyectos> getIAsByExecutionUnit(@Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList,
                                                        @Param("fechaInicio") Date fechaInicio,
                                                        @Param("fechaFin") Date fechaFin);

    /**
     * Query para consultar las imputaciones de los empleados de los
     * RT espeficidos, en un rango de fechas
     *
     * @param idRTList    lista con los id de los RT
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.proyecto.idCiaRT IN :idRTList\
            """)
    List<IaImputacionesProyectos> getIAsByIdsRT(@Param("idRTList") List<Integer> idRTList,
                                                @Param("fechaInicio") Date fechaInicio,
                                                @Param("fechaFin") Date fechaFin);

    /**
     * Query para consultar las imputaciones de una lista de empleados
     * en un rango de fechas
     *
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio    fecha de inicio de la consulta
     * @param fechaFin       fecha de fin de la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad \
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestQuery(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                    @Param("fechaInicio") Date fechaInicio,
                                                                    @Param("fechaFin") Date fechaFin);

    /**
     * Query para consultar las imputaciones de una lista de empleados en una lista de unidades de ejecución
     * en un rango de fechas
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList \
            ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryExecutionUnit(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                                 @Param("fechaInicio") Date fechaInicio,
                                                                                 @Param("fechaFin") Date fechaFin,
                                                                                 @Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList);

    /**
     * Query para consultar las imputaciones de una lista de empleados en una lista de proyectos
     * en un rango de fechas
     *
     * @param idEmpleadoList lista con los empleados de los que se desea obtener información
     * @param fechaInicio    fecha de inicio de la consulta
     * @param fechaFin       fecha de fin de la consulta
     * @param idProyectoList lista con los proyectos sobre los que se desea realizar la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.idProyecto IN :idProyectoList \
            ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryProject(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin") Date fechaFin,
                                                                           @Param("idProyectoList") List<Integer> idProyectoList);

    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.idProyecto IN :idProyectoList \
            ORDER BY ia.idProyecto\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryProjectAdmin(
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin") Date fechaFin,
                                                                           @Param("idProyectoList") List<Integer> idProyectoList);

    /**
     * Query para obtener las imputaciones del proyecto padre con actividad Desarrollo Proyecto/Producto
     *
     * @param idProyecto
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idTipoActividad = 21 AND ia.idProyecto = :idProyecto AND ia.idProyecto <> 0")
    List<IaImputacionesProyectos> getImputacionesActividadDesarolloProducto(@Param("idProyecto") Integer idProyecto);

    /**
     * Query para obtener los idImputacionProyecto de un proyecto con actividad Desarrollo Proyecto/Producto (21)
     *
     * @param idProyecto
     */
    @Query(value = "SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idTipoActividad = 21 AND ia.idProyecto = :idProyecto")
    List<Integer> getImputacionesDesarolloProducto(@Param("idProyecto") Integer idProyecto);

    /**
     * Query para consultar las imputaciones de una lista de empleados en una lista de proyectos y unidades de ejecución
     * en un rango de fechas
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.idProyecto IN :idProyectoList \
            AND ia.proyecto.idUnidadEjecucion IN :idUnidadEjecucionList ORDER BY ia.idProyecto, ia.periodoImputacion.idCiaEmpleado, ia.idTipoActividad\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryProjectAndExecutionUnit(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                                           @Param("fechaFin") Date fechaFin,
                                                                                           @Param("idProyectoList") List<Integer> idProyectoList,
                                                                                           @Param("idUnidadEjecucionList") List<Integer> idUnidadEjecucionList);

    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE  ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList ORDER BY ia.idProyecto\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestQueryAdmin(@Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                         @Param("fechaInicio") Date fechaInicio,
                                                                         @Param("fechaFin") Date fechaFin);

    /**
     * Query para consultar las imputaciones de los empleados de los managers en un rango de fechas
     *
     * @param idManagerList lista con los idCia de los managers
     * @param fechaInicio   fecha de inicio de la consulta
     * @param fechaFin      fecha de fin de la consulta
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE  ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.empleado.idCiaManager IN :idManagerList \
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestByIdsManager(@Param("idManagerList") List<Integer> idManagerList,
                                                                           @Param("fechaInicio") Date fechaInicio,
                                                                           @Param("fechaFin") Date fechaFin);

    /**
     * Query para las imputaciones filtrando por manager/s y empleado/s
     * @param idManagerList
     * @param idEmpleadoList
     * @param fechaInicio
     * @param fechaFin
     * @return List<IaImputacionesProyectos>
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE  ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.empleado.idCiaManager IN :idManagerList AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList ORDER BY ia.idProyecto\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestByIdsManagerIdsEmployee(@Param("idManagerList") List<Integer> idManagerList,
                                                                                      @Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                                      @Param("fechaInicio") Date fechaInicio,
                                                                                      @Param("fechaFin") Date fechaFin);

    /**
     * Query para las imputaciones. Caso de haber seleccionado empleado/s, mananager/s y proyecto/s.
     * @param idManagerList
     * @param idEmpleadoList
     * @param fechaInicio
     * @param fechaFin
     * @param idProyectoList
     * @return List<IaImputacionesProyectos>
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE  ia.idImputacionProyecto in (select ih.idImputacionProyecto from IaImputacionesHoras ih where ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin) \
            AND ia.periodoImputacion.empleado.idCiaManager IN :idManagerList AND ia.periodoImputacion.idCiaEmpleado IN :idEmpleadoList AND ia.idProyecto IN :idProyectoList\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestByIdsManagerIdsEmployeeIdsProyects(@Param("idManagerList") List<Integer> idManagerList,
                                                                                                 @Param("idEmpleadoList") List<Integer> idEmpleadoList,
                                                                                                 @Param("fechaInicio") Date fechaInicio,
                                                                                                 @Param("fechaFin") Date fechaFin,
                                                                                                 @Param("idProyectoList") List<Integer> idProyectoList);

    /**
     * Consulta dinámica que devolverá los resultados dependiendo de los parámetros que le pasemos
     *
     * @param fechaInicio   fecha donde comenzamos la búsqueda
     * @param fechaFin      fecha donde finaliza la búsqueda
     * @param idCiaEmpleado id del RT que hace la búsqueda
     * @param idsEmployees  una lista de ids de los empleados a consultar
     * @param idsProjects   una lista de ids de los proyectos a consultar
     * @param idsUnits      una lista de ids de las unidades de ejecución a consultar
     * @return devuelve un mapa con las imputaciones resultantes de los filtros aplicados.
     **/

    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto \
            from IaImputacionesHoras ih where ih.fechaImputacion BETWEEN :fechaInicio AND :fechaFin) \
            AND ia.proyecto.idCiaRT = :idCiaEmpleado \
            AND ( :#{#idsProjects.isEmpty()} = true OR ia.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsEmployees.isEmpty()} = true OR ia.periodoImputacion.idCiaEmpleado IN (:idsEmployees)) \
            AND ( :#{#idsUnits.isEmpty()} = true OR ia.proyecto.idUnidadEjecucion IN (:idsUnits))\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestByIdRT(@Param("fechaInicio") Date fechaInicio,
                                                                     @Param("fechaFin") Date fechaFin,
                                                                     @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                     @Param("idsProjects") List<Integer> idsProjects,
                                                                     @Param("idsEmployees") List<Integer> idsEmployees,
                                                                     @Param("idsUnits") List<Integer> idsUnits);

    /**
     * Consulta dinámica que devolverá los resultados dependiendo de los parámetros que le pasemos
     *
     * @param fechaInicio  fecha donde comenzamos la búsqueda
     * @param fechaFin     fecha donde finaliza la búsqueda
     * @param idsEmployees una lista de ids de los empleados a consultar
     * @param idsProjects  una lista de ids de los proyectos a consultar
     * @param idsUnits     una lista de ids de las unidades de ejecución a consultar
     * @return devuelve un mapa con las imputaciones resultantes de los filtros aplicados.
     **/

    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto \
            from IaImputacionesHoras ih where ih.fechaImputacion BETWEEN :fechaInicio AND :fechaFin) \
            AND ia.idProyecto IN (SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)\
            AND ( :#{#idsProjects.isEmpty()} = true OR ia.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsEmployees.isEmpty()} = true OR ia.periodoImputacion.idCiaEmpleado IN (:idsEmployees)) \
            AND ( :#{#idsUnits.isEmpty()} = true OR ia.proyecto.idUnidadEjecucion IN (:idsUnits))\
            """)
    List<IaImputacionesProyectos> getActivityAllocationRequestByValidador(@Param("fechaInicio") Date fechaInicio,
                                                                          @Param("fechaFin") Date fechaFin,
                                                                          @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                          @Param("idsProjects") List<Integer> idsProjects,
                                                                          @Param("idsEmployees") List<Integer> idsEmployees,
                                                                          @Param("idsUnits") List<Integer> idsUnits);

    /**
     * Query para obtener las imputaciones de un empleado en una semana determinados
     *
     * @param idPeriodoImputaciones id de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT new IaImputacionesProyectos(ia.idImputacionProyecto, ia.idProyecto, ia.tipoActividad, ia.estadoImputacion) FROM IaImputacionesProyectos ia WHERE\
             ia.idPeriodoImputacion = :idPeriodoImputaciones\
            """)
    List<IaImputacionesProyectos> getImputedProjectsByPeriodoImputaciones(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones);

    /**
     * Consulta a BBDD para recuperar todos los registros de las imputaciones a proyectos de un empleado en un
     * periodo concreto.
     *
     * @param fechaInicio
     * @param fechaFin
     * @param idCiaEmpleado
     **/
    @Query( """
    SELECT ip.idImputacionProyecto FROM IaImputacionesProyectos ip \
    JOIN IaPeriodoImputaciones pi ON ip.idPeriodoImputacion = pi.idPeriodoImputacion \
    WHERE pi.fechaInicio>=:fechaInicio AND pi.fechaFin<=:fechaFin AND pi.idCiaEmpleado = :idCiaEmpleado \
    """)
    List<Integer> getAllImputedProjectsByFechaAndIdCiaEmpleado( @Param("fechaInicio") Date fechaInicio,
                                                                                @Param("fechaFin") Date fechaFin,
                                                                                @Param("idCiaEmpleado") Integer idCiaEmpleado
                                                                               );

    /**
     * Recupera los datos de idImputacionProyecto, el id del proyecto, tipo actividad y el estado de imputación de una
     * lista de periodos que le pasamos por parametro
     * @param idPeriodoImputacion la lista de ids de los periodos de imputación
     */
    @Query(value = """
            SELECT new IaImputacionesProyectos(ia.idImputacionProyecto, ia.idProyecto, ia.tipoActividad, ia.estadoImputacion) \
            FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion IN (:idPeriodoImputacion)\
            """)
    List<IaImputacionesProyectos> getImputedProjectsByIdsPeriodoImputaciones(@Param("idPeriodoImputacion") List<Integer> idPeriodoImputacion);

    /**
     * Query para obtener las imputaciones de un empleado en una semana determinados
     *
     * @param idsPeriodosImputaciones Los ids de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT new IaImputacionesProyectos(ia.idImputacionProyecto, ia.idProyecto, ia.tipoActividad, ia.estadoImputacion) FROM IaImputacionesProyectos ia WHERE\
             ia.idPeriodoImputacion IN (:idsPeriodosImputaciones)\
            """)
    List<IaImputacionesProyectos> getImputedProjectsByIdsPeriodosImputaciones(@Param("idsPeriodosImputaciones") List<Integer> idsPeriodosImputaciones);

    /**
     * Query para obtener las imputaciones de un empleado en una semana determinada
     *
     * @param idPeriodoImputaciones id de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT new IaImputacionesProyectos(ia.idImputacionProyecto, ia.idProyecto, ia.idTipoActividad, ia.estadoImputacion) FROM IaImputacionesProyectos ia WHERE\
             ia.idPeriodoImputacion = :idPeriodoImputaciones\
            """)
    List<IaImputacionesProyectos> getImputedProjectsByPeriodoImputacion(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones);

    /**
     * Query para obtener la imputación al proyecto de un periodo, proyecto y actividad
     *
     * @param idPeriodoImputacion id del periodo de imputación
     * @param idProyecto          id del proyecto
     * @param idTipoActividad     id del tipo de actividad
     * @return imputación al proyecto.
     */
    @Query(value = """
            SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia \
            WHERE ia.idPeriodoImputacion = :idPeriodoImputacion \
            AND ia.idProyecto = :idProyecto \
            AND ia.idTipoActividad = :idTipoActividad\
            """)
    Integer getImputedProjectByPeriodoImputacionIdProyectoAndActividad(@Param("idPeriodoImputacion") Integer idPeriodoImputacion,
                                                                       @Param("idProyecto") Integer idProyecto,
                                                                       @Param("idTipoActividad") Integer idTipoActividad);

    /**
     * Query para obtener las imputaciones de un empleado en un proyecto y semanas determinados
     *
     * @param idsPeriodoImputaciones ids de IaPeriodoImputaciones
     * @param idsProyectos           lista de ids de proyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE\
             ia.idPeriodoImputacion IN :idsPeriodoImputaciones AND ia.idProyecto IN :idsProyectos AND ia.idTipoActividad IN :idsTiposActividad ORDER BY ia.idProyecto ASC, ia.idTipoActividad ASC, ia.idPeriodoImputacion ASC\
            """)
    List<IaImputacionesProyectos> getImputedProjectsByPeriodosImputacionesAndProjects(@Param("idsPeriodoImputaciones") List<Integer> idsPeriodoImputaciones,
                                                                                      @Param("idsProyectos") List<Integer> idsProyectos,
                                                                                      @Param("idsTiposActividad") List<Integer> idsTiposActividad);

    /**
     * Query para obtener las imputaciones en base a una lista de ids de periodo imputaciones
     *
     * @param idsPeriodoImputaciones lista de id de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE\
             ia.idPeriodoImputacion IN :idsPeriodoImputaciones AND ia.idTipoActividad IN :idsTiposActividad ORDER BY ia.idProyecto ASC, ia.idTipoActividad ASC, ia.idPeriodoImputacion ASC\
            """)
    List<IaImputacionesProyectos> getImputedProjectsByIdsPeriodoImputaciones(@Param("idsPeriodoImputaciones") List<Integer> idsPeriodoImputaciones,
                                                                             @Param("idsTiposActividad") List<Integer> idsTiposActividad);

    /**
     * Query para obtener las imputaciones rechazadas de un empleado
     *
     * @param idPeriodoImputaciones id de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputaciones AND ia.idEstadoImputacion = " + IasConstants.RECHAZA + " ORDER BY ia.idImputacionProyecto DESC")
    List<IaImputacionesProyectos> getRejectedIAs(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones);

    /**
     * Query para actualizar el tipo de actividad de una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @param idTipoActividad      id del tipo de actividad
     * @return número con los registros actualizados.
     */
    @Modifying
    @Query(value = """
            UPDATE IaImputacionesProyectos ia SET ia.idTipoActividad = :idTipoActividad, ia.idEstadoImputacion = :idEstadoImputacion WHERE\
             ia.idImputacionProyecto = :idImputacionProyecto\
            """)
    Integer updateTipoActividad(@Param("idImputacionProyecto") Integer idImputacionProyecto,
                                @Param("idTipoActividad") Integer idTipoActividad,
                                @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Query para trasvasar las actividades al proyecto hijo
     *
     * @param idImputacionProyecto lista de id de IaImputacionesProyectos
     * @param idProyecto
     */
    @Modifying
    @Query(value= "UPDATE IaImputacionesProyectos ia SET ia.idProyecto = :idProyecto WHERE ia.idImputacionProyecto = :idImputacionProyecto")
    void updateActividadDesarrolloProductoProyectoPadre(@Param("idImputacionProyecto") Integer idImputacionProyecto,
                                                        @Param("idProyecto") Integer idProyecto);
    /**
     * Query para borrar las imputaciones
     *
     * @param idImputacionProyecto lista de id de IaImputacionesProyectos
     * @return número con los registros borrados.
     */
    @Modifying
    @Query(value = """
            DELETE FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto NOT IN :idImputacionProyecto \
            AND ia.idPeriodoImputacion = :idPeriodoImputacion\
            """)
    Integer deleteImputaciones(@Param("idImputacionProyecto") List<Integer> idImputacionProyecto,
                               @Param("idPeriodoImputacion") Integer idPeriodoImputacion);


    /**
     * Consultar el id de la imputacion de un empleado a un proyecto dentro de un rango de fechas de un estado determinado con las observaciones en vacaciones
     **/
    @Query(value = """
            SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion = :idPeriodoImputacion \
            AND ia.idProyecto >= :idProyecto AND ia.idTipoActividad <= :idTipoActividad AND ia.idEstadoImputacion = :idEstadoImputacion\
            """)
    Integer getIdImputacionProyecto(@Param("idPeriodoImputacion") Integer idPeriodoImputacion,
                                    @Param("idProyecto") Integer idProyecto,
                                    @Param("idTipoActividad") Integer idTipoActividad,
                                    @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Query para eliminar datos de la tabla de ia imputacion proyecto una vez se ha cancelado una solicitud ya validada
     * por RRHH
     **/
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto = :idImputacionProyecto")
    void deleteIaImputacionProyectoByIdImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);


    ////////////////// CONSULTA RESPONSABLE COMERCIAL  /////////////////////

    /**
     * Consulta dinámica que devolverá los resultados dependiendo de los parámetros que le pasemos
     *
     * @param fechaInicio   fecha donde comenzamos la búsqueda
     * @param fechaFin      fecha donde finaliza la búsqueda
     * @param idCiaEmpleado id del RC que hace la búsqueda
     * @param idsEmployees  una lista de ids de los empleados a consultar
     * @param idsProjects   una lista de ids de los proyectos a consultar
     * @param idsUnits      una lista de ids de las unidades de ejecución a consultar
     * @return devuelve un mapa con las imputaciones resultantes de los filtros aplicados.
     **/
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto in (select ih.idImputacionProyecto \
            from IaImputacionesHoras ih where ih.fechaImputacion BETWEEN :fechaInicio AND :fechaFin) \
            AND ia.proyecto.idCiaRC = :idCiaEmpleado \
            AND ( :#{#idsProjects.isEmpty()} = true OR ia.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsEmployees.isEmpty()} = true OR ia.periodoImputacion.idCiaEmpleado IN (:idsEmployees)) \
            AND ( :#{#idsUnits.isEmpty()} = true OR ia.proyecto.idUnidadEjecucion IN (:idsUnits))\
            """)
    List<IaImputacionesProyectos> getIAsByRC(@Param("fechaInicio") Date fechaInicio,
                                             @Param("fechaFin") Date fechaFin,
                                             @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                             @Param("idsProjects") List<Integer> idsProjects,
                                             @Param("idsEmployees") List<Integer> idsEmployees,
                                             @Param("idsUnits") List<Integer> idsUnits);

    ////////////////// CONSULTA ESTADO DE PERIODOS  /////////////////////
    /**
     * Consultar los id de la imputacion a un proyecto por el id del periodo de imputación
     **/
    @Query(value = """
            SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion IN (:idPeriodosImputaciones) \
            AND ia.idProyecto IN (:idProyectosRT) AND ia.idEstadoImputacion = :idEstadoImputacion\
            """)
    List<Integer> getIdImputacionProyectoByProyectosAndIdImputacion(@Param("idPeriodosImputaciones") List<Integer> idPeriodosImputaciones,
                                                                    @Param("idProyectosRT") List<Integer> idProyectosRT,
                                                                    @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Consultar los id de la imputacion a un proyecto por el id del periodo de imputación
     **/
    @Query(value = "SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion IN (:idPeriodosImputaciones) " +
            "AND ia.idProyecto IN (:idProyectos) AND ia.idEstadoImputacion IN (" + IasConstants.PENDIENTE + "," + IasConstants.COMPLETA + "," + IasConstants.MODIFICA + ")")
    List<Integer> getImputacionProyectosByIdProyectosPendientesCompletasYModificadas(@Param("idPeriodosImputaciones") List<Integer> idPeriodosImputaciones,
                                                                    @Param("idProyectos") List<Integer> idProyectos);


    /**
     * Consultar los id de la imputacion a un proyecto por el id del periodo de imputación sin importar el estado de la imputacion
     **/
    @Query(value = """
            SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion IN (:idPeriodosImputaciones) \
            AND ia.idProyecto IN (:idProyectos)\
            """)
    List<Integer> getIdImputacionProyectoByProyectos(@Param("idPeriodosImputaciones") List<Integer> idPeriodosImputaciones,
                                                     @Param("idProyectos") List<Integer> idProyectos);

    /**
     * Consultar los id de la imputacion a un proyecto por el id del periodo de imputación con estado de la imputacion
     * completada(2) y modificada(5)
     * @param idPeriodosImputaciones id del periodo de imputación
     * @param idProyectos lista de ids de proyectos
     * @param idEstados lista de ids de los estados de imputación a proyectos
     **/
    @Query(value = """
            SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion IN (:idPeriodosImputaciones) \
            AND ia.idProyecto IN (:idProyectos) AND ia.idEstadoImputacion in (:idEstados)\
            """)
    List<Integer> getIdImputacionProyectoByProyectosWithEstadoImputacion(@Param("idPeriodosImputaciones") List<Integer> idPeriodosImputaciones,
                                                     @Param("idProyectos") List<Integer> idProyectos, @Param("idEstados") List<Integer> idEstados);

    @Query(value = "SELECT ia.idProyecto FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto IN (:idImputacionProyecto) ")
    List<Integer> getIdProyectoByIdImputacionProyecto(@Param("idImputacionProyecto") List<Integer> idImputacionProyecto);

    /**
     * Consultar los id de la imputacion a un proyecto por el id del periodo de imputación
     **/
    @Query(value = "SELECT ia.idProyecto FROM IaImputacionesProyectos ia WHERE ia.idProyecto IN (:idProyectos) AND ia.idImputacionProyecto IN (:idImputacionesProyecto)")
    List<Integer> getIdProyectosImputadosByIdProyecto(@Param("idProyectos") List<Integer> idProyectos, @Param("idImputacionesProyecto") List<Integer> idImputacionesProyecto);

    /**
     * Consultar los id de los proyectos por id de imputacion del periodo
     **/
    @Query(value = "SELECT ia.idProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion IN (:idPeriodoImputacion)")
    List<Integer> getIdProyectosByIdPeriodoImputacion(@Param("idPeriodoImputacion") List<Integer> idPeriodoImputacion);


    /**
     * Query para actualizar el estado de una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @param idEstadoImputacion   id del estado de la imputación
     */
    @Modifying
    @Query(value = """
            UPDATE IaImputacionesProyectos ia SET ia.idEstadoImputacion = :idEstadoImputacion, \
            ia.observaciones = :comentario WHERE ia.idImputacionProyecto IN (:idImputacionProyecto)\
            """)
    Integer validateImputacionProyectoById(@Param("idImputacionProyecto") List<Integer> idImputacionProyecto,
                                           @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                           @Param("comentario") String comentario);

    /**
     * Query para modificar el campo Observaciones de IA_IMPUTACIONES_PROYECTO al realizar
     * una migración de horas desde proyecto padre a proyecto hijo.
     *
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @param comentario   texto que se va a añadir al campo Observaciones
     *
     * COALESCE para evitar posibles errores si recibe el campo Observaciones como null.
     */
    @Modifying
    @Query("""
            UPDATE IaImputacionesProyectos SET observaciones = CONCAT(COALESCE(observaciones, ''),\
            CASE\
               WHEN COALESCE(observaciones, '') = '' THEN :comentario\
               ELSE CONCAT(' - ', :comentario)\
            END)
            WHERE idImputacionProyecto = :idImputacionProyecto
        """)
    void updateObservacionesMigracion(@Param("idImputacionProyecto") Integer idImputacionProyecto,
                                      @Param("comentario") String comentario);

    /**
     * Query para obtener una lista con los id del periodo de imputación pasando por parametro el id de la imputacion a un proyecto
     **/
    @Query(value = "SELECT ia.idPeriodoImputacion FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto IN (:idImputacionProyecto) ")
    List<Integer> getIdsPeriodoByIdImputacionProyecto(@Param("idImputacionProyecto") List<Integer> idImputacionProyecto);

    /**
     * @param idPeriodoImputacion id del periodo de imputación
     * @return lista con los estados de las imputaciones
     */
    @Query(value = "SELECT ia.idEstadoImputacion FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion = :idPeriodoImputacion ")
    List<Integer> getEstadosImputacionesByIdPeriodo(@Param("idPeriodoImputacion") Integer idPeriodoImputacion);

    /**
     * Consultar todas las imputaciones de un empleado en un periodo determinado
     **/
    @Query(value = """
            SELECT new es.futurespace.intranet.dto.ia.ValidacionIAsProyectosDTO(ia.idProyecto, ia.idPeriodoImputacion, ia.proyecto.nombre\
            , ia.idTipoActividad, ia.tipoActividad, ia.idEstadoImputacion, ia.estadoImputacion, ia.observaciones, ia.idCiaValidador)\
             FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto = :idImputacionProyecto \
            """)
    ValidacionIAsProyectosDTO getIaProjectByIdImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);


    /////////////////// CONSULTAS DE PERIODOS DE IMPUTACIONES POR RESPONSABLE TÉCNICO /////////////

    /**
     * Consulta para obtener los RT dentro de un rango de fechas
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idsRT       un parámetro opcional con la lista de los ids de los RT
     **/
    @Query(value = """
            SELECT ia.proyecto.responsableTecnico FROM IaImputacionesProyectos ia WHERE ia.periodoImputacion.fechaInicio >= :fechaInicio \
            AND ia.periodoImputacion.fechaFin <= :fechaFin \
            AND ( :#{#idsRT.isEmpty()} = true OR ia.proyecto.idCiaRT IN (:idsRT)) \
            """)
    Set<EmEmpleados> getRTs(@Param("fechaInicio") Date fechaInicio,
                            @Param("fechaFin") Date fechaFin,
                            @Param("idsRT") List<Integer> idsRT);

    /**
     * Consultamos los proyectos con imputaciones de un RT dentro de un rango de fechas
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idCiaRT     el id del RT a consultar
     **/
    @Query(value = """
            SELECT ia.proyecto FROM IaImputacionesProyectos ia WHERE ia.periodoImputacion.fechaInicio >= :fechaInicio \
            AND ia.periodoImputacion.fechaFin <= :fechaFin AND ia.proyecto.idCiaRT = :idCiaRT\
            """)
    Set<PrProyectos> getProyectos(@Param("fechaInicio") Date fechaInicio,
                                  @Param("fechaFin") Date fechaFin,
                                  @Param("idCiaRT") Integer idCiaRT);

    /**
     * Consulta para las imputaciones de un proyecto en un rango de fechas
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idProyecto  el id del proyecto a consultar
     **/
    @Query(value = """
            SELECT ia FROM IaImputacionesProyectos ia WHERE ia.periodoImputacion.fechaInicio >= :fechaInicio \
            AND ia.periodoImputacion.fechaFin <= :fechaFin AND ia.idProyecto = :idProyecto ORDER BY ia.periodoImputacion.fechaInicio ASC\
            """)
    List<IaImputacionesProyectos> getImputacionesProyecto(@Param("fechaInicio") Date fechaInicio,
                                                          @Param("fechaFin") Date fechaFin,
                                                          @Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query(value = """
            UPDATE IaImputacionesProyectos ia SET ia.idEstadoImputacion = :idEstado \
            WHERE ia.idImputacionProyecto = :idImputacionProyecto\
            """)
    void updateIdImputacionProyecto(@Param("idEstado") Integer idEstado,
                                    @Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Cuenta el número de imputaciones asociadas directamente a un proyecto padre específico.
     * Este método consulta en la base de datos y retorna el total de imputaciones que coinciden
     * con el ID del proyecto padre proporcionado. Es útil para determinar si un proyecto padre
     * tiene imputaciones asociadas antes de realizar operaciones que dependen de esta condición.
     *
     * @param idProyecto El ID del proyecto padre para el cual se quiere contar las imputaciones asociadas.
     * @return La cantidad de imputaciones encontradas para el proyecto padre.
     */
    @Query("SELECT COUNT(ip) FROM IaImputacionesProyectos ip WHERE ip.idProyecto = :idProyecto")
    long countByProyectoPadre(@Param("idProyecto") Integer idProyecto);


    /**
     * Recupera todas las imputaciones de proyectos asociadas a un ID de proyecto específico.
     * Este método realiza una consulta a la base de datos para obtener todas las instancias de imputaciones realizadas en el contexto de un proyecto determinado, identificado por su ID único.
     * Las imputaciones de proyectos son registros que detallan las horas trabajadas, entre otros datos, relacionadas con un proyecto específico.
     *
     * @param idProyecto El identificador único del proyecto para el cual se desean recuperar las imputaciones. Debe ser un valor entero positivo que corresponda a un proyecto existente en la base de datos.
     * @return Una lista de objetos {@link IaImputacionesProyectos}, cada uno representando una imputación de proyecto asociada al ID de proyecto proporcionado. Si no existen imputaciones para el proyecto especificado, se devuelve una lista vacía.
     */
    @Query("SELECT ip FROM IaImputacionesProyectos ip WHERE ip.proyecto.idProyecto = :idProyecto")
    List<IaImputacionesProyectos> findAllByProyectoId(@Param("idProyecto") Integer idProyecto);

    /** * Recupera una lista de imputaciones a proyectos de un empleado en concreto y una fecha pasada por parámetro
     * * @param fechaImputacion Fecha de imputación
     * * @param idCiaEmpleado Código de empleado
     * * @return Devuelve una lista de objetos IaImputacionesProyectos */
    @Query(value = """        
            SELECT ip FROM IaImputacionesProyectos ip \
            JOIN IaImputacionesHoras ih ON ip.idImputacionProyecto = ih.idImputacionProyecto \
            JOIN IaPeriodoImputaciones pi ON ip.idPeriodoImputacion = pi.idPeriodoImputacion \
            WHERE ih.fechaImputacion = :fechaImputacion AND ih.horasImputadas > 0 \
            AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado\
            """)
    List<IaImputacionesProyectos> imputacionesPorFechaYEmpleado(@Param("fechaImputacion") java.util.Date fechaImputacion,
                                                                @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
   select distinct ip.idImputacionProyecto
   from IaImputacionesProyectos ip
   where ip.idPeriodoImputacion in :idPeriodos
     and ip.idEstadoImputacion in :estados
     and ip.idProyecto not in :proyectosExcluidos
""")
    List<Integer> getIdImputacionProyectoByPeriodosAndEstadosAndProyectoNotIn(
            @Param("idPeriodos") List<Integer> idPeriodos,
            @Param("estados") List<Integer> estados,
            @Param("proyectosExcluidos") List<Integer> proyectosExcluidos
    );
}