package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesVacacionesProyectoRepository extends JpaRepository<VcSolicitudesVacacionesProyecto, Integer> {

    @Query(value = "select vp.solicitudVacaciones from VcSolicitudesVacacionesProyecto vp " +
            "where vp.solicitudVacaciones.fechaInicio >= :fechaInicio and  vp.solicitudVacaciones.fechaFin <= :fechaFin " +
            "and  vp.idProyecto in (:idsProyectos) and vp.solicitudVacaciones.idEstadoVacaciones in (:idsEstados)")
    List<VcSolicitudesVacaciones> getVacationByProjectID(@Param("fechaInicio") Date fechaInicio,
                                                         @Param("fechaFin") Date fechaFin,
                                                         @Param("idsProyectos") List<Integer> idsProyectos,
                                                         @Param("idsEstados") List<Long> idsEstados);

//    @Query(value = "DELETE FROM VcSolicitudesVacacionesProyecto vp WHERE vp.idSolicitudVacaciones = :idSolicitudVacaciones")
//    void deleteByIdVacationRequest(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Transactional
    @Modifying
    @Query(value = "UPDATE VcSolicitudesVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones")
    void updateStateByIdVacationRequest(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
                                        @Param("idEstadoVacaciones") Integer idEstadoVacaciones);
}


