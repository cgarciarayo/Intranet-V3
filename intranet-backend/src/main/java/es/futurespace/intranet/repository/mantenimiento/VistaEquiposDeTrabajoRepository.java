package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.time.LocalDateTime;
import java.util.List;

@Repository
@Transactional
public interface VistaEquiposDeTrabajoRepository extends JpaRepository<PrEquiposTrabajo, Long> {

    /**
     * Query para buscar a que equipos de trabajo pertenece un empleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */

    List<PrEquiposTrabajo> findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para buscar a que equipos de trabajo pertenece un empleado donde el proyecto debe
     * tener una fecha de inicio igual o superior y una fecha Fin igual o inferior a la indicada
     *
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findEquiposTrabajoByEmpleadoAndFechasInicioFin(
            @Param("idCiaEmpleado")       Integer idCiaEmpleado,
            @Param("fechaInicio")   java.sql.Date fechaInicio,
            @Param("fechaFin")      java.sql.Date fechaFin);

    /**
     * Query para buscar a que equipos de trabajo pertenece un empleado donde el proyecto debe
     * tener una fecha de inicio igual o superior a la incicada
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findEquiposTrabajoByEmpleadoAndFechaInicio(
            @Param("idCiaEmpleado")       Integer idCiaEmpleado,
            @Param("fechaInicio")   java.sql.Date fechaInicio);

    /**
     * Query para buscar a que equipos de trabajo pertenece un empleado
     * @param idCiaEmpleado
     * @return Una lista con los equipos de trabajo
     */
    @Query("""
    SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND \
    et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p \
    WHERE p.fechaGarantia >= curdate() OR (p.fechaGarantia is null AND p.fechaFin > curdate())) \
    order by et.idCiaEmpleado,et.idProyecto asc
    """)
    List<PrEquiposTrabajo> findByIdCiaEmpleadoActive(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Query para buscar a que equipos de trabajo pertenece un empleado donde el proyecto debe
     * tener una fecha de inicio igual o superior y una fecha Fin igual o inferior a la indicada
     *
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    @Query("""
            SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND \
            et.fechaInicio >= :fechaInicio AND et.fechaFin <= :fechaFin AND et.idProyecto IN \
            (SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaGarantia >= curdate() OR \
            (p.fechaGarantia is null AND p.fechaFin > curdate())) order by et.idCiaEmpleado,et.idProyecto asc\
            """)

//            "SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND et.idProyecto IN " +
//            "(SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin AND p.fechaFin >= curdate()) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findEquiposTrabajoByEmpleadoAndFechasInicioFinActive(
            @Param("idCiaEmpleado")       Integer idCiaEmpleado,
            @Param("fechaInicio")   java.sql.Date fechaInicio,
            @Param("fechaFin")      java.sql.Date fechaFin);

    /**
     * Query para buscar a que equipos de trabajo pertenece un empleado donde el proyecto debe
     * tener una fecha de inicio igual o superior a la incicada
     * @param idCiaEmpleado
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    @Query("""
            SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND \
            et.fechaInicio >= :fechaInicio AND et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p \
            WHERE p.fechaGarantia >= curdate() OR (p.fechaGarantia is null AND p.fechaFin > curdate())) \
            order by et.idCiaEmpleado,et.idProyecto asc\
            """)

//    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado AND et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio AND p.fechaFin >= curdate()) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findEquiposTrabajoByEmpleadoAndFechaInicioActive(
            @Param("idCiaEmpleado")       Integer idCiaEmpleado,
            @Param("fechaInicio")   java.sql.Date fechaInicio);






    /**
     * Query para buscar los equipos de trabajo en los que un empleado es Proyect Leader
     * @param idCiaRT
     * @return Una lista con los equipos de trabajo
     */
    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findPLEquiposTrabajoByIdCiaRT(@Param("idCiaRT") Integer idCiaRT);

