package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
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
public interface SolicitudesVacacionesProyectoRepository extends JpaRepository<VcSolicitudesVacacionesProyecto, Integer>{
    @Query(value = "SELECT vc.solicitudVacaciones FROM VcSolicitudesVacacionesProyecto vc WHERE " +
            "vc.idProyecto in (:idsProyectos) AND vc.idEstadoVacaciones in (:idsEstados)")
    List<VcSolicitudesVacaciones> getVacationByProjectID(@Param("idsProyectos") List<Integer> idsProyectos,
                                                                    @Param("idsEstados") List<Long> idsEstados);

    @Transactional
    @Modifying
    @Query(value = "UPDATE VcSolicitudesVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones " +
            "WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones")
    void updateStateByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
                                       @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Transactional
    @Modifying
    @Query(value = "UPDATE VcSolicitudesVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones," +
            " vc.idCiaUsuarioModi = :idCiaUserModi " +
            " WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones AND vc.idProyecto IN (:idProyectos)")
    void updateStateByIdSolicitudVacacionesAndIdProyectos(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
                                                          @Param("idProyectos") List<Integer> idProyectos,
                                                          @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                                          @Param("idCiaUserModi") Integer idCiaUserModi);

    @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM EmEmpleados e " +
            "WHERE e.idCiaEmpleado IN (" +
            "SELECT p.idCiaRT FROM PrProyectos p " +
            "WHERE p.idProyecto IN (" +
            "SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp " +
            "WHERE vcp.idSolicitudVacaciones = :idSolicitudVacaciones " +
            "AND vcp.idEstadoVacaciones = 10) " +
            "GROUP BY (p.idCiaRT))")
    List<EmEmpleados> getPLsByVacationId(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query("SELECT p FROM PrProyectos p " +
            "WHERE p.idProyecto IN (" +
            "SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp " +
            "WHERE vcp.idSolicitudVacaciones = :idSolicitudVacaciones )")
    List<PrProyectos> getProjectsByVacationId(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query( "SELECT vcp FROM VcSolicitudesVacacionesProyecto AS vcp " +
            "WHERE vcp.idProyecto IN(" +
            "SELECT p.idProyecto FROM PrProyectos as p " +
            "JOIN EmEmpleados as e " +
            "ON e.idCiaEmpleado = p.idCiaRT " +
            "WHERE e.idCiaEmpleado = :idCiaEmpleado)" +
            "AND vcp.idEstadoVacaciones = 10")
    List<VcSolicitudesVacacionesProyecto> getProjects2ValidateByIdPL(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query( "SELECT vcp FROM VcSolicitudesVacacionesProyecto AS vcp " +
            "WHERE vcp.idProyecto IN(" +
            "SELECT p.idProyecto FROM PrProyectos as p " +
            "JOIN EmEmpleados as e " +
            "ON e.idCiaEmpleado = p.idCiaRT " +
            "WHERE e.idCiaEmpleado = :idCiaEmpleado)" +
            "AND vcp.idEstadoVacaciones = 10" +
            "AND vcp.idProyecto = :idProyecto")
    List<VcSolicitudesVacacionesProyecto> getProjects2ValidateByIdPLAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado
            , @Param("idProyecto") Integer idProyecto);

    @Query( "SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto AS vcp " +
            "WHERE vcp.idProyecto IN(" +
            "SELECT p.idProyecto FROM PrProyectos as p " +
            "JOIN EmEmpleados as e " +
            "ON e.idCiaEmpleado = p.idCiaRT " +
            "WHERE e.idCiaEmpleado = :idCiaEmpleado) " +
            "GROUP BY vcp.idProyecto ")
    List<Integer> getIdProject2ValidateByIdPL(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para obtener los VcSolicitudesVacacionesProyecto dado un determinado id de solicitud
     * @param idSolicitudVacaciones el id de la solicitud en cuestión
     * @return la lista de periodos
     */
    @Query(value = "SELECT vc from VcSolicitudesVacacionesProyecto as vc WHERE vc.idSolicitudVacaciones=:idSolicitudVacaciones")
    List<VcSolicitudesVacacionesProyecto> findByIdSolicitud(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    /**
     * Query para obtener los estados de los VcSolicitudesVacacionesProyecto dado un determinado id de solicitud
     * @param idSolicitudVacaciones el id de la solicitud en cuestión
     * @return la lista de periodos
     */
    @Query(value = "SELECT vc.idEstadoVacaciones from VcSolicitudesVacacionesProyecto as vc WHERE vc.idSolicitudVacaciones=:idSolicitudVacaciones")
    List<Integer> findIdEstadosByIdSolicitud(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    /**
     * Query para encontrar los proyectos coincidentes para 2 solicitudes de vacaciones
     * @param idSolicitudVacaciones1 el id de la solicitud 1
     * @param idSolicitudVacaciones2 el id de la solicitud 2
     * @return los códigos de los proyectos que hay en común en las 2 solicitudes
     */
    @Query("SELECT DISTINCT vsp.idProyecto FROM VcSolicitudesVacacionesProyecto as vsp WHERE " +
            "vsp.idSolicitudVacaciones = :idSolicitudVacaciones1 AND (vsp.idProyecto IN (" +
            "SELECT DISTINCT vsp2.idProyecto FROM VcSolicitudesVacacionesProyecto as vsp2 WHERE " +
            "vsp2.idSolicitudVacaciones = :idSolicitudVacaciones2))")
    List<Integer> findIdProyectosComunEntre2Solicitudes(@Param("idSolicitudVacaciones1") Integer idSolicitudVacaciones1,
                                                        @Param("idSolicitudVacaciones2") Integer idSolicitudVacaciones2);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN (SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp WHERE (vcp.idSolicitudVacaciones = :idSolicitudVacaciones AND vcp.idEstadoVacaciones = :idEstadoVacaciones))")
    List<PrProyectos> getProyectosByIdSolicitudAndIdEstado(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones, @Param("idEstadoVacaciones") Integer idEstadoVacaciones);
}