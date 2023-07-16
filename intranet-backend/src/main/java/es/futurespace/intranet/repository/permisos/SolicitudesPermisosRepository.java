package es.futurespace.intranet.repository.permisos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import io.swagger.models.auth.In;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
@Repository
@Transactional
public interface SolicitudesPermisosRepository extends JpaRepository<PmSolicitudPermiso,Integer> {

    /**
     * Método que comprueba si existe algun permiso con ese tipo de permiso
     * @param id id del tipo de permiso buscado
     * @return devuelve un boolean confirmando si existe o no
     */
    boolean existsByIdTipoPermiso(Integer id);

    /**
     * Método que obtiene todas las solicitudes de un empleado ordenador por fecha de solicitud
     * @param idCiaEmpleado id del empleado
     * @return lista de solicitudes de permisos
     */
    @Query(value = "SELECT s from PmSolicitudPermiso s WHERE s.idCiaEmpleado = :idCiaEmpleado ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);


    /**
     * Query para obtener la solicitud pendiente de un empleado con un determinado manager
     * @param idCiaManager
     * @return
     */
    @Query(value ="SELECT s from PmSolicitudPermiso as s WHERE s.idEstado=1 AND " +
            "s.empleado.idCiaManager = :idCiaManager")
    List<PmSolicitudPermiso> getPermisosPendientesDeValidarPorManagerByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);
    /**
     * Query para obtener la solicitud pendiente de un empleado con un determinado RRHH
     * @return
     */
    @Query(value="SELECT s from PmSolicitudPermiso as s WHERE s.idEstado=3  ")
    List<PmSolicitudPermiso> getPermisosPendientesDeValidarByIdRRHH();

    PmSolicitudPermiso findByIdSolicitudPermiso(Integer idSolicitudPermiso);
    @Modifying
    @Transactional
    @Query(value = "UPDATE PmSolicitudPermiso s SET s.idEstado=:idEstado, s.motivo =:motivo WHERE s.idSolicitudPermiso=:idSolicitudPermiso")
    void updateSolicitudPermisoState(@Param("idSolicitudPermiso") Integer idSolicitudPermiso,@Param("idEstado") Integer idEstado,@Param("motivo") String motivo);

    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdEstado(Integer idEstado);

    @Query(value="SELECT s FROM PmSolicitudPermiso AS s WHERE s.idCiaEmpleado = :idCiaEmpleado AND YEAR(s.fechaSolicitud) = :year AND s.idEstado=6")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoAndYear(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("year") Integer year);

    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idCiaEmpleado= :idCiaEmpleado AND s.idEstado=6")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoAprobada(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Modifying
    @Transactional
    @Query(value = "UPDATE  PmSolicitudPermiso s SET s.justificante=null  WHERE s.idSolicitudPermiso=:idSolicitudPermiso")
    void updateJustificanteNull(@Param("idSolicitudPermiso") Integer idSolicitudPermiso);

    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE YEAR(s.fechaSolicitud) = :year AND s.idEstado=6 ")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByYearAprobado(@Param("year") Integer year);

}
