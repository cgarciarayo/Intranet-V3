package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface ProyectoRepository extends JpaRepository<PrProyectos, Integer> {

    @Query(value="SELECT p FROM PrProyectos p WHERE p.nombre=:nombre")
    PrProyectos findProyectoByNombre(@Param("nombre") String nombre);

    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    PrProyectos findProyectoById(@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p) " +
            "from PrProyectos p " +
            "where p.idProyectoPadre.idProyecto = :idProyecto ")
    boolean isProyectFather(@Param("idProyecto") Integer idProyecto);


    @Query(value = "select p " +
            "from PrProyectos p " +
            "where p.idProyectoPadre.idProyecto = :idProyecto ")
    List<PrProyectos> getProyectosHijosCompletos (@Param("idProyecto") Integer idProyecto);

    @Query(value = "select count(p)  " +
            "from PrProyectos p " +
            "where p.idProyecto = :idProyecto AND p.idProyectoPadre.idProyecto <> 0 ")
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
            "where p.idProyectoPadre.idProyecto = :idProyecto ")
    List<Integer> getProyectosHijos(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.idProyectoPadre.idProyecto FROM PrProyectos p where p.idProyecto = :idProyecto AND p.idProyectoPadre.idProyecto is not null")
    Integer getPadre(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT p.fechaInicio FROM PrProyectos p WHERE p.idProyecto = :idProyecto")
    Date findFechaInicio(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT DISTINCT p.idProyectoPadre.idProyecto FROM PrProyectos p")
    List<Integer> getIdsPadres();

    @Query(value="SELECT p FROM PrProyectos p WHERE p.idProyecto=:idProyecto")
    PrProyectos getProyectoById(@Param("idProyecto") Integer idProyecto);


    @Query(value = "SELECT p FROM PrProyectos p WHERE p.idProyecto = 0")
    public PrProyectos getProyecto0();

    @Query(value = "SELECT ep.estadoproyecto FROM PrProyectos ep WHERE ep.idProyecto =: idProyecto")
    public Integer getIdEstadosProyecto(@Param("idEstadoProyecto") Integer idProyecto);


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

}

