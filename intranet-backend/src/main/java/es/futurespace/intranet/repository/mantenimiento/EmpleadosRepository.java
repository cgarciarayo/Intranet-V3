package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

@Repository
@Transactional
public interface EmpleadosRepository extends JpaRepository<EmEmpleados, Integer> {

    //////////////////////////////////////////////// Empleados \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @Query()
    EmEmpleados findByIdEmpleado(@Param("idEmpleado") Integer idEmpleado);

    // Obtiene la lista de empleados activos en el momento de la consulta
    @Query("SELECT e FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployees();

    /**
     * Selector de empleados, ADMIN
     * @param pageable
     * @param userTextFilter
     * @return
     */
    @Query(value="SELECT e FROM EmEmpleados e WHERE " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%) AND" +
            " (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> getEmpleadosActivosByNombreAndIdCiaEmpleado(Pageable pageable,
                                          @Param("userTextFilter") String userTextFilter);

    @Query(value="SELECT e FROM EmEmpleados e WHERE " +
            " (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> getEmpleadosActivos(Pageable pageable);

    @Query(value="SELECT e FROM EmEmpleados e WHERE " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getEmpleadosByNombreAndIdCiaEmpleado(Pageable pageable,
                                                                  @Param("userTextFilter") String userTextFilter);

    @Query(value="SELECT * FROM EM_EMPLEADOS", nativeQuery = true)
    Page<EmEmpleados> getEmpleados(Pageable pageable);

    /**
     * Selector de empleados, Manager
     * @param idCiaManager
     * @return
     */
    @Query(value="SELECT e FROM EmEmpleados e WHERE " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%) AND" +
            " (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)" +
            " AND e.idCiaManager =:idCiaManager")
    Page<EmEmpleados> getEmpleadosActivosByNombreAndIdCiaEmpleadoAndManager(Pageable pageable,
                                                                  @Param("userTextFilter") String userTextFilter,
                                                                            @Param("idCiaManager") Integer idCiaManager);

    @Query(value="SELECT e FROM EmEmpleados e WHERE " +
            " (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)" +
            " AND e.idCiaManager =:idCiaManager")
    Page<EmEmpleados> getEmpleadosActivosByManager(Pageable pageable,
                                                    @Param("idCiaManager") Integer idCiaManager);

    @Query(value="SELECT e FROM EmEmpleados e WHERE " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)" +
            " AND e.idCiaManager =:idCiaManager")
    Page<EmEmpleados> getEmpleadosByNombreAndIdCiaEmpleadoAndManager(Pageable pageable,
                                                                     @Param("userTextFilter") String userTextFilter,
                                                                     @Param("idCiaManager") Integer idCiaManager);

    @Query(value="SELECT e FROM EmEmpleados e WHERE e.idCiaManager =:idCiaManager " +
            "AND e.idCiaManager =:idCiaManager")
    Page<EmEmpleados> getEmEmpleadosByManager(Pageable pageable, @Param("idCiaManager") Integer idCiaManager);

    /**
     * Querys para validadores - SELECTOR DE EMPLEADOS
     * @param pageable
     * @return
     */
    @Query("SELECT e FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in (5,6,8,9,12,13,14,15,16,17,20,21) or 9 in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado))and (e.fechaBajaCia is NULL or e.fechaBajaCia " +
            ">= current_date) ORDER BY e.idCiaEmpleado ")
    Page<EmEmpleados> getEmpleadosValidadoresActivos(Pageable pageable);

