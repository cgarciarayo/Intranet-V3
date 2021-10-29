package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesVacacionesRepository extends JpaRepository<VcSolicitudesVacaciones, Integer> {

    @Query(value = "SELECT em FROM VcSolicitudesVacaciones em " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado)")
    List<VcSolicitudesVacaciones> findByIdCiaEmpleado(@Param("idCiaEmpleado")Integer idCiaEmpleado);

    @Query(value = "SELECT pa from VcSolicitudesVacaciones pa WHERE " +
            "pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin " +
            "AND pa.idCiaEmpleado IN (:idsCiaEmpleado)" +
            "AND pa.idEstadoVacaciones IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<VcSolicitudesVacaciones> findPeticionesByDateAndByEmployees(@Param("idsCiaEmpleado")List<Integer> idsCiaEmpleado, @Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);

    @Query(value = "SELECT pa from VcSolicitudesVacaciones pa WHERE " +
            "pa.fechaInicio >= :fechaInicio AND pa.fechaFin <= :fechaFin " +
            "AND pa.idEstadoVacaciones IN (:idsEstados) " +
            "ORDER BY pa.empleado.idCiaEmpleado, pa.fechaInicio")
    List<VcSolicitudesVacaciones> findAllPeticionesOfAllEmployeesByDate(@Param("fechaInicio") java.sql.Date fInicio, @Param("fechaFin") java.sql.Date fFin, @Param("idsEstados")List<Long> idsEstados);


    //VALIDACION
    @Query(value = "SELECT vc from VcSolicitudesVacaciones vc WHERE vc.idEstadoVacaciones = 10 " +
            "AND vc.idCiaEmpleado IN (SELECT eq.empleado.idEmpleado FROM PrEquiposTrabajo eq " +
            "WHERE eq.proyecto.idProyecto IN (SELECT pr.idProyecto FROM PrProyectos pr WHERE pr.idCiaRT = :idCiaPL)) " +
            "ORDER BY vc.fechaAlta desc, vc.fechaInicio")
    List<VcSolicitudesVacaciones> findSolicitudesPorPL(@Param("idCiaPL")Integer idCiaPL);


    @Query(value = "SELECT vc from VcSolicitudesVacaciones vc WHERE vc.idEstadoVacaciones IN (10,11,12,16,18) " +
            "ORDER BY vc.fechaAlta desc, vc.fechaInicio")
    List<VcSolicitudesVacaciones> findSolicitudesPorRRHH();

    @Modifying
    @Transactional
    @Query(value = "UPDATE VcSolicitudesVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones AND vc.idProyecto = :idProyecto")
    void updateEstadoSolicitudesProyecto(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
                                @Param("idProyecto") Integer idProyecto,
                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query(value = "SELECT vc.idEstadoVacaciones from VcSolicitudesVacacionesProyecto vc WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones ")
    List<Integer> findEstadosPorSolicitudes(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones);

    @Modifying
    @Transactional
    @Query(value = "UPDATE VcSolicitudesVacaciones vc SET " +
            "vc.descripcion = :descripcion, " +
            "vc.idEstadoVacaciones = :idEstadoVacaciones, " +
            "vc.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudesVacaciones")
    void updateEstadoVacaciones(@Param("idSolicitudesVacaciones") Integer idSolicitudesVacaciones,
                                @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
                                @Param("descripcion") String descripcion);

    @Query("SELECT vc FROM VcSolicitudesVacaciones vc " +
            "WHERE vc.idEstadoVacaciones IN (10,11,12,19) " +
            "AND vc.fechaInicio <= :fechaLimite")
    List<VcSolicitudesVacaciones> findPendingVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("SELECT vc FROM VcSolicitudesVacaciones vc " +
            "WHERE vc.idEstadoVacaciones IN (10,11,12) " +
            "AND vc.idCiaEmpleado = :idCiaEmpleado")
    List<VcSolicitudesVacaciones> findPendingVacationRequestOfEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT vc FROM VcSolicitudesVacaciones vc " +
            "WHERE vc.idEstadoVacaciones = 16 " +
            "AND vc.fechaFin < :fechaLimite")
    List<VcSolicitudesVacaciones> findValidatedVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);
}

