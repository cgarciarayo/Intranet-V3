package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface ProyectoRepository extends JpaRepository<PrProyectos, Integer> , PagingAndSortingRepository<PrProyectos, Integer> {

    @Query(value="SELECT p FROM PrProyectos p WHERE p.nombre=:nombre")
    PrProyectos findProyectoByNombre(@Param("nombre") String nombre);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p) " +
            "from PrProyectos p " +
            "where p.idProyectoPadre = :idProyecto ")
    boolean isProyectFather(@Param("idProyecto") Integer idProyecto);


    @Query(value = "select p " +
            "from PrProyectos p " +
            "where p.idProyectoPadre = :idProyecto ")
    List<PrProyectos> getProyectosHijosCompletos (@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p)  " +
            "from PrProyectos p " +
            "where p.idProyecto = :idProyecto AND p.idProyectoPadre <> 0 ")
    boolean isProyectHijo(@Param("idProyecto") Integer idProyecto);

    @Query(nativeQuery =true, value = "SELECT PR_PROYECTOS_H.idEstadosProyecto FROM PR_PROYECTOS_H " +
            "WHERE idProyecto= :idProyecto " +
            "AND (idEstadosProyecto = 4  OR idEstadosProyecto = 6)")
    List<Integer> getEstadosAnterioresProyecto (@Param("idProyecto")Integer idProyecto);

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
            "where p.responsableCM.idCiaEmpleado = :idEmpleado " +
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

    @Query(value="SELECT p FROM PrProyectos p WHERE p.idProyecto=:idProyecto")
    PrProyectos getProyectoById(@Param("idProyecto") Integer idProyecto);


    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = 0")
    PrProyectos getProyecto0();

    @Query(value = "SELECT ep.estadoproyecto FROM PrProyectos ep WHERE ep.idProyecto =: idProyecto")
    Integer getIdEstadosProyecto(@Param("idEstadoProyecto") Integer idProyecto);


    /////////////////////////////////////////////// Informe de Productividad \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /* Obtiene los ids de proyectos que se encuentran activos para un rango de fechas y que pertenezcan
 a las unidades de ejecución indicadas
 */
    @Query(value = "SELECT p.idProyecto FROM PrProyectos p WHERE p.unidadEjecucion.idUnidadEjecucion in (:idsUnidadesEjecucion)" +
            " AND (p.fechaGarantia IS NULL AND (p.fechaInicio >= :fechaInicio AND p.fechaFin <= :fechaFin))" +
            " OR (p.fechaGarantia IS NOT NULL AND (p.fechaInicio >= :fechaInicio AND p.fechaGarantia <= :fechaFin))")
    List<Integer> getActiveProjectsIdOnDateRangeByExecutionsUnitId(@Param("fechaInicio")Date fechaInicio,
                                                                   @Param("fechaFin")Date fechaFin,
                                                                   @Param("idsUnidadesEjecucion")List<Integer> idsUnidadesEjecucion);
