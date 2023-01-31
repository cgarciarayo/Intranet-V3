package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface UnidadEjecucionRepository extends JpaRepository<CtUnidadesEjecucion, Integer> {

    //Busca una Unidad de Ejecución por nombre y que no esté dada de baja

    @Query(value = "SELECT lower(ue.nombre) FROM CtUnidadesEjecucion ue WHERE lower(ue.nombre) = lower(:nombre) AND ue.fechaBaja IS NULL")
    List<String> verification(@Param("nombre") String nombre);

    //Devuelve una lista con las unidades de ejecución activas
    @Query(value = "SELECT p FROM CtUnidadesEjecucion p" +
            " WHERE (p.fechaBaja is null OR p.fechaBaja > CURRENT_TIMESTAMP ) ORDER BY p.nombre ASC")
    List<CtUnidadesEjecucion> searchActives();

    @Modifying
    @Transactional
    //Actualiza la unidad de ejecución con el id que le pasemos
    @Query(value = "UPDATE CtUnidadesEjecucion ct SET ct.nombre = :nombre," +
            " ct.idCiaUsuarioModi=:idCiaUsuarioModi," +
            " ct.idCiaDirector=:idCiaDirector," +
            " ct.idCiaPM=:idCiaPM" +
            " WHERE ct.idUnidadEjecucion = :idUnidadEjecucion")
    void updateUnidadEjecucion(@Param("idUnidadEjecucion") Integer idUnidadEjecucion,
                               @Param("nombre") String nombre,
                               @Param("idCiaDirector") Integer idCiaDirector,
                               @Param("idCiaPM") Integer idCiaPM,
                               @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Obtiene una lista de unidades de ejecución activas para un rango de fechas
    @Query(value = "SELECT ue from CtUnidadesEjecucion ue WHERE ue.fechaAlta <= :fechaFin AND (ue.fechaBaja IS NULL" +
            " OR (ue.fechaBaja BETWEEN :fechaInicio AND :fechaFin))")
    List<CtUnidadesEjecucion> getAllActiveExecutionUnitsOnDateRange(@Param("fechaInicio") Date fechaInicio,
                                                                    @Param("fechaFin") Date fechaFin);

    //Devuelve una lista con los id de las unidades de ejecución asignadas al director que le pasemos
    @Query(value = "SELECT ue FROM CtUnidadesEjecucion ue " +
            "WHERE ue.idCiaDirector = :idCiaDirector")
    List<CtUnidadesEjecucion> findUnidadEjecucionByIdCiaDirector(@Param("idCiaDirector") Integer idCiaDirector);

    //Devuelve una lista con los id de las unidades de ejecución asignadas al director que le pasemos
    @Query(value = "SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue " +
            "WHERE ue.idCiaDirector = :idCiaDirector")
    List<Integer> findIdUnidadEjecucionByIdCiaDirector(@Param("idCiaDirector") Integer idCiaDirector);

    //Devuelve una lista con los id de las unidades de ejecución asignadas al PM que le pasemos
    @Query(value = "SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue " +
            "WHERE ue.idCiaPM = :idCiaPM")
    List<Integer> findIdUnidadEjecucionByIdCiaPM(@Param("idCiaPM") Integer idCiaPM);

    //Devuelve una lista con las unidades de ejecución que estén incluidas en la lista que le pasemos
    @Query(value = "SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idUnidadEjecucion IN(:unidadesEjecucionElegidas)")
    List<Integer> getUnidadesEjecucionValidas(@Param("unidadesEjecucionElegidas") List<Integer> unidadesEjecucionElegidas);

    //Devuelve una lista con todos los responsables comerciales de los proyectos que hay activos
    @Query("SELECT eu FROM CtUnidadesEjecucion as eu WHERE eu.idUnidadEjecucion IN (SELECT p.idUnidadEjecucion " +
            "FROM PrProyectos as p WHERE (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6))")
    List<CtUnidadesEjecucion> getAllEUFromActiveProjects();

    //Devuelve una lista con todos los responsables comerciales de todos los proyectos
    @Query("SELECT eu FROM CtUnidadesEjecucion as eu WHERE eu.idUnidadEjecucion IN (SELECT p.idUnidadEjecucion " +
            "FROM PrProyectos as p)")
    List<CtUnidadesEjecucion> getAllEUFromAllProjects();

    /**
     * Busca todos los proyectos activos en los que el empleado participa como RT, RC, Director o TAM/SDM y obtiene las
     * unidades de ejecución de esos proyectos
     *
     * @param idCiaEmpleado el código del empleado en cuestión
     * @return una lista de unidades de ejecución
     */
    @Query("SELECT eu FROM CtUnidadesEjecucion as eu WHERE eu.idUnidadEjecucion IN (SELECT p.idUnidadEjecucion " +
            "FROM PrProyectos as p INNER JOIN ClClientes as cl on p.idCliente=cl.idCliente " +
            "INNER JOIN CtUnidadesEjecucion as ue on p.idUnidadEjecucion=ue.idUnidadEjecucion " +
            "WHERE (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)" +
            "AND (p.idCiaRT = :idCiaEmpleado OR p.idCiaRC = :idCiaEmpleado OR ue.idCiaDirector = :idCiaEmpleado" +
            " OR cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))")
    List<CtUnidadesEjecucion> getAllEUFromActiveProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Busca todos los proyectos en los que el empleado participa o participó como RT, RC, Director o TAM/SDM y
     * obtiene las unidades de ejecución de esos proyectos
     *
     * @param idCiaEmpleado el código del empleado en cuestión
     * @return una lista de unidades de ejecución
     */
    @Query("SELECT eu FROM CtUnidadesEjecucion as eu WHERE eu.idUnidadEjecucion IN (SELECT p.idUnidadEjecucion " +
            "FROM PrProyectos as p INNER JOIN ClClientes as cl on p.idCliente=cl.idCliente " +
            "INNER JOIN CtUnidadesEjecucion as ue on p.idUnidadEjecucion=ue.idUnidadEjecucion " +
            "WHERE (p.idCiaRT = :idCiaEmpleado OR p.idCiaRC = :idCiaEmpleado OR ue.idCiaDirector = :idCiaEmpleado" +
            " OR cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))")
    List<CtUnidadesEjecucion> getAllEUFromAllProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    boolean existsByNombre(String nombre);
}