    @Query("SELECT e FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in (5,6,8,9,12,13,14,15,16,17,20,21) or 9 in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado)) and " +
            "(e.fechaBajaCia is NULL or e.fechaBajaCia >= current_date) and " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)" +
            " ORDER BY e.idCiaEmpleado ")
    Page<EmEmpleados> getEmpleadosValidadoresActivosByNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query("SELECT e FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in (5,6,8,9,12,13,14,15,16,17,20,21) or 9 in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado)) ORDER BY e.idCiaEmpleado ")
    Page<EmEmpleados> getEmpleadosValidadores(Pageable pageable);

    @Query("SELECT e FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in (5,6,8,9,12,13,14,15,16,17,20,21) or 9 in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado)) and " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)" +
            " ORDER BY e.idCiaEmpleado ")
    Page<EmEmpleados> getEmpleadosValidadoresByNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    /**
     * Querys para jefes de proyectos - SELECTOR DE EMPLEADOS
     * @param idCiaRT
     * @return
     */

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT )")
    Page<EmEmpleados> getEmpleadosByRT(Pageable page, @Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) and" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getEmpleadosByRTAndNombreAndIdCiaEmpleado(Pageable page, @Param("idCiaRT") Integer idCiaRT, @Param("userTextFilter") String userTExtFilter);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) AND " +
            "(e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> getEmpleadosActivosByRT(Pageable page, @Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) and" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%) AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> getEmpleadosActivosByRTAndNombreAndIdCiaEmpleado(Pageable page, @Param("idCiaRT") Integer idCiaRT, @Param("userTextFilter") String userTExtFilter);


    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC )")
    Page<EmEmpleados> getEmpleadosByRC(Pageable page, @Param("idCiaRC") Integer idCiaRC);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC ) and" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getEmpleadosByRCAndNombreAndIdCiaEmpleado(Pageable page, @Param("idCiaRC") Integer idCiaRC, @Param("userTextFilter") String userTExtFilter);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC ) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> getEmpleadosActivosByRC(Pageable page, @Param("idCiaRC") Integer idCiaRC);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC ) and" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%) AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> getEmpleadosActivosByRCAndNombreAndIdCiaEmpleado(Pageable page, @Param("idCiaRC") Integer idCiaRC, @Param("userTextFilter") String userTExtFilter);


    /**
     * Selector de empleados RTs, RCs
     * @return
     */
    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (7)) AND " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesComercialesActivosAndNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (7)) AND " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesComercialesAndNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (7))")
    Page<EmEmpleados> getResponsablesComercialesActivos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (7))")
    Page<EmEmpleados> getResponsablesComerciales(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (5)) AND " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesTecnicosActivosAndNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (5)) AND " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesTecnicosAndNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (5))")
    Page<EmEmpleados> getResponsablesTecnicosActivos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (6))")
    Page<EmEmpleados> getResponsablesTecnicos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (6)) AND " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getManagersActivosAndNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (6)) AND " +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%)")
    Page<EmEmpleados> getManagersAndNombreAndIdCiaEmpleado(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (6))")
    Page<EmEmpleados> getManagersActivos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN (6))")
    Page<EmEmpleados> getManagers(Pageable pageable);








    // Obtiene la lista de empleados activos en el momento de la consulta filtrando por idCiaEmpleado
    @Query("SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idsCiaEmpleados) AND e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployeesByIdCia(@Param("idsCiaEmpleados") List<Integer> idsCiaEmpleados);

    // Obtiene la lista de empleados activos en el momento de la consulta filtrando por idCiaEmpleado limitada a unos campos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idsCiaEmpleados) AND e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployeesByIdCiaLimited(@Param("idsCiaEmpleados") List<Integer> idsCiaEmpleados);

    // Obtiene la lista de empleados filtrando por idCiaEmpleado
    @Query("SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:empleadosIds)")
    List<EmEmpleados> getAllEmployeesByIdCia(@Param("empleadosIds") List<Integer> empleadosIds);

    /* Obtiene la lista de empleados activos (capados*) en el momento de la consulta
    (*)Los datos que contiene cada empleado son: idCia, nombre, apellidos e email
     */
    @Query(value = "SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployeesLimited();

    /* Obtiene la lista de empleados activos (capados*) en el momento de la consulta */
    @Query(value = "SELECT NEW EmEmpleados(e.idEmpleado, e.idCiaEmpleado, e.idCiaManager, e.nombre, e.primerApellido, e.segundoApellido, " +
            "e.email, e.idPuesto, e.horasSemanales, e.fechaAltaCia, e.fechaBajaCia, e.diasVacacionesPasado, " +
            "e.vacacionesPasadoNoCaducan, e.diasVacacionesPresente, e.diasVacacionesFuturo, e.idOficina, e.tarjeta, " +
            "e.accesoCPD, e.accesoAlmacen, e.excluidoNotificaciones)" +
            "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployeesLimitedViewEmpleados();

    /* Obtiene la lista de empleados activos e inactivos (capados) en el momento de la consulta */
    @Query(value = "SELECT NEW EmEmpleados(e.idEmpleado, e.idCiaEmpleado, e.idCiaManager, e.nombre, e.primerApellido, e.segundoApellido, " +
            "e.email, e.idPuesto, e.horasSemanales, e.fechaAltaCia, e.fechaBajaCia, e.diasVacacionesPasado, " +
            "e.vacacionesPasadoNoCaducan, e.diasVacacionesPresente, e.diasVacacionesFuturo, e.idOficina, e.tarjeta, " +
            "e.accesoCPD, e.accesoAlmacen, e.excluidoNotificaciones) FROM EmEmpleados e")
    List<EmEmpleados> getAllEmployeesLimited();

    /* Obtiene una lista de empleados activos (capados*) en un rango de fechas
     (*)Los datos que contiene cada empleado son: idCia, nombre, apellidos e email
     */
    @Query(value = "SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            "FROM EmEmpleados e WHERE e.fechaAltaCia <= :fechaFin AND (e.fechaBajaCia IS NULL" +
            " OR (e.fechaBajaCia BETWEEN :fechaInicio AND :fechaFin))")
    List<EmEmpleados> getAllActiveEmployeesOnDateRangeLimited(@Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);

    // Obtiene una lista de empleados activos en un rango de fechas a partir del idCia
    @Query("SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idsCiaEmpleados) AND e.fechaAltaCia <= :fechaFin " +
            "AND (e.fechaBajaCia IS NULL OR (e.fechaBajaCia BETWEEN :fechaInicio AND :fechaFin))")
    List<EmEmpleados> getAllActiveEmployeesOnDateRangeByIdCIa(@Param("idsCiaEmpleados") List<Integer> idsCiaEmpleados,
                                                              @Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);

    // Obtiene un empleado por su idCia
    EmEmpleados findByIdCiaEmpleado(Integer idCiaEmpleado);

    //Obtiene una lista de empleados por su idCiaManager
    @Query(value = "Select new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "from EmEmpleados e where e.idCiaManager = :idCiaManager")
    List<EmEmpleados> getEmployeeByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);

    //Obtiene una lista de empleados desde una lista de Managers
    @Query(value = "Select e from EmEmpleados e where e.idCiaManager in (:idManagersList)")
    List<EmEmpleados> getEmployeesByManagers(@Param("idManagersList") List<Integer> idManagersList);

    //Obtiene una lista de empleados por su idCiaManager
    @Query(value = "Select e.idCiaEmpleado from EmEmpleados e where e.idCiaManager = :idCiaManager")
    List<Integer> getEmployeeIdCiaByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);

    /* Obtiene un empleado (capado*) a través de su id Cia
     (*)Los datos que contiene el empleado son: idCia, nombre, apellidos e email
     */
    @Query(value = "Select new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            "FROM EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado ")
    EmEmpleados findByIdCiaEmpleadoLimited(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    // Obtiene una lista de correos de los empleados activos
    @Query(value = "SELECT e.email FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL")
    List<Object> getEmailsListOfActivesEmployees();

    // Obtiene una lista de correos de los empleados activos exceptuando el del empleado con el idCia que se indica
    @Query(value = "SELECT e.email FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL " +
            "AND e.idCiaEmpleado NOT IN (:idCiaEmpleado)")
    List<Object> getEmailsListOfActivesEmployeesExceptIdCiaEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    // Actualiza los datos de un empleado
    @Modifying
    @Query(value = "UPDATE EmEmpleados e SET e.tarjeta = :tarjeta, e.horasSemanales = :horasSemanales," +
            " e.fechaAltaCia = :fechaAltaCia, e.fechaBajaCia = :fechaBajaCia, e.nombre = :nombre," +
            " e.primerApellido = :primerApellido, e.segundoApellido = :segundoApellido, e.email = :email," +
            " e.idPuesto = :idPuesto, e.idOficina = :idOficina, e.excluidoNotificaciones = :excluidoNotificaciones," +
            " e.idCiaManager = :idCiaManager, e.diasVacacionesPasado = :diasVacacionesPasado," +
            " e.vacacionesPasadoNoCaducan = :vacacionesPasadoNoCaducan, e.diasVacacionesPresente = :diasVacacionesPresente," +
            " e.diasVacacionesFuturo = :diasVacacionesFuturo, e.diasVacacionesTotal = :diasVacacionesTotales, e.idCiaUsuarioModi = :idCiaUsuarioModi," +
            "e.accesoCPD = :accesoCPD, e.accesoAlmacen = :accesoAlmacen" + " WHERE e.idCiaEmpleado = :idCiaEmpleado")
    void updateEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                        @Param("tarjeta") String tarjeta,
                        @Param("accesoCPD") boolean accesoCPD,
                        @Param("accesoAlmacen") boolean accesoAlmacen,
                        @Param("horasSemanales") BigDecimal horasSemanales,
                        @Param("fechaAltaCia") Date fechaAltaCia,
                        @Param("fechaBajaCia") Date fechaBajaCia,
                        @Param("nombre") String nombre,
                        @Param("primerApellido") String primerApellido,
                        @Param("segundoApellido") String segundoApellido,
                        @Param("email") String email,
                        @Param("idPuesto") Integer idPuesto,
                        @Param("idOficina") Integer idOficina,
                        @Param("excluidoNotificaciones") boolean excluidoNotificaciones,
                        @Param("idCiaManager") Integer idCiaManager,
                        @Param("diasVacacionesPasado") Integer diasVacacionesPasado,
                        @Param("vacacionesPasadoNoCaducan") boolean vacacionesPasadoNoCaducan,
                        @Param("diasVacacionesPresente") Integer diasVacacionesPresente,
                        @Param("diasVacacionesFuturo") Integer diasVacacionesFuturo,
                        @Param("diasVacacionesTotales") Integer diasVacacionesTotales,
                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Actualiza los dias de sobreesfuerzo del empleado
    @Modifying
    @Query(value = "UPDATE EmEmpleados em SET em.diasSobreesfuerzo = :diasSobreesfuerzo, em.diasVacacionesTotal = :diasVacacionesTotal, " +
            "em.idCiaUsuarioModi = :idCiaUsuarioModi WHERE em.idCiaEmpleado = :idCiaEmpleado")
    Integer updateDiasSobreesfuerzoEmpleado(@Param("diasSobreesfuerzo") Integer diasSobreesfuerzo, @Param("diasVacacionesTotal") Integer diasVacacionesTotal, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, @Param("idCiaEmpleado") Integer idCiaEmpleado);

    // Actualiza el idCiaManager del empleado
    @Modifying
    @Query(value = "UPDATE EmEmpleados em SET em.idCiaManager = :idCiaManager, em.fechaModi = :fechaModi, " +
            "em.idCiaUsuarioModi = :idCiaUsuarioModi WHERE em.idCiaEmpleado = :idCiaEmpleado")
    Integer updateIdCiaManagerEmpleado(@Param("idCiaManager") Integer idCiaManager, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, @Param("fechaModi") Timestamp fechaModi, @Param("idCiaEmpleado") Integer idCiaEmpleado);


    ///////////////////////////////////////// Empleados por Manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Obtiene una lista con todos los empleados activos que son managers y los que están inactivos y siguen estando
    // asignados como manager de alguien, utilizando como criterio si tienen el rol de manager o si están asignados en
    // el idCiaManager de algún empleado activo. Aquellos empleados que se tengan a si mismos como managers se excluyen
    // de la consulta, se presupone que son registros incorrectos que quedaron alli durante las pruebas de depuración
    @Query(value = "SELECT * FROM EM_EMPLEADOS e WHERE ((idCiaEmpleado IN (SELECT DISTINCT idCiaManager FROM EM_EMPLEADOS" +
            " WHERE idCiaManager IS NOT NULL AND (fechaBajaCia IS NULL OR fechaBajaCia >= current_date())) OR " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EM_ROLES_EMPLEADO ere WHERE ere.idRol IN (6))) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= current_date()) OR (idCiaEmpleado IN (SELECT DISTINCT " +
            "idCiaManager FROM EM_EMPLEADOS WHERE idCiaManager IS NOT NULL AND (fechaBajaCia IS NULL OR fechaBajaCia " +
            ">= current_date())) AND (fechaBajaCia IS NOT NULL AND fechaBajaCia < current_date()))) AND " +
            "IF(ISNULL(e.idCiaManager) ,TRUE,e.idCiaEmpleado <> e.idCiaManager) ORDER BY e.idCiaEmpleado;"
            , nativeQuery = true)
    List<EmEmpleados> findAllManagers();

    //Obtiene una lista con todos los empleados activos que son managers, utilizando como criterio si tienen el rol de
    // manager o si estan asignados en el idCiaManager de algun empleado activo. Aquellos empleados que se tengan a si
    // mismos como managers se excluyen de la consulta, se presupone que son registros incorrectos que quedaron alli
    // durante las pruebas de depuración
    @Query(value = "SELECT * FROM EM_EMPLEADOS e WHERE (idCiaEmpleado IN (SELECT DISTINCT idCiaManager FROM EM_EMPLEADOS" +
            " WHERE idCiaManager IS NOT NULL AND (fechaBajaCia IS NULL OR fechaBajaCia >= current_date())) OR " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EM_ROLES_EMPLEADO ere WHERE ere.idRol IN (6))) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= current_date()) AND " +
            "IF(ISNULL(e.idCiaManager) ,TRUE,e.idCiaEmpleado <> e.idCiaManager) ORDER BY e.idCiaEmpleado ASC;"
            , nativeQuery = true)
    List<EmEmpleados> findAllActiveManagers();

    // Obtiene una lista con los empleados activos en un rango de fechas asociados a un manager
    @Query("SELECT e FROM EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND e.fechaAltaCia <= :fechaFin" +
            " AND (e.fechaBajaCia IS NULL OR (e.fechaBajaCia BETWEEN :fechaInicio AND :fechaFin))")
    List<EmEmpleados> findEmployeesByIdCiaManagerOnDateRange(@Param("fechaInicio") Date fechaInicio,
                                                             @Param("fechaFin") Date fechaFin,
                                                             @Param("idsCiaManagers") List<Integer> idsCiaManagers);

    //Obtiene solo los idCia de los empleados asignados a un determinado manager
    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers)" +
            " AND e.fechaBajaCia is NULL " +
            "OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=CURRENT_DATE)" +
            " ORDER BY e.idCiaManager")
    List<Integer> findIdsCiaEmpleadoManagerByIdCiaManager(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

    // Obtiene el número de empleados asignados a un manager, como parámetro necesita el idCiaEmpleado del empleado que
    //es manager
    @Query(value = "SELECT count(e) FROM EmEmpleados e WHERE e.idCiaManager = :idCiaManager " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)")
    Integer countEmployeesAssigned2Manager(@Param("idCiaManager") Integer idCiaManager);

    //Buscar a los empleados activos que pueden ser asignados a un manager a partir de su idCiaManager, en la lista no
    // aparecerán los que tengan como idCiaManager un Null (el presidente por ejemplo), ni tampoco el propio manager (
    // un empleado no se puede asignar a si mismo como manager). Igualmente, por si acaso, se comprueba que no tenga el
    // idPuesto 20, que es el del presidente
    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> 20 AND " +
            "(e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> findActiveEmpleadosCanBeAssigned2ThisManager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> 20 AND " +
            "(e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosActivosQuePuedenSerAsignadosAEsteManager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> 20 ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosQuePuedenSerAsignadosAEsteManager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> 20 AND " +
            "(e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE) AND " +
            "(CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosActivosQuePuedenSerAsignadosAEsteManagerPorNombreOIdCia(@Param("idCiaManager")Integer idCiaManager,
                                                                                          @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> 20 AND " +
            "(CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter%) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosQuePuedenSerAsignadosAEsteManagerPorNombreOIdCia(@Param("idCiaManager") Integer idCiaManager,
                                                                                   @Param("userTextFilter") String userTextFilter);




    //////////////////////////////////////////////// Puestos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    // Obtiene una lista de empleados en función del id del puesto
    @Query("SELECT new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            " FROM EmEmpleados e WHERE e.idPuesto = :idPuesto ORDER BY e.idCiaEmpleado")
    List<EmEmpleados> findEmpleadoByIdPuesto(@Param("idPuesto") Integer idPuesto);

    @Query("SELECT new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            " FROM EmEmpleados e WHERE e.idPuesto =15 or e.idPuesto = 21 ORDER BY e.idCiaEmpleado")
    List<EmEmpleados> findEmpleadoByIdPuestoTamSdm();

    ///////////////////////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /* Obtiene una lista de empleados (capados*) a partir del idRol indicado
     (*)Los datos que contiene cada empleado son: idCia, nombre, apellidos e email
     */
    @Query("SELECT e FROM EmEmpleados e JOIN e.roles  ea WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)" +
            " AND (ea.idRol = :idRol) ORDER BY e.idCiaEmpleado ")
    List<EmEmpleados> findEmpleadosWithIdRol(@Param("idRol") Integer idRol);

    // Obtiene la lista de empleados que no contiene el idRol indicado y que no tengan el puesto
    //     de "Developer" o "Presales"
    @Query("SELECT e" +
            " FROM EmEmpleados e WHERE e.idPuesto NOT IN (0)" +
            " AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE )" +
            " AND e.idCiaEmpleado NOT IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere" +
            " WHERE ere.idRol IN (:idRol)) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> findEmpleadosWithoutConsultedIdRol(@Param("idRol") Integer idRol);

    /* Obtiene la lista de empleados que tiene más roles que el de "ROL_USER" y que no tengan el puesto
       de "Developer" o "Presales"
     */
    @Query("SELECT e" +
            " FROM EmEmpleados e WHERE e.idPuesto NOT IN (0)" +
            " AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)" +
            " AND e.idCiaEmpleado IN" +
            " (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol NOT IN (8))" +
            " ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> findEmpleadosWithMoreThanUserRole();

    ////////////////////////////////////////////// Cuenta Bancaria \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    // Actualiza la cuenta bancaria del empleado que realiza la solicitud desde "Cambio Cuenta Bancaria"
    @Modifying
    @Query("UPDATE EmEmpleados e SET e.cuentaBancaria =:encriptada  WHERE e.idCiaEmpleado =:idEmpleadoCia")
    void updateCuenta(@Param("idEmpleadoCia") Integer idEmpleadoCia, @Param("encriptada") String encriptada);

    ///////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    @Query("SELECT e.diasVacacionesPasado FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findPastVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Query("SELECT e.diasVacacionesPresente FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findPresentVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Query("SELECT e.diasSobreesfuerzo FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findOverexertionVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Modifying
    @Query("UPDATE EmEmpleados e SET e.diasVacacionesPasado =:diasVacacionesPasado, e.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE e.idCiaEmpleado = :idEmpleadoCia")
    void updatePastVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                        @Param("diasVacacionesPasado") Integer diasVacacionesPasado,
                                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query("UPDATE EmEmpleados e SET e.diasVacacionesPresente =:diasVacacionesPresente, e.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE e.idCiaEmpleado = :idEmpleadoCia")
    void updatePresentVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                           @Param("diasVacacionesPresente") Integer diasVacacionesPresente,
                                           @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query("UPDATE EmEmpleados e SET e.diasSobreesfuerzo =:diasSobreesfuerzo, e.idCiaUsuarioModi = :idCiaUsuarioModi " +
            "WHERE e.idCiaEmpleado = :idEmpleadoCia")
    void updateOverexertionDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                        @Param("diasSobreesfuerzo") Integer diasSobreesfuerzo,
                                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Establece el contador de diasVacacionesPasado a 0 a todos los empleado que tengan dias de vacaciones del año anterio
    // y ademas esos dias caduquen (flag vacacionesPasadoNoCaducan false)
    @Modifying
    @Query("UPDATE EmEmpleados e SET e.diasVacacionesPasado = 0, e.idCiaUsuarioModi = :idCiaUsuarioModi  " +
            "WHERE e.diasVacacionesPasado > 0 AND e.vacacionesPasadoNoCaducan = false AND e.fechaBajaCia IS null")
    void resetPastVacationDaysCounterAllEmployees(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Actualiza los contadores de vacaciones de todos los empelados en año nuevo
    @Modifying
    @Query("UPDATE EmEmpleados e SET " +
            "e.diasVacacionesPasado = e.diasVacacionesPresente, " +
            "e.diasVacacionesPresente = e.diasVacacionesFuturo, " +
            "e.diasVacacionesFuturo = 0, " +
            "e.diasVacacionesTotal = e.diasVacacionesPasado + e.diasVacacionesPresente, " +
            "e.idCiaUsuarioModi = :idCiaUsuarioModi  " +
            "WHERE e.fechaBajaCia IS null")
    void updateVacationDaysCountersNewYear(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Query("SELECT e FROM EmEmpleados e WHERE :fechaInicio <= e.fechaBajaCia AND e.fechaBajaCia <= :fechaFin")
    List<EmEmpleados> getDischargedEmployeesBetweenDates(Date fechaInicio, Date fechaFin);


    ///////////////////////////////////////////// Pendiente de Revisión \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @Query("SELECT e FROM EmEmpleados e WHERE e.email = :email AND (e.fechaBajaCia is null OR e.fechaBajaCia >= current_date)")
    EmEmpleados findByEmailAndActive(@Param("email") String email);

    @Query("SELECT e from EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND (e.fechaBajaCia is NULL)" +
            "ORDER BY e.idCiaManager")
    List<EmEmpleados> findEmpleadoByIdCiaManager(@Param("idsCiaManagers") List<Integer> idsCiaManagers);


    @Query("SELECT NEW EmEmpleados(e.idEmpleado, e.idCiaEmpleado, e.idCiaManager, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "from EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND (e.fechaBajaCia is NULL)" +
            "ORDER BY e.idCiaManager")
    List<EmEmpleados> findEmpleadoByIdCiaManagerLimited(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

    @Query(value = "SELECT DISTINCT e.idCiaManager FROM EmEmpleados e WHERE e.idCiaManager IS NOT NULL " +
            "AND e.fechaBajaCia is NULL OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=current_date)" +
            "ORDER BY e.idCiaManager")
    List<Integer> findAllIdCiaManagersActive();


    ///////////////////////////////////////////// Proyectos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN " +
            "(SELECT et.empleado.idCiaEmpleado FROM PrEquiposTrabajo et WHERE et.idEquipoTrabajo IN(:idEquipostrabajo))")
    List<EmEmpleados> findEmpleadosfromWorkTeam(@Param("idEquipostrabajo") List<Integer> idEquipostrabajo);

    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaEmpleado IN " +
            "(SELECT et.empleado.idCiaEmpleado FROM PrEquiposTrabajo et WHERE et.idProyecto IN(:idProyectos))")
    List<Integer> findIdsCiaEmpleadosfromWorkTeamByIdProject(@Param("idProyectos") List<Integer> idProyectos);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN " +
            "(SELECT et.empleado.idCiaEmpleado FROM PrEquiposTrabajo et WHERE et.idProyecto IN(:idProyectos))")
    List<EmEmpleados> findEmpleadosfromWorkTeamByIdProject(@Param("idProyectos") List<Integer> idProyectos);

    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaManager = :idCiaManager AND e.fechaBajaCia is NULL " +
            "OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=current_date)")
    List<Integer> findIdCiaEmpleadoByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e " +
            "WHERE e.idCiaEmpleado IN (SELECT DISTINCT cli.idCiaEmpleadoTamSdm FROM ClClientes cli " +
            "WHERE cli.idCliente IN (SELECT DISTINCT p.idCliente FROM PrProyectos p WHERE p.idProyecto= :idProyecto ) )")
    List<EmEmpleados> getTAMProyecto(@Param("idProyecto") Integer idProyecto);

    @Query(value = "SELECT e FROM EmEmpleados e " +
            "WHERE e.idCiaEmpleado IN (SELECT DISTINCT ue.idCiaPM  FROM  CtUnidadesEjecucion ue WHERE ue.idUnidadEjecucion IN" +
            " (SELECT DISTINCT p.idUnidadEjecucion FROM PrProyectos p WHERE p.idProyecto = :idProyecto))")
    List<EmEmpleados> getPMProyecto(@Param("idProyecto") Integer idProyecto);

    /**
     * Esta query busca aquellos empleados activos que ocupen un puésto dentro de la lista
     * (5,6,8,9,12,13,14,15,16,17,20,21) o que tengan el rol de validador (9).
     *
     * @return una lista con los empleados, que según los criterios actuales, pueden ser validadores de un proyecto
     */
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in (5,6,8,9,12,13,14,15,16,17,20,21) or 9 in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado))and (e.fechaBajaCia is NULL or e.fechaBajaCia " +
            ">= current_date) ORDER BY e.idCiaEmpleado ")
    List<EmEmpleados> findEmpleadosCanBeValidators();

    ///////////////////////////////////////////// Fichajes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.tarjeta = :tarjeta AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >=current_date)")
    List<EmEmpleados> findEmpleadoByTarjeta(@Param("tarjeta") String tarjeta);

    //Obtiene una lista de empleados activos con tarjeta de empleado en el momento de la consulta
    @Query("SELECT e FROM EmEmpleados e WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE AND e.tarjeta IS NOT NULL)")
    List<EmEmpleados> getAllActiveEmployeesWithCard();

    //////////////////////////////////////////////////Responsables////////////////////////////////////////////////////////

    //Devuelve una lista con todos los responsables técnicos de los proyectos que hay activos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados as e WHERE e.idCiaEmpleado IN (SELECT p.idCiaRT FROM PrProyectos as p WHERE " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6))")
    List<EmEmpleados> getAllRtsFromActiveProjects();

    //Devuelve una lista con todos los responsables técnicos de todos los proyectos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados as e WHERE e.idCiaEmpleado IN (SELECT p.idCiaRT FROM PrProyectos as p)")
    List<EmEmpleados> getAllRtsFromAllProjects();

    //Devuelve una lista de empleados de los proyectos que se es responsable técnico
    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT IN (:idRTList) )")
    List<EmEmpleados> getEmployeesByRTList(@Param("idRTList") List<Integer> idRTList);

    //Devuelve una lista con todos los responsables comerciales de los proyectos que hay activos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados as e WHERE e.idCiaEmpleado IN (SELECT p.idCiaRC FROM PrProyectos as p WHERE " +
            "(p.idEstadoProyecto=3 OR p.idEstadoProyecto=4 OR p.idEstadoProyecto=6))")
    List<EmEmpleados> getAllRcsFromActiveProjects();

    //Devuelve una lista con todos los responsables comerciales de todos los proyectos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados as e WHERE e.idCiaEmpleado IN (SELECT p.idCiaRC FROM PrProyectos as p)")
    List<EmEmpleados> getAllRcsFromAllProjects();

    /**
     * Busca el idCiaEmpleado a partir del email del empleado
     *
     * @param email
     * @return idCiaEmpleado
     */
    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.email = :email ORDER BY e.fechaAltaCia DESC")
    List<Integer> findIdByEmail(@Param("email") String email);

    /**
     * Busca los empleados que tienen el rol Responsable Técnico
     *
     * @param idCiaRtsByRol los idCias de los empleados que tienen el rol
     * @return una lista de RTs
     */
    @Query(value = "SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)"
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND e.idCiaEmpleado IN (:idCiaRtsByRol)")
    List<EmEmpleados> getAllRts(@Param("idCiaRtsByRol") List<Integer> idCiaRtsByRol);

    /**
     * Busca los empleados que tienen el rol Responsable Comercial
     *
     * @param idCiaRcsByRol los idCias de los empleados que tienen el rol
     * @return una lista de RCs
     */
    @Query(value = "SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)"
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND e.idCiaEmpleado IN (:idCiaRcsByRol)")
    List<EmEmpleados> getAllRcs(@Param("idCiaRcsByRol") List<Integer> idCiaRcsByRol);

    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados as e " +
            "WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<Integer> getAllIdCiaEmpleadoActive();

    //Obtiene el nombre y apellidos de un empleado por su idCia
    @Query(value = "Select new EmEmpleados(e.nombre, e.primerApellido, e.segundoApellido) " +
            "from EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado")
    EmEmpleados getEmployeeNameByidCia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            "FROM EmEmpleados e WHERE e.idCiaEmpleado = :idCiaEmpleado")
    EmEmpleados getEmployeeByidCia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT e.idPuesto FROM EmEmpleados e WHERE e.idCiaEmpleado=:idCiaEmpleado")
    Integer findTipoCategoria(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(nativeQuery = true, value = "SELECT idPuesto FROM EM_EMPLEADOS_H WHERE idCiaEmpleado=:idCiaEmpleado AND idPuesto <> :puestoActual " +
            "AND fechaModi >= :fechaIa ORDER BY fechaModi ASC LIMIT 1")
    Integer findTipoCategoriaHistorico(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("puestoActual") Integer puestoActual, @Param("fechaIa") Date fechaIa);
}
