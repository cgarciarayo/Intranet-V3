package es.futurespace.intranet.repository.ia;

import es.futurespace.intranet.dto.ia.ValidacionIAsPeriodosDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmManager;
import es.futurespace.intranet.utils.constants.IasConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Repository
@Transactional
public interface PeriodoImputacionesRepository extends JpaRepository<IaPeriodoImputaciones, Integer> {

    /**
     * Query para el periodo de imputaciones de un empleado entre dos fechas
     *
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio   fecha con la que se determina el primer día
     * @param fechaFin      fecha con la que se determina el último día
     * @return periodo de imputaciones correspondiente.
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia \
            WHERE ia.idCiaEmpleado = :idCiaEmpleado \
             AND ia.fechaInicio = :fechaInicio AND ia.fechaFin = :fechaFin ORDER BY ia.idPeriodoImputacion DESC\
            """)
    IaPeriodoImputaciones getImputationPeriodOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                        @Param("fechaInicio") Date fechaInicio,
                                                                        @Param("fechaFin") Date fechaFin);


    /**
     * Query para el periodo de imputaciones de un empleado entre dos fechas
     *
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio   fecha con la que se determina el primer día
     * @param fechaFin      fecha con la que se determina el último día
     * @return periodo de imputaciones correspondiente.
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia \
            WHERE ia.idCiaEmpleado = :idCiaEmpleado \
             AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idPeriodoImputacion DESC\
            """)
    List<IaPeriodoImputaciones> getImputationPeriodBetweenDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                                   @Param("fechaInicio") Date fechaInicio,
                                                                                   @Param("fechaFin") Date fechaFin);

    /**
     * Query para la tabla IaPeriodoImputaciones. Se consiguen los periodos de imputaciones que sean vacaciones con las fechas de inicio y fin,
     * el id del empleado y en observaciones debe poner vacaciones.
     * @param idCiaEmpleado
     * @param fechaInicio
     * @param fechaFin
     * @return
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia \
            WHERE ia.idCiaEmpleado = :idCiaEmpleado \
             AND (ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.observaciones = 'Vacaciones')\
            """)
    List <IaPeriodoImputaciones> getImputationPeriodHolidayOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                                      @Param("fechaInicio") Date fechaInicio,
                                                                                      @Param("fechaFin") Date fechaFin);
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia \
            WHERE ia.idCiaEmpleado = :idCiaEmpleado \
             AND (ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.observaciones = 'Permisos')\
            """)
    List <IaPeriodoImputaciones> getImputationPeriodPermitOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                                     @Param("fechaInicio") Date fechaInicio,
                                                                                     @Param("fechaFin") Date fechaFin);


    /**
     * Query para obtener los id de las imputaciones de un periodo determinado y de un empleado determinado
     *
     * @param idCiaEmpleado id del empleado a obtener
     * @param fechaInicio   fecha con la que se determina el primer día
     * @param fechaFin      fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idCiaEmpleado
                AND ((ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin) OR \
                (ia.fechaInicio < :fechaInicio AND ia.fechaFin >= :fechaInicio) OR \
                (ia.fechaInicio <= :fechaFin AND ia.fechaFin > :fechaFin)) \
                ORDER BY ia.fechaInicio ASC\
            """)
    List<Integer> getImputationsOnDateRangeByIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                           @Param("fechaInicio") Date fechaInicio,
                                                           @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener los id de las imputaciones de un periodo determinado y de un empleado determinado
     *
     * @param idCiaEmpleado Lista de id del empleado a obtener
     * @param fechaInicio   fecha con la que se determina el primer día
     * @param fechaFin      fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN (:idCiaEmpleado)\
             AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idPeriodoImputacion DESC\
            """)
    List<Integer> getImputationsOnDateRangeByIdCiaEmpleados(@Param("idCiaEmpleado") List<Integer> idCiaEmpleado,
                                                            @Param("fechaInicio") Date fechaInicio,
                                                            @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener las imputaciones de un periodo determinado y de unos empleados determinados
     *
     * @param idsCiaEmpleado id del empleado a obtener
     * @param fechaInicio    fecha con la que se determina el primer día
     * @param fechaFin       fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idsCiaEmpleado\
             AND ((ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin) OR \
              (ia.fechaInicio < :fechaInicio AND ia.fechaFin >= :fechaInicio) OR \
              (ia.fechaInicio <= :fechaFin AND ia.fechaFin > :fechaFin)) \
              ORDER BY ia.fechaInicio ASC\
            """)
    List<IaPeriodoImputaciones> getImputationsOnDateRangeByIdsCiaEmpleado(@Param("idsCiaEmpleado") List<Integer> idsCiaEmpleado,
                                                                          @Param("fechaInicio") Date fechaInicio,
                                                                          @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener los empleados que han imputado en unos periodos determinados
     *
     * @param idsCiaEmpleado id del empleado a obtener
     * @param fechaInicio    fecha con la que se determina el primer día
     * @param fechaFin       fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT DISTINCT ia.idCiaEmpleado FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idsCiaEmpleado\
             AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idCiaEmpleado DESC\
            """)
    List<Integer> getEmpleadosWhoImputedOnDateRanged(@Param("idsCiaEmpleado") List<Integer> idsCiaEmpleado,
                                                     @Param("fechaInicio") Date fechaInicio,
                                                     @Param("fechaFin") Date fechaFin);

    /**
     * Query para obtener los empleados que han imputado en unos periodos determinados
     *
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin    fecha con la que se determina el último día
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT DISTINCT ia.idCiaEmpleado FROM IaPeriodoImputaciones ia WHERE \
             ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idCiaEmpleado DESC\
            """)
    List<Integer> getEmpleadosWhoImputedOnDateRangedNoEmpleados(@Param("fechaInicio") Date fechaInicio,
                                                                @Param("fechaFin") Date fechaFin);

    /**
     * Query para actualizar el estado de la IA
     *
     * @param idPeriodoImputaciones id del periodo a modificar
     * @param idEstadoImputacion    estado nuevo
     * @return Número de registros actualizados
     */
    @Modifying
    @Query(value = """
            UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstadoImputacion WHERE\
             ia.idPeriodoImputacion = :idPeriodoImputaciones\
            """)
    Integer updateIdEstado(@Param("idPeriodoImputaciones") Integer idPeriodoImputaciones,
                           @Param("idEstadoImputacion") Integer idEstadoImputacion);


