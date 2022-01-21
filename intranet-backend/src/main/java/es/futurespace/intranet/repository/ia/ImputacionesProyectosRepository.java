package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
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

}
