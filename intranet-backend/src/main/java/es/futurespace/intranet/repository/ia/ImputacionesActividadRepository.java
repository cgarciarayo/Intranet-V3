package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesActividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface ImputacionesActividadRepository extends JpaRepository<IaImputacionesActividad, Integer> {

    @Query(value = "SELECT DISTINCT ia.idProyecto FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado" +
            " AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<Integer> getImputedProjectsIdsOndateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                  @Param("fechaInicio") Date fechaInicio,
                                                                  @Param("fechaFin")Date fechaFin);

    @Query(value = "SELECT count(ia) FROM IaImputacionesActividad ia WHERE ia.idProyecto = :idProyecto " +
            "AND ia.empleado.idPuesto IN :puestosAnalysts")
    boolean areAnalystsInProject(@Param("puestosAnalysts") List<Integer> puestosAnalysts, @Param("idProyecto") Integer idProyecto);


    /**Consultar todas las imputaciones de un empleado **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado")
    List<IaImputacionesActividad> getIaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**Consultar las imputaciones de un empleado dentro de un rango de fechas **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado AND ia.fechaActividad " +
            "BETWEEN :fechaInicio AND :fechaFin")
    List<IaImputacionesActividad> getIaEmployeeRange(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                     @Param("fechaInicio") Date fechaInicio,
                                                     @Param("fechaFin") Date fechaFin);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas y proyectos **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.idProyecto IN (:idProyecto) AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<IaImputacionesActividad> getIaEmployeeDateAndProject(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                              @Param("idProyecto") List<Integer> idsProyecto,
                                                              @Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas y unidad de ejecuciòn **/
    @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
            "AND ia.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion) AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
    List<IaImputacionesActividad> getEmployeeDateAndUnit(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                @Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin,
                                                                @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion);

    /**Consultar las imputaciones de un empleado dentro de rango de fechas, proyecto y unidad de ejecuciòn **/
     @Query(value = "SELECT ia FROM IaImputacionesActividad ia WHERE ia.idCiaEmpleado = :idCiaEmpleado " +
             "AND ia.proyecto.idUnidadEjecucion IN (:idUnidadEjecucion) AND ia.idProyecto IN (:idProyecto) " +
             "AND ia.fechaActividad BETWEEN :fechaInicio AND :fechaFin")
     List<IaImputacionesActividad> getEmployeeDateUnitAndProject(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                               @Param("fechaInicio") Date fechaInicio,
                                               @Param("fechaFin") Date fechaFin,
                                               @Param("idUnidadEjecucion") List<Integer> idUnidadEjecucion,
                                               @Param("idProyecto") List<Integer> idsProyecto);


}
