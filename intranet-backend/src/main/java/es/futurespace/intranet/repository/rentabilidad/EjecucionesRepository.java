package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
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
public interface EjecucionesRepository extends JpaRepository<RtEjecuciones, Integer> {

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto ")
    List<RtEjecuciones> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto);


    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtEjecuciones e WHERE e.idProyecto = :idProyecto AND (e.mes > :mesGarantia)")
    void deleteEjecucionesGarantiaRowsOutOfNewDate(@Param("idProyecto") Integer idProyecto,
                                                   @Param("mesGarantia") Date mesGarantia);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtEjecucionesRent e WHERE e.idProyecto = :idProyecto AND (e.mes > :mesGarantia)")
    void deleteEjecucionesRentGarantiaRowsOutOfNewDate(@Param("idProyecto") Integer idProyecto,
                                                   @Param("mesGarantia") Date mesGarantia);



    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto ")
    <T> List<T> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto, Class<T> type);

    @Modifying
    @Query(value = "DELETE FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND re.mes < :fecha AND re.idTipoCalculoRentabilidad != " + RentabilidadConstants.CALCULO_RENTABILIDAD_1 + " AND re.idTipoCalculoRentabilidad != " + RentabilidadConstants.CALCULO_RENTABILIDAD_8 +" ")
    void deleteAllBeforeDate(@Param("idProyecto") Integer idProyecto, @Param("fecha") Date fecha);

    @Modifying
    @Query(value = "DELETE FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND re.mes > :fecha")
    void deleteAllAfterDate(@Param("idProyecto") Integer idProyecto, @Param("fecha") Date fecha);

    /**
     * Método para obtener las ejecuciones de un proyecto para un determinado tipo de rentabilidad
     *
     * @param idProyecto         el id del proyecto
     * @param idTipoRentabilidad el id del tipo de rentabilidad
     * @return la lista de ejecuciones encontradas
     */
    @Query(value = """
            SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND \
            re.idTipoCalculoRentabilidad = :idTipoRentabilidad ORDER BY re.mes\
            """)
    List<RtEjecuciones> getEjecucionesByIdProyectoAndIdTipoRentabilidad(@Param("idProyecto") Integer idProyecto,
                                                                        @Param("idTipoRentabilidad") Integer idTipoRentabilidad);

    ///////////////////CONSULTAS DE DISTRIBUCION MENSUAL///////////////////

    /**
     * Método para obtener una lista con la distrubcuion mensual dentro de un rango de fechas y un id de proyecto
     *
     * @param fechaInicio la fecha donde comienza la búsqueda
     * @param fechaFin    la fecha donde termina la búsqueda
     * @param idProyecto  el id del proyecto a consultar
     * @return la lista de resultados
     **/
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.mes >= :fechaInicio AND re.mes <= :fechaFin AND re.idProyecto = :idProyecto ")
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
    @Query(value = """
            SELECT re FROM RtEjecuciones re JOIN re.proyecto p WHERE re.mes  >= :fechaInicio AND re.mes <= :fechaFin \
            AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) \
            AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) \
            AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 OR p.idEstadoProyecto = 352)\
            """)
    List<RtEjecuciones> getAllEjecuciones(@Param("fechaInicio") Date fechaInicio,
                                          @Param("fechaFin") Date fechaFin,
                                          @Param("idsProjects") List<Integer> idsProjects,
                                          @Param("idsUnit") List<Integer> idsUnit,
                                          @Param("idsCostumers") List<Integer> idsCostumers,
                                          @Param("filterActive") Boolean filterActive);
    @Query(value = """
        SELECT re FROM RtEjecuciones re JOIN re.proyecto p 
        WHERE re.mes >= :fechaInicio 
        AND re.mes <= :fechaFin 
        AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) 
        AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) 
        AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) 
        AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 OR p.idEstadoProyecto = 352)
        """)
    List<RtEjecuciones> getAllExecutionProjects(@Param("fechaInicio") Date fechaInicio,
                                                @Param("fechaFin") Date fechaFin,
                                                @Param("idsProjects") List<Integer> idsProjects,
                                                @Param("idsUnit") List<Integer> idsUnit,
                                                @Param("idsCostumers") List<Integer> idsCostumers,
                                                @Param("filterActive") Boolean filterActive);

    @Query(value = """
            SELECT re FROM RtEjecuciones re JOIN re.proyecto p WHERE re.mes  >= :fechaInicio AND re.mes <= :fechaFin \
            AND (p.idCiaRT = :idCiaRT) \
            AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) \
            AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) \
            AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 OR p.idEstadoProyecto = 352)\
            """)
    List<RtEjecuciones> getAllEjecucionesRT(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idCiaRT") Integer idCiaEmpleado,
                                            @Param("idsProjects") List<Integer> idsProjects,
                                            @Param("idsUnit") List<Integer> idsUnit,
                                            @Param("idsCostumers") List<Integer> idsCostumers,
                                            @Param("filterActive") Boolean filterActive);

    @Query(value = """
        SELECT re FROM RtEjecuciones re JOIN re.proyecto p \
        WHERE re.mes >= :fechaInicio \
        AND re.mes <= :fechaFin \
        AND (p.idCiaRT = :idCiaRT) \
        AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) \
        AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) \
        AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) \
        AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 OR p.idEstadoProyecto = 352)\
        """)
    List<RtEjecuciones> getAllExecutionProjectsRT(@Param("fechaInicio") Date fechaInicio,
                                                  @Param("fechaFin") Date fechaFin,
                                                  @Param("idCiaRT") Integer idCiaEmpleado,
                                                  @Param("idsProjects") List<Integer> idsProjects,
                                                  @Param("idsUnit") List<Integer> idsUnit,
                                                  @Param("idsCostumers") List<Integer> idsCostumers,
                                                  @Param("filterActive") Boolean filterActive);

    @Query(value = """
            SELECT re FROM RtEjecuciones re JOIN re.proyecto p WHERE re.mes  >= :fechaInicio AND re.mes <= :fechaFin \
            AND (p.idCiaRC = :idCiaRC) \
            AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) \
            AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) \
            AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) \
            AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 OR p.idEstadoProyecto = 352)\
            """)
    List<RtEjecuciones> getAllEjecucionesRC(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idCiaRC") Integer idCiaEmpleado,
                                            @Param("idsProjects") List<Integer> idsProjects,
                                            @Param("idsUnit") List<Integer> idsUnit,
                                            @Param("idsCostumers") List<Integer> idsCostumers,
                                            @Param("filterActive") Boolean filterActive);

    @Query(value = """
        SELECT re FROM RtEjecuciones re JOIN re.proyecto p \
        WHERE re.mes >= :fechaInicio \
        AND re.mes <= :fechaFin \
        AND (p.idCiaRC = :idCiaRC) \
        AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) \
        AND ( :#{#idsUnit.isEmpty()} = true OR p.idUnidadEjecucion IN (:idsUnit)) \
        AND ( :#{#idsCostumers.isEmpty()} = true OR p.idCliente IN (:idsCostumers)) \
        AND (:filterActive = false OR p.idEstadoProyecto = 3 OR p.idEstadoProyecto = 4 OR p.idEstadoProyecto = 6 OR p.idEstadoProyecto = 352)\
        """)
    List<RtEjecuciones> getAllExecutionProjectsRC(@Param("fechaInicio") Date fechaInicio,
                                                  @Param("fechaFin") Date fechaFin,
                                                  @Param("idCiaRC") Integer idCiaEmpleado,
                                                  @Param("idsProjects") List<Integer> idsProjects,
                                                  @Param("idsUnit") List<Integer> idsUnit,
                                                  @Param("idsCostumers") List<Integer> idsCostumers,
                                                  @Param("filterActive") Boolean filterActive);


}