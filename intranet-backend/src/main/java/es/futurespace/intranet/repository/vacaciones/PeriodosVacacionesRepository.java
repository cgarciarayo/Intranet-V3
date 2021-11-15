package es.futurespace.intranet.repository.vacaciones;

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

    @Query(value = "SELECT em FROM VcPeriodosVacaciones em " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado)")
    List<VcPeriodosVacaciones> findByIdCiaEmpleado(@Param("idCiaEmpleado")Integer idCiaEmpleado);

    @Query(value = "SELECT pa from VcPeriodosVacaciones pa WHERE " +
            "pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin " +
            "AND pa.idCiaEmpleado IN (:idsCiaEmpleado)" +
            "AND pa.idEstadoVacaciones IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<VcPeriodosVacaciones> findPeticionesByDateAndByEmployees(@Param("idsCiaEmpleado")List<Integer> idsCiaEmpleado, @Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);

    @Query(value = "SELECT pa from VcPeriodosVacaciones pa WHERE " +
            "pa.fechaInicio >= :fechaInicio AND pa.fechaFin <= :fechaFin " +
            "AND pa.idEstadoVacaciones IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<VcPeriodosVacaciones> findAllPeticionesOfAllEmployeesByDate(@Param("fechaInicio") java.sql.Date fInicio, @Param("fechaFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);


    //VALIDACION
    @Query(value = "SELECT vc FROM VcPeriodosVacaciones AS vc " +
            "WHERE vc.idSolicitudVacaciones IN( " +
                "SELECT vcp.idSolicitudVacaciones FROM VcPeriodosVacacionesProyecto AS vcp " +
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


    @Query(value = "SELECT vc from VcPeriodosVacaciones vc WHERE vc.idEstadoVacaciones IN (10,11,12,16,18) " +
            "ORDER BY vc.fechaAlta desc, vc.fechaInicio")
    List<VcPeriodosVacaciones> findSolicitudesPorRRHH();

    @Modifying
    @Transactional
    @Query(value = "UPDATE VcPeriodosVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones AND vc.idProyecto = :idProyecto")
    void updateEstadoSolicitudesProyecto(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
                                @Param("idProyecto") Integer idProyecto,
                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query(value = "SELECT vc.idEstadoVacaciones from VcPeriodosVacacionesProyecto vc WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones ")
    List<Integer> findEstadosPorSolicitudes(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones);

    @Modifying
    @Transactional
    @Query(value = "UPDATE VcPeriodosVacaciones vc SET " +
            "vc.descripcion = :descripcion, " +
            "vc.idEstadoVacaciones = :idEstadoVacaciones, " +
            "vc.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones")
    void updateEstadoVacaciones(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
                                @Param("descripcion") String descripcion);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc " +
            "WHERE vc.idEstadoVacaciones IN (10,11,12,19) " +
            "AND vc.fechaInicio <= :fechaLimite")
    List<VcPeriodosVacaciones> findPendingVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc " +
            "WHERE vc.idEstadoVacaciones IN (10,11,12) " +
            "AND vc.idCiaEmpleado = :idCiaEmpleado")
    List<VcPeriodosVacaciones> findPendingVacationRequestOfEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc " +
            "WHERE vc.idEstadoVacaciones = 16 " +
            "AND vc.fechaFin < :fechaLimite")
    List<VcPeriodosVacaciones> findValidatedVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc " +
            "WHERE vc.idEstadoVacaciones = :idEstadoVacaciones")
    List<VcPeriodosVacaciones> findByIdEstadoVacaciones(@Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query(value = "SELECT vc from VcPeriodosVacaciones vc WHERE vc.idEstadoVacaciones IN (10,11) " +
            "ORDER BY vc.fechaAlta desc, vc.fechaInicio")
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarPLManager();
}

