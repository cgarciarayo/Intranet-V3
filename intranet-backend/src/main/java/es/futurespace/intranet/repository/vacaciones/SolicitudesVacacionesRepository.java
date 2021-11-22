package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SolicitudesVacacionesRepository extends JpaRepository<VcSolicitudesVacaciones, Integer> {

    @Query(value = "SELECT sv FROM VcSolicitudesVacaciones sv " +
            "WHERE(sv.idSolicitudVacaciones = :idSolicitudVacaciones)")
    VcSolicitudesVacaciones findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones")Integer idSolicitudVacaciones);

    @Query(value = "SELECT sv FROM VcSolicitudesVacaciones sv " +
            "WHERE(sv.idEstadoVacaciones = :idEstadoVacaciones)")
    List<VcSolicitudesVacaciones> findByIdEstadoVacaciones(@Param("idEstadoVacaciones")Integer idEstadoVacaciones);

    @Query(value = "SELECT sv FROM VcSolicitudesVacaciones sv " +
            "WHERE(sv.idCiaEmpleado = :idCiaEmpleado)")
    VcSolicitudesVacaciones findByIdCiaEmpleado(@Param("idCiaEmpleado")Integer idCiaEmpleado);

    /**
     * Query para obtener, dado el idCia de un empleado (lo suyo es que sea un empleado con rol de manager), todas las
     * validaciones que tiene pendientes por validar como manager
     * @param idCiaManager el idCia del empleado en cuestíón (con rol de manager)
     * @return una lista con las solicitudes pendientes de validar por este empelado
     */
    @Query(value = "SELECT vc FROM VcSolicitudesVacaciones as vc WHERE vc.idEstadoVacaciones = 11 AND " +
            "vc.empleado.idCiaManager = :idCiaManager")
    List<VcSolicitudesVacaciones> findSolicitudPendienteDeValidarPorManagerByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);

}
