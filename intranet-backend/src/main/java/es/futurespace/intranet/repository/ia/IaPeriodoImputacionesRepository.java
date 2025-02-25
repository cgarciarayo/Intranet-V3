package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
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
     *
     * @param idCiaEmpleado identificador de empleado
     * @return lista de imputaciones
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

}
