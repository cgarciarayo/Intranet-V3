package es.futurespace.intranet.repository.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     *
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto ")
    <T> List<T> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto, Class<T> type);

    @Modifying
    @Query(value = "DELETE FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND re.mes < :fecha AND re.idTipoCalculoRentabilidad != 1 AND re.idTipoCalculoRentabilidad != 8")
    void deleteAllBeforeDate(@Param("idProyecto") Integer idProyecto, @Param("fecha") Date fecha);

    /**
     * Método para obtener las ejecuciones de un proyecto para unos determinados tipos de rentabilidad
     *
     * @param idProyecto           el id del proyecto
     * @param idsTiposRentabilidad la lista de ids tipo de rentabilidad
     * @return la lista de ejecuciones
     */
    @Query("SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND re.idTipoCalculoRentabilidad IN (:idsTiposRentabilidad)")
    List<RtEjecuciones> getEjecucionesByIdProyectoAndInIdTipoRentabilidadList(@Param("idProyecto") Integer idProyecto,
                                                                              @Param("idsTiposRentabilidad") List<Integer> idsTiposRentabilidad);

    /**
     * Método para obtener las ejecuciones de un proyecto para un determinado tipo de rentabilidad
     *
     * @param idProyecto         el id del proyecto
     * @param idTipoRentabilidad el id del tipo de rentabilidad
     * @return la lista de ejecuciones encontradas
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND " +
            "re.idTipoCalculoRentabilidad = :idTipoRentabilidad ORDER BY re.mes")
    List<RtEjecuciones> getEjecucionesByIdProyectoAndIdTipoRentabilidad(@Param("idProyecto") Integer idProyecto,
                                                                        @Param("idTipoRentabilidad") Integer idTipoRentabilidad);


    /**
     * Método para obtener el registro de rentabilidad de un proyecto en funcion del mes y el tipo de rentabilidad
     *
     * @param idProyecto         el id del proyecto
     * @param idTipoRentabilidad el id del tipo de rentabilidad
     * @param mesEjecucion       el mes de ejecución como un java.sql.date en formato yyyy-MM-01
     * @return el objeto RtEjecuciones encontrado
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND " +
            "re.idTipoCalculoRentabilidad = :idTipoRentabilidad AND re.mes = :mesEjecucion")
    RtEjecuciones getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(@Param("idProyecto") Integer idProyecto,
                                                                        @Param("idTipoRentabilidad") Integer idTipoRentabilidad,
                                                                        @Param("mesEjecucion") Date mesEjecucion);

    /**
     * Método para actualizar el valor de un registro de la tabla ejecuciones
     *
     * @param idEjecucion      el id del registro
     * @param valor            el nuevo valor
     * @param idCiaUsuarioModi el código del empleado que hace la modificación
     */
    @Modifying
    @Query("UPDATE RtEjecuciones rt SET rt.valor = :valor, rt.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE rt.idEjecucion = :idEjecucion")
    void updateValorRtEjecucion(@Param("idEjecucion") Integer idEjecucion,
                                @Param("valor") double valor,
                                @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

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
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.mes  >= :fechaInicio AND re.mes <= :fechaFin " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsUnit.isEmpty()} = true OR re.proyecto.idUnidadEjecucion IN (:idsUnit)) " +
            "AND ( :#{#idsCostumers.isEmpty()} = true OR re.proyecto.idCliente IN (:idsCostumers))  ")
    List<RtEjecuciones> getAllEjecuciones(@Param("fechaInicio") Date fechaInicio,
                                          @Param("fechaFin") Date fechaFin,
                                          @Param("idsProjects") List<Integer> idsProjects,
                                          @Param("idsUnit") List<Integer> idsUnit,
                                          @Param("idsCostumers") List<Integer> idsCostumers);

    //Cron Integracion IAs: Obtener los registros de horas que deben eliminarse para actualizar
    @Query(value = "SELECT r FROM RtEjecuciones r WHERE r.idTipoCalculoRentabilidad <> 1 AND r.idTipoCalculoRentabilidad <> 8 " +
            "AND r.idTipoCalculoRentabilidad <> 2 AND r.mes < :fActual AND r.mes >= :fechaInicioRango " +
            "AND r.mes < :fechaFinRango")
    List<RtEjecuciones> findHorasToUpdate(@Param("fActual") Date fActual,
                                          @Param("fechaInicioRango") Date fechaInicioRango,
                                          @Param("fechaFinRango") Date fechaFinRango);

    @Query(value = "SELECT r FROM RtEjecuciones r WHERE r.idTipoCalculoRentabilidad <> 1 AND r.idTipoCalculoRentabilidad <> 8 " +
            "AND r.idTipoCalculoRentabilidad <> 2 AND r.mes < :fActual AND r.mes >= :fechaInicioRango " +
            "AND r.mes < :fechaFinRango AND r.idProyecto IN :idsProyectos")
    List<RtEjecuciones> findHorasToUpdateByProyectos(@Param("fActual") Date fActual,
                                                     @Param("fechaInicioRango") Date fechaInicioRango,
                                                     @Param("fechaFinRango") Date fechaFinRango,
                                                     @Param("idsProyectos") List<Integer> idsProyectos);

    @Query(value = "SELECT DISTINCT r.idProyecto FROM RtEjecuciones r")
    List<Integer> findIds();

    @Query(value = "SELECT count(r) FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto AND r.idTipoCalculoRentabilidad = :idTipocal AND r.mes = :fMes")
    Integer ejecucionesCount(@Param("idProyecto") int idProyecto,
                             @Param("idTipocal") int idTipocal,
                             @Param("fMes") Date fMes);

    //Actualizar registros
    @Modifying
    @Query(value = "UPDATE RtEjecuciones r SET r.idProyecto = :idProyecto, r.idTipoCalculoRentabilidad = :idTipocal, " +
            "r.mes = :fMes, r.valor = :valor, r.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE r.idProyecto = :idProyecto " +
            "AND r.idTipoCalculoRentabilidad = :idTipocal " +
            "AND r.mes = :fMes")
    void updateEjecucionesByidProyectoAndidTipoCal(@Param("idProyecto") int idProyecto,
                                                   @Param("idTipocal") int idTipocal,
                                                   @Param("fMes") Date fMes,
                                                   @Param("valor") Double valor,
                                                   @Param("idCiaUsuarioModi") int idUsumodi);

    @Query(value = "SELECT r.valor  " +
            "FROM RtEjecuciones r " +
            "WHERE r.idProyecto = :idProyecto " +
            "AND r.idTipoCalculoRentabilidad = :idTipocal " +
            "AND r.mes = :mes")
    BigDecimal findValorByidProyectoAndidTipoCal(@Param("idProyecto") int idProyecto,
                                                 @Param("idTipocal") int idTipocal,
                                                 @Param("mes") Date mes);

    /**
     * Para buscar una ejecución por proyecto e idTipoCal
     *
     * @param idProyecto el id del proyecto
     * @param idTipoCal  el id del tipo de dato
     * @return una lista de ejecuciones para los distintos meses
     */
    @Query(value = "SELECT r FROM RtEjecuciones r " +
            "WHERE r.idTipoCalculoRentabilidad = :idTipoCal AND r.idProyecto = :idProyecto")
    List<RtEjecuciones> getDatosEjecucionByIdProyectoAndIdTipoCal(@Param("idProyecto") int idProyecto,
                                                                  @Param("idTipoCal") int idTipoCal);

    /**
     * Para buscar una ejecución por proyecto e idTipoCal
     *
     * @param idProyecto el id del proyecto
     * @param idTipoCal  el id del tipo de dato
     * @return una lista de ejecuciones para los distintos meses
     */
    @Query(value = "SELECT r FROM RtEjecuciones r " +
            "WHERE r.idTipoCalculoRentabilidad = :idTipoCal AND r.idProyecto IN (:idProyecto)")
    List<RtEjecuciones> getDatosEjecucionByIdProyectoAndTipos(@Param("idProyecto") int idProyecto,
                                                                  @Param("idTipoCal") Integer... idTipoCal);

    /**
     * Método para actualizar solo la rentabilidad actualFinal de un estado de rentabilidad
     *
     * @param idProyecto      id del proyecto
     * @param rentActualFinal la rentabilidad ActualFinal
     * @param idUsuModi       el id del usuario que realiza la modificación
     */
    @Modifying
    @Query(value = "UPDATE RtEstadosRentabilidad r SET " +
            "r.rentabilidadActualFinal = :rentActualFinal, r.idCiaUsuarioModi = :idUsuModi WHERE r.idProyecto = :idProyecto")
    void updateEstadosRentabilidadRentActualFinal(@Param("idProyecto") int idProyecto,
                                                  @Param("rentActualFinal") BigDecimal rentActualFinal,
                                                  @Param("idUsuModi") int idUsuModi);

    /**
     * Método que devuelve los proyectos con grado de avance
     */
    @Query(value = "SELECT DISTINCT r.idProyecto FROM RtEjecuciones r WHERE r.idTipoCalculoRentabilidad = 1")
    List<Integer> getProyectosUpdateRent();

    /**
     * Método para borrar los datos de ejecucion
     */
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RtEjecuciones rt WHERE rt.idProyecto = :idProyecto and rt.mes IN (:mes)")
    void deleteEjecucionesByIdProyectoAndMonth(@Param("idProyecto") Integer idPRoyecto,
                                               @Param("mes") List<Date> mes);


}
