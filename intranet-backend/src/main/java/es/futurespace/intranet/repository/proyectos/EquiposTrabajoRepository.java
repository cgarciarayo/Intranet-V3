package es.futurespace.intranet.repository.proyectos;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.sql.Date;
import java.util.List;


@Repository
@Transactional
public interface EquiposTrabajoRepository extends JpaRepository<PrEquiposTrabajo, Long> {

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto in :idProyecto")
    List<PrEquiposTrabajo> findById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto in :idProyecto")
    List<PrEquiposTrabajo> findById(@Param("idProyecto") List<Integer> idProyecto);

    @Query(value = "SELECT pr FROM PrEquiposTrabajo pr WHERE pr.idProyecto = :idProyecto")
    List<PrEquiposTrabajo> getEquiposTrabajoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe.empleado.idCiaEmpleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto = :idProyecto")
    List<Integer> getIdCiaEmpleadosById(@Param("idProyecto") Integer idProyecto);

    //Query para seleccionar todos los ids de los empleados asignados a una lista de proyectos, sin duplicados
    @Query(value = "SELECT DISTINCT pe.empleado.idCiaEmpleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto IN :projectsIds")
    List<Integer> getEmpleadosByIdProyectos(@Param("projectsIds") List<Integer> projectsIds);

    //Query para seleccionar todos los los empleados asignados a una lista de proyectos, sin duplicados
    @Query(value = "SELECT DISTINCT pe.empleado FROM PrEquiposTrabajo pe WHERE pe.proyecto.idProyecto IN :projectsIds")
    List<EmEmpleados> getEmployeesByProjectsIds(@Param("projectsIds") List<Integer> projectsIds);

    @Query("""
            SELECT pr FROM PrProyectos pr JOIN PrEquiposTrabajo et ON pr.idProyecto = et.idProyecto
            WHERE et.idCiaEmpleado = :idCiaEmpleado AND pr.idEstadoProyecto IN (4,6)
            AND (pr.fechaFin >= :fechaInicio OR pr.fechaGarantia  >= :fechaInicio)
            """)
    List<PrProyectos> findProjectsByIdCiaEmpleadoAndDateWithGarantiaOrFechaFin(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fechaInicio") Date fechaInicio);

    @Query(value = """
            SELECT pr FROM PrProyectos pr JOIN PrEquiposTrabajo et ON pr.idProyecto = et.idProyecto
            WHERE et.idCiaEmpleado = :idCiaEmpleado AND pr.fechaInicio <= current_date
            AND (pr.fechaFin >= current_date OR pr.fechaGarantia  >= current_date)
            """)
    List<PrProyectos> findProjectsByIdCiaEmpleadoAndStartDateWithGarantiaOrFechaFin(@Param("idCiaEmpleado") Integer idCiaEmpleado);
    @Query(value = """
            SELECT pe FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado \
            and pe.idProyecto = :idProyecto\
            """)
    PrEquiposTrabajo findByIdCiaEmpleadoAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                      @Param("idProyecto") Integer idProyecto);

    @Query(value = """
            SELECT pe FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado \
            and pe.fechaInicio = :fechaInicioEmEdit \
            and pe.fechaFin = :fechaFinEmEdit \
            and pe.idProyecto = :idProyecto\
            """)
    PrEquiposTrabajo findByIdCiaEmpleadoIdProyectoAndDate(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                          @Param("fechaInicioEmEdit") Date fechaInicioEmEdit,
                                                          @Param("fechaFinEmEdit") Date fechaFinEmEdit,
                                                          @Param("idProyecto") Integer idProyecto);

    @Query(value = """
            SELECT pe FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado \
            and pe.fechaInicio = :fechaInicioEmEdit \
            and pe.idProyecto = :idProyecto\
            """)
    PrEquiposTrabajo findByIdCiaEmpleadoIdProyectoAndInitialDate(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                          @Param("fechaInicioEmEdit") Date fechaInicioEmEdit,
                                                          @Param("idProyecto") Integer idProyecto);
    @Query("""
            SELECT pr FROM PrProyectos pr JOIN PrEquiposTrabajo et ON pr.idProyecto = et.idProyecto
            WHERE et.idCiaEmpleado = :idCiaEmpleado AND pr.fechaArranqueProyecto <= :fechaInicio
            AND (pr.fechaFin >= current_date OR pr.fechaGarantia  >= current_date)
            """)
    List<PrProyectos> findProjectsByIdCiaEmpleadoAndDate(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("fechaInicio") Date fechaInicio);

    @Query(value = """
            SELECT pr FROM PrProyectos pr JOIN PrEquiposTrabajo et ON pr.idProyecto = et.idProyecto
            WHERE et.idCiaEmpleado = :idCiaEmpleado AND pr.fechaInicio <= current_date
            AND (pr.fechaFin >= current_date OR pr.fechaGarantia  >= current_date)
            """)
    List<PrProyectos> findProjectsByIdCiaEmpleadoAndStartDate(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT pe FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado \
            and pe.idProyecto = :idProyecto\
            """)
    List<PrEquiposTrabajo> findByIdCiaEmpleadoAndIdProyectoList(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                      @Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query("DELETE FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado AND pe.idProyecto = :idProyecto")
    void deleteByIdCiaEmpleadoAndIdProyecto(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query("DELETE FROM PrEquiposTrabajo pe WHERE pe.idEquipoTrabajo = :idEquipoTrabajo")
    void deleteByIdEquipoTrabajo(@Param("idEquipoTrabajo") Integer idEquipoTrabajo);

    @Modifying
    @Query(value = "UPDATE PrEquiposTrabajo pe SET pe.fechaInicio = :fechaInicio, pe.fechaFin = :fechaFin WHERE pe.idCiaEmpleado = :idCiaEmpleado AND pe.idProyecto = :idProyecto")
    void updateFechasEquipoTrabajo(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);
    @Modifying
    @Query(value = "UPDATE PrEquiposTrabajo pe SET pe.fechaFin = :fechaFin WHERE pe.idCiaEmpleado = :idCiaEmpleado AND pe.idProyecto = :idProyecto")
    void updateFechaFinEquipoTrabajo(@Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

    @Modifying
    @Query(value = "UPDATE PrEquiposTrabajo pe SET pe.estado = :estado WHERE pe.idCiaEmpleado = :idCiaEmpleado AND pe.idProyecto = :idProyecto")
    void updateEstado(@Param("estado") Integer estado, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT pe FROM PrEquiposTrabajo pe WHERE pe.idCiaEmpleado = :idCiaEmpleado" )
    List<PrEquiposTrabajo> findByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);







    // ---------> AQUI PROBAR A HACER UN INSERT DESDE EL ELSE DE LA 105 DE EQUIPOTRABAJOSERVICEIMPL
    //@Query(value = "INSERT into PrEquiposTrabajo pe (pe.fechaInicio, pe.fechaFin, pe.idCiaEmpleado, pe.idProyecto")
    //void insertNuevoPeriodoEmpleado(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin, @Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idProyecto") Integer idProyecto);

}
