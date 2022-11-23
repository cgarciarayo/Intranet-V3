package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.GenericRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ProyectoRepository extends GenericRepository<PrProyectos>, JpaRepository<PrProyectos, Integer> {

    ////////////////Obtener lista de proyectos //////////////////////
    @Query(value = "SELECT * FROM PR_PROYECTOS as pr INNER JOIN CL_CLIENTES as cl on pr.idCliente=cl.idCliente " +
            "INNER JOIN CT_ESTADOS_PROYECTO as ep on pr.idEstadoProyecto=ep.idEstadoProyecto WHERE :query", nativeQuery = true)
    Page<PrProyectos> findProyectosPageable(Pageable pageable, @Param("query") String query);

    ////////////////////////////////////////////////////////////////

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.nombre=:nombre")
    PrProyectos findProyectoByNombre(@Param("nombre") String nombre);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT NEW PrProyectos(p.idProyecto, p.nombre, p.idCiaRT) FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findProyectoInfoIAById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCiaRT=:idCiaRT")
    List<PrProyectos> findProyectoByRT(@Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCiaRC= :idCiaRC")
    List<PrProyectos> findProjectByRC(@Param("idCiaRC") Integer idCiaRC);

    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRC= :idCiaRC")
    List<Integer> findIdsProyectoByRC(@Param("idCiaRC") Integer idCiaRC);

    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.idCiaRT=:idCiaRT")
    List<Integer> findIdsProyectoByRT(@Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idUnidadEjecucion IN (:idsUE)")
    List<PrProyectos> findProyectoByUE(@Param("idsUE") List<Integer> idsUE);

    @Query(value = "SELECT p.idCiaRT FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    Integer findIdCiaRTByidProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para obtener los proyectos de los que un empleado es validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = "SELECT p FROM PrProyectos as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)")
    List<PrProyectos> findProyectosByValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los proyectos de los empleados que se es Manager
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado)")
    List<PrProyectos> findProyectosByManager(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los id's de los proyectos de los empleados que se es Manager
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado)")
    List<Integer> findIdProyectosByManager(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los ids de proyectos de los que un empleado es validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = "SELECT p.idProyecto FROM PrProyectos as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PrValidadores as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)")
    List<Integer> findIdsProyectosByValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Método para obtener los Responsables Técnicos de los proyectos identificados por su id.
     *
     * @param idProyectos lista de los ids de los proyectos.
     * @return lista de responsables tecnicos
     */
    @Query(value = "SELECT DISTINCT NEW EmEmpleados(p.responsableTecnico.idCiaEmpleado, p.responsableTecnico.nombre, " +
            "p.responsableTecnico.primerApellido, p.responsableTecnico.segundoApellido, p.responsableTecnico.email)" +
            " FROM PrProyectos as p WHERE p.idProyecto IN :idProyectos ")
    List<EmEmpleados> getRTsByIdProjectsLimited(@Param("idProyectos") List<Integer> idProyectos);

    /**
     * Método para obtener los Responsables Comerciales de los proyectos identificados por su id.
     *
     * @param idProyectos lista de los ids de los proyectos.
     * @return lista de responsables comerciales
     */
    @Query(value = "SELECT DISTINCT NEW EmEmpleados(p.responsableComercial.idCiaEmpleado, p.responsableComercial.nombre, " +
            "p.responsableComercial.primerApellido, p.responsableComercial.segundoApellido, p.responsableComercial.email)" +
            " FROM PrProyectos as p WHERE p.idProyecto IN :idProyectos ")
    List<EmEmpleados> getRCsByIdProjectsLimited(@Param("idProyectos") List<Integer> idProyectos);

    /**
     * Método para obtener los proyectos por RC
     *
     * @param idCiaRC id cia del responsable.
     * @return lista de proyectos
     */
    @Query(value = "select p " +
            "from PrProyectos p " +
            "where p.idCiaRC = :idCiaRC " +
            "and ((p.fechaGarantia >= current_date )" +
            "or (p.fechaGarantia is null and p.fechaFin>= current_date))")
    Optional<List<PrProyectos>> getProjectsByRC(@Param("idCiaRC") Integer idCiaRC);

    /**
     * Método para obtener los proyectos por RT
     *
     * @param idCiaRT id cia del responsable.
     * @return lista de proyectos
     */
    @Query(value = "select p " +
            "from PrProyectos p " +
            "where p.idCiaRT = :idCiaRT " +
            "and ((p.fechaGarantia >= current_date )" +
            "or (p.fechaGarantia is null and p.fechaFin>= current_date))")
    Optional<List<PrProyectos>> getProjectsByRT(@Param("idCiaRT") Integer idCiaRT);

    @Modifying
    @Query(value = "UPDATE PrProyectos p SET p.nombre = :nombre, p.idCliente = :idCliente, " +
            "p.idEstadoProyecto=:idEstadoProyecto," + "p.lugar=:lugar," + "p.idTipoProyecto=:idTipoProyecto," +
            "p.idTipoDesarrollo=:idTipoDesarrollo," + "p.idUnidadEjecucion=:idUnidadEjecucion," + "p.idProyectoPadre=:idProyectoPadre," +
            "p.fechaInicio=:fechaInicio," + "p.fechaFin=:fechaFin," + "p.fechaGarantia=:fechaGarantia," +
            "p.idTipoGestorDocumental=:idTipoGestorDocumental," + "p.observaciones=:observaciones," + "p.idCiaRT=:idCiaRT," +
            "p.idCiaRC=:idCiaRC," + "p.idCompania=:idCompania," + "p.fechaKickOff=:fechaKickOff" + " WHERE p.idProyecto = :idProyecto")
    void updateProject(@Param("idProyecto") Integer idProyecto, @Param("nombre") String nombre,
                       @Param("idCliente") Integer idCliente, @Param("idEstadoProyecto") Integer idEstadoProyecto, @Param("lugar") String lugar,
                       @Param("idTipoProyecto") Integer idTipoProyecto, @Param("idTipoDesarrollo") Integer idTipoDesarrollo,
                       @Param("idUnidadEjecucion") Integer idUnidadEjecucion, @Param("idProyectoPadre") Integer idProyectoPadre,
                       @Param("fechaInicio") Date fechaInicio, @Param("fechaFin") Date fechaFin,
                       @Param("fechaGarantia") Date fechaGarantia, @Param("idTipoGestorDocumental") Integer idTipoGestorDocumental,
                       @Param("observaciones") String observaciones, @Param("idCiaRT") Integer idCiaRT,
                       @Param("idCiaRC") Integer idCiaRC, @Param("idCompania") Integer idCompania, @Param("fechaKickOff") Date fechaKickOff);


    @Modifying
    @Query(value = "UPDATE PrProyectos p SET " + "p.idEstadoProyecto=:idEstadoProyecto" + " WHERE p.idProyecto = :idProyecto")
    void projectFinished(@Param("idProyecto") Integer idProyecto, @Param("idEstadoProyecto") Integer idEstadoProyecto);

    @Query(value = "select count(p) " +
            "from PrProyectos p " +
            "where p.idProyectoPadre = :idProyecto ")
    boolean isProyectFather(@Param("idProyecto") Integer idProyecto);


    @Query(value = "select p " +
            "from PrProyectos p " +
            "where p.idProyectoPadre = :idProyecto ")
    List<PrProyectos> getProyectosHijosCompletos(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p)  " +
            "from PrProyectos p " +
            "where p.idProyecto = :idProyecto AND p.idProyectoPadre <> 0 ")
    boolean isProyectHijo(@Param("idProyecto") Integer idProyecto);

    @Query(nativeQuery = true, value = "SELECT PR_PROYECTOS_H.idEstadoProyecto FROM PR_PROYECTOS_H " +
            "WHERE idProyecto= :idProyecto " +
            "AND (idEstadoProyecto = 4  OR idEstadoProyecto = 6)")
    List<Integer> getEstadosAnterioresProyecto(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p) " +
            "from PrProyectos p " +
            "where p.idProyecto = :idProyecto " +
            "and (p.fechaFin >= current_date " +
            "or p.fechaGarantia >= current_date)")
    boolean isProyectActive(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p) " +
            "from PrProyectos p " +
            "where p.idProyecto = :idProyecto " +
            "and (p.fechaGarantia >= current_date " +
            "or (p.fechaGarantia is null and p.fechaFin>= current_date))")
    PrProyectos findByIdProAndIsActive(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p)" +
            "from PrProyectos p " +
            "where p.responsableComercial.idCiaEmpleado = :idEmpleado " +
            "and p.idProyecto = :idProyecto ")
    boolean isRespComercialProyecto(@Param("idEmpleado") Integer idEmpleado, @Param("idProyecto") Integer proyectoId);

    @Query(value = "SELECT p.idProyecto from PrProyectos p WHERE p.fechaGarantia >= CURRENT_DATE OR p.fechaGarantia is null and p.fechaFin >= CURRENT_DATE ")
    List<Integer> findAllIdsProyectoActivos();

    @Query(value = "SELECT p.idProyecto from PrProyectos p")
    List<Integer> findAllIdsProyecto();

    @Query(value = "select p.idProyecto " +
            "from PrProyectos p " +
            "where p.idProyectoPadre = :idProyecto ")
    List<Integer> getProyectosHijos(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.idProyectoPadre FROM PrProyectos p where p.idProyecto = :idProyecto AND p.idProyectoPadre is not null")
    Integer getPadre(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.fechaInicio FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    Date findFechaInicio(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT DISTINCT p.idProyectoPadre FROM PrProyectos p")
    List<Integer> getIdsPadres();

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto=:idProyecto")
    PrProyectos getProyectoById(@Param("idProyecto") Integer idProyecto);


    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = 0")
    PrProyectos getProyecto0();

    @Query(value = "SELECT ep.idEstadoProyecto FROM PrProyectos ep WHERE ep.idProyecto =: idProyecto")
    Integer getIdEstadoProyecto(@Param("idEstadoProyecto") Integer idProyecto);

    @Query(value = "SELECT e FROM EmEmpleados e JOIN PrProyectos p ON e.idCiaEmpleado = p.idCiaRT WHERE p.idProyecto = :idProyecto")
    EmEmpleados getResponsableTecnico(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para obtener todos los proyectos activos
     *
     * @return lista con los proyectos activos
     */
    @Query(value = "SELECT p FROM PrProyectos as p WHERE (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)", nativeQuery = true)
    List<PrProyectos> getAllActiveProjects();

    /**
     * Método para obtener los ids de los proyectos de los que un empleado es RT o validador
     *
     * @param idCiaEmpleado el código del empleado
     * @return una lista con los ids de los proyectos
     */
    @Query(value = "SELECT DISTINCT p.idProyecto FROM PR_PROYECTOS as p WHERE p.idCiaRT = :idCiaEmpleado UNION ALL " +
            "SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado AND ISNULL(pv.fechaFin)",
            nativeQuery = true)
    List<Integer> findIdProyectosWhereEmployeeIsRTOrValidator(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    ////////////////////////////////////////// Querys para obtener proyectos padre\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Devuelve una lista con todos los proyectos padre en objetos PrProyectos con solo los parámetros necesarios
    @Query("SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre) " +
            "FROM PrProyectos as pr_aux)")
    List<PrProyectos> getAllParentProjectsLimited();

    //Devuelve una lista con todos los proyectos padre de los proyectos que hay activos
    @Query("SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre) " +
            "FROM PrProyectos as pr_aux WHERE pr_aux.idEstadoProyecto IN (3,4,6))")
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
            "WHERE pr_aux.idEstadoProyecto IN (3,4,6) AND (pr_aux.idCiaRT = :idCiaEmpleado" +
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
    @Query("SELECT pr FROM PrProyectos as pr WHERE pr.idProyecto IN (SELECT DISTINCT(pr_aux.idProyectoPadre)" +
            "FROM PrProyectos as pr_aux  " +
            "INNER JOIN ClClientes as cl on pr_aux.idCliente=cl.idCliente " +
            "INNER JOIN CtUnidadesEjecucion as ue on pr_aux.idUnidadEjecucion=ue.idUnidadEjecucion " +
            "WHERE (pr_aux.idCiaRT = :idCiaEmpleado OR pr_aux.idCiaRC = :idCiaEmpleado OR " +
            "ue.idCiaDirector = :idCiaEmpleado OR cl.idCiaEmpleadoTamSdm=:idCiaEmpleado))")
    List<PrProyectos> getAllParentProjectsFromAllProjectsByUser(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    /////////////////////////////////////////////// Informe de Productividad \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /* Obtiene los ids de proyectos que se encuentran activos para un rango de fechas y que pertenezcan
 a las unidades de ejecución indicadas
 */
    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.unidadEjecucion.idUnidadEjecucion in (:idsUnidadesEjecucion)" +
            " AND ((p.fechaGarantia IS NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaFin >= :fechaFin))" +
            " OR (p.fechaGarantia IS NOT NULL AND (p.fechaInicio <= :fechaInicio AND p.fechaGarantia >= :fechaFin)))")
    List<Integer> getActiveProjectsIdOnDateRangeByExecutionsUnitId(@Param("fechaInicio") Date fechaInicio,
                                                                   @Param("fechaFin") Date fechaFin,
                                                                   @Param("idsUnidadesEjecucion") List<Integer> idsUnidadesEjecucion);
//////////////////////////////////////////////////GESTION DE PROYECTOS\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @Query(value = "SELECT COUNT(ep) FROM PrEquiposTrabajo ep WHERE ep.proyecto.idProyecto =:idProyecto")
    Integer checkWorkTeam(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT COUNT(o) FROM PrOfertas o WHERE o.idProyecto =:idProyecto AND o.fechaBaja IS NULL")
    Integer checkActiveOffers(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT COUNT(p) FROM PrPedidos p WHERE p.idProyecto =:idProyecto AND p.fechaBaja IS NULL")
    Integer checkActiveDelivery(@Param("idProyecto") Integer idProyecto);

    //@Query(value="SELECT p.idCliente FROM PrProyectos P WHERE p.idCliente IN(:idsCliente)" +
    //        "AND p.idUnidadEjecucion IN(SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue " +
    //        "WHERE ue.idCiaPM =:idCiaPM)")
    //List<Integer> getAllIdCiaClientFromPM(@Param("idsCliente") List<Integer> idsCliente,
    //                                      @Param("idCiaPM") Integer idCiaPM);

    ///////////////////////////////// Vacaciones ////////////////////////////////////

    @Query(value = "SELECT p FROM PrProyectos as p WHERE p.idProyecto IN ( " +
            "SELECT DISTINCT pvp.idProyecto FROM VcSolicitudesVacacionesProyecto as pvp " +
            "WHERE pvp.idSolicitudVacaciones = :idSolicitudVacaciones)")
    List<PrProyectos> findByIdSolicitudVacaciones(@Param("idSolicitudVacaciones") Integer idSolicitudVacaciones);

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
    @Query(value = "SELECT p FROM PrProyectos p WHERE p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR p.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsRT.isEmpty()} = true OR p.idCiaRT IN (:idsRT)) ")
    List<PrProyectos> getProyectosCalidad(@Param("fechaInicio") Date fechaInicio,
                                          @Param("fechaFin") Date fechaFin,
                                          @Param("idsProjects") List<Integer> idsProjects,
                                          @Param("idsRT") List<Integer> idsRT);

    @Query(value = "SELECT CASE WHEN EXISTS (SELECT * FROM PR_OFERTAS WHERE idProyecto = :idProyecto " +
            "AND importe IS NOT NULL AND importe > 0) THEN 'true' ELSE 'false' END AS tieneOferta", nativeQuery = true)
    Boolean oferta(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT CASE WHEN EXISTS (SELECT * FROM PR_PEDIDOS WHERE idProyecto = :idProyecto) " +
            "THEN 'true' ELSE 'false' END AS tienePedido ", nativeQuery = true)
    Boolean pedido(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT new PrProyectos(p.idProyecto, p.nombre) FROM PrProyectos as p WHERE p.idProyecto = :idProyecto")
    PrProyectos findByIdNoRecursive(@Param("idProyecto") Integer idProyecto);

    /**
     * Querys selector de proyectos para admin o el usuario en ia imputacion semanal
     *
     * @param pageable
     * @param userTextFilter
     * @return
     */

    @Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6) AND " +
            " ( CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter% )",
            nativeQuery = true)
    Page<PrProyectos> findActiveProjectsSelectorByText(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE (p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6) ",
            nativeQuery = true)
    Page<PrProyectos> findActiveProjectsSelector(Pageable pageable);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter% ",
            nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByText(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT * FROM PR_PROYECTOS",
            nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelector(Pageable pageable);


    /**
     * Querys para selctor de proyectos siendo RT
     *
     * @param pageable
     * @param idCiaRT
     * @return
     */
    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRT=:idCiaEmpleado", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRT(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE  " +
            "CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter% AND " +
            "p.idCiaRT=:idCiaEmpleado", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRTByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRT=:idCiaEmpleado AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)", nativeQuery = true)
    Page<PrProyectos> findActiveProjectsSelectorByRT(Pageable pageable,
                                                     @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRT=:idCiaEmpleado " +
            "AND (CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)", nativeQuery = true)
    Page<PrProyectos> findActiveProjectsSelectorByRTByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                           @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Querys para selctor de proyectos siendo RC
     *
     * @param pageable
     * @param idCiaRT
     * @return
     */
    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRC=:idCiaEmpleado", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRC(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRC=:idCiaEmpleado " +
            "AND (CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)", nativeQuery = true)
    Page<PrProyectos> findAllProjectsSelectorByRCByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRC=:idCiaEmpleado AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)", nativeQuery = true)
    Page<PrProyectos> findActiveProjectsSelectorByRC(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS p WHERE p.idCiaRC=:idCiaEmpleado " +
            "AND (CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%) AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)",
            nativeQuery = true)
    Page<PrProyectos> findActiveProjectsSelectorByRCByText(Pageable pageable, @Param("userTextFilter") String userTextFilter,
                                                           @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Querys para selctor de proyectos siendo Validador
     *
     * @param pageable
     * @param idCiaRT
     * @return
     */
    @Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)", nativeQuery = true)
    Page<PrProyectos> findAllProjectsByValidador(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado)" +
            "AND (CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)", nativeQuery = true)
    Page<PrProyectos> findAllProjectsByValidadorByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                       @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado) AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)", nativeQuery = true)
    Page<PrProyectos> findActiveProjectsByValidador(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT * FROM PR_PROYECTOS as p WHERE p.idProyecto IN " +
            "(SELECT DISTINCT pv.idProyecto FROM PR_VALIDADORES as pv WHERE pv.idCiaEmpleado = :idCiaEmpleado) AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6) AND " +
            "(CAST(p.idProyecto as CHAR) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)", nativeQuery = true)
    Page<PrProyectos> findActiveProjectsByValidadorByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                          @Param("userTextFilter") String userTextFilter);

    /**
     * Querys para selctor de proyectos siendo Mánager
     *
     * @param pageable
     * @param idCiaRT
     * @return
     */

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado)")
    Page<PrProyectos> findAllProjectsByManager(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado) AND (CAST(p.idProyecto as string) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)")
    Page<PrProyectos> findAllProjectsByManagerByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                     @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado) AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6)")
    Page<PrProyectos> findActiveProjectsByManager(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto IN " +
            "(SELECT et.idProyecto FROM PrEquiposTrabajo et WHERE et.empleado.idCiaManager = :idCiaEmpleado) AND " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6) AND (CAST(p.idProyecto as string) LIKE %:userTextFilter% OR p.nombre LIKE %:userTextFilter%)"
    )
    Page<PrProyectos> findActiveProjectsByManagerByText(Pageable pageable, @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                        @Param("userTextFilter") String userTextFilter);


}

