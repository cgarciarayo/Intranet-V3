package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
@Transactional
public interface SolicitudesVacacionesProyectoRepository extends JpaRepository<VcSolicitudesVacacionesProyecto, Integer> {

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE VcSolicitudesVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones,\
             vc.idCiaUsuarioModi = :idCiaUserModi \
             WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones AND vc.idProyecto IN (:idProyectos)\
            """)
    void updateStateByIdSolicitudVacacionesAndIdProyectos(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
                                                          @Param("idProyectos") List<Integer> idProyectos,
                                                          @Param("idEstadoVacaciones") Integer idEstadoVacaciones,
                                                          @Param("idCiaUserModi") Integer idCiaUserModi);


    /**
     * Query para obtener Solicitudes VacacionesProyecto dado un determinado id de solicitud
     *
     * @param idSolicitudVacaciones el id de la solicitud en cuestión
     * @return VcSolicitudesVacacionesProyecto
     */
    @Query("""
            SELECT vcp FROM VcSolicitudesVacacionesProyecto vcp \
            WHERE vcp.idSolicitudVacaciones = :idSolicitudVacaciones AND vcp.idEstadoVacaciones=13 AND vcp.idCiaUsuarioModi is not null\
            """)
    VcSolicitudesVacacionesProyecto findByidSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query("""
            SELECT p FROM PrProyectos p \
            WHERE p.idProyecto IN (\
            SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp \
            WHERE vcp.idSolicitudVacaciones = :idSolicitudVacaciones )\
            """)
    List<PrProyectos> getProjectsByVacationId(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    /**
     * Query para obtener los estados de los VcSolicitudesVacacionesProyecto dado un determinado id de solicitud
     *
     * @param idSolicitudVacaciones el id de la solicitud en cuestión
     * @return la lista de periodos
     */
    @Query(value = "SELECT vc.idEstadoVacaciones from VcSolicitudesVacacionesProyecto as vc WHERE vc.idSolicitudVacaciones=:idSolicitudVacaciones")
    List<Integer> findIdEstadosByIdSolicitud(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    /**
     * Query para encontrar los proyectos coincidentes para 2 solicitudes de vacaciones
     *
     * @param idSolicitudVacaciones1 el id de la solicitud 1
     * @param idSolicitudVacaciones2 el id de la solicitud 2
     * @return los códigos de los proyectos que hay en común en las 2 solicitudes
     */
    @Query("""
            SELECT DISTINCT vsp.idProyecto FROM VcSolicitudesVacacionesProyecto as vsp WHERE \
            vsp.idSolicitudVacaciones = :idSolicitudVacaciones1 AND (vsp.idProyecto IN (\
            SELECT DISTINCT vsp2.idProyecto FROM VcSolicitudesVacacionesProyecto as vsp2 WHERE \
            vsp2.idSolicitudVacaciones = :idSolicitudVacaciones2))\
            """)
    List<Integer> findIdProyectosComunEntre2Solicitudes(@Param("idSolicitudVacaciones1") Integer idSolicitudVacaciones1,
                                                        @Param("idSolicitudVacaciones2") Integer idSolicitudVacaciones2);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN (SELECT vcp.idProyecto FROM VcSolicitudesVacacionesProyecto vcp WHERE (vcp.idSolicitudVacaciones = :idSolicitudVacaciones AND vcp.idEstadoVacaciones = :idEstadoVacaciones))")
    List<PrProyectos> getProyectosByIdSolicitudAndIdEstado(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones, @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    /**
     * Query para obtener los iDproyectos a los que está asignado un empleado por su idCiaEmpleado
     **/
    @Query(value = "SELECT vsp.idProyecto FROM VcSolicitudesVacacionesProyecto vsp WHERE vsp.idCiaUsuarioAlta=:idCiaUsuarioAlta")
    List<Integer> findIdProyectosByIdCiaUsuarioAlta(@Param("idCiaUsuarioAlta") Integer idCiaUsuarioAlta);

    @Query(value = "SELECT vsp.idProyecto FROM VcSolicitudesVacacionesProyecto vsp WHERE vsp.idSolicitudVacaciones=:idSolicitudVacaciones")
    List<Integer> findIdProyectosByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    /**
     * Query para obtener los RT de varios proyectos
     */
    @Query("SELECT pr.idCiaRT FROM PrProyectos pr WHERE pr.idProyecto IN (:idsProyecto)")
    List<Integer> getIdCiaRTByidProyecto(@Param("idsProyecto") List<Integer> idsProyecto);


    //

    /**
     * Query para obtener Solicitudes VacacionesProyecto dado un determinado id de solicitud
     *
     * @param idSolicitudVacaciones el id de la solicitud en cuestión
     * @return VcSolicitudesVacacionesProyecto
     */
    @Query("""
           SELECT vsp FROM VcSolicitudesVacacionesProyecto vsp WHERE vsp.idSolicitudVacaciones =:idSolicitudVacaciones
            """)
    List<VcSolicitudesVacacionesProyecto> findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);



    /**
     * Query para obtener Solicitudes id de proyecto dado un determinado id de solicitud
     *
     * @param idProyecto el id de la solicitud en cuestión
     * @return VcSolicitudesVacacionesProyecto
     */
    @Query("""
           SELECT vsp FROM VcSolicitudesVacacionesProyecto vsp WHERE vsp.idProyecto =:idProyecto
            """)
    List<VcSolicitudesVacacionesProyecto> findByIdProyecto(@Param("idProyecto") Integer idProyecto);


    /**
     * Query para obtener Solicitudes por fecha de modificacion dado un determinada fecha de solicitud
     *
     * @param fechaModi el id de la solicitud en cuestión
     * @return VcSolicitudesVacacionesProyecto
     */
    @Query("""
           SELECT vsp FROM VcSolicitudesVacacionesProyecto vsp WHERE DATE(vsp.fechaModi) =:fechaModi
            """)
    List<VcSolicitudesVacacionesProyecto> findFechaModi(@Param("fechaModi") LocalDate fechaModi);


    /**
     * Query para obtener todas las Solicitudes
     *
     *
     * @return VcSolicitudesVacacionesProyecto
     */
    Page<VcSolicitudesVacacionesProyecto> findAll(Pageable pageable);



}