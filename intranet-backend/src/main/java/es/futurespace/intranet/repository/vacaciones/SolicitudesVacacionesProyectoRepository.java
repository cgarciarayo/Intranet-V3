package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesVacacionesProyectoRepository extends JpaRepository<VcSolicitudesVacacionesProyecto, Integer> {
    @Transactional
    @Modifying
    @Query(value = "UPDATE VcSolicitudesVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones")
    void updateStateByIdVacationRequest(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
                                        @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM EmEmpleados e " +
            "WHERE e.idCiaEmpleado IN (" +
                "SELECT p.idCiaRT FROM PrProyectos p " +
                "WHERE p.idProyecto IN (" +
                    "SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp " +
                    "WHERE vcp.idSolicitudVacaciones = :idSolicitudVacaciones " +
                    "AND vcp.solicitudVacaciones.estadoVacaciones.idEstadoVacaciones = 10) " +
                "GROUP BY (p.idCiaRT))")
    List<EmEmpleados> getPLsByVacationId(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query("SELECT p FROM PrProyectos p " +
            "WHERE p.idProyecto IN (" +
                "SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp " +
                "WHERE vcp.idSolicitudVacaciones = :idSolicitudVacaciones )")
    List<PrProyectos> getProjectsByVacationId(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);
}