//////////////////////////////////////////////////GESTION DE PROYECTOS\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\



    @Query(value="SELECT p FROM PrProyectos p " +
            "WHERE (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto IN (3,4,6)")//poner los parámetros
    Page<PrProyectos> getAllProyectsActive(PageRequest pageRequest);

    @Query(value="SELECT p FROM PrProyectos p WHERE  p.idResponsablePR= :idResponsablePR ")
    Page<PrProyectos> getAllProyectsFromPRResponsable(@Param("idResponsablePR") Integer idResponsablePR,Pageable pageable);

    @Query(value="SELECT p FROM PrProyectos p " +
            "WHERE p.idResponsablePR= :idResponsablePR " +
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProyectsFromPRResponsableActive(@Param("idResponsablePR") Integer idResponsablePR, Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM ")
    Page<PrProyectos> getAllProyectsFromCMResponsable(@Param("idResponsableCM") Integer idResponsableCM, Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM "+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProyectsFromCMResponsableActive(@Param("idResponsableCM") Integer idResponsableCM,Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM AND p.idResponsablePR = :idResponsablePR")
    Page<PrProyectos> getAllProyectsFromCMPRResponsable(@Param("idResponsableCM") Integer idResponsableCM,@Param("idResponsablePR") Integer idResponsablePR, Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM " +
            "AND p.idResponsablePR = :idResponsablePR AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) " +
            "OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProyectsFromCMPRResponsableActive(@Param("idResponsableCM") Integer idResponsableCM,@Param("idResponsablePR") Integer idResponsablePR,Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idUnidadEjecucion IN(:idUnidadEjecucion) ")
    Page<PrProyectos> getAllProyectsFromEU (@Param("idUnidadEjecucion") List<Integer> idunidadEjecucion, Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idUnidadEjecucion IN(:idUnidadEjecucion) "+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProyectsFromEUActive(@Param("idUnidadEjecucion") List<Integer> idunidadEjecucion, Pageable pageable);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCliente IN(:idsCliente)")
    Page<PrProyectos> getAllProjectFromidCliente(@Param("idsCliente")List<Integer> idsCliente,Pageable pageable);


    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idCliente IN(:idsCliente)" +
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProjectFromidClienteActive(@Param("idsCliente")List<Integer> idsCliente,Pageable pageable);


    @Query(value="SELECT p FROM PrProyectos p WHERE p.idCliente IN( SELECT cl.idCliente FROM CltClientes cl WHERE cl.idCiaEmpleadoTAM =:idCiaTAM)")
    Page<PrProyectos> getAllProjectsByTAM(@Param("idCiaTAM") Integer idCiaTAM,Pageable pageable);



    @Query(value="SELECT p FROM PrProyectos p WHERE p.idCliente IN( SELECT cl.idCliente FROM CltClientes cl WHERE cl.idCiaEmpleadoTAM =:idCiaTAM)"+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProjectsByTAMActive(@Param("idCiaTAM") Integer idCiaTAM,Pageable pageable);

    @Query(value="SELECT p FROM PrProyectos p WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM)")
    Page<PrProyectos> getAllProjectsByProductManager(@Param("idCiaPM") Integer idCiaPM,Pageable pageable);

    @Query(value="SELECT p FROM PrProyectos p WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM)"+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProjectsByProductManagerActive(@Param("idCiaPM") Integer idCiaPM,Pageable pageable);

   @Query(value="SELECT p FROM PrProyectos p " +
            "WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM) " +
            "AND p.idCliente IN(:idsCliente)")
    Page<PrProyectos> getAllProjectsByProductManagerAndClient(@Param("idCiaPM") Integer idCiaPM,@Param("idsCliente") List<Integer> idsCliente,Pageable pageablet);

    @Query(value="SELECT p FROM PrProyectos p " +
            "WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM) " +
            "AND p.idCliente IN(:idsCliente)"+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Page<PrProyectos> getAllProjectsByProductManagerActiveAndClient(@Param("idCiaPM") Integer idCiaPM,@Param("idsCliente") List<Integer> idsCliente, Pageable pageable);

    @Query(value="SELECT COUNT(ep) FROM PrEquiposTrabajo ep WHERE ep.proyecto.idProyecto =:idProyecto")
    Integer checkWorkTeam(@Param("idProyecto") Integer idProyecto);

    @Query(value="SELECT COUNT(o) FROM Ofertas o WHERE o.idProyecto.idProyecto =:idProyecto")
    List<Integer> checkOffers(@Param("idProyecto") Integer idProyecto);

    @Query(value="SELECT COUNT(p) FROM PrPedido p WHERE p.idProyecto =:idProyecto")
    Integer checkDelivery(@Param("idProyecto") Integer idProyecto);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p")
    Integer getNumberOfAllProjects();

    @Query(value="SELECT COUNT(p) FROM PrProyectos p  WHERE (p.fechaGarantia IS NULL AND p.fechaFin >= current_date)" +
            " OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberOfAllProjectsActive();

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE  p.idResponsablePR= :idResponsablePR ")
    Integer getNumberOfProjectsFromPRResponsable(@Param("idResponsablePR") Integer idResponsablePR);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p " +
            "WHERE p.idResponsablePR= :idResponsablePR " +
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberOfProyectsFromPRResponsableActive(@Param("idResponsablePR") Integer idResponsablePR);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM ")
    Integer getNumberOfProyectsFromCMResponsable(@Param("idResponsableCM") Integer idResponsableCM);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idResponsableCM =:idResponsableCM "+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberProyectsFromCMResponsableActive(@Param("idResponsableCM") Integer idResponsableCM);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM AND p.idResponsablePR = :idResponsablePR")
    Integer getNumberOfProyectsFromCMPRResponsable(@Param("idResponsableCM") Integer idResponsableCM,@Param("idResponsablePR") Integer idResponsablePR);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idResponsableCM= :idResponsableCM " +
            "AND p = :idResponsablePR AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) " +
            "OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberOfProyectsFromCMPRResponsableActive(@Param("idResponsableCM") Integer idResponsableCM,@Param("idResponsablePR") Integer idResponsablePR);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idUnidadEjecucion IN(:idUnidadEjecucion)")
    Integer getNumberOfProjectFromEU(@Param("idUnidadEjecucion") List<Integer> idunidadEjecucion);
    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idUnidadEjecucion IN(:idUnidadEjecucion)" +
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberOfProjectFromEUActive(@Param("idUnidadEjecucion") List<Integer> idunidadEjecucion);

    @Query(value = "SELECT COUNT(p) FROM PrProyectos p WHERE p.idCliente IN(:idsCliente)")
    Integer getNumberProjectFromidCliente(@Param("idsCliente")List<Integer> idsCliente);

    @Query(value = "SELECT COUNT(p) FROM PrProyectos p WHERE p.idCliente IN(:idsCliente)" +
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberProjectFromidClienteActive(@Param("idsCliente")List<Integer> idsCliente);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idCliente IN( SELECT cl.idCliente FROM CltClientes cl WHERE cl.idCiaEmpleadoTAM =:idCiaTAM)")
    Integer getNumberProjectsByTAM(@Param("idCiaTAM") Integer idCiaTAM);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idCliente IN( SELECT cl.idCliente FROM CltClientes cl WHERE cl.idCiaEmpleadoTAM =:idCiaTAM)"+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberProjectsByTAMActive(@Param("idCiaTAM") Integer idCiaTAM);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM)")
    Integer getNumberProjectsByProductManager(@Param("idCiaPM") Integer idCiaPM);
    @Query(value="SELECT COUNT(p) FROM PrProyectos p WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM)"+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberProjectsByProductManagerActive(@Param("idCiaPM") Integer idCiaPM);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p " +
            "WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM) " +
            "AND p.idCliente IN(:idsCliente)")
    Integer getNumberProjectsByProductManagerAndClient(@Param("idCiaPM") Integer idCiaPM,@Param("idsCliente") List<Integer> idsCliente);

    @Query(value="SELECT COUNT(p) FROM PrProyectos p " +
            "WHERE p.idUnidadEjecucion IN( SELECT ue.idUnidadEjecucion FROM CtUnidadesEjecucion ue WHERE ue.idCiaPM =:idCiaPM) " +
            "AND p.idCliente IN(:idsCliente)"+
            "AND (p.fechaGarantia IS NULL AND p.fechaFin >= current_date) OR (p.fechaGarantia IS NOT NULL AND p.fechaGarantia >= current_date )" +
            "AND p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6")
    Integer getNumberProjectsByProductManagerActiveAndClient(@Param("idCiaPM") Integer idCiaPM,@Param("idsCliente") List<Integer> idsCliente);



}