    /**
     * Query para buscar los equipos de trabajo en los que un empleado es Proyect Leader y
     * donde el proyecto tener una fecha de inicio igual o superior a la indicada
     * @param idCiaRT
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT AND p.fechaInicio >= :fechaInicio) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findPLEquiposTrabajoByIdCiaRTAndFechaInicio(
            @Param("idCiaRT")           Integer idCiaRT,
            @Param("fechaInicio") java.sql.Date fechaInicio);

    /**
     * Query para buscar los equipos de trabajo en los que un empleado es Proyect Leader y donde el
     * proyecto tener una fecha de inicio igual o superior y una fecha Fin igual o inferior a la indicada
     * @param idCiaRT
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    @Query("SELECT et FROM PrEquiposTrabajo et WHERE et.idProyecto IN (SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT AND p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin) order by et.idCiaEmpleado,et.idProyecto asc")
    List<PrEquiposTrabajo> findPLEquiposTrabajoByIdCiaRTAndFechasInicioFin(
            @Param("idCiaRT")             Integer idCiaRT,
            @Param("fechaInicio")   java.sql.Date fechaInicio,
            @Param("fechaFin")      java.sql.Date fechaFin);


    /**
     * Query para buscar los equipos de trabajo en los que un empleado es Proyect Leader
     * @param idCiaRT
     * @return Una lista con los equipos de trabajo
     */
    @Query("""
            SELECT et FROM PrEquiposTrabajo et WHERE et.idProyecto IN \
            (SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT AND (p.fechaGarantia >= curdate() OR \
            (p.fechaGarantia is null AND p.fechaFin > curdate()))) order by et.idCiaEmpleado,et.idProyecto asc\
            """)
    List<PrEquiposTrabajo> findPLEquiposTrabajoByIdCiaRTActive(@Param("idCiaRT") Integer idCiaRT);

    /**
     * Query para buscar los equipos de trabajo en los que un empleado es Proyect Leader y
     * donde el proyecto tener una fecha de inicio igual o superior a la indicada
     * @param idCiaRT
     * @param fechaInicio
     * @return Una lista con los equipos de trabajo
     */
    @Query("""
            SELECT et FROM PrEquiposTrabajo et WHERE et.fechaInicio >= :fechaInicio AND et.idProyecto IN \
            (SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT AND (p.fechaGarantia >= curdate() OR \
            (p.fechaGarantia is null AND p.fechaFin > curdate()))) order by et.idCiaEmpleado,et.idProyecto asc\
            """)
    List<PrEquiposTrabajo> findPLEquiposTrabajoByIdCiaRTAndFechaInicioActive(
            @Param("idCiaRT")           Integer idCiaRT,
            @Param("fechaInicio") java.sql.Date fechaInicio);

    /**
     * Query para buscar los equipos de trabajo en los que un empleado es Proyect Leader y donde el
     * proyecto tener una fecha de inicio igual o superior y una fecha Fin igual o inferior a la indicada
     * @param idCiaRT
     * @param fechaInicio
     * @param fechaFin
     * @return Una lista con los equipos de trabajo
     */
    @Query("""
            SELECT et FROM PrEquiposTrabajo et WHERE \
            et.fechaInicio >= :fechaInicio AND et.fechaFin <= :fechaFin AND et.idProyecto IN \
            (SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT AND (p.fechaGarantia >= curdate() OR \
            (p.fechaGarantia is null AND p.fechaFin > curdate()))) order by et.idCiaEmpleado,et.idProyecto asc\
            """)
    List<PrEquiposTrabajo> findPLEquiposTrabajoByIdCiaRTAndFechasInicioFinActive(
            @Param("idCiaRT")             Integer idCiaRT,
            @Param("fechaInicio")   java.sql.Date fechaInicio,
            @Param("fechaFin")      java.sql.Date fechaFin);

    @Query("""
        SELECT et FROM PrEquiposTrabajo et
        WHERE (et.fechaInicio >= :fecha OR et.fechaModi >= :fecha)
          AND et.idProyecto IN (
              SELECT p.idProyecto FROM PrProyectos p
              WHERE p.fechaGarantia >= CURRENT_DATE
                 OR (p.fechaGarantia IS NULL AND p.fechaFin > CURRENT_DATE)
          )
        ORDER BY et.idCiaEmpleado, et.idProyecto ASC
    """)
    List<PrEquiposTrabajo> findEquiposTrabajoByFechaAltaOrModiActive(@Param("fecha") java.sql.Date fecha);

}