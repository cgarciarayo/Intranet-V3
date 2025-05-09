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
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaEmpleado(@Param("idCiaEmpleado") int idCiaEmpleado, Pageable pageable);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idSolicitudVacaciones = :idSolicitudVacaciones")
    VcSolicitudesVacaciones getVcSolicitudesVacacionesByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") int idSolicitudVacaciones);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where FUNCTION('DATE', sv.fechaAlta) = :fechaAlta")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByFechaAlta(@Param("fechaAlta") Date fechaAlta, Pageable pageable);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaUsuarioAlta(@Param("idCiaUsuarioAlta") int idCiaUsuarioAlta, Pageable pageable);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where FUNCTION('DATE', sv.fechaModi) = :fechaModi")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByFechaModi(@Param("fechaModi") Date fechaModi, Pageable pageable);

    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaUsuarioModi = :idCiaUsuarioModi")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaUsuarioModi(@Param("idCiaUsuarioModi") int idCiaUsuarioModi, Pageable pageable);

    @Query(value = "Select em.idCiaEmpleado from EmEmpleados em")
    List<Integer> getIdsEmpleados();

    @Query(value = "Select sv.idSolicitudVacaciones from VcSolicitudesVacaciones sv")
    List<Integer> getIdsSolicitudesVacaciones();

    @Query(value = "Select ev.idEstadoVacaciones from CtEstadosVacaciones ev")
    List<Integer> getIdsEstadoVacaciones();
}
