package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.projection.ReporteProyectoProjection;
import es.futurespace.intranet.utils.constants.ProyectosConstants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ProyectoRepository extends JpaRepository<PrProyectos, Integer>, JpaSpecificationExecutor<PrProyectos> {


    //Selector de proyectos a los que está asignado un empleado

    /*@Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PR_EQUIPOS_TRABAJO et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND " +
            "((p.fechaGarantia >= current_date ) OR " +
            "(p.fechaGarantia is null and p.fechaFin>= current_date)) AND " +
            "(CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)",
                nativeQuery = true)
    Page<PrProyectos> findActiveProjectsByEmployeeByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                         @Param("userTextFilter") String userTextFilter);*/
    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND \
            ((p.fechaGarantia >= current_date ) OR \
            (p.fechaGarantia IS NULL AND p.fechaFin >= current_date)) AND \
            (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsByEmployeeByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                         @Param("userTextFilter") String userTextFilter);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND \
            ((p.fechaGarantia >= current_date ) OR \
            (p.fechaGarantia is null and p.fechaFin>= current_date)) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsByEmployee(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
            SELECT p FROM PrProyectos p WHERE (p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) OR p.idCiaRC = :idCiaEmpleado) AND \
            ((p.fechaGarantia >= current_date ) OR \
            (p.fechaGarantia is null and p.fechaFin>= current_date)) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsByEmployeeOrRC(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
            SELECT p FROM PrProyectos p WHERE (p.idProyecto IN (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) OR p.idCiaRC = :idCiaEmpleado) AND ((p.fechaGarantia >= current_date ) OR (p.fechaGarantia is null and p.fechaFin>= current_date)) AND \
            (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsByEmployeeOrRCByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                         @Param("userTextFilter") String userTextFilter);
    /*@Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PR_EQUIPOS_TRABAJO et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND " +
            "((p.fechaGarantia >= current_date ) OR " +
            "(p.fechaGarantia is null and p.fechaFin>= current_date))",
            nativeQuery = true)
    List<PrProyectos> findActiveProjectsByEmployee( @Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND \
            ((p.fechaGarantia >= current_date ) OR \
            (p.fechaGarantia is null and p.fechaFin>= current_date))\
            """)
    List<PrProyectos> findActiveProjectsByEmployee( @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*@Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PR_EQUIPOS_TRABAJO et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND " +
            "CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%",
    nativeQuery = true)
    Page<PrProyectos> findAllProjectsByEmployeeByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                      @Param("userTextFilter") String userTextFilter);*/
    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) AND \
            (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findAllProjectsByEmployeeByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                      @Param("userTextFilter") String userTextFilter);

    @Query(value = """
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.idCiaEmpleado = :idCiaEmpleado) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findAllProjectsByEmployee(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    //-------------------------------------------------------------------------//

    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.nombre=:nombre")
    Integer findIdsProyectoByNombre(@Param("nombre") String nombre);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.nombre=:nombre")
    PrProyectos findProyectoByNombre(@Param("nombre") String nombre);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM PrProyectos p WHERE p.idProyectoPadre = :id")
    boolean checkIdPadre(@Param("id") Integer id);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT NEW PrProyectos(p.idProyecto, p.nombre, p.idCiaRT) FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findProyectoInfoIAById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCiaRT=:idCiaRT")
    List<PrProyectos> findProyectoByRT(@Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCiaRC= :idCiaRC")
    List<PrProyectos> findProjectByRC(@Param("idCiaRC") Integer idCiaRC);

    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT=:idCiaRT")
    List<Integer> findIdsProyectoByRT(@Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.nombre=:nombre")
    Integer getIdProjectByName(@Param("nombre") String nombre);


    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idUnidadEjecucion IN (:idsUE)")
    List<PrProyectos> findProyectoByUE(@Param("idsUE") List<Integer> idsUE);

    /**
     * Método para obtener los proyectos de los que un empleado es validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = """
            SELECT p FROM PrProyectos as p WHERE p.idProyecto IN \
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)\
            """)
    List<PrProyectos> findProyectosByValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los id's de los proyectos de los que un empleado es validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = """
            SELECT p.idProyecto FROM PrProyectos as p WHERE p.idProyecto IN \
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)\
            """)
    List<Integer> findIdProyectosByValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los proyectos de los empleados que se es Manager
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = """
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado)\
            """)
    List<PrProyectos> findProyectosByManager(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los ids de proyectos de los que un empleado es validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = """
            SELECT p.idProyecto FROM PrProyectos as p WHERE p.idProyecto IN \
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)\
            """)
    List<Integer> findIdsProyectosByValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los proyectos por RC con fecha de garantía o de fin mayor al dia que haces la consulta
     *
     * @param idCiaRC id cia del responsable.
     * @return lista de proyectos
     */
    @Query(value = """
            select p \
            from PrProyectos p \
            where p.idCiaRC = :idCiaRC \
            and ((p.fechaGarantia >= current_date )\
            or (p.fechaGarantia is null and p.fechaFin>= current_date))\
            """)
    Optional<List<PrProyectos>> getProjectsByRC(@Param("idCiaRC") Integer idCiaRC);

    /**
     * Método para obtener los proyectos por RC
     *
     * @param idCiaRC id cia del responsable.
     * @return lista de proyectos
     */
    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCiaRC = :idCiaRC")
    Optional<List<PrProyectos>> getAllProjectsByRC(@Param("idCiaRC") Integer idCiaRC);

    /**
     * Método para obtener los proyectos por RT con fecha de garantía o de fin mayor al dia que haces la consulta
     *
     * @param idCiaRT id cia del responsable.
     * @return lista de proyectos
     */
    @Query(value = """
            select p \
            from PrProyectos p \
            where p.idCiaRT = :idCiaRT \
            and ((p.fechaGarantia >= current_date )\
            or (p.fechaGarantia is null and p.fechaFin>= current_date))\
            """)
    Optional<List<PrProyectos>> getProjectsByRT(@Param("idCiaRT") Integer idCiaRT);

    /**
     * Método para obtener los proyectos por RT
     *
     * @param idCiaRT id cia del responsable.
     * @return lista de proyectos
     */
    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCiaRT = :idCiaRT")
    Optional<List<PrProyectos>> getAllProjectsByRT(@Param("idCiaRT") Integer idCiaRT);

    @Modifying
    @Query(value = """
            UPDATE PrProyectos p SET p.nombre = :nombre, p.idCliente = :idCliente, \
            p.idEstadoProyecto=:idEstadoProyecto,\
            p.lugar=:lugar,\
            p.idTipoProyecto=:idTipoProyecto,\
            p.idTipoDesarrollo=:idTipoDesarrollo,\
            p.idUnidadEjecucion=:idUnidadEjecucion,\
            p.idLineasNegocio=:idLineasNegocio,\
            p.idProyectoPadre=:idProyectoPadre,\
            p.fechaInicio=:fechaInicio,\
            p.fechaFin=:fechaFin,\
            p.fechaGarantia=:fechaGarantia,\
            p.idTipoGestorDocumental=:idTipoGestorDocumental,\
            p.observaciones=:observaciones,\
            p.idCiaRT=:idCiaRT,\
            p.idCiaSegundoRT=:idCiaSegundoRT,\
            p.idCiaRC=:idCiaRC,\
            p.idCompania=:idCompania,\
            p.fechaArranqueProyecto=:fechaArranqueProyecto\
             WHERE p.idProyecto = :idProyecto\
             AND p.idProyecto != 0\
            """)
    void updateProject(@Param("idProyecto") Integer idProyecto, @Param("nombre") String nombre,
                       @Param("idCliente") Integer idCliente, @Param("idEstadoProyecto") Integer idEstadoProyecto, @Param("lugar") String lugar,
                       @Param("idTipoProyecto") Integer idTipoProyecto, @Param("idTipoDesarrollo") Integer idTipoDesarrollo,
                       @Param("idUnidadEjecucion") Integer idUnidadEjecucion, @Param("idLineasNegocio") Integer idLineasNegocio,
                       @Param("idProyectoPadre") Integer idProyectoPadre, @Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin,
                       @Param("fechaGarantia") Date fechaGarantia, @Param("idTipoGestorDocumental") Integer idTipoGestorDocumental,
                       @Param("observaciones") String observaciones, @Param("idCiaRT") Integer idCiaRT, @Param("idCiaSegundoRT") Integer idCiaSegundoRT,
                       @Param("idCiaRC") Integer idCiaRC, @Param("idCompania") Integer idCompania, @Param("fechaArranqueProyecto") Date fechaArranqueProyecto);

    @Modifying
    @Query(value = """
            UPDATE PrProyectos p SET p.nombre = :nombre, p.idCliente = :idCliente, \
            p.idEstadoProyecto=:idEstadoProyecto,\
            p.lugar=:lugar,\
            p.idTipoProyecto=:idTipoProyecto,\
            p.idTipoDesarrollo=:idTipoDesarrollo,\
            p.idUnidadEjecucion=:idUnidadEjecucion,\
            p.idLineasNegocio=:idLineasNegocio,\
            p.idProyectoPadre=:idProyectoPadre,\
            p.fechaInicio=:fechaInicio,\
            p.fechaFin=:fechaFin,\
            p.fechaGarantia=:fechaGarantia,\
            p.idTipoGestorDocumental=:idTipoGestorDocumental,\
            p.observaciones=:observaciones,\
            p.idCiaRT=:idCiaRT,\
            p.idCiaSegundoRT=:idCiaSegundoRT,\
            p.idCiaRC=:idCiaRC,\
            p.idCompania=:idCompania,\
            p.fechaArranqueProyecto=:fechaArranqueProyecto,\
            p.idCiaUsuarioModi=:idCiaUsuarioModi\
             WHERE p.idProyecto = :idProyecto\
             AND p.idProyecto != 0\
            """)
    void updateProjectConUsuarioModi(@Param("idProyecto") Integer idProyecto, @Param("nombre") String nombre,
                       @Param("idCliente") Integer idCliente, @Param("idEstadoProyecto") Integer idEstadoProyecto, @Param("lugar") String lugar,
                       @Param("idTipoProyecto") Integer idTipoProyecto, @Param("idTipoDesarrollo") Integer idTipoDesarrollo,
                       @Param("idUnidadEjecucion") Integer idUnidadEjecucion, @Param("idLineasNegocio") Integer idLineasNegocio,
                       @Param("idProyectoPadre") Integer idProyectoPadre, @Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin,
                       @Param("fechaGarantia") Date fechaGarantia, @Param("idTipoGestorDocumental") Integer idTipoGestorDocumental,
                       @Param("observaciones") String observaciones, @Param("idCiaRT") Integer idCiaRT, @Param("idCiaSegundoRT") Integer idCiaSegundoRT,
                       @Param("idCiaRC") Integer idCiaRC, @Param("idCompania") Integer idCompania, @Param("fechaArranqueProyecto") Date fechaArranqueProyecto,
                       @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query(value = "UPDATE PrProyectos p SET p.idCiaUsuarioModi = :idCiaUsuarioModi" + " WHERE p.idProyecto = :idProyecto AND p.idProyecto != 0")
    void updateIdCiaUsuarioModi(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,@Param("idProyecto") Integer idProyecto);
    @Modifying
    @Query(value="UPDATE PrProyectos p SET p.fechaGarantia=:fechaGarantia WHERE p.idProyecto = :idProyecto AND p.idProyecto != 0")
    void updateFechaGarantia(@Param("idProyecto") Integer idProyecto, @Param("fechaGarantia") Date fechaGarantia);

    @Modifying
    @Query(value = "UPDATE PrProyectos p SET p.idEstadoProyecto = :idEstadoProyecto WHERE p.idProyecto = :idProyecto AND p.idProyecto != 0")
    void projectStateChange(@Param("idProyecto") Integer idProyecto, @Param("idEstadoProyecto") Integer idEstadoProyecto);


    @Query(value = """
            select p \
            from PrProyectos p \
            where p.idProyectoPadre = :idProyecto \
            """)
    List<PrProyectos> getProyectosHijosCompletos(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto=:idProyecto")
    PrProyectos getProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = " + ProyectosConstants.CLIENTE + " ")
    PrProyectos getProyecto0();

    /**
     * Método para obtener todos los proyectos activos
     *
     * @return lista con los proyectos activos
     */
    @Query(value = "SELECT p FROM PrProyectos as p WHERE (p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_3 + "OR p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_4 + " OR p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_6 + " OR p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_352 + ")")
    List<PrProyectos> getAllActiveProjects();

    /**
     * Método para obtener todos los proyectos activos que no están en garantía
     *
     * @return lista con los proyectos activos
     */
    @Query(value = "SELECT p FROM PrProyectos as p WHERE (p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_3 + "OR p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_4 + " OR p.idEstadoProyecto=" + ProyectosConstants.ID_PROYECTO_6 + ")")
    List<PrProyectos> getAllProjectsBeforeFinalDate();

    /**
     * Query que elimina el guardado previo del método "transparentSave" utilizado para la Rentabilidad si
     * se pulsa en Cancelar o Volver en Proyectos.
     * @param idProyecto
     */
    @Modifying
    @Query("DELETE FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    void deleteProyectoVolverCancelar(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para obtener los ids de los proyectos de los que un empleado es RT o validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    /*@Query(value = "SELECT DISTINCT p.idProyecto FROM PR_PROYECTOS as p WHERE p.idCiaRT = :idCiaEmpleado UNION ALL " +
            "SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado AND ISNULL(pv.fechaFin)",
            nativeQuery = true)
    List<Integer> findIdProyectosWhereEmployeeIsRTOrValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("""
            SELECT DISTINCT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT = :idCiaEmpleado OR \
            p.idProyecto IN (SELECT DISTINCT pv.idProyecto FROM PrValidadores pv WHERE pv.idCiaEmpleado = :idCiaEmpleado AND pv.fechaFin IS NULL)\
            """)
    List<Integer> findIdProyectosWhereEmployeeIsRTOrValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    ////////////////////////////////////////// Querys para obtener proyectos padre\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Devuelve una lista con todos los proyectos padre en objetos PrProyectos con solo los parámetros necesarios
    @Query("""
            SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre) \
            FROM PrProyectos as pr_aux)\
            """)
    List<PrProyectos> getAllParentProjectsLimited();

    //Devuelve una lista con todos los proyectos padre de los proyectos que hay activos
    @Query("SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre) " +
            "FROM PrProyectos as pr_aux WHERE pr_aux.idEstadoProyecto IN (" + ProyectosConstants.ID_PROYECTO_3 + "," + ProyectosConstants.ID_PROYECTO_4 + "," + ProyectosConstants.ID_PROYECTO_6 + "))")
    List<PrProyectos> getAllParentProjectsLimitedFromActiveProjects();

    /**
     * Busca todos los proyectos activos en los que el empleado participa como RT, RC, Director o TAM/SDM y obtiene los
     * proyectos padre de esos proyectos
     *
     * @param idCiaEmpleado el código del empleado en cuestión
     * @return una lista de proyectos
     */
    @Query("SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre)" +
            "FROM PrProyectos as pr_aux  " +
            "INNER JOIN ClClientes as cl on pr_aux.idCliente=cl.idCliente " +
            "INNER JOIN CtUnidadesEjecucion as ue on pr_aux.idUnidadEjecucion=ue.idUnidadEjecucion " +
            "WHERE pr_aux.idEstadoProyecto IN (" + ProyectosConstants.ID_PROYECTO_3 + "," + ProyectosConstants.ID_PROYECTO_4 + "," + ProyectosConstants.ID_PROYECTO_6 + ") AND (pr_aux.idCiaRT = :idCiaEmpleado" +
            " OR pr_aux.idCiaRC = :idCiaEmpleado OR ue.idCiaDirector = :idCiaEmpleado OR " +
            "cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))")
    List<PrProyectos> getAllParentProjectsFromActiveProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Busca todos los proyectos en los que el empleado participa o participó como RT, RC, Director o TAM/SDM y
     * obtiene los proyectos padre de esos proyectos
     *
     * @param idCiaEmpleado el código del empleado en cuestión
     * @return una lista de proyectos
     */
    @Query("""
            SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre)\
            FROM PrProyectos as pr_aux  \
            INNER JOIN ClClientes as cl on pr_aux.idCliente=cl.idCliente \
            INNER JOIN CtUnidadesEjecucion as ue on pr_aux.idUnidadEjecucion=ue.idUnidadEjecucion \
            WHERE (pr_aux.idCiaRT = :idCiaEmpleado OR pr_aux.idCiaRC = :idCiaEmpleado OR \
            ue.idCiaDirector = :idCiaEmpleado OR cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))\
            """)
    List<PrProyectos> getAllParentProjectsFromAllProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /////////////////////////////////////////////// Informe de Productividad \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /* Obtiene los ids de proyectos que se encuentran activos para un rango de fechas y que pertenezcan
 a las unidades de ejecución indicadas
 */
    /*@Query(value = """
            SELECT p.idProyecto FROM PrProyectos p WHERE p.unidadEjecucion.idUnidadEjecucion in (:idsUnidadesEjecucion)\
             AND ((p.fechaGarantia IS NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaFin >= :fechaFin))\
             OR (p.fechaGarantia IS NOT NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaGarantia >= :fechaFin)))\
            """)
    List<Integer> getActiveProjectsIdOnDateRangeByExecutionsUnitId(@Param("fechaInicio") Date fechaInicio,
                                                                   @Param("fechaFin") Date fechaFin,
                                                                   @Param("idsUnidadesEjecucion") List<Integer> idsUnidadesEjecucion);*/


    /**
     * Consulta para obtener los Proyectos en un rango de fechas y filtrados por UE y LN.
     * @param fechaInicio
     * @param fechaFin
     * @param idsUnidadesEjecucion
     * @param lineasNegocio
     * @return
     */
    @Query(value = """
            SELECT p.idProyecto FROM PrProyectos p WHERE p.unidadEjecucion.idUnidadEjecucion in (:idsUnidadesEjecucion)\
             AND p.idLineasNegocio in (:lineasNegocio) AND ((p.fechaGarantia IS NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaFin >= :fechaFin))\
             OR (p.fechaGarantia IS NOT NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaGarantia >= :fechaFin)))\
            """)
    List<Integer> getActiveProjectsIdOnDateRangeByExecutionsUnitId(@Param("fechaInicio") Date fechaInicio,
                                                                   @Param("fechaFin") Date fechaFin,
                                                                   @Param("idsUnidadesEjecucion") List<Integer> idsUnidadesEjecucion,
                                                                   @Param("lineasNegocio")List<Integer> lineasNegocio);

    /**
     * Consulta para obtener los Proyectos en un rango de fechas y filtrados solo por UE.
     * @param fechaInicio
     * @param fechaFin
     * @param idsUnidadesEjecucion
     * @return
     */
    @Query(value = """
            SELECT p.idProyecto FROM PrProyectos p WHERE p.unidadEjecucion.idUnidadEjecucion in (:idsUnidadesEjecucion)\
             AND ((p.fechaGarantia IS NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaFin >= :fechaFin))\
             OR (p.fechaGarantia IS NOT NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaGarantia >= :fechaFin)))\
            """)
    List<Integer> getActiveProjectsIdOnDateRangeByExecutionsUnitIdLnNull(@Param("fechaInicio") Date fechaInicio,
                                                                         @Param("fechaFin") Date fechaFin,
                                                                         @Param("idsUnidadesEjecucion") List<Integer> idsUnidadesEjecucion);


//////////////////////////////////////////////////GESTION DE PROYECTOS\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @Query(value = "SELECT COUNT(ep) FROM PrEquiposTrabajo ep WHERE ep.proyecto.idProyecto =:idProyecto")
    Integer checkWorkTeam(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT COUNT(o) FROM PrOfertas o WHERE o.idProyecto =:idProyecto AND o.fechaBaja IS NULL")
    Integer checkActiveOffers(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT COUNT(p) FROM PrPedidos p WHERE p.idProyecto =:idProyecto AND p.fechaBaja IS NULL")
    Integer checkActiveDelivery(@Param("idProyecto") Integer idProyecto);

    ///////////////////////////////// Calidad ////////////////////////////////////

    /**
     * Consulta dinámica con los filtros de la vista de consulta calidad
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde termina la búsqueda
     * @param idsProjects lista de ids de proyectos
     * @param idsRT       lista con los ids de los responsables técnicos
     * @return la lista de los proyectos
     **/
    @Query(value = """
            SELECT p FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin \
            AND ( :#{#idsProjects.isEmpty()} = true OR p.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsRT.isEmpty()} = true OR p.idCiaRT IN (:idsRT)) \
            """)
    List<PrProyectos> getProyectosCalidad(@Param("fechaInicio") Date fechaInicio,
                                          @Param("fechaFin") Date fechaFin,
                                          @Param("idsProjects") List<Integer> idsProjects,
                                          @Param("idsRT") List<Integer> idsRT);

    /*@Query(value = "SELECT CASE WHEN EXISTS (SELECT * FROM PR_OFERTAS WHERE idProyecto = :idProyecto " +
            "AND importe IS NOT NULL AND importe > 0) THEN 'true' ELSE 'false' END AS tieneOferta", nativeQuery = true)
    Boolean oferta(@Param("idProyecto") Integer idProyecto);*/
    @Query("SELECT CASE WHEN EXISTS (SELECT o FROM PrOfertas o WHERE o.idProyecto = :idProyecto " +
            "AND o.importe IS NOT NULL AND o.importe > " + ProyectosConstants.IMPORTE_MINIMO + ") THEN TRUE ELSE FALSE END FROM PrProyectos p")
    Boolean oferta(@Param("idProyecto") Integer idProyecto);

    /*@Query(value = "SELECT CASE WHEN EXISTS (SELECT * FROM PR_PEDIDOS WHERE idProyecto = :idProyecto) " +
            "THEN 'true' ELSE 'false' END AS tienePedido ", nativeQuery = true)
    Boolean pedido(@Param("idProyecto") Integer idProyecto);*/
    @Query("""
            SELECT CASE WHEN EXISTS (SELECT p FROM PrPedidos p WHERE p.idProyecto = :idProyecto) \
            THEN TRUE ELSE FALSE END FROM PrProyectos pp \
            """)
    Boolean pedido(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT new PrProyectos(p.idProyecto, p.nombre) FROM PrProyectos as p WHERE p.idProyecto = :idProyecto")
    PrProyectos findByIdNoRecursive(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findByIDProyecto(@Param("idProyecto") Integer idProyecto);


    /**
     * Querys selector de proyectos para admin o el usuario en ia imputacion semanal
     *
     * @param pageable pageable
     * @param userTextFilter userTextFilter
     * @return Page<PrProyectos>
     */
    @Query("""
            SELECT p FROM PrProyectos p WHERE ( p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 \
            OR p.idEstadoProyecto = 352) AND ( CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR \
            p.nombre LIKE %:userTextFilter% ) ORDER BY p.idProyecto DESC
            """)
    Page<PrProyectos> findActiveProjectsSelectorByText(Pageable pageable, @Param("userTextFilter") String userTextFilter);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 \
            OR p.idEstadoProyecto = 352 ORDER BY p.idProyecto DESC
            """)
    Page<PrProyectos> findActiveProjectsSelector(Pageable pageable);

    @Query("""
            SELECT p FROM PrProyectos p WHERE ( p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 \
            OR p.idEstadoProyecto = 352) AND ( CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR \
            p.nombre LIKE %:userTextFilter% ) AND (p.idProyectoPadre = 0 OR p.idProyecto = 0) ORDER BY p.idProyecto DESC
            """)
    Page<PrProyectos> findActiveProjectsPadreSelectorByText(Pageable pageable, @Param("userTextFilter") String userTextFilter);


    @Query("""
            SELECT p FROM PrProyectos p WHERE (p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 \
            OR p.idEstadoProyecto = 352) AND (p.idProyectoPadre = 0 OR p.idProyecto = 0) ORDER BY p.idProyecto DESC
            """)
    Page<PrProyectos> findActiveProjectsPadreSelector(Pageable pageable);


    @Query("SELECT p FROM PrProyectos p WHERE CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter% ORDER BY p.idProyecto DESC")
    Page<PrProyectos> findAllProjectsSelectorByText(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    /*@Query(value = "SELECT * FROM PR_PROYECTOS",
            nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelector(Pageable pageable);*/
    @Query("SELECT p FROM PrProyectos p ORDER BY p.idProyecto DESC")
    Page<PrProyectos> findAllProjectsSelector(Pageable pageable);

    /**
     * Querys para selector de proyectos siendo RT
     *
     * @param pageable pageable
     * @param idCiaEmpleado idCiaEmpleado
     * @return Page<PrProyectos>
     */
    /*@Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRT=:idCiaEmpleado", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRT(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("SELECT p FROM PrProyectos p WHERE p.idCiaRT=:idCiaEmpleado ORDER BY p.idProyecto DESC")
    Page<PrProyectos> findAllProjectsSelectorByRT(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*@Query(value = "SELECT * FROM PR_PROYECTOS p WHERE  " +
            "CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter% AND " +
            "p.idCiaRT=:idCiaEmpleado", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRTByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("""
            SELECT p FROM PrProyectos p WHERE  \
            CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter% AND \
            p.idCiaRT=:idCiaEmpleado ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findAllProjectsSelectorByRTByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idCiaRT=:idCiaEmpleado AND \
            (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6  OR p.idEstadoProyecto = 352) \
            ORDER BY p.idProyecto DESC\
             """)
    Page<PrProyectos> findActiveProjectsSelectorByRT(Pageable pageable,
                                                     @Param("idCiaEmpleado") Integer idCiaEmpleado);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idCiaRT=:idCiaEmpleado \
            AND (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) AND \
            (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6  OR p.idEstadoProyecto = 352) \
            ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsSelectorByRTByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                           @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Querys para selctor de proyectos siendo RC
     *
     * @param pageable pageable
     * @param idCiaEmpleado idCiaEmpleado
     * @return Page<PrProyectos>
     */
    /*@Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRC=:idCiaEmpleado", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRC(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("SELECT p FROM PrProyectos p WHERE p.idCiaRC=:idCiaEmpleado ORDER BY p.idProyecto DESC")
    Page<PrProyectos> findAllProjectsSelectorByRC(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*@Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRC=:idCiaEmpleado " +
            "AND (CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRCByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idCiaRC=:idCiaEmpleado \
            AND (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findAllProjectsSelectorByRCByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idCiaRC = :idCiaEmpleado AND \
            (p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6  OR p.idEstadoProyecto = 352) \
            ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsSelectorByRC(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idCiaRC = :idCiaEmpleado \
            AND (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) AND \
            (p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6  OR p.idEstadoProyecto = 352) \
            ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsSelectorByRCByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                           @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Querys para selctor de proyectos siendo Validador
     *
     * @param pageable pageable
     * @param idCiaEmpleado idCiaEmpleado
     * @return Page<PrProyectos>
     */
    /*@Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)", nativeQuery = true)
    Page<PrProyectos> findAllProjectsByValidador(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);*/
    @Query("""
            SELECT p FROM PrProyectos as p WHERE p.idProyecto IN \
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores pv WHERE pv.idCiaEmpleado = :idCiaEmpleado) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findAllProjectsByValidador(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /*@Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)" +
            "AND (CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)", nativeQuery = true)
    Page<PrProyectos> findAllProjectsByValidadorByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                       @Param("userTextFilter") String userTextFilter);*/
    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)\
            AND (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findAllProjectsByValidadorByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                       @Param("userTextFilter") String userTextFilter);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN \
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores pv WHERE pv.idCiaEmpleado = :idCiaEmpleado) AND \
            (p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6  OR p.idEstadoProyecto = 352) \
            ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsByValidador(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);


    @Query("""
            SELECT p FROM PrProyectos p WHERE p.idProyecto IN
            (SELECT DISTINCT pv.idProyecto FROM PrValidadores pv WHERE pv.idCiaEmpleado = :idCiaEmpleado) AND \
            (p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6  OR p.idEstadoProyecto = 352) AND \
            (CONCAT(p.idProyecto, '') LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) ORDER BY p.idProyecto DESC\
            """)
    Page<PrProyectos> findActiveProjectsByValidadorByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                          @Param("userTextFilter") String userTextFilter);


    /**
     * Método para obtener todos los proyectos activos en estado PEDIDO (6) y GARANTÍA (352).
     * @return Devuelve una lista con los proyectos
     */
    @Query(value = "SELECT p FROM PrProyectos as p WHERE p.idEstadoProyecto IN (6, 352)")
    List<PrProyectos> getProjectsByIdEstadoProyecto();

    @Query(value = "SELECT p.idEstadoProyecto FROM PrProyectos p WHERE idProyecto = :idProyecto")
    Integer getEstadoProyecto(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.idEstadoProyecto FROM PR_PROYECTOS_H p WHERE idProyecto = :idProyecto", nativeQuery = true)
    List<Integer> getEstadosHistorico(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.fechaModi FROM PrProyectos p WHERE idProyecto = :idProyecto")
    Timestamp getFechaModiProyectoEstadoPedido(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.fechaModi FROM PR_PROYECTOS_H p WHERE idProyecto = :idProyecto AND p.idEstadoProyecto = 6 " +
            "ORDER by p.fechaModi ASC LIMIT 1", nativeQuery = true)
    Timestamp getFechaModiEstadoPedidoHistorico(@Param("idProyecto") Integer idProyecto);

    @Query(value = """
        SELECT p.*
        FROM PR_PROYECTOS p
        WHERE p.idEstadoProyecto = 3
          AND p.fechaInicio IS NOT NULL
          AND p.fechaInicio >= DATE_SUB(CURDATE(), INTERVAL 2 YEAR)
          AND NOT EXISTS (
              SELECT 1
              FROM PR_OFERTAS o
              WHERE o.idProyecto = p.idProyecto
          )
          AND COALESCE(
              (
                  SELECT MAX(ph.fechaModi)
                  FROM PR_PROYECTOS_H ph
                  WHERE ph.idProyecto = p.idProyecto
              ),
              p.fechaAlta
        ) < :fechaLimite
        """, nativeQuery = true)
    List<PrProyectos> getProyectosActivosHaceMasDeSeisMeses(@Param("fechaLimite") Date fechaLimite);

    @Query("""
        SELECT p
        FROM PrProyectos p
        WHERE p.fechaBaja IS NULL
          AND p.idEstadoProyecto IN :idsEstado
          AND p.fechaInicio IS NOT NULL
          AND p.fechaInicio >= :fechaInicioMinima
          AND NOT EXISTS (
              SELECT rp.idEjecucion
              FROM RtPlanning rp
              WHERE rp.idProyecto = p.idProyecto
          )
        """)
    List<PrProyectos> getProyectosSinPlanningByEstados(@Param("idsEstado") List<Integer> idsEstado,
                                                       @Param("fechaInicioMinima") Date fechaInicioMinima);

    @Query("select p.idProyecto from PrProyectos p where p.idCiaRT = :idCiaEmpleado")
    List<Integer> findIdsProyectoByPL(@Param("idCiaEmpleado") Integer idCiaEmpleado);
 
     @Query(value = """
             SELECT
                 p.idProyecto AS numeroOP,
                p.nombre AS nombreOP,
                cli.nombre AS cuenta,
                tp.nombre AS tipoProyecto,
                ep.nombre AS estado,
                p.idProyectoPadre AS idProyectoPadre,
                TRIM(CONCAT_WS(' ', e.nombre, e.primerApellido, e.segundoApellido)) AS responsableComercial,
            
                CASE 
                    WHEN p.idProyectoPadre IS NULL OR p.idProyectoPadre = 0 THEN 0
                    ELSE COALESCE(rerPadre.valorOferta,0)
                END AS impTot,
            
                COALESCE(rerHijo.valorOferta,0) AS ingrUE,
            
                pa.*
            
            FROM PR_PROYECTOS p
            
            INNER JOIN (
                SELECT
                    pl.idProyecto,
            
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=1  THEN pl.valor ELSE 0 END) AS Enero,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=2  THEN pl.valor ELSE 0 END) AS Febrero,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=3  THEN pl.valor ELSE 0 END) AS Marzo,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=4  THEN pl.valor ELSE 0 END) AS Abril,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=5  THEN pl.valor ELSE 0 END) AS Mayo,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=6  THEN pl.valor ELSE 0 END) AS Junio,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=7  THEN pl.valor ELSE 0 END) AS Julio,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=8  THEN pl.valor ELSE 0 END) AS Agosto,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=9  THEN pl.valor ELSE 0 END) AS Septiembre,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=10 THEN pl.valor ELSE 0 END) AS Octubre,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=11 THEN pl.valor ELSE 0 END) AS Noviembre,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes)=12 THEN pl.valor ELSE 0 END) AS Diciembre,
            
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes) BETWEEN 1 AND 3  THEN pl.valor ELSE 0 END) AS Q1,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes) BETWEEN 4 AND 6  THEN pl.valor ELSE 0 END) AS Q2,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes) BETWEEN 7 AND 9  THEN pl.valor ELSE 0 END) AS Q3,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE()) AND MONTH(pl.mes) BETWEEN 10 AND 12 THEN pl.valor ELSE 0 END) AS Q4,
            
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE())-1 THEN pl.valor ELSE 0 END) AS AnioAnt,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE())   THEN pl.valor ELSE 0 END) AS AnioAct,
                    SUM(CASE WHEN YEAR(pl.mes)=YEAR(CURDATE())+1 THEN pl.valor ELSE 0 END) AS AnioSgte
            
                FROM RT_PLANNING pl
                WHERE pl.idTipoCalculoRentabilidad = 2
                GROUP BY pl.idProyecto
            
            ) pa ON pa.idProyecto = p.idProyecto
                  AND pa.AnioAct > 0
            
            INNER JOIN CT_ESTADOS_PROYECTO ep
                    ON ep.idEstadoProyecto = p.idEstadoProyecto
            
            LEFT JOIN CL_CLIENTES cli
                    ON cli.idCliente = p.idCliente
            
            LEFT JOIN CT_TIPOS_PROYECTO tp
                    ON tp.idTipoProyecto = p.idTipoProyecto
            
            LEFT JOIN EM_EMPLEADOS e
                    ON e.idCiaEmpleado = p.idCiaRC
            
            LEFT JOIN RT_ESTADOS_RENTABILIDAD rerHijo
                    ON rerHijo.idProyecto = p.idProyecto
            
            LEFT JOIN RT_ESTADOS_RENTABILIDAD rerPadre
                    ON rerPadre.idProyecto = p.idProyectoPadre
            
            WHERE
            (
                ep.nombre IN ('CUALIFICACIÓN','PROPUESTA','ACUERDO','PEDIDO')
                OR
                (
                    ep.nombre IN ('FINALIZADO','GARANTÍA')
                    AND EXISTS (
                        SELECT 1
                        FROM PR_PROYECTOS_H ph
                        INNER JOIN CT_ESTADOS_PROYECTO eph
                                ON eph.idEstadoProyecto = ph.idEstadoProyecto
                        WHERE ph.idProyecto = p.idProyecto
                          AND YEAR(ph.fechaModi) = YEAR(CURDATE())
                          AND eph.nombre NOT IN ('FINALIZADO','GARANTÍA')
                    )
                )
             )
             """, nativeQuery = true)
     List<ReporteProyectoProjection> obtenerReporteProyectos();
}
