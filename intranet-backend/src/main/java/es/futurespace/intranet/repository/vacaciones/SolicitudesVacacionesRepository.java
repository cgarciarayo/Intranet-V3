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

    @Query("SELECT vc FROM VcSolicitudesVacaciones vc " +
            "WHERE vc.idEstadoVacaciones IN (10, 11, 12, 16) " +
            "AND vc.empleado.idOficina = :idOficina AND (" +
            ":fechaInicio BETWEEN vc.fechaInicio AND vc.fechaFin OR" +
            ":fechaFin BETWEEN vc.fechaInicio AND vc.fechaFin)")
    List<VcSolicitudesVacaciones> findActiveVacationRequestByIdOfficeBetweenDates(@Param("idOficina") Integer idOficina,
                                                                                  @Param("fechaInicio") java.sql.Date fechaInicio,
                                                                                  @Param("fechaFin") java.sql.Date fechaFin);
}

