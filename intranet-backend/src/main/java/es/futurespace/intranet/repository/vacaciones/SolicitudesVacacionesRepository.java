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


}
