package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.utils.constants.VacacionesConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface PeriodosVacacionesRepository extends JpaRepository<VcPeriodosVacaciones, Integer> {

    /*@Query(value = "SELECT em.idPeriodoVacaciones, em.idSolicitudVacaciones, em.idCiaEmpleado, em.fechaInicio, em.fechaFin, em.fechaAlta," +
            "em.idCiaUsuarioAlta, em.fechaModi, em.idCiaUsuarioModi, sv.descripcion, sv.idEstadoVacaciones FROM" +
            " VC_PERIODOS_VACACIONES em INNER JOIN VC_SOLICITUDES_VACACIONES sv ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado)", nativeQuery = true)
    List<VcPeriodosVacaciones> findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);*/

    //Optional<EmEmpleados> empleadoPorIdCia(Integer idCiaEmpleado);
    @Query(value = """
            Select new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)\
            FROM EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado \
            """)
    EmEmpleados empleadoPorIdCia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
            SELECT em FROM\
             VcPeriodosVacaciones em INNER JOIN VcSolicitudesVacaciones sv ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones \
            WHERE(em.idCiaEmpleado = :idCiaEmpleado)\
            """)
    List<VcPeriodosVacaciones> findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*@Query(value = "SELECT em.idPeriodoVacaciones, em.idSolicitudVacaciones, em.idCiaEmpleado, em.fechaInicio, em.fechaFin, em.fechaAlta," +
            "em.idCiaUsuarioAlta, em.fechaModi, em.idCiaUsuarioModi, sv.descripcion, sv.idEstadoVacaciones FROM" +
            " VC_PERIODOS_VACACIONES em INNER JOIN VC_SOLICITUDES_VACACIONES sv ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado AND sv.idEstadoVacaciones = 16)", nativeQuery = true)
    List<VcPeriodosVacaciones> findByIdCiaEmpleadoValidadas(@Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("SELECT em FROM" +
            " VcPeriodosVacaciones em INNER JOIN VcSolicitudesVacaciones sv ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado AND sv.idEstadoVacaciones = " + VacacionesConstants.VALIDADA + ")")
    List<VcPeriodosVacaciones> findByIdCiaEmpleadoValidadas(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT pa from VcPeriodosVacaciones pa WHERE \
            pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin \
            AND pa.idCiaEmpleado =:idCiaEmpleado \
            """)
    List<VcPeriodosVacaciones> findPeticionesByDateAndByEmployees(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fInicio") java.sql.Date fInicio, @Param("fFin") java.sql.Date fFin);

    @Query(value = """
            SELECT pa from VcPeriodosVacaciones pa JOIN VcSolicitudesVacaciones sv \
            ON pa.idSolicitudVacaciones = sv.idSolicitudVacaciones WHERE \
            pa.fechaInicio >= :fInicio AND pa.fechaFin <= :fFin \
            AND pa.idCiaEmpleado =:idCiaEmpleado AND \
            sv.idEstadoVacaciones =:idEstado\
            """)
    List<VcPeriodosVacaciones> findPeriodosVacacionesByEmpleadoFrom(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                    @Param("fInicio") java.sql.Date fInicio,
                                                                    @Param("fFin") java.sql.Date fFin,
                                                                    @Param("idEstado") Integer idEstado);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc JOIN VcSolicitudesVacaciones sv " +
            "WHERE sv.idEstadoVacaciones IN ("+ VacacionesConstants.PENDIENTE_PL+","+ VacacionesConstants.PENDIENTE_MANAGER+","+ VacacionesConstants.PENDIENTE_RRHH+","+ VacacionesConstants.DISFRUTADA_PENDIENTE_RRHH+") " +
            "AND vc.fechaInicio <= :fechaLimite")
    List<VcPeriodosVacaciones> findPendingVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("SELECT vc FROM VcPeriodosVacaciones vc JOIN VcSolicitudesVacaciones sv " +
            "WHERE sv.idEstadoVacaciones IN ("+ VacacionesConstants.PENDIENTE_PL+","+ VacacionesConstants.PENDIENTE_MANAGER+","+ VacacionesConstants.PENDIENTE_RRHH+") " +
            "AND vc.idCiaEmpleado = :idCiaEmpleado")
    List<VcPeriodosVacaciones> findPendingVacationRequestOfEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*@Query("SELECT vc FROM VcPeriodosVacaciones as vc JOIN VcSolicitudesVacaciones as sv " +
            "ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones " +
            "WHERE sv.idEstadoVacaciones = "+ VacacionesConstants.VALIDADA+" " +
            "AND vc.fechaFin < :fechaLimite")
    List<VcPeriodosVacaciones> findValidatedVacationRequestBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);*/

    /**
     * Consulta los periodos de vacaciones y recupera los que estén en estado pendientes de validar por el project
     * Leader(10), el mánager(11) y RRHH(12), y los periodos validados(16) cuya fecha de fin sea inferior al día de hoy.
     * @param fechaLimite es el día de hoy.
     */
    @Query(value = """
            SELECT p.idSolicitudVacaciones, s.idEstadoVacaciones FROM VC_PERIODOS_VACACIONES p
            JOIN VC_SOLICITUDES_VACACIONES s ON p.idSolicitudVacaciones = s.idSolicitudVacaciones
            WHERE p.fechaFin < :fechaLimite AND s.idEstadoVacaciones IN (10,11,12,16)
            """, nativeQuery = true)
    List<Object[]> findPendingAndValidationVacationRequestsBeforeDate(@Param("fechaLimite") java.sql.Date fechaLimite);

    @Query("""
            SELECT vc FROM VcPeriodosVacaciones vc  \
            WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones\
            """)
    List<VcPeriodosVacaciones> findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query("""
            SELECT vc FROM VcPeriodosVacaciones vc  \
            WHERE vc.idSolicitudVacaciones = :idSolicitudVacaciones\
            """)
    List<VcPeriodosVacaciones> findByIdSolicitudVacacionesEntityList(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);


    /*@Query(value = "SELECT em.idPeriodoVacaciones, em.idSolicitudVacaciones, em.idCiaEmpleado, em.fechaInicio, em.fechaFin, em.fechaAlta, " +
            "em.idCiaUsuarioAlta, em.fechaModi, em.idCiaUsuarioModi, sv.descripcion, sv.idEstadoVacaciones FROM" +
            " VC_PERIODOS_VACACIONES em INNER JOIN VC_SOLICITUDES_VACACIONES sv ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones " +
            "WHERE(em.idCiaEmpleado = :idCiaEmpleado and sv.idEstadoVacaciones = :idEstadoVacaciones)", nativeQuery = true)
    List<VcPeriodosVacaciones> findByIdCiaEmpleadoEstado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                         @Param("idEstadoVacaciones") Integer idEstadoVacaciones);*/
    @Query("""
        SELECT em FROM VcPeriodosVacaciones em INNER JOIN VcSolicitudesVacaciones sv
        ON em.idSolicitudVacaciones = sv.idSolicitudVacaciones
        WHERE em.idCiaEmpleado = :idCiaEmpleado
        AND sv.idEstadoVacaciones = :idEstadoVacaciones
        """)
    List<VcPeriodosVacaciones> findByIdCiaEmpleadoEstado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                         @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    /*@Query(value = "SELECT vc.*,sv.* from VC_PERIODOS_VACACIONES vc INNER JOIN VC_SOLICITUDES_VACACIONES sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones IN (10,11)", nativeQuery = true)
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarPLManager();*/
    @Query("SELECT vc, sv from VcPeriodosVacaciones vc INNER JOIN VcSolicitudesVacaciones sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones IN ("+ VacacionesConstants.PENDIENTE_PL+","+ VacacionesConstants.PENDIENTE_MANAGER+")")
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarPLManager();

    /*@Query(value = "SELECT vc.*,sv.* from VC_PERIODOS_VACACIONES vc INNER JOIN VC_SOLICITUDES_VACACIONES sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones IN (12,19)", nativeQuery = true)
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarRRHH();*/
    @Query("SELECT vc, sv from VcPeriodosVacaciones vc INNER JOIN VcSolicitudesVacaciones sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones IN ("+ VacacionesConstants.PENDIENTE_RRHH+","+ VacacionesConstants.DISFRUTADA_PENDIENTE_RRHH+")")
    List<VcPeriodosVacaciones> getSolicitudesVacacionesPendienteValidarRRHH();

    /*@Query(value = "SELECT vc.*,sv.* from VC_PERIODOS_VACACIONES vc INNER JOIN VC_SOLICITUDES_VACACIONES sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  " +
            "  sv.idEstadoVacaciones = :idEstadoVacaciones", nativeQuery = true)
    List<VcPeriodosVacaciones> findByIdEstadoVacaciones(@Param("idEstadoVacaciones") Integer idEstadoVacaciones);*/
    @Query("""
            SELECT vc, sv from VcPeriodosVacaciones vc INNER JOIN VcSolicitudesVacaciones sv ON vc.idSolicitudVacaciones = sv.idSolicitudVacaciones  WHERE  \
              sv.idEstadoVacaciones = :idEstadoVacaciones\
            """)
    List<VcPeriodosVacaciones> findByIdEstadoVacaciones(@Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query(value = """
            SELECT pv FROM VcPeriodosVacaciones pv \
            WHERE pv.fechaInicio >= :fechaInicio \
            AND pv.fechaFin <= :fechaFin \
            AND pv.idCiaEmpleado = :idCiaEmpleado \
            AND pv.idSolicitudVacaciones = :idSolicitudVacaciones\
            """)
    List<VcPeriodosVacaciones> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                            @Param("fechaInicio") java.sql.Date fechaInicio,
                                                                            @Param("fechaFin") java.sql.Date fechaFin,
                                                                            @Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    @Query(value = "SELECT pv FROM VcPeriodosVacaciones pv  " +
            "WHERE pv.idSolicitudVacaciones = :idSolicitudVacaciones " +
            "AND pv.idSolicitudVacaciones IN( " +
            "SELECT pvp.idSolicitudVacaciones FROM VcSolicitudesVacacionesProyecto pvp " +
            "WHERE pvp.idEstadoVacaciones = "+ VacacionesConstants.PENDIENTE_PL+")")
    List<VcPeriodosVacaciones> findByIdSolicitudVacacionesAndPendienteValidarPL(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

    /**
     * Método para detectar si una solicitud tiene periodos de vacaciones comprendidos entre 2 fechas dadas.
     *
     * @param idSolicitudVacaciones el id de la solicitud a la que se le quieren revisar los periodos
     * @param fechaInicio           fecha inicio del rango de búsqueda
     * @param fechaFin              fecha fin del rango de búsqueda
     * @return la lista de periodos que estan dentro del rango
     */
    @Query("""
            SELECT pv FROM VcPeriodosVacaciones as pv WHERE pv.idSolicitudVacaciones=:idSolicitudVacaciones AND \
            ((pv.fechaInicio BETWEEN :fechaInicio AND :fechaFin) OR (pv.fechaFin BETWEEN :fechaInicio AND :fechaFin))\
            """)
    List<VcPeriodosVacaciones> findPeriodosByDateRangeAndIdSolicitud(
            @Param("idSolicitudVacaciones") Integer idSolicitudVacaciones,
            @Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin);
}

