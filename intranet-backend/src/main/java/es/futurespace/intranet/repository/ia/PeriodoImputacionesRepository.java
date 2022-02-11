package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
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
@Transactional
public interface PeriodoImputacionesRepository extends JpaRepository<IaPeriodoImputaciones, Integer> {

    /**
     * Query para obtener las imputaciones de un periodo determinado
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado" +
            " AND ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin ORDER BY ia.idPeriodoImputacion DESC")
    List<IaPeriodoImputaciones> getImputedProjectsIdsOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                          @Param("fechaInicio") Date fechaInicio,
                                                                          @Param("fechaFin")Date fechaFin);

    /**
     * Query para actualizar el estado de la IA
     * @param idPeriodoImputaciones id del periodo a modificar
     * @param idEstadoImputacion estado nuevo
     * @return Número de registros actualizados
     */
    @Modifying
    @Query(value = "UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstadoImputacion WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputaciones")
    Integer updateIdEstado(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones,
                                                            @Param("idEstadoImputacion") Integer idEstadoImputacion);


    /**Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado**/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.idEstadoImputacion in (:idEstadoImputacion)")
    List<IaPeriodoImputaciones> getIAsEmployeeDateState(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                        @Param("fechaInicio") Date fechaInicio,
                                                        @Param("fechaFin") Date fechaFin,
                                                        @Param("idEstadoImputacion") List<Integer> idEstadoImputacion);

    /**Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado**/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin")
    List<IaPeriodoImputaciones> getIAsEmployeeBetween(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                      @Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin);



    /**Consultar las imputaciones de un empleado según el estado de la imputacion**/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.idEstadoImputacion in (:idEstadoImputacion)")
    List<IaPeriodoImputaciones> getDataWithOutDates(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                    @Param("idEstadoImputacion") List<Integer> idEstadoImputacion);


    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado ")
    List<IaPeriodoImputaciones> findAllIasEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado con las observaciones en vacaciones**/
    @Query(value = "SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.observaciones = :observaciones")
    Integer getIdPeriodoImputacion(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                   @Param("fechaInicio") Date fechaInicio,
                                   @Param("fechaFin") Date fechaFin,
                                   @Param("observaciones") String observaciones);
}
