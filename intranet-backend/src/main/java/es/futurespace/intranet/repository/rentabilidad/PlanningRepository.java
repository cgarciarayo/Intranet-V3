package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtPlanning;
import es.futurespace.intranet.utils.constants.RentabilidadConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Repository
@Transactional
public interface PlanningRepository extends JpaRepository<RtPlanning, Integer> {

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtPlanning re WHERE re.idProyecto = :idProyecto ")
    List<RtPlanning> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtPlanning re WHERE re.idProyecto = :idProyecto ")
    <T> List<T> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto, Class<T> type);

    @Modifying
    @Query(value = "DELETE FROM RtPlanning re WHERE re.idProyecto = :idProyecto AND re.mes < :fecha AND re.idTipoCalculoRentabilidad != " + RentabilidadConstants.CALCULO_RENTABILIDAD_1 + " AND re.idTipoCalculoRentabilidad != " + RentabilidadConstants.CALCULO_RENTABILIDAD_8 +" ")
    void deleteAllBeforeDate(@Param("idProyecto") Integer idProyecto, @Param("fecha") Date fecha);

    @Modifying
    @Query(value = "DELETE FROM RtPlanning re WHERE re.idProyecto = :idProyecto AND re.mes > :fecha")
    void deleteAllAfterDate(@Param("idProyecto") Integer idProyecto, @Param("fecha") Date fecha);

    @Modifying
    @Query(value = "DELETE FROM RtPlanning re WHERE re.idProyecto = :idProyecto")
    void deleteAll(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para obtener las ejecuciones de un proyecto para un determinado tipo de rentabilidad
     *
     * @param idProyecto         el id del proyecto
     * @param idTipoRentabilidad el id del tipo de rentabilidad
     * @return la lista de ejecuciones encontradas
     */
    @Query(value = "SELECT re FROM RtPlanning re WHERE re.idProyecto = :idProyecto AND " +
            "re.idTipoCalculoRentabilidad = :idTipoRentabilidad ORDER BY re.mes")
    List<RtEjecuciones> getEjecucionesByIdProyectoAndIdTipoRentabilidad(@Param("idProyecto") Integer idProyecto,
                                                                        @Param("idTipoRentabilidad") Integer idTipoRentabilidad);

    /**
     * Query para obtener los meses guardados en la Planning de un proyecto.
     * @param idProyecto
     * @return
     */

    @Query(value = "SELECT MIN(i.mes), MAX(i.mes) FROM RtPlanning i WHERE i.idProyecto = :idProyecto")
    List<Object[]> findMesesPlanning(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT i FROM RtPlanning i WHERE i.idProyecto = :idProyecto AND (i.mes < :mesInicio OR i.mes > :mesFin) " +
            "AND i.idTipoCalculoRentabilidad != 2")
    List<Object[]> findMesesPlanningSobrantes(@Param("idProyecto") Integer idProyecto,
                                              @Param("mesInicio") Date mesInicio,
                                              @Param("mesFin") Date mesFin);

    @Query(value = "SELECT i.valor FROM RtPlanning i WHERE i.idProyecto = :idProyecto AND (i.mes < :mesInicio OR i.mes > :mesFin)" +
            "AND i.idTipoCalculoRentabilidad NOT IN(2,3) AND i.valor != 0.00")
    List<Double> findValoresPlanningSobrantes(@Param("idProyecto") Integer idProyecto,
                                              @Param("mesInicio") Date mesInicio,
                                              @Param("mesFin") Date mesFin);

    @Query(value = "SELECT e.valor FROM RtEjecuciones e WHERE e.idProyecto = :idProyecto AND (e.mes < :mesInicio OR e.mes > :mesFin)" +
            "AND e.idTipoCalculoRentabilidad NOT IN(2,3) AND e.valor != 0.00")
    List<Double> findValoresEjecucionesSobrantes(@Param("idProyecto") Integer idProyecto,
                                                 @Param("mesInicio") Date mesInicio,
                                                 @Param("mesFin") Date mesFin);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtPlanning i WHERE i.idProyecto = :idProyecto AND (i.mes < :mesInicio OR i.mes > :mesFin)")
    void deletePlanningRowsOutOfNewDate(@Param("idProyecto") Integer idProyecto,
                                        @Param("mesInicio") Date mesInicio,
                                        @Param("mesFin") Date mesFin);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtEjecuciones e WHERE e.idProyecto = :idProyecto AND (e.mes < :mesInicio OR e.mes > :mesFin)")
    void deleteEjecucionesRowsOutOfNewDate(@Param("idProyecto") Integer idProyecto,
                                           @Param("mesInicio") Date mesInicio,
                                           @Param("mesFin") Date mesFin);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtEjecucionesRent e WHERE e.idProyecto = :idProyecto AND (e.mes < :mesInicio OR e.mes > :mesFin)")
    void deleteEjecucionesRentRowsOutOfNewDate(@Param("idProyecto") Integer idProyecto,
                                           @Param("mesInicio") Date mesInicio,
                                           @Param("mesFin") Date mesFin);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtPlanning e WHERE e.idProyecto = :idProyecto AND (e.mes > :mesGarantia)")
    void deletePlanningGarantiaRowsOutOfNewDate(@Param("idProyecto") Integer idProyecto,
                                                   @Param("mesGarantia") Date mesGarantia);

    ///////////////////CONSULTAS DE DISTRIBUCION MENSUAL///////////////////

    /**
     * Método para obtener una lista con la distrubcuion mensual dentro de un rango de fechas y un id de proyecto
     *
     * @param fechaInicio la fecha donde comienza la búsqueda
     * @param fechaFin    la fecha donde termina la búsqueda
     * @param idProyecto  el id del proyecto a consultar
     * @return la lista de resultados
     **/
    @Query(value = "SELECT re FROM RtPlanning re WHERE re.mes >= :fechaInicio AND re.mes <= :fechaFin AND re.idProyecto = :idProyecto ")
    List<RtEjecuciones> getExecutionProject(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idProyecto") Integer idProyecto);

    /**
     * Consulta dinámica con los filtros de la vista
     *
     * @param fechaInicio  la fecha donde comienza la búsqueda
     * @param fechaFin     la fecha donde termina la búsqueda
     * @param idsProjects  una lista de ids de proyectos
     * @param idsUnit      una lista de ids de las unidades de ejecución
     * @param idsCostumers una lista con los ids de los clientes
     * @return la lista de los proyectos scon su distribución mensual de ingresos
     **/
    @Query(value = "SELECT re FROM RtPlanning re JOIN re.proyecto p WHERE re.mes  >= :fechaInicio AND re.mes <= :fechaFin " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) " +
            "AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) " +
            "AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6)")
    List<RtEjecuciones> getAllEjecuciones(@Param("fechaInicio") Date fechaInicio,
                                          @Param("fechaFin") Date fechaFin,
                                          @Param("idsProjects") List<Integer> idsProjects,
                                          @Param("idsUnit") List<Integer> idsUnit,
                                          @Param("idsCostumers") List<Integer> idsCostumers,
                                          @Param("filterActive") Boolean filterActive);

    @Query(value = """
                SELECT p.valor FROM RtPlanning p WHERE p.idProyecto = :idProyecto 
                AND p.mes = :mes
                AND p.idTipoCalculoRentabilidad = 1
            """)
    Double getValorTipo1(@Param("idProyecto") Integer idProyecto,
                      @Param("mes") Date mes);

}
