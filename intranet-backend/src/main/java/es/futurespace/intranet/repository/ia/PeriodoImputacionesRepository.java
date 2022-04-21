package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.dto.ia.ValidacionIAsHorasDTO;
import es.futurespace.intranet.dto.ia.ValidacionIAsPeriodosDTO;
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
@Transactional
public interface PeriodoImputacionesRepository extends JpaRepository<IaPeriodoImputaciones, Integer> {

    /**
     * Query para el periodo de imputaciones de un empleado entre dos fechas
     *
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio   fecha con la que se determina el primer día
     * @param fechaFin      fecha con la que se determina el último día
     * @return periodo de imputaciones correspondiente.
     */
    @Query(value = "SELECT new IaPeriodoImputaciones(ia.idPeriodoImputacion, ia.estadoImputacion) FROM IaPeriodoImputaciones ia " +
            "WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            " AND ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin ORDER BY ia.idPeriodoImputacion DESC")
    IaPeriodoImputaciones getImputationPeriodOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                        @Param("fechaInicio") Date fechaInicio,
                                                                        @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener los id de las imputaciones de un periodo determinado y de un empleado determinado
     *
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio   fecha con la que se determina el primer día
     * @param fechaFin      fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idCiaEmpleado" +
            " AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idPeriodoImputacion DESC")
    List<Integer> getImputationsOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                           @Param("fechaInicio") Date fechaInicio,
                                                           @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener las imputaciones de un periodo determinado y de unos empleados determinados
     *
     * @param idsCiaEmpleado id del empleado a obtener
     * @param fechaInicio    fecha con la que se determina el primer día
     * @param fechaFin       fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idsCiaEmpleado" +
            " AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idPeriodoImputacion DESC")
    List<IaPeriodoImputaciones> getImputationsOnDateRangeByIdsCiaEmpleado(@Param("idsCiaEmpleado") List<Integer> idsCiaEmpleado,
                                                                          @Param("fechaInicio") Date fechaInicio,
                                                                          @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener los empleados que han imputado en unos periodos determinados
     *
     * @param idsCiaEmpleado id del empleado a obtener
     * @param fechaInicio    fecha con la que se determina el primer día
     * @param fechaFin       fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT DISTINCT ia.idCiaEmpleado FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idsCiaEmpleado" +
            " AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idCiaEmpleado DESC")
    List<Integer> getEmpleadosWhoImputedOnDateRanged(@Param("idsCiaEmpleado") List<Integer> idsCiaEmpleado,
                                                     @Param("fechaInicio") Date fechaInicio,
                                                     @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener los empleados que han imputado en unos periodos determinados
     *
     * @param fechaInicio    fecha con la que se determina el primer día
     * @param fechaFin       fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT DISTINCT ia.idCiaEmpleado FROM IaPeriodoImputaciones ia WHERE " +
            " ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idCiaEmpleado DESC")
    List<Integer> getEmpleadosWhoImputedOnDateRangedNoEmpleados(@Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin);

    /**
     * Query para actualizar el estado de la IA
     *
     * @param idPeriodoImputaciones id del periodo a modificar
     * @param idEstadoImputacion    estado nuevo
     * @return Número de registros actualizados
     */
    @Modifying
    @Query(value = "UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstadoImputacion WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputaciones")
    Integer updateIdEstado(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones,
                           @Param("idEstadoImputacion") Integer idEstadoImputacion);


    /**
     * Queery para traer todas las imputaciones de Ia periodo imputaciones
     * para la vista de IAs Administracion
     *
     * @param fechaInicio fecha inicio del intervalo
     * @param fechaFin    fecha fin del intervalo>
     * @return lista con los registros obtenidos
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin")
    List<IaPeriodoImputaciones> getAllIaPeriodoImputacionesFromAdmin(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin);


    /**
     * Queery para traer todas las imputaciones de Ia periodo imputaciones, igual que el anterior pero con el estado
     * para la vista de IAs Administracion
     *
     * @param fechaInicio        fecha inicio del intervalo
     * @param fechaFin           fecha fin del intervalo>
     * @param idEstadoImputacion estado de la imputación
     * @return lista con los registros obtenidos
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin AND " +
            "ia.idEstadoImputacion = :idEstadoImputacion")
    List<IaPeriodoImputaciones> getAllIaPeriodoImputacionesEstadosFromAdmin(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin,
            @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Queery para traer todas las imputaciones de Ia periodo imputaciones, igual que el anterior pero con el estado
     * para la vista de IAs Administracion
     *
     * @param fechaInicio        fecha inicio del intervalo
     * @param fechaFin           fecha fin del intervalo>
     * @param idEstadoImputacion estado de la imputación
     * @return lista con los registros obtenidos
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin AND " +
            "ia.idEstadoImputacion = :idEstadoImputacion AND ia.idCiaEmpleado = :idCiaEmpleado")
    IaPeriodoImputaciones getImputacionesByDateIdImputacionIdCia(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin,
            @Param("idEstadoImputacion") Integer idEstadoImputacion,
            @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para obtener las imputaciones de un periodo, estado y empleados determinados
     *
     * @param idEmpleados id de los empleados a obtener
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin    fecha con la que se determina el último día
     * @param estado      id del estado
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idEmpleados" +
            " AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.idEstadoImputacion IN :estado" +
            " ORDER BY ia.idCiaEmpleado, ia.fechaInicio, ia.fechaFin DESC")
    List<IaPeriodoImputaciones> getEstadosImputacionesEmpleados(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")
            Date fechaFin, @Param("estado") List<Integer> estado, List<Integer> idEmpleados);

    /**
     * Query para obtener las imputaciones de un periodo y estado
     *
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin    fecha con la que se determina el último día
     * @param estado      id del estado
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE " +
            " ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.idEstadoImputacion IN :estado" +
            " ORDER BY ia.idCiaEmpleado, ia.fechaInicio, ia.fechaFin DESC")
    List<IaPeriodoImputaciones> getEstadosImputacionesAllEmpleados(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")
            Date fechaFin, @Param("estado") List<Integer> estado);

    /**
     * Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado con las observaciones en vacaciones
     **/
    @Query(value = "SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.observaciones = :observaciones")
    Integer getIdPeriodoImputacion(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                   @Param("fechaInicio") Date fechaInicio,
                                   @Param("fechaFin") Date fechaFin,
                                   @Param("observaciones") String observaciones);

    ////////////// CONSULTA DE ESTADO DE VALIDACIONES ////////////////

    /**
     * Query para obtener los estados de las validaciones de las IAs
     *
     * @param fechaInicio la fecha donde comienza la consulta
     * @param fechaFin    la fecha donde termina la consulta
     * @return una lista de los periodos de imputacion con sus estado y validadores
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin " +
            "AND ia.idCiaValidador IS NOT NULL")
    List<IaPeriodoImputaciones> getValidationsStatus(@Param("fechaInicio") Date fechaInicio,
                                                     @Param("fechaFin") Date fechaFin);

    /**
     * Consulta para obtener el estado de las IAs dentro de un rango de fechas y con managers
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin " +
            "AND ia.idCiaValidador IN (:idManager)")
    List<IaPeriodoImputaciones> getValidationStatusWithManager(@Param("fechaInicio") Date fechaInicio,
                                                               @Param("fechaFin") Date fechaFin,
                                                               @Param("idManager") List<Integer> idManager);

    /**
     * Consulta para obtener el estado de las IAs dentro de un rango de fechas y con responsable técnico
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin " +
            "AND ia.idCiaValidador IN (:idRT)")
    List<IaPeriodoImputaciones> getValidationStatusWithRT(@Param("fechaInicio") Date fechaInicio,
                                                          @Param("fechaFin") Date fechaFin,
                                                          @Param("idRT") List<Integer> idRT);

    /**
     * Consulta para obtener el estado de las IAs dentro de un rango de fechas y con responsable técnico y manager
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin " +
            "AND ia.idCiaValidador IN (:idRT) OR ia.idCiaValidador IN (:idManager)")
    List<IaPeriodoImputaciones> getValidationStatusWithRTAndManager(@Param("fechaInicio") Date fechaInicio,
                                                                    @Param("fechaFin") Date fechaFin,
                                                                    @Param("idManager") List<Integer> idManager,
                                                                    @Param("idRT") List<Integer> idRT);

    /**
     * Consultar los idImputacion de las imputaciones dentro de un rango de fechas de un estado determinado
     **/
    @Query(value = "SELECT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE " +
            "ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin <= :fechaFin " +
            "AND ia.imputacionProyecto.idEstadoImputacion = :idEstadoImputacion AND ia.imputacionProyecto.idProyecto IN (:idProyectosRT)")
    List<Integer> getIdPeriodoImputacionByDatesAndState(@Param("fechaInicio") Date fechaInicio,
                                                        @Param("fechaFin") Date fechaFin,
                                                        @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                                        @Param("idProyectosRT") List<Integer> idProyectosRT);

    /**
     * Consultar los idImputacion de las imputaciones dentro de un rango de fechas de un estado determinado para el proyecto 0 y un mager determinado
     **/
    @Query(value = "SELECT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE " +
            "ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin <= :fechaFin " +
            "AND ia.imputacionProyecto.idEstadoImputacion = :idEstadoImputacion AND ia.imputacionProyecto.idProyecto = :idProyecto " +
            "AND ia.imputacionProyecto.periodoImputacion.idCiaEmpleado IN (:idCiaEmpleados)")
    List<Integer> getIdPeriodoImputacionByDatesAndStateAndEmpleado(@Param("fechaInicio") Date fechaInicio,
                                                        @Param("fechaFin") Date fechaFin,
                                                        @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                                        @Param("idProyecto") Integer idProyecto,
                                                        @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    /**
     * Consultar los idImputacion de las imputaciones dentro de un rango de fechas de un estado determinado
     **/
    @Query(value = "SELECT ia.idCiaEmpleado FROM IaPeriodoImputaciones ia WHERE ia.idPeriodoImputacion IN (:idPeriodosImputacion)")
    List<Integer> getIdEmpleadosByIdsPeriodos(@Param("idPeriodosImputacion") List<Integer> idPeriodosImputacion);

    /**
     * Query para actualizar el estado de una imputación
     *
     * @param idPeriodoImputacion id de IaImputacionesProyectos
     * @param idEstadoImputacion  id del estado de la imputación
     */
    @Modifying
    @Query(value = "UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstadoImputacion WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputacion")
    Integer validatePeriodoById(@Param("idPeriodoImputacion") Integer idPeriodoImputacion,
                                @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Consultar todas las imputaciones de un empleado en un periodo determinado
     **/
    @Query(value = "SELECT new es.futurespace.intranet.dto.ia.ValidacionIAsPeriodosDTO (ia.idPeriodoImputacion, " +
            "ia.idCiaEmpleado, ia.fechaInicio, ia.fechaFin, ia.estadoImputacion, ia.idEstadoImputacion, ia.observaciones, " +
            "ia.idCiaValidador, ia.empleado.nombre, ia.empleado.primerApellido, ia.empleado.segundoApellido)" +
            " FROM IaPeriodoImputaciones ia WHERE ia.idPeriodoImputacion = :idPeriodoImputacion ")
    ValidacionIAsPeriodosDTO getIaPeriodByIdPeriodoImputacion(@Param("idPeriodoImputacion") Integer idPeriodoImputacion);

}
