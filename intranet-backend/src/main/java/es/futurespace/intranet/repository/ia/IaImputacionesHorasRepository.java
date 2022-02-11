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


    /**Consultar todas las imputaciones de un empleado **/
    @Query(value="SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.empleado.idCiaEmpleado = :idCiaEmpleado ")
    List<IaImputacionesHoras> getIasEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**Consultar las imputaciones de un empleado dentro de un rango de fechas**/
    @Query(value = "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.fechaImputacion >= :fechaInicio AND ia.fechaImputacion <= :fechaFin GROUP BY ia.idImputacionProyecto")
    List<IaImputacionesHoras> getIAsEmployeeDate(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                 @Param("fechaInicio") Date fechaInicio,
                                                 @Param("fechaFin") Date fechaFin);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas y proyectos **/
    @Query(value =  "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado AND " +
            "ia.imputacionProyecto.proyecto.idProyecto IN (:idProyecto) AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin " +
            "GROUP BY ia.idImputacionProyecto")
    List<IaImputacionesHoras> getIAsEmployeeDateAndProjects(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                            @Param("fechaInicio") Date fechaInicio,
                                                            @Param("fechaFin") Date fechaFin,
                                                            @Param("idProyecto") List<Integer> idsProyecto);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas y unidad de ejecuciòn **/
    @Query(value =  "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.imputacionProyecto.proyecto.unidadEjecucion.idUnidadEjecucion IN (:idUnidadEjecucion) " +
            "AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin GROUP BY ia.idImputacionProyecto")
    List<IaImputacionesHoras> getIAsDateAndUnit(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                @Param("fechaInicio") Date fechaInicio,
                                                @Param("fechaFin") Date fechaFin,
                                                @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas, proyecto y unidad de ejecuciòn **/
    @Query(value =  "SELECT ia FROM IaImputacionesHoras ia WHERE ia.imputacionProyecto.periodoImputacion.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.imputacionProyecto.proyecto.idProyecto IN (:idProyecto) " +
            "AND ia.imputacionProyecto.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion) " +
            "AND ia.fechaImputacion BETWEEN :fechaInicio AND :fechaFin GROUP BY ia.idImputacionProyecto")
    List<IaImputacionesHoras> getIAsEmployeeDateProjectAndUnit(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                               @Param("fechaInicio") Date fechaInicio,
                                                               @Param("fechaFin") Date fechaFin,
                                                               @Param("idProyecto") List<Integer> idsProyecto,
                                                               @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);


    /**
     * Query para eliminar datos de la tabla de ia imputacion horas una vez se ha cancelado una solicitud ya validada
     * por RRHH**/
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM IaImputacionesHoras ia WHERE ia.idImputacionProyecto = :idImputacionProyecto")
    void deleteIaImputacionHorasByIdImputacionProyecto (@Param("idImputacionProyecto") Integer idImputacionProyecto);
}
