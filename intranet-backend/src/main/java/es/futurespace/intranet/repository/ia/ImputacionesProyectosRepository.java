package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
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
public interface ImputacionesProyectosRepository extends JpaRepository<IaImputacionesProyectos, Integer> {

    /**
     * Query para obtener las imputaciones de un empleado en un proyecto y semana determinados
     * @param idPeriodoImputaciones id de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputaciones")
    List<IaImputacionesProyectos> getImputedProjectsByPeriodoImputaciones(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones);

    /**
     * Query para obtener las imputaciones rechazadas de un empleado
     * @param idPeriodoImputaciones id de IaPeriodoImputaciones
     * @return lista con los registros obtenidos.
     */
    @Query(value = "SELECT ia FROM IaImputacionesProyectos ia WHERE" +
            " ia.idPeriodoImputacion = :idPeriodoImputaciones AND ia.idEstadoImputacion = 4 ORDER BY ia.idImputacionProyecto DESC")
    List<IaImputacionesProyectos> getRejectedIAs(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones);

    /**
     * Query para actualizar el tipo de actividad de una imputación
     * @param idImputacionProyecto id de IaImputacionesProyectos
     * @param idTipoActividad id del tipo de actividad
     * @return número con los registros actualizados.
     */
    @Modifying
    @Query(value = "UPDATE IaImputacionesProyectos ia SET ia.idTipoActividad = :idTipoActividad, ia.idEstadoImputacion = :idEstadoImputacion WHERE" +
            " ia.idImputacionProyecto = :idImputacionProyecto")
    Integer updateTipoActividad(@Param("idImputacionProyecto") Integer idImputacionProyecto,
                                @Param("idTipoActividad") Integer idTipoActividad,
                                @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Query para borrar las imputaciones
     * @param idImputacionProyecto lista de id de IaImputacionesProyectos
     * @return número con los registros borrados.
     */
    @Modifying
    @Query(value = "DELETE FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto NOT IN :idImputacionProyecto " +
            "AND ia.idPeriodoImputacion = :idPeriodoImputacion")
    Integer deleteImputaciones(@Param("idImputacionProyecto") List<Integer> idImputacionProyecto,
                               @Param("idPeriodoImputacion") Integer idPeriodoImputacion);


    /**Consultar el id de la imputacion de un empleado a un proyecto dentro de un rango de fechas de un estado determinado con las observaciones en vacaciones**/
    @Query(value = "SELECT ia.idImputacionProyecto FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion = :idPeriodoImputacion " +
            "AND ia.idProyecto >= :idProyecto AND ia.idTipoActividad <= :idTipoActividad AND ia.idEstadoImputacion = :idEstadoImputacion")
    Integer getIdImputacionProyecto(@Param("idPeriodoImputacion") int idPeriodoImputacion,
                                    @Param("idProyecto") int idProyecto,
                                    @Param("idTipoActividad") int idTipoActividad,
                                    @Param("idEstadoImputacion") int idEstadoImputacion);

    /**
     * Query para eliminar datos de la tabla de ia imputacion proyecto una vez se ha cancelado una solicitud ya validada
     * por RRHH **/
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM IaImputacionesProyectos ia WHERE ia.idImputacionProyecto = :idImputacionProyecto")
    void deleteIaImputacionProyectoByIdImputacionProyecto (@Param("idImputacionProyecto") Integer idImputacionProyecto);


    ////////////////// CONSULTA ESTADO DE PERIODOS  /////////////////////
    /**
     * Query para periodo y estado de validacion de los proyectos de un responsable técnico
     * @param idCiaValidador id del empleado validador
     * @param fechaInicio
     * @param  fechaFin
     * **/
    @Query(value="SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idCiaValidador = :idCiaValidador " +
            "AND ia.periodoImputacion.fechaInicio >= :fechaInicio AND ia.periodoImputacion.fechaFin <= :fechaFin")
    List<IaImputacionesProyectos> getStatusValidationProyects(@Param("idCiaValidador") Integer idCiaValidador,
                                                              @Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);

    /**Consulta para obtener los idProyectos de las imputaciones proyectos cdentro de un rango de fechas
     * agurpada por id de proyectos para que no se repitan **/
    @Query(value="SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idCiaValidador = :idCiaValidador " +
            "AND ia.periodoImputacion.fechaInicio >= :fechaInicio AND ia.periodoImputacion.fechaFin <= :fechaFin " +
            "GROUP BY ia.idProyecto")
    List<IaImputacionesProyectos> getStatusValidationProyectsGroup(@Param("idCiaValidador") Integer idCiaValidador,
                                                                   @Param("fechaInicio") Date fechaInicio,
                                                                   @Param("fechaFin") Date fechaFin);

    /** Consulta para obtener las fechas de los periodos de imputacion por validador y el id de proyecto**/
    @Query(value="SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idCiaValidador = :idCiaValidador " +
            "AND ia.periodoImputacion.fechaInicio >= :fechaInicio AND ia.periodoImputacion.fechaFin <= :fechaFin " +
            "AND ia.idProyecto = :idProyecto")
    List<IaImputacionesProyectos> getStatusValidationPeriodos(@Param("idCiaValidador") Integer idCiaValidador,
                                                              @Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin,
                                                              @Param("idProyecto") Integer idProyecto);


    /**
     * Consulta para obtener la imputación de un periodo para un determinado proyecto y tipo de actividad
     * @param idPeriodoImputacion el periodo de la imputación
     * @param idProyecto el id del proyecto
     * @param idTipoActividad el id del tipo de actividad
     * @return un objeto con el proyecto imputado
     */
    @Query("SELECT ia FROM IaImputacionesProyectos ia WHERE ia.idPeriodoImputacion = :idPeriodoImputacion AND " +
            "ia.idProyecto = :idProyecto AND ia.idTipoActividad = :idTipoActividad")
    IaImputacionesProyectos findIdPeriodoProyectoActividad(@Param("idPeriodoImputacion") Integer idPeriodoImputacion,
                                                           @Param("idProyecto") Integer idProyecto,
                                                           @Param("idTipoActividad") Integer idTipoActividad);

}