    /**
     * Queery para traer todas las imputaciones de Ia periodo imputaciones que no sean periodos de vacaciones
     * para la vista de IAs Administracion
     *
     * @param fechaInicio fecha inicio del intervalo
     * @param fechaFin    fecha fin del intervalo>
     * @return lista con los registros obtenidos
     **/
    @Query(value = """
        SELECT ia FROM IaPeriodoImputaciones ia 
        WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.observaciones IS NULL
        """)
    List<IaPeriodoImputaciones> getAllIaPeriodoImputacionesFromAdmin(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin);


    /**
     * Queery para traer todas las imputaciones de Ia periodo imputaciones, igual que el anterior pero con el estado
     * para la vista de IAs Administracion
     *
     * @param fechaInicio        fecha inicio del intervalo
     * @param fechaFin           fecha fin del intervalo>
     * @param idEstadoImputacion estado de la imputación
     * @return lista con los registros obtenidos
     **/
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND \
            ia.idEstadoImputacion = :idEstadoImputacion AND ia.observaciones IS NULL \
            """)
    List<IaPeriodoImputaciones> getAllIaPeriodoImputacionesEstadosFromAdmin(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin,
            @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Query para obtener las imputaciones de un periodo, estado y empleados determinados
     *
     * @param idEmpleados id de los empleados a obtener
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin    fecha con la que se determina el último día
     * @param estado      id del estado
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado IN :idEmpleados\
             AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.idEstadoImputacion IN :estado\
             ORDER BY ia.idCiaEmpleado, ia.fechaInicio, ia.fechaFin DESC\
            """)
    List<IaPeriodoImputaciones> getEstadosImputacionesEmpleados(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")
    Date fechaFin, @Param("estado") List<Integer> estado, @Param("idEmpleados") List<Integer> idEmpleados);

    /**
     * Query para obtener las imputaciones de un periodo y estado
     *
     * @param fechaInicio fecha con la que se determina el primer día
     * @param fechaFin    fecha con la que se determina el último día
     * @param estado      id del estado
     * @return lista con los registros obtenidos.
     */
    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE \
             ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.idEstadoImputacion IN :estado\
             ORDER BY ia.idCiaEmpleado, ia.fechaInicio, ia.fechaFin DESC\
            """)
    List<IaPeriodoImputaciones> getEstadosImputacionesAllEmpleados(@Param("fechaInicio") Date fechaInicio, @Param("fechaFin")
    Date fechaFin, @Param("estado") List<Integer> estado);

    /**
     * Consultar las imputaciones de un empleado dentro de un rango de fechas de un estado determinado con las observaciones en vacaciones
     **/
    @Query(value = """
            SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia WHERE ia.idCiaEmpleado = :idCiaEmpleado \
            AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin AND ia.observaciones = :observaciones\
            """)
    Integer getIdPeriodoImputacion(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                                   @Param("fechaInicio") Date fechaInicio,
                                   @Param("fechaFin") Date fechaFin,
                                   @Param("observaciones") String observaciones);


    ////////////// CONSULTA DE ESTADO DE VALIDACIONES RESPONSABLES TÉCNICOS ////////////////

    /**
     * Consultar los idImputacion de las imputaciones dentro de un rango de fechas de un estado determinado
     *
     * @param fechaInicio fecha donde iniciamos la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     **/
    @Query(value = """
            SELECT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE \
            ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin <= :fechaFin \
            AND ia.imputacionProyecto.idEstadoImputacion = :idEstadoImputacion AND ia.imputacionProyecto.idProyecto IN (:idProyectosRT)\
            """)
    List<Integer> getIdPeriodoImputacionByDatesAndState(@Param("fechaInicio") Date fechaInicio,
                                                        @Param("fechaFin") Date fechaFin,
                                                        @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                                        @Param("idProyectosRT") List<Integer> idProyectosRT);

    /**
     * Consultar los idImputacion de las imputaciones dentro de un rango de fechas de un estado determinado para el proyecto 0
     **/
    @Query(value = """
            SELECT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE \
            ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin <= :fechaFin \
            AND ia.imputacionProyecto.idEstadoImputacion = :idEstadoImputacion AND ia.imputacionProyecto.idProyecto = :idProyecto \
            AND ia.imputacionProyecto.periodoImputacion.idCiaEmpleado IN (:idCiaEmpleados)\
            """)
    List<Integer> getIdPeriodoImputacionByDatesAndStateAndEmpleado(@Param("fechaInicio") Date fechaInicio,
                                                                   @Param("fechaFin") Date fechaFin,
                                                                   @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                                                   @Param("idProyecto") Integer idProyecto,
                                                                   @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    @Query(value = """
            SELECT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE \
            ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio \
            AND ia.imputacionProyecto.idEstadoImputacion = :idEstadoImputacion AND ia.imputacionProyecto.idProyecto = :idProyecto \
            AND ia.imputacionProyecto.periodoImputacion.idCiaEmpleado IN (:idCiaEmpleados)\
            """)
    List<Integer> getIdPeriodoImputacionByFIniAndStateAndEmpleado(@Param("fechaInicio") Date fechaInicio,
                                                                  @Param("idEstadoImputacion") Integer idEstadoImputacion,
                                                                  @Param("idProyecto") Integer idProyecto,
                                                                  @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    @Query(value = """
            SELECT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE \
            ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio AND ia.imputacionProyecto.periodoImputacion.fechaFin <= :fechaFin \
            AND ia.imputacionProyecto.idEstadoImputacion IN (:idEstadoImputacion) AND ia.imputacionProyecto.idProyecto = :idProyecto \
            AND ia.imputacionProyecto.periodoImputacion.idCiaEmpleado IN (:idCiaEmpleados)\
            """)
    List<Integer> getIdPeriodoImputacionByDatesAndStatesAndEmpleado(@Param("fechaInicio") Date fechaInicio,
                                                                    @Param("fechaFin") Date fechaFin,
                                                                    @Param("idEstadoImputacion") List<Integer> idEstadoImputacion,
                                                                    @Param("idProyecto") Integer idProyecto,
                                                                    @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    /**
     * Consultar los idImputacion de los periodos anteriores de IAs pendientes por validar de un manager
     */
    @Query(value = "SELECT DISTINCT ia.imputacionProyecto.periodoImputacion.idPeriodoImputacion FROM IaImputacionesHoras ia WHERE " +
                   "ia.imputacionProyecto.periodoImputacion.fechaInicio >= :fechaInicio "+
                   "AND ia.imputacionProyecto.periodoImputacion.fechaFin <= :fechaFin " +
                   "AND ia.imputacionProyecto.periodoImputacion.idEstadoImputacion IN (" + IasConstants.MODIFICA + ")" +
                   "AND ia.imputacionProyecto.idProyecto IN (:idProyectos)" +
                   "AND ia.imputacionProyecto.periodoImputacion.idCiaEmpleado IN (:idCiaEmpleados)")
    List<Integer> getIdPeriodoImputacionesModificadas(@Param("fechaInicio") Date fechaInicio,
                                                      @Param("fechaFin") Date fechaFin,
                                                      @Param("idProyectos") List<Integer> idProyectos,
                                                      @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    /**
     * Query para actualizar el estado de una imputación
     *
     * @param idPeriodoImputacion id de IaImputacionesProyectos
     * @param idEstadoImputacion  id del estado de la imputación
     */
    @Modifying
    @Query(value = """
            UPDATE IaPeriodoImputaciones ia SET ia.idEstadoImputacion = :idEstadoImputacion WHERE\
             ia.idPeriodoImputacion = :idPeriodoImputacion\
            """)
    Integer validatePeriodoById(@Param("idPeriodoImputacion") Integer idPeriodoImputacion,
                                @Param("idEstadoImputacion") Integer idEstadoImputacion);

    /**
     * Consultar todas las imputaciones de un empleado en un periodo determinado
     **/
    @Query(value = """
            SELECT new es.futurespace.intranet.dto.ia.ValidacionIAsPeriodosDTO (ia.idPeriodoImputacion, \
            ia.idCiaEmpleado, ia.fechaInicio, ia.fechaFin, ia.estadoImputacion, ia.idEstadoImputacion, ia.observaciones, \
            ia.idCiaValidador, ia.empleado.nombre, ia.empleado.primerApellido, ia.empleado.segundoApellido)\
             FROM IaPeriodoImputaciones ia WHERE ia.idPeriodoImputacion = :idPeriodoImputacion \
            """)
    ValidacionIAsPeriodosDTO getIaPeriodByIdPeriodoImputacion(@Param("idPeriodoImputacion") Integer idPeriodoImputacion);

    ////////////////  CONSULTAS PARA ESTADO VALIDACIONES MANAGERS ///////////

    /**
     * Consulta dinámica para obetener los managers en un rango de fechas de periodos de validaciones
     * tiene un parámetro opcional que es una lista de ids de los managers que deseamos consultar para filtrar mas la consulta
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idsManagers este parámetro es opcional, es una lista de ids de los managers que queremos conultar
     **/
    @Query(value = """
            SELECT ia.empleado.manager FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin \
            AND ( :#{#idsManagers.isEmpty()} = true OR ia.empleado.idCiaManager IN (:idsManagers))\
            """)
    Set<EmManager> getManagersStatusValidations(@Param("fechaInicio") Date fechaInicio,
                                                @Param("fechaFin") Date fechaFin,
                                                @Param("idsManagers") List<Integer> idsManagers);


    /**
     * Consulta e los periodos de imputaciones de los empleados de un manager
     *
     * @param fechaInicio  fecha donde comienza la búsqueda
     * @param fechaFin     fecha donde acaba la búsqueda
     * @param idCiaManager id del manager a consultar
     **/
    @Query(value = """
            SELECT ia.empleado FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio \
            AND ia.fechaFin <= :fechaFin AND ia.empleado.idCiaManager = :idCiaManager\
            """)
    Set<EmEmpleados> getIdCiaEmpleadoPeriodoImputacion(@Param("fechaInicio") Date fechaInicio,
                                                       @Param("fechaFin") Date fechaFin,
                                                       @Param("idCiaManager") Integer idCiaManager);

    /**
     * Consulta los periodos de imputaciones de un empleado
     *
     * @param fechaInicio   fecha donde comienza la búsqueda
     * @param fechaFin      fecha donde acaba la búsqueda
     * @param idCiaEmpleado id del empleado a consultar
     **/

    @Query(value = """
            SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio >= :fechaInicio \
            AND ia.fechaFin <= :fechaFin AND ia.idCiaEmpleado = :idCiaEmpleado ORDER BY ia.fechaInicio\
            """)
    List<IaPeriodoImputaciones> getPeriodoByEmpleado(@Param("fechaInicio") Date fechaInicio,
                                                     @Param("fechaFin") Date fechaFin,
                                                     @Param("idCiaEmpleado") Integer idCiaEmpleado);

    /**
     * Consulta de todos los periodos dentro de un rango de fechas y
     * las devuelve ordenadas de menor a mayor
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     **/
    @Query(value = "SELECT ia FROM IaPeriodoImputaciones ia WHERE ia.fechaInicio BETWEEN :fechaInicio AND :fechaFin ORDER BY ia.fechaInicio ")
    List<IaPeriodoImputaciones> getPeridoFechas(@Param("fechaInicio") Date fechaInicio,
                                                @Param("fechaFin") Date fechaFin);


    @Query("""
            SELECT DISTINCT ip.periodoImputacion.fechaInicio, ip.periodoImputacion.fechaFin FROM IaImputacionesProyectos ip WHERE ip.periodoImputacion.fechaInicio >= :fechaInicio AND \
            ip.periodoImputacion.fechaFin <= :fechaFin AND ip.idProyecto IN (:proyectos) AND ip.idEstadoImputacion IN (:estadosImputacion) ORDER BY ip.periodoImputacion.fechaInicio\
            """)
    List<List<java.sql.Date>> findPeriodosImputacionByFechaAndEstadoAndProyecto(@Param("fechaInicio") Date fechaInicio,
                                                                                @Param("fechaFin") Date fechaFin,
                                                                                @Param("estadosImputacion") List<Integer> estadosImputacion,
                                                                                @Param("proyectos") List<Integer> proyectos);
    /**
     * Consulta de las fechas de los periodos de imputación a proyectos de los empleados pasados por parámetro
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde termina la búsqueda
     * @param estadosImputacion lista de ids de los estados de imputación a proyectos
     * @param proyectos lista de ids de proyectos
     * @param listaIdCiaEmpleados lista de los ids de empleados asociados a los demás parámetros
     * */
    @Query("""
            SELECT DISTINCT ip.periodoImputacion.fechaInicio, ip.periodoImputacion.fechaFin FROM IaImputacionesProyectos ip WHERE ip.periodoImputacion.fechaInicio >= :fechaInicio AND \
            ip.periodoImputacion.fechaFin <= :fechaFin AND ip.idProyecto IN (:proyectos) AND ip.idEstadoImputacion IN (:estadosImputacion) \
            AND ip.periodoImputacion.idCiaEmpleado IN (:empleados) ORDER BY ip.periodoImputacion.fechaInicio\
            """)
    List<List<java.sql.Date>> findPeriodosImputacionByFechaAndEstadoAndProyectoByEmpleadosList(@Param("fechaInicio") Date fechaInicio,
                                                                                               @Param("fechaFin") Date fechaFin,
                                                                                               @Param("estadosImputacion") List<Integer> estadosImputacion,
                                                                                               @Param("proyectos") List<Integer> proyectos,
                                                                                               @Param("empleados") List<Integer> listaIdCiaEmpleados);

    /**
     * Esta consulta a BBDD recupera una lista de ids de los periodos de imputación de un empleado en una fecha en
     * en concreto.
     * @param fechaInicio los ids periodoImputaciones deben de estar en un fecha igual o superior a la pasado por este parametro
     * @param fechaFin los ids periodoImputaciones deben de estar en un fecha igual o inferior a la pasado por este parametro
     * @param idCiaEmpleado el id de la compañía del empleado
     */
    @Query(value = """
            SELECT ia.idPeriodoImputacion FROM IaPeriodoImputaciones ia \
            WHERE ia.idCiaEmpleado = :idCiaEmpleado \
            AND ia.fechaInicio >= :fechaInicio AND ia.fechaFin <= :fechaFin ORDER BY ia.idPeriodoImputacion  DESC\
            """)
    List<Integer> getIdPeriodoImputacionByIdCiaEmpleado(@Param("fechaInicio") java.sql.Date fechaInicio,
                                                        @Param("fechaFin") java.sql.Date fechaFin,
                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("""
    select distinct ip.idPeriodoImputacion
    from IaImputacionesProyectos ip
    join IaPeriodoImputaciones p on p.idPeriodoImputacion = ip.idPeriodoImputacion
    where p.fechaInicio >= :fechaInicio
      and p.fechaFin <= :fechaFin
      and ip.idProyecto in :idsProyectos
""")
    List<Integer> getIdPeriodoImputacionByDatesAndProjects(@Param("fechaInicio") Date fechaInicio,
                                                           @Param("fechaFin") Date fechaFin,
                                                           @Param("idsProyectos") List<Integer> idsProyectos);


    @Query("""
   select distinct p.idPeriodoImputacion
   from IaPeriodoImputaciones p
   where p.fechaInicio >= :fechaInicio
     and p.fechaFin <= :fechaFin
     and p.idEstadoImputacion in :estados
     and p.idCiaEmpleado in :idEmpleados
""")
    List<Integer> getIdPeriodoImputacionByDatesAndStatesAndEmpleados(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin,
            @Param("estados") List<Integer> estados,
            @Param("idEmpleados") List<Integer> idEmpleados
    );
}
