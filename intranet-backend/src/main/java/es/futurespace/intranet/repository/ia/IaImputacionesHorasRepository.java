package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface IaImputacionesHorasRepository extends JpaRepository<IaImputacionesHoras, Integer> {

    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<IaImputacionesHoras> getHorasImputadas(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT new IaImputacionesHoras(ia.idImputacion,ia.idImputacionProyecto,ia.horasImputadas) FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion DESC")
    List<IaImputacionesHoras> getImputedHoursByImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia.horasImputadas FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion DESC")
    List<Float> getImputedHoursByImputacionProyectoWithoutId(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = "SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto ")
    List<Float> getHorasImputadasByIdImputacionProyecto(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = "SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  = :fechaImputacion " +
            "AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto ")
    Float getHorasImputadasByIdImputacionProyectoAndFechaImputacion(@Param("fechaImputacion") Date fechaImputacion,
                                                                    @Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT sum(ia.horasImputadas) FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto GROUP BY ia.idImputacionProyecto")
    Float getTotalHoursByImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una lista de imputaciones
     *
     * @param idsImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT sum(ia.horasImputadas) FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto IN :idsImputacionProyecto")
    Float getTotalHoursByImputacionProyectos(@Param("idsImputacionProyecto") List<Integer> idsImputacionProyecto);

    /**
     * Consultar todas las imputaciones de un empleado
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.empleado.idCiaEmpleado = :idCiaEmpleado ")
    List<IaImputacionesHoras> getIasEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Consultar las imputaciones de un empleado dentro de un rango de fechas
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaImputacion >= :fechaInicio AND ia.fechaImputacion <= :fechaFin ")
    List<IaImputacionesHoras> getIAsEmployeeDate(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                 @Param("fechaInicio") Date fechaInicio,
                                                 @Param("fechaFin") Date fechaFin);

    /**
     * Consultar las imputaciones de un empleado dentro de rango de fechas y proyectos
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado AND " +
            "ia.imputacionProyecto.proyecto.idProyecto IN (:idProyecto) AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin ")
    List<IaImputacionesHoras> getIAsEmployeeDateAndProjects(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                            @Param("fechaInicio") Date fechaInicio,
                                                            @Param("fechaFin") Date fechaFin,
                                                            @Param("idProyecto") List<Integer> idsProyecto);

    /**
     * Consultar las imputaciones de un empleado dentro de rango de fechas y unidad de ejecuciòn
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.imputacionProyecto.proyecto.unidadEjecucion.idUnidadEjecucion IN (:idUnidadEjecucion) " +
            "AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin ")
    List<IaImputacionesHoras> getIAsDateAndUnit(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                @Param("fechaInicio") Date fechaInicio,
                                                @Param("fechaFin") Date fechaFin,
                                                @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    /**
     * Consultar las imputaciones de un empleado dentro de rango de fechas, proyecto y unidad de ejecuciòn
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.imputacionProyecto.proyecto.idProyecto IN (:idProyecto) " +
            "AND ia.imputacionProyecto.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion) " +
            "AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin ")
    List<IaImputacionesHoras> getIAsEmployeeDateProjectAndUnit(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                               @Param("fechaInicio") Date fechaInicio,
                                                               @Param("fechaFin") Date fechaFin,
                                                               @Param("idProyecto") List<Integer> idsProyecto,
                                                               @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    @Query(value = "SELECT function('date_format', ih.fechaImputacion, '%d/%m/%Y') FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<String> getFechasImputacionByIdImputacionProyecto(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

    /**
     * Query para actualizar las horas de una imputación
     *
     * @param idImputacion     id de IaImputacionesProyectos
     * @param horasImputadas   horas imputadas
     * @param fechaModi        fecha de modificación
     * @param idCiaUsuarioModi usuario que ejecuta la consulta
     * @return número con los registros actualizados.
     */
    @Modifying
    @Query(value = "UPDATE IaImputacionesHoras ia SET ia.horasImputadas = :horasImputadas, " +
            "ia.fechaModi = :fechaModi, " +
            "ia.idCiaUsuarioModi = :idCiaUsuarioModi WHERE " +
            "ia.idImputacion = :idImputacion")
    Integer updateHorasImputadas(@Param("idImputacion") Integer idImputacion,
                                 @Param("horasImputadas") Float horasImputadas,
                                 @Param("fechaModi") Date fechaModi,
                                 @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    /**
     * Query para eliminar datos de la tabla de ia imputacion horas una vez se ha cancelado una solicitud ya validada
     * por RRHH
     **/
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM IaImputacionesHoras ia WHERE ia.idImputacionProyecto = :idImputacionProyecto")
    void deleteIaImputacionHorasByIdImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);


    /****/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.idProyecto = :idProyecto ")
    List<IaImputacionesHoras> getIAsEmployeesByIdProyecto(@Param("idProyecto") Integer idProyecto);


    /**
     *
     **/
    @Query(value = "SELECT DISTINCT ia.imputacionProyecto.periodoImputacion.idCiaEmpleado FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.idProyecto = :idProyecto  " +
            "AND ia.idImputacionProyecto IN (:idImputacionProyecto)")
    List<Integer> getEmployeesIdByIdProyectoAndProyectoImputado(@Param("idProyecto") Integer idProyecto, @Param("idImputacionProyecto") List<Integer> idImputacionProyecto);

    /**
     *
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.proyecto.idProyecto = :idProyectosRT  " +
            "AND ia.idImputacionProyecto IN (:idImputacionProyecto)")
    List<IaImputacionesHoras> getIAsByIdProyectoAndIdImputacionProyecto(@Param("idProyectos") Integer idProyecto, @Param("idImputacionProyecto") List<Integer> idImputacionProyecto);

    /**
     * Consultar todas las imputaciones de un empleado en unas imputaciones a proyectos determinados
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.empleado.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.idImputacionProyecto IN (:idImputacionProyecto) AND ia.imputacionProyecto.idProyecto = :idProyecto")
    List<IaImputacionesHoras> getIasEmployeeByIdAndImputacionProyectoAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                                   @Param("idImputacionProyecto") List<Integer> idImputacionProyecto,
                                                                                   @Param("idProyecto") Integer idProyecto);
}
