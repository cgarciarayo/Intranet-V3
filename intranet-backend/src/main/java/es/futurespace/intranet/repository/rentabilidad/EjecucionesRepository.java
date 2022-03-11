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
     * Método para obtener un registro de ejecuciones por su id
     * @param idEjecucion el id del registro
     * @return un objeto RtEjecuciones
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idEjecucion = :idEjecucion ")
    RtEjecuciones getEjecucionById(@Param("idEjecucion") Integer idEjecucion);

    /**
     * Método para obtener la lista de ejecuciones de un proyecto
     * @param idProyecto el id del proyecto
     * @return la lista con las ejecuciones para ese proyecto
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto ")
    List<RtEjecuciones> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Método para obtener las ejecuciones de un proyecto para unos determinados tipos de rentabilidad
     * @param idProyecto el id del proyecto
     * @param idsTiposRentabilidad la lista de ids tipo de rentabilidad
     * @return la lista de ejecuciones
     */
    @Query("SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND re.idTipoCalculoRentabilidad IN (:idsTiposRentabilidad)")
    List<RtEjecuciones> getEjecucionesByIdProyectoAndInIdTipoRentabilidadList(@Param("idProyecto") Integer idProyecto,
                                                                              @Param("idsTiposRentabilidad") List<Integer> idsTiposRentabilidad);

    /**
     * Método para obtener las ejecuciones de un proyecto para un determinado tipo de rentabilidad
     * @param idProyecto el id del proyecto
     * @param idTipoRentabilidad el id del tipo de rentabilidad
     * @return la lista de ejecuciones encontradas
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND " +
            "re.idTipoCalculoRentabilidad = :idTipoRentabilidad ORDER BY re.mes")
    List<RtEjecuciones> getEjecucionesByIdProyectoAndIdTipoRentabilidad(@Param("idProyecto") Integer idProyecto,
                                                                        @Param("idTipoRentabilidad") Integer idTipoRentabilidad);


    /**
     * Método para obtener el registro de rentabilidad de un proyecto en funcion del mes y el tipo de rentabilidad
     * @param idProyecto el id del proyecto
     * @param idTipoRentabilidad el id del tipo de rentabilidad
     * @param mesEjecucion el mes de ejecución como un java.sql.date en formato yyyy-MM-01
     * @return el objeto RtEjecuciones encontrado
     */
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.idProyecto = :idProyecto AND " +
            "re.idTipoCalculoRentabilidad = :idTipoRentabilidad AND re.mes = :mesEjecucion")
    RtEjecuciones getEjecucionesByIdProyectoAndIdTipoRentabilidadAndMes(@Param("idProyecto") Integer idProyecto,
                                                                              @Param("idTipoRentabilidad") Integer idTipoRentabilidad,
                                                                              @Param("mesEjecucion") Date mesEjecucion);

    /**
     * Método para actualizar el valor de un registro de la tabla ejecuciones
     * @param idEjecucion el id del registro
     * @param valor el nuevo valor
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
     * Método para obtener la lista de ejecuciones dentro de un rango de fechas
     * @param fechaInicio la fecha donde comienza la búsqueda
     * @param  fechaFin la fecha donde termina la búsqueda
     * @return la lista obtenida
     * **/
    @Query(value = "SELECT re FROM RtEjecuciones re WHERE re.mes >= :fechaInicio AND re.mes <= :fechaFin ")
    List<RtEjecuciones> getEjecucionesByDate(@Param("fechaInicio") Date fechaInicio,
                                             @Param("fechaFin") Date fechaFin);

    /**Método para obtener una lista con la distrubcuion mensual dentro de un rango de fechas y un id de proyecto
     * @param fechaInicio la fecha donde comienza la búsqueda
     * @param  fechaFin la fecha donde termina la búsqueda
     * @param  idProyecto el id del proyecto a consultar
     * @return la lista de resultados
     * **/
    @Query(value="SELECT re FROM RtEjecuciones re WHERE re.mes >= :fechaInicio AND re.mes <= :fechaFin AND re.idProyecto = :idProyecto ")
    List<RtEjecuciones> getExecutionProject(@Param("fechaInicio") Date fechaInicio,
                                            @Param("fechaFin") Date fechaFin,
                                            @Param("idProyecto") Integer idProyecto);

    /**Consulta dinámica con los filtros de la vista
     * @param fechaInicio la fecha donde comienza la búsqueda
     * @param  fechaFin la fecha donde termina la búsqueda
     * @param idsProjects una lista de ids de proyectos
     * @param idsUnit una lista de ids de las unidades de ejecución
     * @param  idsCostumers una lista con los ids de los clientes
     * @return la lista de los proyectos scon su distribución mensual de ingresos
     * **/
    @Query(value="SELECT re FROM RtEjecuciones re WHERE re.mes  >= :fechaInicio AND re.mes <= :fechaFin " +
            "AND ( :#{#idsProjects.isEmpty()} = true OR re.idProyecto IN (:idsProjects)) " +
            "AND ( :#{#idsUnit.isEmpty()} = true OR re.proyecto.idUnidadEjecucion IN (:idsUnit)) "+
            "AND ( :#{#idsCostumers.isEmpty()} = true OR re.proyecto.idCliente IN (:idsCostumers))  ")
    List<RtEjecuciones> getAllEjecuciones(@Param("fechaInicio") Date fechaInicio,
                                       @Param("fechaFin") Date fechaFin,
                                       @Param("idsProjects") List<Integer> idsProjects,
                                       @Param("idsUnit") List<Integer> idsUnit,
                                       @Param("idsCostumers") List<Integer> idsCostumers);

}
