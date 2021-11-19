package es.futurespace.intranet.repository.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacacionesProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Deprecated
@Repository
@Transactional
public interface PeriodosVacacionesProyectoRepository extends JpaRepository<VcPeriodosVacacionesProyecto, Integer> {

    @Query(value = "select vp.periodoVacaciones from VcPeriodosVacacionesProyecto vp " +
            "where vp.periodoVacaciones.fechaInicio >= :fechaInicio and  vp.periodoVacaciones.fechaFin <= :fechaFin " +
            "and  vp.idProyecto in (:idsProyectos) and vp.idEstadoVacaciones in (:idsEstados)")
    List<VcPeriodosVacaciones> getVacationByProjectID(@Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin,
                                                      @Param("idsProyectos") List<Integer> idsProyectos,
                                                      @Param("idsEstados") List<Long> idsEstados);

    @Transactional
    @Modifying
    @Query(value = "UPDATE VcPeriodosVacacionesProyecto vc SET vc.idEstadoVacaciones = :idEstadoVacaciones " +
            "WHERE vc.idPeriodoVacaciones = :idPeriodoVacaciones")
    void updateStateByIdVacationPeriod(@Param("idPeriodoVacaciones") Integer idPeriodoVacaciones,
                                        @Param("idEstadoVacaciones") Integer idEstadoVacaciones);

    @Query("SELECT new EmEmpleados (e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM EmEmpleados e " +
            "WHERE e.idCiaEmpleado IN (" +
                "SELECT p.idCiaRT FROM PrProyectos p " +
                "WHERE p.idProyecto IN (" +
                    "SELECT vcp.idProyecto FROM VcPeriodosVacacionesProyecto vcp " +
                    "WHERE vcp.idPeriodoVacaciones = :idPeriodoVacaciones " +
                    "AND vcp.estadoVacaciones.idEstadoVacaciones = 10) " +
                "GROUP BY (p.idCiaRT))")
    List<EmEmpleados> getPLsByVacationId(@Param("idPeriodoVacaciones") Integer idPeriodoVacaciones);

    @Query("SELECT p FROM PrProyectos p " +
            "WHERE p.idProyecto IN (" +
                "SELECT vcp.idProyecto FROM VcPeriodosVacacionesProyecto vcp " +
                "WHERE vcp.idPeriodoVacaciones = :idPeriodoVacaciones )")
    List<PrProyectos> getProjectsByVacationId(@Param("idPeriodoVacaciones") Integer idPeriodoVacaciones);

    @Query( "SELECT vcp FROM VcPeriodosVacacionesProyecto AS vcp " +
            "WHERE vcp.idProyecto IN(" +
                "SELECT p.idProyecto FROM PrProyectos as p " +
                "JOIN EmEmpleados as e " +
                "ON e.idCiaEmpleado = p.idCiaRT " +
                "WHERE e.idCiaEmpleado = :idCiaEmpleado)" +
            "AND vcp.estadoVacaciones.idEstadoVacaciones = 10")
    List<VcPeriodosVacacionesProyecto> getProjects2ValidateByIdPL(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query( "SELECT vcp FROM VcPeriodosVacacionesProyecto AS vcp " +
            "WHERE vcp.idProyecto IN(" +
                "SELECT p.idProyecto FROM PrProyectos as p " +
                "JOIN EmEmpleados as e " +
                "ON e.idCiaEmpleado = p.idCiaRT " +
                "WHERE e.idCiaEmpleado = :idCiaEmpleado)" +
            "AND vcp.estadoVacaciones.idEstadoVacaciones = 10" +
            "AND vcp.idProyecto = :idProyecto")
    List<VcPeriodosVacacionesProyecto> getProjects2ValidateByIdPLAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado
                                                                                , @Param("idProyecto") Integer idProyecto);

    @Query( "SELECT vcp.idProyecto FROM VcPeriodosVacacionesProyecto AS vcp " +
            "WHERE vcp.idProyecto IN(" +
                "SELECT p.idProyecto FROM PrProyectos as p " +
                "JOIN EmEmpleados as e " +
                "ON e.idCiaEmpleado = p.idCiaRT " +
                "WHERE e.idCiaEmpleado = :idCiaEmpleado) " +
            "GROUP BY vcp.idProyecto ")
    List<Integer> getIdProject2ValidateByIdPL(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    //@Query()
    //void updateStateByIdSolicitudVacacionesAndIdProject(Integer idSolicitudVacaciones, Integer idProyecto, Integer estado);
}
