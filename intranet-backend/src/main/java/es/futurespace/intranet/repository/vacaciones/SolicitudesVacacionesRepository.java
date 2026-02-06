package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.utils.constants.VacacionesConstants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesVacacionesRepository extends JpaRepository<VcSolicitudesVacaciones, Integer> {

    @Query(value = """
            SELECT sv FROM VcSolicitudesVacaciones sv \
            WHERE(sv.idSolicitudVacaciones = :idSolicitudVacaciones)\
            """)
    VcSolicitudesVacaciones findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);
    @Query("""
            SELECT sv FROM\
             VcSolicitudesVacaciones sv \
            WHERE(sv.idCiaEmpleado = :idCiaEmpleado)\
            """)
    List<VcSolicitudesVacaciones> findSolicitudesByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT sv FROM VcSolicitudesVacaciones sv \
            WHERE(sv.idCiaEmpleado = :idCiaEmpleado)\
            """)
    VcSolicitudesVacaciones findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Modifying
    @Query(value = """
            UPDATE VcSolicitudesVacaciones sv SET sv.idCiaEmpleado = :idCiaEmpleado, sv.idEstadoVacaciones = :idEstadoVacaciones, \
            sv.descripcion= :descripcion,\
            sv.diasPasadoConsumidos= :diasPasadoConsumidos,\
            sv.diasPresenteConsumidos= :diasPresenteConsumidos\
             WHERE sv.idSolicitudVacaciones = :idSolicitudVacaciones\
            """)
    void updateVacationRequest(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                               @Param("idEstadoVacaciones") Integer idEstadoVacaciones, @Param("descripcion") String descripcion,
                               @Param("diasPasadoConsumidos") Integer diasPasadoConsumidos, @Param("diasPresenteConsumidos") Integer diasPresenteConsumidos);

    @Modifying
    @Query(value = """
            UPDATE VcSolicitudesVacaciones sv SET sv.correoCodError = :correoCodError\
             WHERE sv.idSolicitudVacaciones = :idSolicitudVacaciones\
            """)
    void updateVacationRequestCorreoCodError(@Param("correoCodError") Integer correoCodError, @Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query(value = """
            SELECT sv FROM VcSolicitudesVacaciones sv \
            WHERE sv.idCiaEmpleado = :idCiaEmpleado AND \
            sv.idSolicitudVacaciones IN (\
            SELECT pv.idSolicitudVacaciones FROM VcPeriodosVacaciones as pv \
            WHERE pv.fechaInicio >= :fechaInicio AND pv.fechaFin <= :fechaFin\
            )\
            """)
    List<VcSolicitudesVacaciones> findByIdCiaEmpleadoAndFechasPeriodo(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                      @Param("fechaInicio") java.sql.Date fechaInicio,
                                                                      @Param("fechaFin") java.sql.Date fechaFin);

    @Query(value = "SELECT sv FROM VcSolicitudesVacaciones sv WHERE sv.idEstadoVacaciones = "+ VacacionesConstants.PENDIENTE_PL +" AND sv.idCiaEmpleado <>:idCiaEmpleado AND sv.idSolicitudVacaciones " +
            "IN (SELECT DISTINCT vp.idSolicitudVacaciones FROM VcSolicitudesVacacionesProyecto vp WHERE( " +
            " vp.idProyecto IN(SELECT DISTINCT p.idProyecto FROM PrProyectos as p WHERE p.idCiaRT = :idCiaEmpleado) AND " +
            "vp.idEstadoVacaciones = "+ VacacionesConstants.PENDIENTE_PL +")" +
            " OR vp.idProyecto IN(SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = " +
            " :idCiaEmpleado AND pv.fechaFin IS NULL))")
    List<VcSolicitudesVacaciones> findSolicitudPendienteDeValidarPorPLByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*"SELECT sv FROM VcSolicitudesVacaciones sv WHERE sv.idEstadoVacaciones = 10 AND sv.idSolicitudVacaciones " +
            "IN (SELECT DISTINCT vp.idSolicitudVacaciones FROM VcSolicitudesVacacionesProyecto vp " +
            "WHERE(vp.idProyecto IN (SELECT DISTINCT p.idProyecto FROM PrProyectos  as p WHERE p.idCiaRT = :idCiaEmpleado)))*/
    @Query(value = """
            SELECT sv FROM VcSolicitudesVacaciones sv \
            WHERE sv.idCiaEmpleado = :idCiaEmpleado AND \
            sv.estadoVacaciones.estado = :estado AND \
            sv.idSolicitudVacaciones IN (\
            SELECT pv.idSolicitudVacaciones FROM VcPeriodosVacaciones as pv \
            WHERE pv.fechaInicio >= :fechaInicio AND pv.fechaFin <= :fechaFin\
            )\
            """)
    List<VcSolicitudesVacaciones> findByIdCiaEmpleadoAndFechasPeriodoAndEstado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                               @Param("fechaInicio") java.sql.Date fechaInicio,
                                                                               @Param("fechaFin") java.sql.Date fechaFin,
                                                                               @Param("estado") String estado);

    /**
     * Método para obtener las solicitudes de los miembros del equipo de trabajo del RT
     *
     * @param idCiaEmpleado idCia del RT/validador
     * @return la lista de solicitudes encontrada
     */
    @Query(value = "SELECT sv FROM VcSolicitudesVacaciones sv " +
            "WHERE sv.estadoVacaciones.idEstadoVacaciones IN("+ VacacionesConstants.PENDIENTE_PL+","+ VacacionesConstants.PENDIENTE_MANAGER+","+ VacacionesConstants.PENDIENTE_RRHH+","+ VacacionesConstants.VALIDADA+","+ VacacionesConstants.ESTADO_DISFRUTADA+","+ VacacionesConstants.DISFRUTADA_PENDIENTE_RRHH+") " +
            "AND sv.idSolicitudVacaciones " +
            "IN (SELECT DISTINCT vp.idSolicitudVacaciones FROM VcSolicitudesVacacionesProyecto vp WHERE " +
            " vp.idProyecto IN(SELECT DISTINCT p.idProyecto FROM PrProyectos as p WHERE p.idCiaRT = :idCiaEmpleado)" +
            " OR vp.idProyecto IN(SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = " +
            " :idCiaEmpleado AND pv.fechaFin IS NULL))")
    List<VcSolicitudesVacaciones> findSolicitudesByIdCiaRT(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para obtener, dado el idCia de un empleado (lo suyo es que sea un empleado con rol de manager), todas las
     * validaciones que tiene pendientes por validar como manager
     *
     * @param idCiaManager el idCia del empleado en cuestíón (con rol de manager)
     * @return una lista con las solicitudes pendientes de validar por este empelado
     */
    @Query(value = "SELECT vc FROM VcSolicitudesVacaciones as vc WHERE vc.idEstadoVacaciones = "+ VacacionesConstants.PENDIENTE_MANAGER+" AND " +
            "vc.empleado.idCiaManager = :idCiaManager")
    List<VcSolicitudesVacaciones> findSolicitudPendienteDeValidarPorManagerByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);

    /**
     * Query para obtener, dado el idCia de un empleado (lo suyo es que sea un empleado con rol de manager), todas las
     * solicitudes de los empleados de los que se es manager
     *
     * @param idCiaEmpleados Lista de idCias de los empleados de los que se es mánaer
     * @return una lista con las solicitudes pendientes de validar por este empelado
     */
    @Query(value = "SELECT vc FROM VcSolicitudesVacaciones as vc WHERE " +
            "vc.idCiaEmpleado IN (:idCiaEmpleados) AND vc.idEstadoVacaciones NOT IN ("+ VacacionesConstants.CANCELADA+","+ VacacionesConstants.RECHAZADA_RRHH+","+ VacacionesConstants.RECHAZADA_MANAGER+","+ VacacionesConstants.RECHAZADA_PL+")")
    List<VcSolicitudesVacaciones> findSolicitudesVacacionesByManager(@Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    /**
     * Query para obtener las solicitudes de vacaciones en un determinado estado
     * @return una lista con las solicitudes
     */
//    @Query(value = "SELECT vc FROM VcSolicitudesVacaciones as vc WHERE vc.idEstadoVacaciones=:idEstadoVacaciones AND (CAST(vc.idCiaEmpleado as string) LIKE %:filter% OR concat(vc.empleado.nombre,' ',vc.empleado.primerApellido,' ',vc.empleado.segundoApellido) LIKE %:filter% ) ORDER BY vc.idSolicitudVacaciones DESC")
    @Query(value = "SELECT vc FROM VcSolicitudesVacaciones as vc WHERE vc.idEstadoVacaciones=:idEstadoVacaciones AND concat(vc.empleado.nombre,' ',vc.empleado.primerApellido,' ',vc.empleado.segundoApellido) LIKE %:filter% ORDER BY vc.idSolicitudVacaciones DESC")
    Page<VcSolicitudesVacaciones> findSolicitudesByEstado(Pageable pageable, @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                                          @Param("filter") String filter);
    /**
     * Query para modificar el estado y descripción de una solicitud de vacaciones
     *
     * @param idSolicitudVacaciones el id de la solicitud a actualizar
     * @param idEstadoVacaciones    el nuevo estado que tiene que tener
     * @param descripcion           la nueva descripción
     */
    @Modifying
    @Query("""
            UPDATE VcSolicitudesVacaciones sv SET sv.idEstadoVacaciones = :idEstadoVacaciones, \
            sv.descripcion= :descripcion, sv.idCiaUsuarioModi = :idCiaUsuario\
             WHERE sv.idSolicitudVacaciones = :idSolicitudVacaciones\
            """)
    void updateVacationStateAndDescription(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
                                           @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                           @Param("descripcion") String descripcion,
                                           @Param("idCiaUsuario") Integer idCiaUsuario);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE VcSolicitudesVacaciones vc SET \
            vc.idEstadoVacaciones = :idEstadoVacaciones, \
            vc.idCiaUsuarioModi = :idCiaUsuarioModi, \
            vc.descripcion = :descripcion \
            WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones\
            """)
    void updateEstadoVacaciones(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
                                @Param("descripcion") String descripcion);


    /**
     * Método para encontrar las solicitudes con proyectos coincidentes con solicitud dada. Se buscan en función de
     * los proyectos en los que está asignado el empleado y se descartan las solicitudes ya disfrutadas, rechazadas o
     * canceladas
     *
     * @param idSolicitudVacaciones el id de la solicitud que se quiere comparar con el resto de solicitudes
     * @return las solicitudes no disfrutadas que tienen los mismos proyectos que la solicitud dada
     */
    @Query("SELECT DISTINCT vsv FROM VcSolicitudesVacaciones as vsv WHERE " +
            "(vsv.idSolicitudVacaciones <> :idSolicitudVacaciones) AND vsv.idSolicitudVacaciones IN (" +
            "SELECT DISTINCT vsp.idSolicitudVacaciones FROM VcSolicitudesVacacionesProyecto as vsp WHERE vsp.idProyecto " +
            "IN (SELECT DISTINCT vsp2.idProyecto FROM VcSolicitudesVacacionesProyecto as vsp2 WHERE " +
            "vsp2.idSolicitudVacaciones = :idSolicitudVacaciones) AND vsp.idProyecto IN (:idsProyectoRt)) " +
            "AND vsv.idEstadoVacaciones NOT IN ("+ VacacionesConstants.CANCELADA+","+ VacacionesConstants.RECHAZADA_RRHH+","+ VacacionesConstants.RECHAZADA_MANAGER+","+ VacacionesConstants.RECHAZADA_PL+","+ VacacionesConstants.ESTADO_DISFRUTADA+","+ VacacionesConstants.DISFRUTADA_PENDIENTE_RRHH+")")
    List<VcSolicitudesVacaciones> findSolicitudesWithSameProjects(
            @Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @Param("idsProyectoRt") List<Integer> idsProyectoRt);

    boolean existsByIdEstadoVacaciones(Integer estado);

    @Query("SELECT v.diasPresenteConsumidos " +
            "FROM VcSolicitudesVacaciones v " +
            "WHERE v.diasPresenteConsumidos IS NOT NULL " +
            "AND v.diasPresenteConsumidos > 0 " +
            "AND v.idEstadoVacaciones IN (10, 11, 12, 16, 18, 19)" +
            "AND v.fechaAlta BETWEEN :startOfYear AND :endOfYear " +
            "AND v.idCiaEmpleado = :idCiaEmpleado")
    List<Integer> findDiasPresenteConsumidosPorRango(
            @Param("startOfYear") Date startOfYear,
            @Param("endOfYear") Date endOfYear,
            @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT v.diasPasadoConsumidos " +
            "FROM VcSolicitudesVacaciones v " +
            "WHERE v.diasPasadoConsumidos IS NOT NULL " +
            "AND v.diasPasadoConsumidos > 0 " +
            "AND v.idEstadoVacaciones IN (10, 11, 12, 16, 18, 19)" +
            "AND v.fechaAlta BETWEEN :startOfYear AND :endOfYear " +
            "AND v.idCiaEmpleado = :idCiaEmpleado")
    List<Integer> findDiasPasadoConsumidosPorRango(
            @Param("startOfYear") Date startOfYear,
            @Param("endOfYear") Date endOfYear,
            @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT v.diasSobreEsfuerzoConsumidos " +
            "FROM VcSolicitudesVacaciones v " +
            "WHERE v.diasSobreEsfuerzoConsumidos IS NOT NULL " +
            "AND v.diasSobreEsfuerzoConsumidos > 0 " +
            "AND v.idEstadoVacaciones IN (10, 11, 12, 16, 18, 19)" +
            "AND v.fechaAlta BETWEEN :startOfYear AND :endOfYear " +
            "AND v.idCiaEmpleado = :idCiaEmpleado")
    List<Integer> findDiasSobreesfuerzoConsumidosPorRango(
            @Param("startOfYear") Date startOfYear,
            @Param("endOfYear") Date endOfYear,
            @Param("idCiaEmpleado") Integer idCiaEmpleado);
}
