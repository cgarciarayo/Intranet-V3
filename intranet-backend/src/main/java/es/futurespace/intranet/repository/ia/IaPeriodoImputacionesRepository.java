package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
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




    /** Insertar un nuevo valor a iaPeriodoImputaciones **/

    @Query( value = "INSERT INTO IaPeriodoImputaciones (idCiaEmpleado,fechaInicio,fechaFin,idEstadoImputacionobservaciones,dCiaUsuarioAlta) " +
            "VALUES (:idCiaEmpleado, :fechaInicio, :fechaFin, :idEstadoImputacion, :observaciones, :idCiaUsuarioAlta)",
    nativeQuery = true)
    @Modifying
    void postIaImputacionPeriodo(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                 @Param("fechaInicio") Date fechaInicio,
                                 @Param("fechaFin") Date fechaFin,
                                 @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                 @Param("observaciones") String observaciones,
                            @Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta);

    /** Actualizar el estado de imputación de un periodo **/
    @Modifying
    @Transactional
    @Query(value=" UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstado WHERE ia.idPeriodoImputacion = :idPeriodo")
    void postIdEstadoImputacion(@Param("idEstado") Integer idEstado,
                                @Param("idPeriodo") Integer idPeriodo);

}
