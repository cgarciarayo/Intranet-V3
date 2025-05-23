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

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesAll(Pageable pageable);

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaEmpleado
    @param idCiaEmpleado
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaEmpleado = :idCiaEmpleado")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaEmpleado(@Param("idCiaEmpleado") int idCiaEmpleado, Pageable pageable);

    /*
    Busca un registro de la tabla VC_SOLICITUDES_VACACIONES por su id
    @param idSolicitudVacaciones
    @return: El registro pedido
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idSolicitudVacaciones = :idSolicitudVacaciones")
    VcSolicitudesVacaciones getVcSolicitudesVacacionesByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") int idSolicitudVacaciones);

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una fechaAlta
    @param fechaAlta
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where FUNCTION('DATE', sv.fechaAlta) = :fechaAlta")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByFechaAlta(@Param("fechaAlta") Date fechaAlta, Pageable pageable);

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaUsuarioAlta
    @param idCiaUsuarioAlta
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaUsuarioAlta = :idCiaUsuarioAlta")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaUsuarioAlta(@Param("idCiaUsuarioAlta") int idCiaUsuarioAlta, Pageable pageable);

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con una fechaModi
    @param fechaModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where FUNCTION('DATE', sv.fechaModi) = :fechaModi")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByFechaModi(@Param("fechaModi") Date fechaModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaUsuarioModi
    @param idCiaUsuarioModi
    @param pageable: Para paginar el resultado
    @return: Lista paginada con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaUsuarioModi = :idCiaUsuarioModi")
    Page<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaUsuarioModi(@Param("idCiaUsuarioModi") int idCiaUsuarioModi, Pageable pageable);

    /*
    Busca todos los registros de la tabla VC_SOLICITUDES_VACACIONES con un idCiaEmpleado y fechaModi
    @param idCiaEmpleado
    @param fechaModi
    @return: Lista con los registros
    */
    @Query(value = "Select sv from VcSolicitudesVacaciones sv where sv.idCiaEmpleado = :idCiaEmpleado and " +
            "FUNCTION('DATE', sv.fechaModi) = :fechaModi")
    List<VcSolicitudesVacaciones> getVcSolicitudesVacacionesByIdCiaEmpleadoAndFechaModi(int idCiaEmpleado,
                                                                                        Date fechaModi);

    /*
    Busca todos los ids de empleados de la tabla EM_EMPLEADOS
    @return: Lista con los ids de los empleados
    */
    @Query(value = "Select em.idCiaEmpleado from EmEmpleados em")
    List<Integer> getIdsEmpleados();

    /*
    Busca todos los ids de las solicitudes de vacaciones de la tabla VC_SOLICITUDES_VACACIONES
    @return: Lista con los ids de las solicitudes de las vacaciones
    */
    @Query(value = "Select sv.idSolicitudVacaciones from VcSolicitudesVacaciones sv")
    List<Integer> getIdsSolicitudesVacaciones();

    /*
    Busca todos los ids de los estados vacaciones de la tabla CT_ESTADOS_VACACIONES
    @return: Lista con los ids de los estados vacaciones
    */
    @Query(value = "Select ev.idEstadoVacaciones from CtEstadosVacaciones ev")
    List<Integer> getIdsEstadoVacaciones();
}
