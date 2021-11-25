package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface PeriodosVacacionesRepository extends JpaRepository<VcPeriodosVacaciones, Integer> {

    @Query(value = "SELECT em.idPeriodoVacaciones, em.idSolicitudVacaciones, em.idCiaEmpleado, em.fechaInicio, em.fechaFin, em.fechaAlta," +
            "em.idCiaUsuarioAlta, em.fechaModi, em.idCiaUsuarioModi, sv.descripcion, sv.idEstadoVacaciones FROM" +
            " VC_PERIODOS_VACACIONES em INNER JOIN VC_SOLICITUDES_VACACIONES sv ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado)", nativeQuery = true)
    List<VcPeriodosVacaciones> findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT pa from VcPeriodosVacaciones pa JOIN VcSolicitudesVacaciones sv WHERE " +
            "pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin " +
            "AND pa.idCiaEmpleado IN (:idsCiaEmpleado)" +
            "AND sv.idEstadoVacaciones IN (:idsEstados) " +
            "ORDER BY pa.idCiaEmpleado, pa.fechaInicio")
    List<VcPeriodosVacaciones> findPeticionesByDateAndByEmployees(@Param("idsCiaEmpleado")List<Integer> idsCiaEmpleado, @Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);

    @Query(value = "SELECT pa from VcPeriodosVacaciones pa JOIN VcSolicitudesVacaciones sv WHERE " +
            "pa.fechaInicio >= :fechaInicio AND pa.fechaFin <= :fechaFin " +
            "AND sv.idEstadoVacaciones IN (:idsEstados) " +
            "ORDER BY pa.idCiaEmpleado, pa.fechaInicio")
    List<VcPeriodosVacaciones> findAllPeticionesOfAllEmployeesByDate(@Param("fechaInicio") java.sql.Date fInicio, @Param("fechaFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);


    //VALIDACION
    @Query(value = "SELECT vc FROM VcPeriodosVacaciones AS vc " +
            "WHERE vc.idPeriodoVacaciones IN( " +
                "SELECT vcp.idPeriodoVacaciones FROM VcPeriodosVacacionesProyecto AS vcp " +
                "WHERE vcp.idProyecto IN( " +
                    "SELECT p.idProyecto FROM PrProyectos as p " +
                    "JOIN EmEmpleados as e " +
                    "ON e.idCiaEmpleado = p.idCiaRT " +
                    "WHERE e.idCiaEmpleado = :idCiaEmpleado " +
                ") " +
                "AND vcp.idProyecto = :idProyecto " +
                "AND vcp.idEstadoVacaciones = 10)")
    List<VcPeriodosVacaciones> findSolicitudesPorPL(@Param("idCiaEmpleado")Integer idCiaEmpleado,
                                                       @Param("idProyecto")Integer idProyecto);


    @Query(value = "SELECT vc from VcPeriodosVacaciones vc JOIN VcSolicitudesVacaciones  sv WHERE sv.idEstadoVacaciones IN (10,11,12,16,18) " +
            "ORDER BY vc.fechaAlta desc, vc.fechaInicio")
    List<VcPeriodosVacaciones> findSolicitudesPorRRHH();

//    @Modifying
//    @Transactional
//    @Query(value = "UPDATE VcPeriodosVacaciones vc SET " +
//            "vc.idCiaUsuarioModi = :idCiaUsuarioModi " +
//            "WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones")
//    void updateEstadoVacaciones(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
//                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
//                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
//                                @Param("descripcion") String descripcion);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc JOIN VcSolicitudesVacaciones sv " +
            "WHERE sv.idEstadoVacaciones IN (10,11,12,19) " +
            "AND vc.fechaInicio <= :fechaLimite")
    List<VcPeriodosVacaciones> findPendingVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc JOIN VcSolicitudesVacaciones sv " +
            "WHERE sv.idEstadoVacaciones IN (10,11,12) " +
            "AND vc.idCiaEmpleado = :idCiaEmpleado")
    List<VcPeriodosVacaciones> findPendingVacationRequestOfEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc JOIN VcSolicitudesVacaciones sv " +
            "WHERE sv.idEstadoVacaciones = 16 " +
            "AND vc.fechaFin < :fechaLimite")
    List<VcPeriodosVacaciones> findValidatedVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc  " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones")
    List<VcPeriodosVacaciones> findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc  " +
            "WHERE vc.idPeriodoVacaciones = :idPeriodoVacaciones")
    VcPeriodosVacaciones findByIdPeriodoVacaciones(@Param("idPeriodoVacaciones") Integer idPeriodoVacaciones);

    @Query(value = "SELECT vc.*,sv.* from VC_PERIODOS_VACACIONES vc INNER JOIN VC_SOLICITUDES_VACACIONES sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones IN (10,11)", nativeQuery = true)
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarPLManager();

    @Query(value = "SELECT vc.*,sv.* from VC_PERIODOS_VACACIONES vc INNER JOIN VC_SOLICITUDES_VACACIONES sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones IN (12,19)", nativeQuery = true)
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarRRHH();

    @Query(value = "SELECT vc.*,sv.* from VC_PERIODOS_VACACIONES vc INNER JOIN VC_SOLICITUDES_VACACIONES sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones = :idEstadoVacaciones", nativeQuery = true)
    List<VcPeriodosVacaciones> findByIdEstadoVacaciones(@Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query(value = "SELECT pv FROM VcPeriodosVacaciones pv " +
                    "WHERE pv.fechaInicio >= :fechaInicio " +
                    "AND pv.fechaFin <= :fechaFin " +
                    "AND pv.idCiaEmpleado = :idCiaEmpleado " +
                    "AND pv.idSolicitudVacaciones = :idSolicitudVacaciones")
    List<VcPeriodosVacaciones> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(@Param("idCiaEmpleado")Integer idCiaEmpleado,
                                                                            @Param("fechaInicio")java.sql.Date fechaInicio,
                                                                            @Param("fechaFin")java.sql.Date fechaFin,
                                                                            @Param("idSolicitudVacaciones")Integer idSolicitudVacaciones);
    /**
     * Query para obtener los periodos dado un determinado id de solicitud
     * @param idSolicitudVacaciones el id de la solicitud en cuestión
     * @return la lista de periodos
     */
    @Query(value = "SELECT vc from VcPeriodosVacaciones as vc WHERE vc.idSolicitudVacaciones=:idSolicitudVacaciones")
    List<VcPeriodosVacaciones> findByIdSolicitud(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);
}

