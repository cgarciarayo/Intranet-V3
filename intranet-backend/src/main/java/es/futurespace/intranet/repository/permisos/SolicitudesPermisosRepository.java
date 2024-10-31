package es.futurespace.intranet.repository.permisos;

import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

/**
 * REPOSITORIO DE PmSolicitudPermiso
 */
@Repository
@Transactional
public interface SolicitudesPermisosRepository extends JpaRepository<PmSolicitudPermiso, Integer> {

    /**
     * Método que comprueba si existe algún permiso con ese tipo de permiso
     *
     * @param id Identificador del tipo de permiso buscado
     * @return devuelve un boolean confirmando si existe o no
     */
    boolean existsByIdTipoPermiso(Integer id);

    /**
     * Método que obtiene todas las solicitudes de un empleado ordenador por fecha de solicitud
     *
     * @param idCiaEmpleado id del empleado
     * @return lista de solicitudes de permisos
     */
    @Query(value = "SELECT s from PmSolicitudPermiso s WHERE s.idCiaEmpleado = :idCiaEmpleado ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT s from PmSolicitudPermiso s WHERE s.idCiaEmpleado = :idCiaEmpleado AND s.idEstado=6")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoAprobado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para obtener la solicitud pendiente de un empleado con un determinado manager
     *
     * @param idCiaManager Identificador del mánager
     * @return Lista de solicitudes
     */
    @Query(value = """
            SELECT s from PmSolicitudPermiso as s WHERE s.idEstado=1 AND \
            s.empleado.idCiaManager = :idCiaManager\
            """)
    List<PmSolicitudPermiso> getPermisosPendientesDeValidarPorManagerByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);


    /**
     * Método para obtener el permiso según su id
     *
     * @param idSolicitudPermiso Identificador de la solicitud
     * @return Solicitud
     */
    PmSolicitudPermiso findByIdSolicitudPermiso(Integer idSolicitudPermiso);


    /***
     * Método para actualizar el estado de una solicitud
     * @param idSolicitudPermiso Identificador de la solicitud
     * @param idEstado Estado que se quiere poner
     * @param motivo Motivo
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE PmSolicitudPermiso s SET s.idEstado=:idEstado, s.motivo =:motivo WHERE s.idSolicitudPermiso=:idSolicitudPermiso")
    void updateSolicitudPermisoState(@Param("idSolicitudPermiso") Integer idSolicitudPermiso, @Param("idEstado") Integer idEstado, @Param("motivo") String motivo);


    /**
     * Método para obtener una lista de solicitudes según su estado
     *
     * @param idEstado Identificador del estado
     * @return Lista de solicitudes
     */
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdEstado(Integer idEstado);

    /**
     * Método para obtener las solicitudes según el identificador del empleado, con estado APROBADA
     *
     * @return Lista de permisos
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idEstado=:idEstado OR s.idEstado=:idEstado2 ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdEstados(Integer idEstado, Integer idEstado2);

    /**
     * Método para actualizar el justificante a null
     *
     * @param idSolicitudPermiso Identificador de la solicitud
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE  PmSolicitudPermiso s SET s.justificante=null  WHERE s.idSolicitudPermiso=:idSolicitudPermiso")
    void updateJustificanteNull(@Param("idSolicitudPermiso") Integer idSolicitudPermiso);


    /**
     * Método para obtener los permisos según su año
     *
     * @param year Año de busqueda
     * @return Lista de solicitudes
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE YEAR(s.fechaSolicitud) = :year AND s.idEstado=6 ")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByYearAprobado(@Param("year") Integer year);


    /**
     * Método para obtener las solicitudes según el identificador del empleado, con estado APROBADA
     *
     * @param idCiaEmpleado Identificador del empleado
     * @return Lista de permisos
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idCiaEmpleado= :idCiaEmpleado AND s.idEstado=6")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoAprobada(@Param("idCiaEmpleado") Integer idCiaEmpleado);


    /**
     * Método para obtener una lista de solicitudes de un empleado y año concreto, con el estado APROBADA
     *
     * @param idCiaEmpleado Identificador del empleado
     * @param year          Año
     * @return Lista de solicitudes
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idCiaEmpleado = :idCiaEmpleado AND YEAR(s.fechaSolicitud) = :year AND s.idEstado=6  ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoAndYear(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("year") Integer year);

    /**
     * Método para obtener una lista de solicitudes de un año concreto y un tipo de permiso, con el estado APROBADA
     * @param year
     * @param idTipoPermiso
     * @return
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE YEAR(s.fechaSolicitud) = :year AND s.idTipoPermiso = :idTipoPermiso AND s.idEstado=6  ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByYearAndTipoAprobado(int year, int idTipoPermiso);

    /**
     * Método para obtener una lista de solicitudes de un empleado concreto y un tipo de permiso, con el estado APROBADA
     * @param idCiaEmpleado
     * @param idTipoPermiso
     * @return
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idCiaEmpleado = :idCiaEmpleado AND s.idTipoPermiso = :idTipoPermiso AND s.idEstado=6  ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoAndTipoAprobado(int idCiaEmpleado, int idTipoPermiso);

    /**
     * Método para obtener una lista de solicitudes un tipo de permiso, con el estado APROBADA
     * @param idTipoPermiso
     * @return
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idTipoPermiso = :idTipoPermiso AND s.idEstado=6  ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByTipoAprobado(int idTipoPermiso);

    /**
     * Método para obtener una lista de solicitudes de empleado, un año concreto y un tipo de permiso, con el estado APROBADA
     * @param idCiaEmpleado
     * @param year
     * @param idTipoPermiso
     * @return
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE s.idCiaEmpleado = :idCiaEmpleado AND YEAR(s.fechaSolicitud) = :year AND s.idTipoPermiso = :idTipoPermiso AND s.idEstado=6  ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getPmSolicitudPermisoByIdCiaEmpleadoYearAndTipo(int idCiaEmpleado, int year, int idTipoPermiso);
    /**
     * Método para obtener una lista de solicitudes, con el estado APROBADA
     *
     * @return Lista de solicitudes
     */
    @Query(value = "SELECT s FROM PmSolicitudPermiso AS s WHERE  s.idEstado=6 ORDER BY s.fechaSolicitud DESC")
    List<PmSolicitudPermiso> getAllFilteredTotal();

}
