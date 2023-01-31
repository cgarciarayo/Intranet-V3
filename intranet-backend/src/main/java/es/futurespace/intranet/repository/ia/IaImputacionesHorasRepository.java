package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO;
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

    /**
     * Obtiene las horas imputadas de un empleado en un proyecto
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @param idTipoActividad tipo de actividad
     * @param idCiaEmpleado identificador de empleado
     * @param idProyecto identificador de proyecto
     * @return lista de imputaciones
     */
    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<IaImputacionesHoras> obtenerHorasImputadas(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT new IaImputacionesHoras(ia.idImputacion,ia.idImputacionProyecto,ia.horasImputadas) FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion DESC")
    List<IaImputacionesHoras> obtenerHorasImputadasPorImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia.horasImputadas FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion DESC")
    List<Float> obtenerNumeroHorasImputadasPorImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación en orden ascendente
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia.horasImputadas FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion ASC")
    List<Float> obtenerNumeroHorasImputadasPorImputacionProyectoAsc(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = "SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto ")
    List<Float> obtenerNumeroHorasImputadasPorFechaImputacionProyecto(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = "SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  = :fechaImputacion " +
            "AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto ")
    Float obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(@Param("fechaImputacion") Date fechaImputacion,
                                                                         @Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT sum(ia.horasImputadas) FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto GROUP BY ia.idImputacionProyecto")
    Float obtenerTotalHorasPorImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una lista de imputaciones
     *
     * @param idsImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT sum(ia.horasImputadas) FROM IaImputacionesHoras ia WHERE" +
            " ia.idImputacionProyecto IN :idsImputacionProyecto")
    Float obtenerTotalHorasPorRangoImputacionProyectos(@Param("idsImputacionProyecto") List<Integer> idsImputacionProyecto);

    ///////////////////// QUERY DINAMICA  EMPLEADO IA//////////////////////

    /**
     * Esta consultá se ejecutará dependiendo de los parámtros que se le provean
     *
     * @param fechaInicio       fecha donde comienza la consulta
     * @param fechaFin          fecha donde acaba la consulta
     * @param idCiaEmpleado     id del empleado que hace la consulta
     * @param idsProyecto       una lista de ids de proyectos (opcional)
     * @param idUnidadEjecucion una lista de los ids de las unidades de ejecución (opcional)
     * @return una lista con todas la imputaciones que cumplan con los parámetros.
     **/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin " +
            "AND ( :#{#idProyecto.isEmpty()} = true OR ia.imputacionProyecto.proyecto.idProyecto IN (:idProyecto)) " +
            "AND ( :#{#idUnidadEjecucion.isEmpty()} = true OR ia.imputacionProyecto.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion)) ")
    List<IaImputacionesHoras> obtenerImputacionesEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                          @Param("fechaInicio") Date fechaInicio,
                                                          @Param("fechaFin") Date fechaFin,
                                                          @Param("idProyecto") List<Integer> idsProyecto,
                                                          @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    /**
     * Obtener las fechas de la imputacion de horas por un determinado criterio
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @param idTipoActividad tipo de actividad
     * @param idCiaEmpleado identificador de empleado
     * @param idProyecto identificador de proyecto
     * @return lista de fechas
     */
    @Query(value = "SELECT function('date_format', ih.fechaImputacion, '%d/%m/%Y') FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<String> obtenerFechasIaImputacionesHoras(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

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
    Integer actualizarHorasImputadas(@Param("idImputacion") Integer idImputacion,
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
    void borrarIaImputacionHorasPorIdImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Obtiene la lista de identificadores de empleados que han imputado en un proyecto
     * @param idProyecto identificador de proyecto
     * @param idImputacionProyecto identificador de imputacion
     * @return lista de identificadores
     */
    @Query(value = "SELECT DISTINCT ia.imputacionProyecto.periodoImputacion.idCiaEmpleado FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.idProyecto = :idProyecto  " +
            "AND ia.idImputacionProyecto IN (:idImputacionProyecto)")
    List<Integer> obtenerEmpleadosPorIdProyectoImputacionProyecto(@Param("idProyecto") Integer idProyecto, @Param("idImputacionProyecto") List<Integer> idImputacionProyecto);

    /**
     * Consultar todas las imputaciones de un empleado en unas imputaciones a proyectos determinados
     **/
    @Query(value = "SELECT new es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO(ia.idImputacion, ia.idImputacionProyecto, ia.fechaImputacion, ia.horasImputadas)" +
            " FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.empleado.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.idImputacionProyecto IN (:idImputacionProyecto) AND ia.imputacionProyecto.idProyecto = :idProyecto")
    List<ValidacionIAsHorasDTO> obtenerIasEmpleadosPorIdImputacionProyectoIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                                     @Param("idImputacionProyecto") List<Integer> idImputacionProyecto,
                                                                                     @Param("idProyecto") Integer idProyecto);

    /**
     * Obtener imputaciones de proyecto por fecha de inicio e id de proyecto
     * new: Este método obtiene las imputaciones de las IAs a proyectos posterior a la fecha de finalización del proyecto
     * @param fInicioRent fecha de inicio rentabilidad
     * @param idsPadres ids proyecto padres
     * @param fechaInicioIAs fecha inicio
     * @param inicioRango fecha inicio rango
     * @param finRango fecha fin rango
     * @param idsProyectos identificadores de proyecto
     * @return lista de imputaciones
     */
    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE " +
            "ih.imputacionProyecto.idTipoActividad = 21 AND " +
            "(ih.imputacionProyecto.estadoImputacion.nombre = 'Validada' OR ih.imputacionProyecto.estadoImputacion.nombre = 'Completada') AND " +
            "ih.imputacionProyecto.idProyecto <> 0 " +
            "AND ih.imputacionProyecto.idProyecto NOT IN :idsPadres " +
            "AND ih.imputacionProyecto.proyecto.tipoProyecto.nombre = 'Cliente' " +
            //"AND ih.imputacionProyecto.proyecto.fechaFin > :fInicioRent " +
            "AND (ih.imputacionProyecto.proyecto.fechaAlta <= :fechaInicioIAs " +
            "OR ih.imputacionProyecto.fechaModi <= :fechaInicioIAs " +
            "OR ih.fechaAlta <= :fechaInicioIAs OR ih.fechaModi <= :fechaInicioIAs) " +
            "AND ih.fechaImputacion >= :inicioRango AND ih.fechaImputacion <:finRango " +
            "AND ih.imputacionProyecto.proyecto.idProyecto IN :idsProyectos")
    List<IaImputacionesHoras> obtenerImputacionesProyectoActivoPorFechaInicioIdsProyectos(@Param("fInicioRent") Date fInicioRent, @Param("idsPadres") List<Integer> idsPadres,
                                                                                          @Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs,
                                                                                          @Param("inicioRango") Date inicioRango, @Param("finRango") Date finRango,
                                                                                          @Param("idsProyectos") List<Integer> idsProyectos);

    /**
     * Obtener imputaciones de proyecto activo por fecha de inicio
     *
     * @param fInicioRent fecha de inicio rentabilidad
     * @param idsPadres identificadores de proyecto padres
     * @param fechaInicioIAs fecha de inicio IA
     * @param inicioRango fecha de inicio rango
     * @param finRango fecha de fin de rango
     * @return lista de imputaciones

    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE " +
            "ih.imputacionProyecto.idTipoActividad = 21 AND " +
            "(ih.imputacionProyecto.estadoImputacion.nombre = 'Validada' OR ih.imputacionProyecto.estadoImputacion.nombre = 'Completada') AND " +
            "ih.imputacionProyecto.idProyecto <> 0 " +
            "AND ih.imputacionProyecto.idProyecto NOT IN :idsPadres " +
            "AND ih.imputacionProyecto.proyecto.tipoProyecto.nombre = 'Cliente' " +
            "AND ih.imputacionProyecto.proyecto.fechaFin > :fInicioRent " +
            "AND (ih.imputacionProyecto.proyecto.fechaAlta <= :fechaInicioIAs " +
            "OR ih.imputacionProyecto.fechaModi <= :fechaInicioIAs " +
            "OR ih.fechaAlta <= :fechaInicioIAs OR ih.fechaModi <= :fechaInicioIAs) " +
            "AND ih.fechaImputacion >= :inicioRango AND ih.fechaImputacion <:finRango ")
    List<IaImputacionesHoras> obtenerImputacionesProyectoActivoPorFechaInicio(@Param("fInicioRent") Date fInicioRent, @Param("idsPadres") List<Integer> idsPadres,
                                                                              @Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs,
                                                                              @Param("inicioRango") Date inicioRango, @Param("finRango") Date finRango);
     */

    /**
     * Obtener imputaciones de proyecto activo por fecha de inicio
     * Este método es el mismo que el superior solo que para este también se tienen en cuenta las imputaciones
     * a los proyectos finalizados
     * @param fInicioRent fecha de inicio rentabilidad
     * @param idsPadres identificadores de proyecto padres
     * @param fechaInicioIAs fecha de inicio IA
     * @param inicioRango fecha de inicio rango
     * @param finRango fecha de fin de rango
     * @return lista de imputaciones
     */
    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE " +
            "ih.imputacionProyecto.idTipoActividad = 21 AND " +
            "(ih.imputacionProyecto.estadoImputacion.nombre = 'Validada' OR ih.imputacionProyecto.estadoImputacion.nombre = 'Completada') AND " +
            "ih.imputacionProyecto.idProyecto <> 0 " +
            "AND ih.imputacionProyecto.idProyecto NOT IN :idsPadres " +
            "AND ih.imputacionProyecto.proyecto.tipoProyecto.nombre = 'Cliente' " +
           // "AND ih.imputacionProyecto.proyecto.fechaFin > :fInicioRent " +
            "AND (ih.imputacionProyecto.proyecto.fechaAlta <= :fechaInicioIAs " +
            "OR ih.imputacionProyecto.fechaModi <= :fechaInicioIAs " +
            "OR ih.fechaAlta <= :fechaInicioIAs OR ih.fechaModi <= :fechaInicioIAs) " +
            "AND ih.fechaImputacion >= :inicioRango AND ih.fechaImputacion <:finRango ")
    List<IaImputacionesHoras> obtenerImputacionesProyectoActivoPorFechaInicio(@Param("fInicioRent") Date fInicioRent, @Param("idsPadres") List<Integer> idsPadres,
                                                                              @Param("fechaInicioIAs") java.sql.Timestamp fechaInicioIAs,
                                                                              @Param("inicioRango") Date inicioRango, @Param("finRango") Date finRango);

    /**
     * Consulta los empleados que han imputado en una fecha y un proyecto determinado
     *
     * @param idProyecto identificador de proyecto
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return lista de identificadores
     */
    @Query(value = "SELECT DISTINCT ia.imputacionProyecto.periodoImputacion.idCiaEmpleado FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.proyecto.idProyecto = :idProyecto" +
            " AND ia.imputacionProyecto.periodoImputacion.fechaInicio = :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin = :fechaFin")
    List<Integer> obtenerIdEmpleadosPorFechasProyecto(@Param("idProyecto") Integer idProyecto,
                                                      @Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin);

}
