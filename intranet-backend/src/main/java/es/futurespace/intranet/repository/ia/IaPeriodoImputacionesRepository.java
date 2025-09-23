package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
public interface IaPeriodoImputacionesRepository extends JpaRepository<IaPeriodoImputaciones, Integer> {

    /**
     * Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado
     *
     * @param idCiaEmpleado identificador de empleado
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @param idEstadoImputacion identificador de estado de imputación
     * @return lista de imputaciones
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado \
            AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.idEstadoImputacion in (:idEstadoImputacion)\
            """)
    List<IaPeriodoImputaciones> obtenerImputacionesPorRangoFechasEstado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                        @Param("fechaInicio") Date fechaInicio,
                                                                        @Param("fechaFin") Date fechaFin,
                                                                        @Param("idEstadoImputacion") List<Integer> idEstadoImputacion);

    /**
     * Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado
     *
     * @param idCiaEmpleado identificador de empleado
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return lista de imputaciones
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado AND ia.fechaInicio >= :fechaInicio \
            AND ia.fechaFin <= :fechaFin AND ia.observaciones IS NULL ORDER BY ia.fechaInicio\
            """)
    List<IaPeriodoImputaciones> obtenerImputacionesPorRangoFechas(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                  @Param("fechaInicio") Date fechaInicio,
                                                                  @Param("fechaFin") Date fechaFin);

    /**
     * Consultar las imputaciones de un empleado según el estado de la imputacion
     *
     * @param idCiaEmpleado identificador de empleado
     * @param idEstadoImputacion identificador de estado
     * @return lista de imputaciones
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado \
            AND ia.idEstadoImputacion in (:idEstadoImputacion) AND ia.observaciones IS NULL ORDER BY ia.fechaInicio\
            """)
    List<IaPeriodoImputaciones> obtenerImputacionesPorIdEstado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                               @Param("idEstadoImputacion") List<Integer> idEstadoImputacion);

    /**
     * Obtener todas las imputaciones de un empleado
     * @param idCiaEmpleado identificador de empleado
     *
     * @return Página de imputaciones
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado ")
    List<IaPeriodoImputaciones> obtenerImputacionesEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Obtener todas las imputaciones de un empleado en un rango
     *
     * @param idCiaEmpleado identificador de empleado
     * @param fechaFin fecha fin de la imputacion
     * @param fechaInicio fecha incio de la imputacion
     * @return lista de imputaciones
     */
    @Query ("SELECT COUNT(ia) > 0 FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = ?1 AND ia.fechaInicio = ?2 AND ia.fechaFin = ?3")
    boolean existsByidCiaEmpleadoAndfechaInicioAndfechaFin(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin);

    /**
     * Actualizar estado de imputacion
     *
     * @param idEstado identificador de estado
     * @param idPeriodo identificador de periodo
     */
    @Modifying
    @Transactional
    @Query(value = " UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstado WHERE ia.idPeriodoImputacion = :idPeriodo")
    void actualizarEstadoImputacion(@Param("idEstado") Integer idEstado,
                                    @Param("idPeriodo") Integer idPeriodo);

    /**
     * Encuentra periodos modificados DESPUÉS de una fecha específica.
     * Nota: Usa java.util.Date porque fechaModi en la entidad es de ese tipo.
     * @param fecha La fecha límite (exclusiva).
     * @param pageable Información de paginación y ordenación.
     * @return Lista de periodos modificados después de la fecha dada.
     */
    @Query("SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaModi > :fecha ORDER BY ia.fechaModi DESC")
    Page<IaPeriodoImputaciones> findByFechaModiAfterQuery(@Param("fecha") java.util.Date fecha, Pageable pageable);

    /**
     * Encuentra periodos modificados ENTRE dos fechas específicas (inclusivas).
     * Nota: Usa java.util.Date porque fechaModi en la entidad es de ese tipo.
     * @param fechaInicio La fecha de inicio del rango.
     * @param fechaFin La fecha de fin del rango.
     * @param pageable Información de paginación y ordenación.
     * @return Lista de periodos modificados dentro del rango.
     */
    @Query("SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaModi BETWEEN :fechaInicio AND :fechaFin ORDER BY ia.fechaModi DESC")
    Page<IaPeriodoImputaciones> findByFechaModiBetweenQuery(@Param("fechaInicio") java.util.Date fechaInicio, @Param("fechaFin") java.util.Date fechaFin, Pageable pageable);

    /**
     * Obtener todas las imputaciones de un empleado
     * @param idCiaEmpleado identificador de empleado
     * @param pageable Información de paginación y ordenación.
     * @return Página de imputaciones
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado ")
    Page<IaPeriodoImputaciones> obtenerImputacionesEmpleadoPage(@Param("idCiaEmpleado") Integer idCiaEmpleado, Pageable pageable);

    /**
     * Encuentra periodos por fechaInicio (comparación de día), con paginación.
     * @param fechaInicio La fecha de inicio a buscar (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     */
    Page<IaPeriodoImputaciones> findByFechaInicio(java.sql.Date fechaInicio, Pageable pageable);

    /**
     * Encuentra periodos por idCiaValidador, con paginación.
     * @param idCiaValidador El ID del validador.
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     */
    Page<IaPeriodoImputaciones> findByIdCiaValidador(Integer idCiaValidador, Pageable pageable);

    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado ")
    Page<IaPeriodoImputaciones> findByIdCiaEmpleadoPage(@Param("idCiaEmpleado") Integer idCiaEmpleado, Pageable pageable);


    /**
     * Busca periodos de imputación paginados por idCiaEmpleado, fechaInicio y fechaFin.
     * @param idCiaEmpleado El ID del empleado.
     * @param fechaInicio La fecha de inicio (YYYY-MM-DD).
     * @param fechaFin La fecha de fin (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado AND ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin")
    Page<IaPeriodoImputaciones> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                             @Param("fechaInicio") java.sql.Date fechaInicio,
                                                                             @Param("fechaFin") java.sql.Date fechaFin,
                                                                             Pageable pageable);

    Page<IaPeriodoImputaciones> findByFechaInicioAndFechaFin(java.sql.Date fechaInicio, java.sql.Date fechaFin, Pageable pageable);

    /**
     * Busca periodos por idCiaEmpleado y rango de fechaModi (inclusivo), sin paginación.
     * Usado para encontrar registros para una actualización masiva.
     * @param idCiaEmpleado El ID del empleado.
     * @param fechaModiInicio La fecha/hora de inicio del rango de modificación.
     * @param fechaModiFin La fecha/hora de fin del rango de modificación.
     * @return Lista de periodos que cumplen los criterios.
     */
    @Query("SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado AND ia.fechaModi BETWEEN :fechaModiInicio AND :fechaModiFin")
    List<IaPeriodoImputaciones> findByIdCiaEmpleadoAndFechaModiBetween(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                       @Param("fechaModiInicio") java.util.Date fechaModiInicio,
                                                                       @Param("fechaModiFin") java.util.Date fechaModiFin);

}