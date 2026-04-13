package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.utils.constants.IasConstants;
import es.futurespace.intranet.utils.constants.ProyectosConstants;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface IaImputacionesHorasRepository extends JpaRepository<IaImputacionesHoras, Integer> {

    @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE " +
            "(ih.imputacionProyecto.estadoImputacion.idEstadoImputacion = " + IasConstants.PENDIENTE + " " +
            "OR ih.imputacionProyecto.estadoImputacion.idEstadoImputacion = " + IasConstants.COMPLETA + " " +
            "OR ih.imputacionProyecto.estadoImputacion.idEstadoImputacion = " + IasConstants.VALIDA + " " +
            "OR ih.imputacionProyecto.estadoImputacion.idEstadoImputacion = " + IasConstants.MODIFICA + ") " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto AND ih.imputacionProyecto.idTipoActividad = "+ ProyectosConstants.DESARROLLO_PRODUCTO +" ")
    List<IaImputacionesHoras> obtenerHorasImputadasRentabilidad(@Param("idProyecto") Integer idProyecto);

    /**
     * Obtiene las horas imputadas de un empleado en un proyecto.
     * @param fechaInicio     fecha de inicio
     * @param fechaFin        fecha de fin
     * @param idImputacionProyecto id imputación a proyecto
     * @return lista de imputaciones
     */
    @Query("""
            SELECT ih FROM IaImputacionesHoras ih WHERE ih.fechaImputacion BETWEEN :fechaInicio AND :fechaFin \
            AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto\
            """)
    List<IaImputacionesHoras> obtenerHorasImputadas(@Param("fechaInicio") Date fechaInicio,
                                                    @Param("fechaFin") Date fechaFin,
                                                    @Param("idImputacionProyecto") Integer idImputacionProyecto);

   /* @Query(value = "SELECT ih FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin " +
            "AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad " +
            "AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ih.imputacionProyecto.idProyecto = :idProyecto ")
    List<IaImputacionesHoras> obtenerHorasImputadas(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idTipoActividad") Integer idTipoActividad, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);*/

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT new IaImputacionesHoras(ia.idImputacion,ia.idImputacionProyecto,ia.horasImputadas) FROM IaImputacionesHoras ia WHERE\
             ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.fechaImputacion ASC\
            """)
    List<IaImputacionesHoras> obtenerHorasImputadasPorImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener la lista referente a las fechas de imputacion dado un idProyecto
     *
     * @param idProyecto id del proyecto
     * @return lista con las fechas de imputacion
     */
    @Query(value = "SELECT i.fechaImputacion FROM IaImputacionesHoras i INNER JOIN IaImputacionesProyectos ia ON" +
            " i.idImputacionProyecto = ia.idImputacionProyecto WHERE(ia.idProyecto = :idProyecto AND ia.idTipoActividad = 21) " +
            "ORDER BY i.fechaImputacion ASC")
    List<Date> findFechasImputacion (@Param("idProyecto") Integer idProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia.horasImputadas FROM IaImputacionesHoras ia WHERE\
             ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion DESC\
            """)
    List<Float> obtenerNumeroHorasImputadasPorImputacionProyecto(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación en orden ascendente
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia.horasImputadas FROM IaImputacionesHoras ia WHERE\
             ia.idImputacionProyecto = :idImputacionProyecto ORDER BY ia.idImputacion ASC\
            """)
    List<Float> obtenerNumeroHorasImputadasPorImputacionProyectoAsc(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = """
            SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin \
            AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto \
            """)
    List<Float> obtenerNumeroHorasImputadasPorFechaImputacionProyecto(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = """
            SELECT ih.horasImputadas FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  = :fechaImputacion \
            AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto \
            """)
    Float obtenerTotalHorasImputadasPorImputacionProyectoFechaImputacion(@Param("fechaImputacion") Date fechaImputacion,
                                                                         @Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query(value = """
            SELECT ih.idCiaUsuarioAlta FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  = :fechaImputacion \
            AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto \
            """)
    Integer obtenerEmpleadoQueHaImputado(@Param("fechaImputacion") Date fechaImputacion,
                                                                         @Param("idImputacionProyecto") Integer idImputacionProyecto);

    /**
     * Query para obtener las horas de un empleado en una imputación
     *
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query("""
            SELECT SUM(ia.horasImputadas) FROM IaImputacionesHoras ia WHERE ia.idImputacionProyecto = :idImputacionProyecto \
            AND ia.fechaImputacion >= :fechaInicioMes AND ia.fechaImputacion <= :fechaFinMes
            """)
    Float obtenerTotalHorasPorImputacionProyectoYMes(
            @Param("idImputacionProyecto") Integer idImputacionProyecto,
            @Param("fechaInicioMes") Date fechaInicioMes,
            @Param("fechaFinMes") Date fechaFinMes
    );

    /**
     * Query para obtener las horas de un empleado en una lista de imputaciones
     *
     * @param idsImputacionProyecto id de IaImputacionesProyectos
     * @return lista con los registros obtenidos.
     */
    @Query("""
            SELECT SUM(ia.horasImputadas) FROM IaImputacionesHoras ia \
            WHERE ia.idImputacionProyecto IN :idsImputacionProyecto \
           AND ia.fechaImputacion >= :fechaInicioMes AND ia.fechaImputacion <= :fechaFinMes
            """)
    Float obtenerTotalHorasPorRangoImputacionProyectosYMes(
            @Param("idsImputacionProyecto") List<Integer> idsImputacionProyecto,
            @Param("fechaInicioMes") Date fechaInicioMes,
            @Param("fechaFinMes") Date fechaFinMes
    );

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
     @Query(value = """
            SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado \
            AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin \
            AND ( :#{#idProyecto.isEmpty()} = true OR ia.imputacionProyecto.proyecto.idProyecto IN (:idProyecto)) \
            AND ( :#{#idUnidadEjecucion.isEmpty()} = true OR ia.imputacionProyecto.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion)) \
            AND ia.horasImputadas > 0 \
            """)

    List<IaImputacionesHoras> obtenerImputacionesEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                          @Param("fechaInicio") Date fechaInicio,
                                                          @Param("fechaFin") Date fechaFin,
                                                          @Param("idProyecto") List<Integer> idsProyecto,
                                                          @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    /**
     * Obtener las fechas de la imputacion de horas por un determinado criterio
     *
     * @param fechaInicio     fecha de inicio
     * @param fechaFin        fecha de fin
     * @param idImputacionProyecto id de la imputación a proyecto
     * @return lista de fechas
     */
    @Query(value = """
            SELECT function('date_format', ih.fechaImputacion, '%d/%m/%Y') FROM IaImputacionesHoras ih \
            WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin \
            AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto \
            """)
    List<String> obtenerFechasIaImputacionesHoras(@Param("fechaInicio") Date fechaInicio,
                                                  @Param("fechaFin") Date fechaFin,
                                                  @Param("idImputacionProyecto") Integer idImputacionProyecto);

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
    @Query(value = """
            UPDATE IaImputacionesHoras ia SET ia.horasImputadas = :horasImputadas, \
            ia.fechaModi = :fechaModi, \
            ia.idCiaUsuarioModi = :idCiaUsuarioModi WHERE \
            ia.idImputacion = :idImputacion\
            """)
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
     *
     * @param idProyecto           identificador de proyecto
     * @param idImputacionProyecto identificador de imputacion
     * @return lista de identificadores
     */
    @Query(value = """
            SELECT DISTINCT ia.imputacionProyecto.periodoImputacion.idCiaEmpleado FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.idProyecto = :idProyecto  \
            AND ia.idImputacionProyecto IN (:idImputacionProyecto)\
            """)
    List<Integer> obtenerEmpleadosPorIdProyectoImputacionProyecto(@Param("idProyecto") Integer idProyecto, @Param("idImputacionProyecto") List<Integer> idImputacionProyecto);

    /**
     * Consultar todas las imputaciones de un empleado en unas imputaciones a proyectos determinados
     **/
    @Query(value = """
            SELECT new es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO(ia.idImputacion, ia.idImputacionProyecto, ia.fechaImputacion, ia.horasImputadas)\
             FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.empleado.idCiaEmpleado = :idCiaEmpleado \
            AND ia.idImputacionProyecto IN (:idImputacionProyecto) AND ia.imputacionProyecto.idProyecto = :idProyecto\
            """)
    List<ValidacionIAsHorasDTO> obtenerIasEmpleadosPorIdImputacionProyectoIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                                     @Param("idImputacionProyecto") List<Integer> idImputacionProyecto,
                                                                                     @Param("idProyecto") Integer idProyecto);

    /**
     * Consulta los empleados que han imputado en una fecha y un proyecto determinado
     *
     * @param idProyecto  identificador de proyecto
     * @param fechaInicio fecha de inicio
     * @param fechaFin    fecha de fin
     * @return lista de identificadores
     */
    @Query(value = """
            SELECT DISTINCT ia.imputacionProyecto.periodoImputacion.idCiaEmpleado FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.proyecto.idProyecto = :idProyecto\
             AND ia.imputacionProyecto.periodoImputacion.fechaInicio = :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin = :fechaFin\
            """)
    List<Integer> obtenerIdEmpleadosPorFechasProyecto(@Param("idProyecto") Integer idProyecto,
                                                      @Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin);

    /**
     * Calcula la suma total de horas imputadas asociadas a un proyecto específico.
     * Esta consulta une tres tablas: IA_IMPUTACIONES_HORAS, IA_IMPUTACIONES_PROYECTO, y PR_PROYECTOS,
     * para sumar todas las horas imputadas que están directamente relacionadas con el id del proyecto proporcionado.
     *
     * @param idProyectoPadre El identificador del proyecto para el cual se desea sumar las horas imputadas.
     * @return Un Optional que contiene la suma de todas las horas imputadas si existen registros, o un Optional vacío si no hay horas registradas.
     */
    @Query("""
            SELECT SUM(ih.horasImputadas) FROM IaImputacionesHoras ih \
            JOIN ih.imputacionProyecto ip \
            JOIN ip.proyecto p \
            WHERE p.idProyecto = :idProyecto\
            """)
    Optional<Double> sumHorasByProyectoPadre(@Param("idProyecto") Integer idProyectoPadre);

    /*
    * Calcula las horas imputadas, del mismo modo que hace sumHorasByProyectoPadre,
    * pero en este caso sólo de tipo de Actividad 21 (Desarrollo de Producto. Enfocado a la
    * migración de horas de un proyecto padre al proyecto hijo.
    * */
    @Query("""
            SELECT SUM(ih.horasImputadas) FROM IaImputacionesHoras ih \
            JOIN ih.imputacionProyecto ip \
            JOIN ip.proyecto p \
            WHERE p.idProyecto = :idProyecto AND ip.idTipoActividad = 21
            """)
    Optional<Double> sumHorasByProyectoPadreActividad21(@Param("idProyecto") Integer idProyectoPadre);

    /**
     * Encuentra las horas imputadas asociadas a un ID de proyecto de imputación específico.
     *
     * @param idImputacionProyecto El ID del proyecto de imputación para buscar las horas imputadas.
     * @return Una lista de objetos IaImputacionesHoras que contienen las horas imputadas.
     */
    @Query("SELECT ih FROM IaImputacionesHoras ih WHERE ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto")
    List<IaImputacionesHoras> findByImputacionProyectoId(@Param("idImputacionProyecto") Integer idImputacionProyecto);

    @Query("SELECT ih FROM IaImputacionesHoras ih WHERE ih.idImputacionProyecto = :idImputacionProyecto AND ih.fechaImputacion = :fechaImputacion")
    List<IaImputacionesHoras> findByImputacionProyectoIdAndFechaImputacion(@Param("idImputacionProyecto") Integer idImputacionProyecto, @Param("fechaImputacion") Date fechaImputacion);

    @Modifying
    @Query("DELETE FROM IaImputacionesHoras ih WHERE ih.idImputacion = :idImputacion")
    void deleteIaImputacionesHoras(@Param("idImputacion") Integer idImputacion);

    @Modifying
    @Query("UPDATE IaImputacionesHoras ih SET ih.horasImputadas = :horasImputadas WHERE ih.idImputacion = :idImputacion")
    Integer updateIaImputacionesHoras(@Param("idImputacion") Integer idImputacion, @Param("horasImputadas") Float horasImputadas);


    @Modifying
    @Query(value = "INSERT INTO IA_IMPUTACIONES_HORAS(idImputacionProyecto, idCiaUsuarioAlta, fechaAlta, fechaImputacion, horasImputadas) " +
            "VALUES (:idImputacionProyecto, :idCiaUsuarioAlta, :fechaAlta, :fechaImputacion, :horasImputadas)", nativeQuery = true)
    void insertIaImputacionesHoras(@Param("idImputacionProyecto") Integer idImputacionProyecto, @Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta,
                          @Param("fechaAlta") Date fechaAlta, @Param("fechaImputacion") Date fechaImputacion,
                          @Param("horasImputadas") Float horasImputadas);

    /**
     * Obtener las fechas de la imputacion de horas pasando como parámetro el idImputacionProyecto
     *
     * @param fechaInicio     fecha de inicio
     * @param fechaFin        fecha de fin
     * @param idTipoActividad tipo de actividad
     * @param idCiaEmpleado   identificador de empleado
     * @param idImputacionProyecto identificador de las imputaciones a proyecto
     * @return lista de fechas
     */
    @Query(value = """
            SELECT function('date_format', ih.fechaImputacion, '%d/%m/%Y') FROM IaImputacionesHoras ih WHERE ih.fechaImputacion  BETWEEN  :fechaInicio AND :fechaFin \
            AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad \
            AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado \
            AND ih.imputacionProyecto.idImputacionProyecto = :idImputacionProyecto \
            """)
    List<String> obtenerFechasIaImputacionesHorasByIdImputacionProyecto(@Param("fechaInicio") Date fechaInicio,
                                                  @Param("fechaFin") Date fechaFin,
                                                  @Param("idTipoActividad") Integer idTipoActividad,
                                                  @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                  @Param("idImputacionProyecto") Integer idImputacionProyecto);


    @Query(value = """
            SELECT ih FROM IaImputacionesHoras ih \
            JOIN IaImputacionesProyectos ip ON ih.idImputacionProyecto = ip.idImputacionProyecto \
            JOIN IaPeriodoImputaciones pi ON ip.idPeriodoImputacion = pi.idPeriodoImputacion \
            WHERE ih.fechaImputacion = :fechaImputacion AND ih.imputacionProyecto.idTipoActividad = :idTipoActividad \
            AND ih.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado\
            """)
    List<IaImputacionesHoras> tipoActividadByFechaImputacionExiste (@Param("fechaImputacion") Date fechaImputacion,
                                 @Param("idTipoActividad") Integer idTipoActividad,
                                 @Param("idCiaEmpleado") Integer idCiaEmpleado);


    @Query(value = """
            SELECT MIN(ih.fechaImputacion) FROM IaImputacionesHoras ih
            INNER JOIN IaImputacionesProyectos ip
            ON ip.idImputacionProyecto = ih.idImputacionProyecto
            WHERE (ip.idProyecto = :idProyecto AND ip.idTipoActividad = 21)
            """)
    java.sql.Date fechaMinimaActividad21 (@Param("idProyecto") Integer idProyecto);

    @Query(value = """
            SELECT MAX(ih.fechaImputacion) FROM IaImputacionesHoras ih
            INNER JOIN IaImputacionesProyectos ip
            ON ip.idImputacionProyecto = ih.idImputacionProyecto
            WHERE (ip.idProyecto = :idProyecto AND ip.idTipoActividad = 21)
            """)
    java.sql.Date fechaMaximaActividad21 (@Param("idProyecto") Integer idProyecto);

    @Query(value = """
            SELECT ih.fechaImputacion FROM IaImputacionesHoras ih
            LEFT JOIN IaImputacionesProyectos ip
            ON ip.idImputacionProyecto = ih.idImputacionProyecto
            LEFT JOIN IaPeriodoImputaciones ipi
            ON ipi.idPeriodoImputacion = ip.idPeriodoImputacion
            WHERE ih.fechaImputacion >= :fechaInicio
            AND ih.fechaImputacion <= :fechaFin
            AND ipi.idCiaEmpleado = :idCiaEmpleado
            AND ip.idTipoActividad = 1
            AND ih.horasImputadas <> 0.00
            """)
    List<Date> getListaVacacionesFichajes(@Param("fechaInicio") Date fechaInicio,
                                               @Param("fechaFin") Date fechaFin,
                                               @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT pv.fechaInicio AS fechaInicio, pv.fechaFin AS fechaFin FROM VcPeriodosVacaciones pv
            LEFT JOIN VcSolicitudesVacaciones sv
            ON pv.idSolicitudVacaciones = sv.idSolicitudVacaciones
            WHERE pv.idCiaEmpleado = :idCiaEmpleado
            AND sv.idEstadoVacaciones IN (16,18,19)
            AND( (pv.fechaInicio BETWEEN :fInicio AND :fFin)
                    OR (pv.fechaFin BETWEEN :fInicio AND :fFin)
            )
            """)
    List<Tuple> fechasPeriodoVacaciones(@Param("fInicio") Date fInicio,
                                        @Param("fFin") Date fFin,
                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
    SELECT ih.fechaImputacion, SUM(ih.horasImputadas)
    FROM IaImputacionesHoras ih
    JOIN ih.imputacionProyecto ip
    WHERE ip.periodoImputacion.idCiaEmpleado = :idCiaEmpleado
      AND ih.fechaImputacion BETWEEN :fechaInicio AND :fechaFin
    GROUP BY ih.fechaImputacion
""")
    List<Object[]> sumHorasEmpleadoGroupByFecha(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin
    );
}

