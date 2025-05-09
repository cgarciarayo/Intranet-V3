package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface ApiSolicitudesVacacionesRepository extends JpaRepository<VcSolicitudesVacaciones, Integer> {
    @Query(value = "Select sv from VcSolicitudesVacaciones sv")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesAll(Pageable pageable);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaEmpleado = :idCiaEmpleado")
    List<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaEmpleado(@Param("idCiaEmpleado") int idCiaEmpleado);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idSolicitudVacaciones = :idSolicitudVacaciones")
    VcSolicitudesVacaciones getVcSolicitudesVacacionesByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") int idSolicitudVacaciones);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where FUNCTION('DATE', sv.fechaAlta) = :fechaAlta")
    List<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByFechaAlta(@Param("fechaAlta") Date fechaAlta);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    List<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaUsuarioAlta(@Param("idCiaUsuarioAlta") int idCiaUsuarioAlta);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where FUNCTION('DATE', sv.fechaModi) = :fechaModi")
    List<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByFechaModi(@Param("fechaModi") Date fechaModi);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaUsuarioModi = :idCiaUsuarioModi")
    List<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaUsuarioModi(@Param("idCiaUsuarioModi") int idCiaUsuarioModi);
}
