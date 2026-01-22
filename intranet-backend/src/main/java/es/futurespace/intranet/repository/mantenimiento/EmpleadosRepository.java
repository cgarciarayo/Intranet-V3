package es.futurespace.intranet.repository.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import es.futurespace.intranet.utils.constants.ProyectosConstants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface EmpleadosRepository extends JpaRepository<EmEmpleados, Integer> {

    //////////////////////////////////////////////// Empleados \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    // Obtiene la lista de empleados activos en el momento de la consulta
    @Query("SELECT e FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployees();

    // Obtiene la lista de empleados activos en el momento de la consulta que no sean becarios
    @Query("SELECT e FROM EmEmpleados e WHERE e.idPuesto !=" + EmpleadoConstants.BECARIO + "AND e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployeesNoInterns();

    /**
     * Selector de empleados, ADMIN
     * @param pageable
     * @param userTextFilter
     * @return
     */
    @Query(value= """
            SELECT e FROM EmEmpleados e WHERE\
             (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
             OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) AND\
             (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByNombreAndIdCiaEmpleado(Pageable pageable,
                                                                  @Param("userTextFilter") String userTextFilter);

    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE \
             (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    Page<EmEmpleados> getEmpleadosActivos(Pageable pageable);

    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE\
             (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
             OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)
            """)
    Page<EmEmpleados> getEmpleadosByNombreAndIdCiaEmpleado(Pageable pageable,
                                                           @Param("userTextFilter") String userTextFilter);

    @Query(value="SELECT e FROM EmEmpleados e where e.idCiaEmpleado IN (:idCiaEmpleados)")
    Page<EmEmpleados> getEmpleadosByIdCiaList(Pageable pageable, @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    /**
     * Selector de empleados, ADMIN
     * @param pageable
     * @param userTextFilter
     * @return
     */
    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
             OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) AND\
             (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE) AND e.idCiaEmpleado IN (:idCiaEmpleados)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByNombreAndIdCiaEmpleadoByIdCiaList(Pageable pageable,
                                                                             @Param("userTextFilter") String userTextFilter, @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE \
             (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE) AND e.idCiaEmpleado IN (:idCiaEmpleados)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByIdCiaList(Pageable pageable, @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) AND e.idCiaEmpleado IN (:idCiaEmpleados)\
            """)
    Page<EmEmpleados> getEmpleadosByNombreAndIdCiaEmpleadoByIdCiaList(Pageable pageable,
                                                                      @Param("userTextFilter") String userTextFilter,
                                                                      @Param("idCiaEmpleados") List<Integer> idCiaEmpleados);

    @Query("SELECT em FROM EmEmpleados em")
    Page<EmEmpleados> getEmpleados(Pageable pageable);

    /**
     * Selector de empleados, Manager
     * @param idCiaManager
     * @return
     */
    @Query(value= """
            SELECT e FROM EmEmpleados e WHERE\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
            OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) AND\
            (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            AND e.idCiaManager =:idCiaManager\
            """)
    Page<EmEmpleados> getEmpleadosActivosByNombreAndIdCiaEmpleadoAndManagerAndApellidos(Pageable pageable,
                                                                                        @Param("userTextFilter") String userTextFilter,
                                                                                        @Param("idCiaManager") Integer idCiaManager);

    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE \
             (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
             AND e.idCiaManager =:idCiaManager\
            """)
    Page<EmEmpleados> getEmpleadosActivosByManager(Pageable pageable,
                                                   @Param("idCiaManager") Integer idCiaManager);

    @Query(value= """
            SELECT e FROM EmEmpleados e WHERE\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
            OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)\
             AND e.idCiaManager =:idCiaManager\
            """)
    Page<EmEmpleados> getEmpleadosByNombreAndIdCiaEmpleadoAndManagerAndApellidos(Pageable pageable,
                                                                                 @Param("userTextFilter") String userTextFilter,
                                                                                 @Param("idCiaManager") Integer idCiaManager);

    @Query(value="""
            SELECT e FROM EmEmpleados e WHERE e.idCiaManager =:idCiaManager \
            AND e.idCiaManager =:idCiaManager\
            """)
    Page<EmEmpleados> getEmEmpleadosByManager(Pageable pageable, @Param("idCiaManager") Integer idCiaManager);

    /**
     * Querys para jefes de proyectos - SELECTOR DE EMPLEADOS
     * @param idCiaRT
     * @return
     */

    @Query(value = """
            SELECT DISTINCT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) AND \
            (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    List<Integer> getIdCiaEmpleadosActiveListByRT(@Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT )")
    Page<EmEmpleados> getEmpleadosByRT(Pageable page, @Param("idCiaRT") Integer idCiaRT);

    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT )")
    List<Integer> getIdCiaEmpleadosListByIdCiaRT(@Param("idCiaRT") Integer idCiaRT);

    @Query("SELECT e.idCiaEmpleado FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in ("+ EmpleadoConstants.BECARIO +","+EmpleadoConstants.DESIGNER+","+EmpleadoConstants.RRHH+","+EmpleadoConstants.DIRECTOR+","+EmpleadoConstants.PM+","+EmpleadoConstants.PL+","+EmpleadoConstants.SPECIALIST+","+EmpleadoConstants.TAM+","+EmpleadoConstants.ANALISTA_INTELIGENCIA+","+EmpleadoConstants.VICEPRESIDENTE+","+EmpleadoConstants.PRESIDENTE+","+EmpleadoConstants.SDM+") or "+EmpleadoConstants.DIRECTOR+" in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado)) ORDER BY e.idCiaEmpleado ")
    List<Integer> getIdCiaEmpleadosListByIdCiaValidador(@Param("idCiaValidador") Integer idCiaValidador);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) and\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%
            OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%
            )\
            """)
    Page<EmEmpleados> getEmpleadosByRTAndNombreAndIdCiaEmpleadoAndApellidos(Pageable page, @Param("idCiaRT") Integer idCiaRT, @Param("userTextFilter") String userTExtFilter);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) AND \
            (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByRT(Pageable page, @Param("idCiaRT") Integer idCiaRT);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT =:idCiaRT ) and\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
            OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByRTAndNombreAndIdCiaEmpleadoAndApellidos(Pageable page, @Param("idCiaRT") Integer idCiaRT, @Param("userTextFilter") String userTExtFilter);


    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC )")
    Page<EmEmpleados> getEmpleadosByRC(Pageable page, @Param("idCiaRC") Integer idCiaRC);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC ) and\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
            OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)\
            """)
    Page<EmEmpleados> getEmpleadosByRCAndNombreAndIdCiaEmpleadoAndApellidos(Pageable page, @Param("idCiaRC") Integer idCiaRC, @Param("userTextFilter") String userTExtFilter);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC ) \
            AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByRC(Pageable page, @Param("idCiaRC") Integer idCiaRC);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRC =:idCiaRC ) and\
            (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
            OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    Page<EmEmpleados> getEmpleadosActivosByRCAndNombreAndIdCiaEmpleadoAndApellidos(Pageable page, @Param("idCiaRC") Integer idCiaRC, @Param("userTextFilter") String userTExtFilter);


    /**
     * Selector de empleados RTs, RCs
     * @return
     */
    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_RESP_COMERCIAL +")) AND" +
            "(CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesComercialesActivosAndNombreAndIdCiaEmpleadoAndApellidos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_RESP_COMERCIAL +")) AND" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesComercialesAndNombreAndIdCiaEmpleadoAndApellidos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_RESP_COMERCIAL +"))")
    Page<EmEmpleados> getResponsablesComercialesActivos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_RESP_COMERCIAL +"))")
    Page<EmEmpleados> getResponsablesComerciales(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_JEFE_PROYECTO +")) AND" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesTecnicosActivosAndNombreAndIdCiaEmpleadoAndApellidos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_JEFE_PROYECTO +")) AND" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> getResponsablesTecnicosAndNombreAndIdCiaEmpleadoAndApellidos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_JEFE_PROYECTO +"))")
    Page<EmEmpleados> getResponsablesTecnicosActivos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_JEFE_PROYECTO +"))")
    Page<EmEmpleados> getResponsablesTecnicos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +")) AND" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> getManagersActivosAndNombreAndIdCiaEmpleadoAndApellidos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +")) AND" +
            " (CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> getManagersAndNombreAndIdCiaEmpleadoAndApellidos(Pageable pageable, @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +"))")
    Page<EmEmpleados> getManagersActivos(Pageable pageable);

    @Query(value = "SELECT e "
            + "FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +"))")
    Page<EmEmpleados> getManagers(Pageable pageable);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE ((e.idCiaEmpleado IN (SELECT DISTINCT m.idCiaManager FROM EmEmpleados m" +
            " WHERE m.idCiaManager IS NOT NULL AND (m.fechaBajaCia IS NULL OR m.fechaBajaCia >= current_date)) OR " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +"))) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= current_date ) OR (e.idCiaEmpleado IN (SELECT DISTINCT " +
            "m.idCiaManager FROM EmEmpleados m WHERE m.idCiaManager IS NOT NULL AND (m.fechaBajaCia IS NULL OR m.fechaBajaCia " +
            ">= current_date)) AND (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia < current_date))) AND" +
            "(e.idCiaManager IS null OR (e.idCiaEmpleado != e.idCiaManager)) ORDER BY e.idCiaEmpleado")
    Page<EmEmpleados> getAllManagers(Pageable pageable);


    // Obtiene la lista de empleados activos en el momento de la consulta filtrando por idCiaEmpleado
    @Query("SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idsCiaEmpleados) AND e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE")
    List<EmEmpleados> getAllActiveEmployeesByIdCia(@Param("idsCiaEmpleados") List<Integer> idsCiaEmpleados);

    // Obtiene la lista de empleados activos en el momento de la consulta filtrando por idCiaEmpleado limitada a unos campos
    @Query("""
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) \
            FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idsCiaEmpleados) AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)\
            """)
    List<EmEmpleados> getAllActiveEmployeesByIdCiaLimited(@Param("idsCiaEmpleados") List<Integer> idsCiaEmpleados);

    // Obtiene la lista de empleados filtrando por idCiaEmpleado
    @Query("SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:empleadosIds)")
    List<EmEmpleados> getAllEmployeesByIdCia(@Param("empleadosIds") List<Integer> empleadosIds);


    /* Obtiene la lista de empleados activos (capados*) en el momento de la consulta
    (*)Los datos que contiene cada empleado son: idCia, nombre, apellidos e email
     */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)\
            FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE\
            """)
    List<EmEmpleados> getAllActiveEmployeesLimited();

    /* Obtiene la lista de empleados activos (capados*) en el momento de la consulta */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idEmpleado, e.idCiaEmpleado, e.idCiaManager, e.nombre, e.primerApellido, e.segundoApellido, \
            e.email, e.idPuesto, e.horasSemanales, e.fechaAltaCia, e.fechaBajaCia, e.diasVacacionesPasado, \
            e.vacacionesPasadoNoCaducan, e.diasVacacionesPresente, e.diasVacacionesFuturo, e.idOficina, e.tarjeta, \
            e.accesoCPD, e.accesoAlmacen, e.excluidoNotificaciones)\
            FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE\
            """)
    List<EmEmpleados> getAllActiveEmployeesLimitedViewEmpleados();

    /* Obtiene la lista de empleados activos e inactivos (capados) en el momento de la consulta */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idEmpleado, e.idCiaEmpleado, e.idCiaManager, e.nombre, e.primerApellido, e.segundoApellido, \
            e.email, e.idPuesto, e.horasSemanales, e.fechaAltaCia, e.fechaBajaCia, e.diasVacacionesPasado, \
            e.vacacionesPasadoNoCaducan, e.diasVacacionesPresente, e.diasVacacionesFuturo, e.idOficina, e.tarjeta, \
            e.accesoCPD, e.accesoAlmacen, e.excluidoNotificaciones) FROM EmEmpleados e\
            """)
    List<EmEmpleados> getAllEmployeesLimited();

    /* Obtiene una lista de empleados activos (capados*) en un rango de fechas
     (*)Los datos que contiene cada empleado son: idCia, nombre, apellidos e email
     */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)\
            FROM EmEmpleados e WHERE e.fechaAltaCia <= :fechaFin AND (e.fechaBajaCia IS NULL\
             OR (e.fechaBajaCia BETWEEN :fechaInicio AND :fechaFin))\
            """)
    List<EmEmpleados> getAllActiveEmployeesOnDateRangeLimited(@Param("fechaInicio") Date fechaInicio,
                                                              @Param("fechaFin") Date fechaFin);

    boolean existsByIdCiaEmpleado(Integer idCiaEmpleado);


    boolean existsByEmail(String email);
    @Query("""
            SELECT em FROM EmEmpleados em  WHERE(em.idCiaEmpleado = :idCiaEmpleado)""")
    List<EmEmpleados> findByIdCiaEmpl(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    // Obtiene un empleado por su idCia
    Optional<EmEmpleados> findByIdCiaEmpleado(Integer idCiaEmpleado);

    // Obtiene un empleado por su email
    Optional<EmEmpleados> findByEmail(String email);

    List<EmEmpleados> findAllByEmail(String email);

    // Método que devuelve una lista de empleados con el mismo email, excluyendo el empleado con el id especificado
    List<EmEmpleados> findAllByEmailAndIdCiaEmpleadoNot(String email, Integer idCiaEmpleado);

    Optional<EmEmpleados> findByEmailAndFechaBajaCiaNull(String email);

    //Obtiene una lista de empleados por su idCiaManager
    @Query(value = "Select e.idCiaEmpleado from EmEmpleados e where e.idCiaManager = :idCiaManager AND e.fechaBajaCia IS NULL")
    List<Integer> getEmployeeIdCiaByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);

    /* Obtiene un empleado (capado*) a través de su id Cia
     (*)Los datos que contiene el empleado son: idCia, nombre, apellidos e email
     */
    @Query(value = """
            Select new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)\
            FROM EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado \
            """)
    EmEmpleados findByIdCiaEmpleadoLimited(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    // Actualiza los datos de un empleado
    @Modifying
    @Query(value = """
            UPDATE EmEmpleados e SET e.tarjeta = :tarjeta, e.horasSemanales = :horasSemanales,\
             e.fechaAltaCia = :fechaAltaCia, e.fechaBajaCia = :fechaBajaCia, e.nombre = :nombre,\
             e.primerApellido = :primerApellido, e.segundoApellido = :segundoApellido, e.idUnidadEjecucion = :idUnidadEjecucion, e.email = :email,\
             e.idPuesto = :idPuesto, e.idOficina = :idOficina, e.excluidoNotificaciones = :excluidoNotificaciones,\
             e.idCiaManager = :idCiaManager, e.diasVacacionesPasado = :diasVacacionesPasado,\
             e.vacacionesPasadoNoCaducan = :vacacionesPasadoNoCaducan, e.diasVacacionesPresente = :diasVacacionesPresente, e.diasSobreesfuerzo = :diasSobreesfuerzo,\
             e.diasVacacionesFuturo = :diasVacacionesFuturo, e.diasVacacionesTotal = :diasVacacionesTotales, e.idCiaUsuarioModi = :idCiaUsuarioModi,\
            e.accesoCPD = :accesoCPD, e.accesoAlmacen = :accesoAlmacen\
             WHERE e.idCiaEmpleado = :idCiaEmpleado\
            """)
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
                        @Param("idUnidadEjecucion") Integer idUnidadEjecucion,
                        @Param("email") String email,
                        @Param("idPuesto") Integer idPuesto,
                        @Param("idOficina") Integer idOficina,
                        @Param("excluidoNotificaciones") boolean excluidoNotificaciones,
                        @Param("idCiaManager") Integer idCiaManager,
                        @Param("diasVacacionesPasado") Integer diasVacacionesPasado,
                        @Param("vacacionesPasadoNoCaducan") boolean vacacionesPasadoNoCaducan,
                        @Param("diasVacacionesPresente") Integer diasVacacionesPresente,
                        @Param("diasSobreesfuerzo") Integer diasSobreesfuerzo,
                        @Param("diasVacacionesFuturo") Integer diasVacacionesFuturo,
                        @Param("diasVacacionesTotales") Integer diasVacacionesTotales,
                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);
    // Actualiza los datos de un empleado con el campo esManager
    @Modifying
    @Query(value = """
            UPDATE EmEmpleados e SET e.tarjeta = :tarjeta, e.horasSemanales = :horasSemanales,\
             e.fechaAltaCia = :fechaAltaCia, e.fechaBajaCia = :fechaBajaCia, e.nombre = :nombre,\
             e.primerApellido = :primerApellido, e.segundoApellido = :segundoApellido, e.idUnidadEjecucion = :idUnidadEjecucion, e.email = :email,\
             e.idPuesto = :idPuesto, e.idOficina = :idOficina, e.excluidoNotificaciones = :excluidoNotificaciones,\
             e.idCiaManager = :idCiaManager, e.diasVacacionesPasado = :diasVacacionesPasado,\
             e.vacacionesPasadoNoCaducan = :vacacionesPasadoNoCaducan, e.diasVacacionesPresente = :diasVacacionesPresente, e.diasSobreesfuerzo = :diasSobreesfuerzo,\
             e.diasVacacionesFuturo = :diasVacacionesFuturo, e.diasVacacionesTotal = :diasVacacionesTotales, e.idCiaUsuarioModi = :idCiaUsuarioModi,\
            e.accesoCPD = :accesoCPD, e.accesoAlmacen = :accesoAlmacen, e.esManager = :esManager\
             WHERE e.idCiaEmpleado = :idCiaEmpleado\
            """)
    void updateEmployeeEsManager(@Param("idCiaEmpleado") Integer idCiaEmpleado,
                        @Param("tarjeta") String tarjeta,
                        @Param("accesoCPD") boolean accesoCPD,
                        @Param("accesoAlmacen") boolean accesoAlmacen,
                        @Param("horasSemanales") BigDecimal horasSemanales,
                        @Param("fechaAltaCia") Date fechaAltaCia,
                        @Param("fechaBajaCia") Date fechaBajaCia,
                        @Param("nombre") String nombre,
                        @Param("primerApellido") String primerApellido,
                        @Param("segundoApellido") String segundoApellido,
                        @Param("idUnidadEjecucion") Integer idUnidadEjecucion,
                        @Param("email") String email,
                        @Param("idPuesto") Integer idPuesto,
                        @Param("idOficina") Integer idOficina,
                        @Param("excluidoNotificaciones") boolean excluidoNotificaciones,
                        @Param("esManager") boolean esManager,
                        @Param("idCiaManager") Integer idCiaManager,
                        @Param("diasVacacionesPasado") Integer diasVacacionesPasado,
                        @Param("vacacionesPasadoNoCaducan") boolean vacacionesPasadoNoCaducan,
                        @Param("diasVacacionesPresente") Integer diasVacacionesPresente,
                        @Param("diasSobreesfuerzo") Integer diasSobreesfuerzo,
                        @Param("diasVacacionesFuturo") Integer diasVacacionesFuturo,
                        @Param("diasVacacionesTotales") Integer diasVacacionesTotales,
                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);


    /**
     * Actualiza los contadores de días de sobreesfuerzo y días Totales de vacaciones al validar o rechazar una
     * solicitud de sobreesfuerzo.
     * @param diasSobreesfuerzo Número de días de sobreesfuerzo a actualizar.
     * @param diasVacacionesTotal Cálculo de número de días totales a actualizar.
     * @param idCiaUsuarioModi Empleado que realiza el rechazo o validación de los días de sobreesfuerzo.
     * @param idCiaEmpleado Empleado al que se le actualizan los contadores.
     */
    @Modifying
    @Query(value = """
            UPDATE EmEmpleados em SET em.diasSobreesfuerzo = :diasSobreesfuerzo, \
            em.diasVacacionesTotal = :diasVacacionesTotal, em.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE em.idCiaEmpleado = :idCiaEmpleado\
            """)
    Integer updateDiasSobreesfuerzoEmpleado(@Param("diasSobreesfuerzo") Integer diasSobreesfuerzo,
                                            @Param("diasVacacionesTotal") Integer diasVacacionesTotal,
                                            @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi,
                                            @Param("idCiaEmpleado") Integer idCiaEmpleado);


    // Actualiza el idCiaManager del empleado
    @Modifying
    @Query(value = """
            UPDATE EmEmpleados em SET em.idCiaManager = :idCiaManager, em.fechaModi = :fechaModi, \
            em.idCiaUsuarioModi = :idCiaUsuarioModi WHERE em.idCiaEmpleado = :idCiaEmpleado\
            """)
    void updateIdCiaManagerEmpleado(@Param("idCiaManager") Integer idCiaManager, @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi, @Param("fechaModi") Timestamp fechaModi, @Param("idCiaEmpleado") Integer idCiaEmpleado);


    ///////////////////////////////////////// Empleados por Manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Obtiene una lista con todos los empleados activos que son managers y los que están inactivos y siguen estando
    // asignados como manager de alguien, utilizando como criterio si tienen el rol de manager o si están asignados en
    // el idCiaManager de algún empleado activo. Aquellos empleados que se tengan a si mismos como managers se excluyen
    // de la consulta, se presupone que son registros incorrectos que quedaron alli durante las pruebas de depuración
    @Query(value = "SELECT e FROM EmEmpleados e WHERE ((e.idCiaEmpleado IN (SELECT DISTINCT m.idCiaManager FROM EmEmpleados m" +
            " WHERE m.idCiaManager IS NOT NULL AND (m.fechaBajaCia IS NULL OR m.fechaBajaCia >= current_date)) OR " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +"))) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= current_date ) OR (e.idCiaEmpleado IN (SELECT DISTINCT " +
            "m.idCiaManager FROM EmEmpleados m WHERE m.idCiaManager IS NOT NULL AND (m.fechaBajaCia IS NULL OR m.fechaBajaCia " +
            ">= current_date)) AND (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia < current_date))) AND" +
            "(e.idCiaManager IS null OR (e.idCiaEmpleado != e.idCiaManager)) ORDER BY e.idCiaEmpleado")
    List<EmEmpleados> findAllManagers();

    //Obtiene una lista con todos los empleados activos que son managers, utilizando como criterio si tienen el rol de
    // manager o si estan asignados en el idCiaManager de algun empleado activo. Aquellos empleados que se tengan a si
    // mismos como managers se excluyen de la consulta, se presupone que son registros incorrectos que quedaron alli
    // durante las pruebas de depuración
    @Query(value = "SELECT e FROM EmEmpleados e WHERE (e.idCiaEmpleado IN (SELECT DISTINCT m.idCiaManager FROM EmEmpleados m" +
            " WHERE m.idCiaManager IS NOT NULL AND (m.fechaBajaCia IS NULL OR m.fechaBajaCia >= current_date)) OR " +
            "e.idCiaEmpleado IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere WHERE ere.idRol IN ("+EmpleadoConstants.ROL_MANAGER +"))) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= current_date) AND" +
            "(e.idCiaManager IS null OR (e.idCiaEmpleado != e.idCiaManager)) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> findAllActiveManagers();


    /*
    * Se obtienen todos los empleados que tienen roles 4, 5 ó 6 (Director, Jefe de Proyecto o Manager)
    * teniendo en cuenta que no se repitan las líneas si tienen varios de esos roles,
    * añadiendo el filtro de búsqueda por nombre y/o apellidos y teniendo en cuenta si están activos en la empresa
    * */
    @Query(value= "SELECT e FROM EmEmpleados e WHERE (e.idCiaEmpleado IN (SELECT DISTINCT eRol.idCiaEmpleado " +
            "FROM EmRolesEmpleado eRol WHERE eRol.idRol IN (4, 5, 6))) " +
            "AND (CAST(e.idCiaEmpleado AS string) LIKE %:userTextFilter% " +
            "     OR e.nombre LIKE %:userTextFilter% " +
            "     OR e.primerApellido LIKE %:userTextFilter% " +
            "     OR e.segundoApellido LIKE %:userTextFilter% " +
            "     OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) " +
            "AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE)")
    Page<EmEmpleados> findActiveEmployeesPlMngDir(Pageable pageable,
                                            @Param("userTextFilter") String userTextFilter);


    /*
     * Se obtienen todos los empleados que tienen roles 4, 5 ó 6 (Director, Jefe de Proyecto o Manager)
     * teniendo en cuenta que no se repitan las líneas si tienen varios de esos roles,
     * añadiendo el filtro de búsqueda por nombre y/o apellidos, estén o no activos en la empresa.
     * */
    @Query(value= "SELECT e FROM EmEmpleados e WHERE (e.idCiaEmpleado IN (SELECT DISTINCT eRol.idCiaEmpleado " +
            "FROM EmRolesEmpleado eRol WHERE eRol.idRol IN (4, 5, 6))) " +
            "AND (CAST(e.idCiaEmpleado AS string) LIKE %:userTextFilter% " +
            "     OR e.nombre LIKE %:userTextFilter% " +
            "     OR e.primerApellido LIKE %:userTextFilter% " +
            "     OR e.segundoApellido LIKE %:userTextFilter% " +
            "     OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%)")
    Page<EmEmpleados> findEmployeesPlMngDir(Pageable pageable,
                                                  @Param("userTextFilter") String userTextFilter);

    //Devuelve una lista con todos los responsables tecnicos de los proyectos que hay activos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados as e WHERE e.idCiaEmpleado IN (SELECT p.idCiaRT FROM PrProyectos as p WHERE " +
            "(p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_3 +" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_4+" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_6+"))")
    List<EmEmpleados> getAllRTsFromActiveProjects();

    //Obtiene solo los idCia de los empleados asignados a un determinado manager
    @Query(value = """
            SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers)\
             AND e.fechaBajaCia is NULL \
            OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=CURRENT_DATE)\
             ORDER BY e.idCiaManager\
            """)
    List<Integer> findIdsCiaEmpleadoManagerByIdCiaManager(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

    // Obtiene el número de empleados asignados a un manager, como parámetro necesita el idCiaEmpleado del empleado que
    //es manager
    @Query(value = """
            SELECT count(e) FROM EmEmpleados e WHERE e.idCiaManager = :idCiaManager \
            AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)\
            """)
    Integer countEmployeesAssigned2Manager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> "+EmpleadoConstants.PRESIDENTE+" AND " +
            "(e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosActivosQuePuedenSerAsignadosAEsteManager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> "+EmpleadoConstants.PRESIDENTE+" ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosQuePuedenSerAsignadosAEsteManager(@Param("idCiaManager") Integer idCiaManager);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> "+EmpleadoConstants.PRESIDENTE+" AND " +
            "(e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE) AND" +
            "(CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosActivosQuePuedenSerAsignadosAEsteManagerPorNombreOIdCia(@Param("idCiaManager")Integer idCiaManager,
                                                                                          @Param("userTextFilter") String userTextFilter);

    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaManager <> :idCiaManager AND " +
            "e.idCiaEmpleado <> :idCiaManager AND e.idPuesto <> "+EmpleadoConstants.PRESIDENTE+" AND" +
            "(CAST(e.idCiaEmpleado as string) LIKE %:userTextFilter% OR e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter% " +
            "OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter%) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> getEmpleadosQuePuedenSerAsignadosAEsteManagerPorNombreOIdCia(@Param("idCiaManager") Integer idCiaManager,
                                                                                   @Param("userTextFilter") String userTextFilter);

    //////////////////////////////////////////////// Puestos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    // Obtiene una lista de empleados en función del id del puesto. Obtiene los PM activos actualmente en la empresa.
    @Query("""
            SELECT new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)\
             FROM EmEmpleados e WHERE e.idPuesto = :idPuesto AND e.fechaBajaCia IS NULL ORDER BY e.idCiaEmpleado\
            """)
    List<EmEmpleados> findEmpleadoByIdPuesto(@Param("idPuesto") Integer idPuesto);

    @Query("SELECT new EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)" +
            " FROM EmEmpleados e WHERE e.idPuesto ="+EmpleadoConstants.TAM+" or e.idPuesto = "+EmpleadoConstants.SDM+" ORDER BY e.idCiaEmpleado")
    List<EmEmpleados> findEmpleadoByIdPuestoTamSdm();

    ///////////////////////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /* Obtiene una lista de empleados (capados*) a partir del idRol indicado
     (*)Los datos que contiene cada empleado son: idCia, nombre, apellidos e email
     */
    @Query("""
            SELECT e FROM EmEmpleados e JOIN e.roles  ea WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)\
             AND (ea.idRol = :idRol) AND \
            (e.nombre LIKE %:userTextFilter% OR e.primerApellido LIKE %:userTextFilter% OR e.segundoApellido LIKE %:userTextFilter%\s
             OR CONCAT(e.nombre, ' ', e.primerApellido, ' ', e.segundoApellido) LIKE %:userTextFilter% OR e.idCiaEmpleado LIKE %:userTextFilter%)\
             ORDER BY e.idCiaEmpleado \
            """)
    Page<EmEmpleados> findPageEmpleadosWithIdRol(@Param("idRol") Integer idRol, Pageable pageable,
                                                 @Param("userTextFilter") String userTextFilter);

    @Query("""
            SELECT e FROM EmEmpleados e JOIN e.roles  ea WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)\
             AND (ea.idRol = :idRol) ORDER BY e.idCiaEmpleado \
            """)
    List<EmEmpleados> findListEmpleadosWithIdRol(@Param("idRol") Integer idRol);

    // Obtiene la lista de empleados que no contiene el idRol indicado y que no tengan el puesto
    //     de "Developer" o "Presales"
    @Query("SELECT e" +
            " FROM EmEmpleados e WHERE e.idPuesto NOT IN ("+EmpleadoConstants.NO_PUESTO+")" +
            " AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE )" +
            " AND e.idCiaEmpleado NOT IN (SELECT DISTINCT ere.idCiaEmpleado FROM EmRolesEmpleado ere" +
            " WHERE ere.idRol IN (:idRol)) ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> findEmpleadosWithoutConsultedIdRol(@Param("idRol") Integer idRol);

    /* Obtiene la lista de empleados que tiene más roles que el de "ROL_USER" y que no tengan el puesto
       de "Developer" o "Presales"
     */
    @Query("SELECT e" +
            " FROM EmEmpleados e WHERE e.idPuesto NOT IN ("+EmpleadoConstants.NO_PUESTO+")" +
            " AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= CURRENT_DATE)" +
            " ORDER BY e.idCiaEmpleado ASC")
    List<EmEmpleados> findEmpleadosWithMoreThanUserRole();

    ////////////////////////////////////////////// Cuenta Bancaria \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    // Actualiza la cuenta bancaria del empleado que realiza la solicitud desde "Cambio Cuenta Bancaria"
    @Modifying
    @Query("UPDATE EmEmpleados e SET e.cuentaBancaria = :cuentaBancaria WHERE e.idCiaEmpleado = :idEmpleadoCia")
    void updateCuenta(@Param("idEmpleadoCia") Integer idEmpleadoCia, @Param("cuentaBancaria") String cuentaBancaria);

    ///////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    @Query("SELECT e.diasVacacionesPasado FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findPastVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Query("SELECT e.diasVacacionesPresente FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findPresentVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Query("SELECT e.diasSobreesfuerzo FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findOverexertionVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Query("SELECT e.diasVacacionesFuturo FROM EmEmpleados e WHERE e.idCiaEmpleado = :idEmpleadoCia")
    Integer findFutureVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia);

    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesPasado =:diasVacacionesPasado, e.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE e.idCiaEmpleado = :idEmpleadoCia\
            """)
    void updatePastVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                        @Param("diasVacacionesPasado") Integer diasVacacionesPasado,
                                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesPresente =:diasVacacionesPresente, e.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE e.idCiaEmpleado = :idEmpleadoCia\
            """)
    void updatePresentVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                           @Param("diasVacacionesPresente") Integer diasVacacionesPresente,
                                           @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesFuturo =:diasVacacionesFuturo, e.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE e.idCiaEmpleado = :idEmpleadoCia\
            """)
    void updateFutureVacationDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                           @Param("diasVacacionesFuturo") Integer diasVacacionesFuturo,
                                           @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasSobreesfuerzo =:diasSobreesfuerzo, e.idCiaUsuarioModi = :idCiaUsuarioModi \
            WHERE e.idCiaEmpleado = :idEmpleadoCia\
            """)
    void updateOverexertionDaysEmployee(@Param("idEmpleadoCia") Integer idEmpleadoCia,
                                        @Param("diasSobreesfuerzo") Integer diasSobreesfuerzo,
                                        @Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Establece el contador de diasVacacionesPasado a 0 a todos los empleado que tengan dias de vacaciones del año anterio
    // y ademas esos dias caduquen (flag vacacionesPasadoNoCaducan false)
    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesTotal = e.diasVacacionesTotal-e.diasVacacionesPasado, \
            e.diasVacacionesPasado = 0, e.idCiaUsuarioModi = :idCiaUsuarioModi  \
            WHERE e.diasVacacionesPasado > 0 AND e.vacacionesPasadoNoCaducan = false AND e.fechaBajaCia IS null\
            """)
    void resetPastVacationDaysCounterAllEmployees(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    /**
     * Mueve los dias de vacaciones presente a vacaciones pasado en todos los empleados que esten activos
     * @param idCiaUsuarioModi id cia del usuario que realiza la modificacion
     */
    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesPasado = e.diasVacacionesPresente, e.diasVacacionesPresente = 0, \
            e.idCiaUsuarioModi = :idCiaUsuarioModi WHERE e.fechaBajaCia IS null\
            """)
    void movePastVacationDaysCounterToPresentInAllEmployees(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    /**
     * Mueve los dias de vacaciones a futuro a presente
     * @param idCiaUsuarioModi id cia del usuario que realiza la modificacion
     */
    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesPresente = e.diasVacacionesFuturo, e.diasVacacionesFuturo=0, \
            e.idCiaUsuarioModi = :idCiaUsuarioModi WHERE e.fechaBajaCia IS null\
            """)
    void movePresentVacationDaysFromFutureDaysInAllEmployees(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    /**
     * Setea a 22 los dias de vacaciones futuro de todos los empleados que no sean becarios
     * @param idCiaUsuarioModi id cia del usuario que realiza la modificacion
     */
    @Modifying
    @Query("UPDATE EmEmpleados e SET e.diasVacacionesFuturo = 22, e.idCiaUsuarioModi = :idCiaUsuarioModi  " +
            "WHERE e.fechaBajaCia IS null AND e.idPuesto!=" +EmpleadoConstants.BECARIO)
    void setFutureVacationDaysInAllEmployees(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    /**
     * Update dias de
     * @param idCiaUsuarioModi id cia del usuario que realiza la modificacion
     */
    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET e.diasVacacionesTotal = e.diasVacacionesPresente + e.diasVacacionesPasado, \
            e.idCiaUsuarioModi = :idCiaUsuarioModi WHERE e.fechaBajaCia IS null\
            """)
    void setTotalVacationDaysInAllEmployees(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    // Actualiza los contadores de vacaciones de todos los empelados en año nuevo
    @Modifying
    @Query("""
            UPDATE EmEmpleados e SET \
            e.diasVacacionesPasado = e.diasVacacionesPresente, \
            e.diasVacacionesPresente = e.diasVacacionesFuturo, \
            e.diasVacacionesFuturo = 0, \
            e.diasVacacionesTotal = e.diasVacacionesPasado + e.diasVacacionesPresente + e.diasSobreesfuerzo, \
            e.idCiaUsuarioModi = :idCiaUsuarioModi  \
            WHERE e.fechaBajaCia IS null\
            """)
    void updateVacationDaysCountersNewYear(@Param("idCiaUsuarioModi") Integer idCiaUsuarioModi);

    @Query("SELECT e FROM EmEmpleados e WHERE :fechaInicio <= e.fechaBajaCia AND e.fechaBajaCia <= :fechaFin")
    List<EmEmpleados> getDischargedEmployeesBetweenDates(Date fechaInicio, Date fechaFin);


    ///////////////////////////////////////////// Pendiente de Revisión \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @Query("""
            SELECT e from EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND (e.fechaBajaCia is NULL)\
            ORDER BY e.idCiaManager\
            """)
    List<EmEmpleados> findEmpleadoByIdCiaManager(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

    /**
     * Consulta que devuelve los empleados asociados a un mánager
     * @param idCiaManagers id del mánager al que se asocian los empleados
     * */
    @Query("""
            SELECT e from EmEmpleados e WHERE e.idCiaManager = :idCiaManagers AND (e.fechaBajaCia is NULL)
            """)
    List<EmEmpleados> findEmpleadosByIdCiaManager(@Param("idCiaManagers") Integer idCiaManagers);

    @Query("""
            SELECT NEW EmEmpleados(e.idEmpleado, e.idCiaEmpleado, e.idCiaManager, e.nombre, e.primerApellido, e.segundoApellido, e.email) \
            from EmEmpleados e WHERE e.idCiaManager IN(:idsCiaManagers) AND (e.fechaBajaCia is NULL OR e.fechaBajaCia >= current_date)\
            ORDER BY e.idCiaManager\
            """)
    List<EmEmpleados> findEmpleadoByIdCiaManagerLimited(@Param("idsCiaManagers") List<Integer> idsCiaManagers);

    @Query(value = """
            SELECT DISTINCT e.idCiaManager FROM EmEmpleados e WHERE e.idCiaManager IS NOT NULL \
            AND e.fechaBajaCia is NULL OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=current_date)\
            ORDER BY e.idCiaManager\
            """)
    List<Integer> findAllIdCiaManagersActive();


    ///////////////////////////////////////////// Proyectos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    @Query(value = """
            SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaEmpleado IN \
            (SELECT et.empleado.idCiaEmpleado FROM PrEquiposTrabajo et WHERE et.idProyecto IN(:idProyectos))\
            """)
    List<Integer> findIdsCiaEmpleadosfromWorkTeamByIdProject(@Param("idProyectos") List<Integer> idProyectos);

    @Query(value = """
            SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN \
            (SELECT et.empleado.idCiaEmpleado FROM PrEquiposTrabajo et WHERE et.idProyecto IN(:idProyectos))\
            """)
    List<EmEmpleados> findEmpleadosfromWorkTeamByIdProject(@Param("idProyectos") List<Integer> idProyectos);

    @Query(value = """
            SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.idCiaManager = :idCiaManager AND e.fechaBajaCia is NULL \
            OR (e.fechaBajaCia IS NOT NULL AND e.fechaBajaCia >=current_date)\
            """)
    List<Integer> findIdCiaEmpleadoByIdCiaManager(@Param("idCiaManager") Integer idCiaManager);


    /**
     * Esta query busca aquellos empleados activos que ocupen un puésto dentro de la lista
     * (5,6,8,9,12,13,14,15,16,17,20,21) o que tengan el rol de validador (9).
     *
     * @return una lista con los empleados, que según los criterios actuales, pueden ser validadores de un proyecto
     */
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) FROM " +
            "EmEmpleados  e WHERE (e.idPuesto in ("+EmpleadoConstants.RRHH+","+EmpleadoConstants.DIRECTOR+","+EmpleadoConstants.PM+","+EmpleadoConstants.PL+","+EmpleadoConstants.SPECIALIST+","+EmpleadoConstants.TAM+","+EmpleadoConstants.ANALISTA_INTELIGENCIA+","+EmpleadoConstants.VICEPRESIDENTE+","+EmpleadoConstants.PRESIDENTE+","+EmpleadoConstants.SDM+") or "+EmpleadoConstants.DIRECTOR+" in (SELECT r.idRol FROM " +
            "EmRolesEmpleado r where r.idCiaEmpleado = e.idCiaEmpleado))and (e.fechaBajaCia is NULL or e.fechaBajaCia " +
            ">= current_date) ORDER BY e.idCiaEmpleado ")
    List<EmEmpleados> findEmpleadosCanBeValidators();


    //////////////////////////////////////////////////Responsables////////////////////////////////////////////////////////

    //Devuelve una lista de empleados de los proyectos que se es responsable técnico
    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado IN (SELECT ep.idCiaEmpleado FROM PrEquiposTrabajo ep WHERE ep.proyecto.idCiaRT IN (:idRTList) )")
    List<EmEmpleados> getEmployeesByRTList(@Param("idRTList") List<Integer> idRTList);

    //Devuelve una lista con todos los responsables comerciales de los proyectos que hay activos
    @Query("SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email) " +
            "FROM EmEmpleados as e WHERE e.idCiaEmpleado IN (SELECT p.idCiaRC FROM PrProyectos as p WHERE " +
            "(p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_3 +" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_4+" OR p.idEstadoProyecto="+ ProyectosConstants.ID_PROYECTO_6+"))")
    List<EmEmpleados> getAllRcsFromActiveProjects();


    /**
     * Busca el idCiaEmpleado a partir del email del empleado
     *
     * @param email
     * @return idCiaEmpleado
     */
    @Query(value = "SELECT e.idCiaEmpleado FROM EmEmpleados e WHERE e.email = :email AND(e.fechaBajaCia IS NULL OR e.fechaBajaCia > NOW()) AND e.fechaAltaCia < NOW()")
    Optional<Integer> findIdByEmail(@Param("email") String email);


    @Query(value = "SELECT e FROM EmEmpleados e WHERE e.idCiaEmpleado = :idCiaEmpleado AND (e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_TIMESTAMP) AND e.fechaAltaCia < CURRENT_TIMESTAMP")
    Optional<EmEmpleados> getActiveEmployee(@Param("idCiaEmpleado") Integer idCiaEmpleado);


    /**
     * Busca los empleados que tienen el rol Responsable Técnico sin fecha de baja
     *
     * @param idCiaRtsByRol los idCias de los empleados que tienen el rol
     * @return una lista de RTs
     */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email, e.idPuesto, e.puesto)\
            FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND e.idCiaEmpleado IN (:idCiaRtsByRol)\
            """)
    List<EmEmpleados> getAllRts(@Param("idCiaRtsByRol") List<Integer> idCiaRtsByRol);


    /**
     * Busca los empleados que tienen el rol Responsable Técnico con o sin fecha de baja
     *
     * @param idCiaRtsByRol los idCias de los empleados que tienen el rol
     * @return una lista de RTs
     */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email, e.idPuesto, e.puesto)\
            FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idCiaRtsByRol)\
            """)
    List<EmEmpleados> getAllRtsAltaOBaja(@Param("idCiaRtsByRol") List<Integer> idCiaRtsByRol);

    /**
     * Busca los empleados que tienen el rol Responsable Comercial sin fecha de baja
     *
     * @param idCiaRcsByRol los idCias de los empleados que tienen el rol
     * @return una lista de RCs
     */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email, e.idPuesto, e.puesto)\
            FROM EmEmpleados e WHERE e.fechaBajaCia IS NULL AND e.idCiaEmpleado IN (:idCiaRcsByRol)\
            """)
    List<EmEmpleados> getAllRcs(@Param("idCiaRcsByRol") List<Integer> idCiaRcsByRol);

    /**
     * Busca los empleados que tienen el rol Responsable Comercial con o sin fecha de baja
     *
     * @param idCiaRcsByRol los idCias de los empleados que tienen el rol
     * @return una lista de RCs
     */
    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email, e.idPuesto, e.puesto)\
            FROM EmEmpleados e WHERE e.idCiaEmpleado IN (:idCiaRcsByRol)\
            """)
    List<EmEmpleados> getAllRcsAltaOBaja(@Param("idCiaRcsByRol") List<Integer> idCiaRcsByRol);

    @Query(value = """
            SELECT e.idCiaEmpleado FROM EmEmpleados as e \
            WHERE e.fechaBajaCia IS NULL OR e.fechaBajaCia > CURRENT_DATE\
            """)
    List<Integer> getAllIdCiaEmpleadoActive();

    @Query(value = """
            SELECT e.idCiaEmpleado FROM EmEmpleados as e \
            WHERE (e.fechaBajaCia IS NULL OR e.fechaBajaCia >= :primerDiaDelMes) \
            AND e.fechaAltaCia <= :ultimoDiaDelMes\
            """)
    List<Integer> getAllIdCiaEmpleadosConFichaje(@Param("primerDiaDelMes") LocalDate primerDiaDelMes,
                                                 @Param("ultimoDiaDelMes") LocalDate ultimoDiaDelMes);

    //Obtiene el nombre y apellidos de un empleado por su idCia
    @Query(value = """
            Select new EmEmpleados(e.nombre, e.primerApellido, e.segundoApellido) \
            from EmEmpleados e where e.idCiaEmpleado = :idCiaEmpleado\
            """)
    EmEmpleados getEmployeeNameByidCia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = """
            SELECT NEW EmEmpleados(e.idCiaEmpleado, e.nombre, e.primerApellido, e.segundoApellido, e.email)\
            FROM EmEmpleados e WHERE e.idCiaEmpleado = :idCiaEmpleado\
            """)
    EmEmpleados getEmployeeByidCia(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query("SELECT e.idPuesto FROM EmEmpleados e WHERE e.idCiaEmpleado=:idCiaEmpleado")
    Integer findTipoCategoria(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(nativeQuery = true, value = """
            SELECT idPuesto FROM EM_EMPLEADOS_H WHERE idCiaEmpleado=:idCiaEmpleado AND idPuesto <> :puestoActual \
            AND fechaModi >= :fechaIa ORDER BY fechaModi ASC LIMIT 1\
            """)
    Integer findTipoCategoriaHistorico(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("puestoActual") Integer puestoActual, @Param("fechaIa") java.util.Date fechaIa);

    @Query("SELECT COUNT(r) > 0 FROM EmRolesEmpleado r WHERE r.idCiaEmpleado = :idCiaEmpleado")
    boolean hasRoles(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Modifying
    @Query(value = "INSERT INTO EM_ROLES_EMPLEADO (idCiaEmpleado, idRol, fechaAlta) VALUES (:idCiaEmpleado, :idRol, CURRENT_TIMESTAMP)", nativeQuery = true)
    void insertDefaultRole(@Param("idCiaEmpleado") Integer idCiaEmpleado, @Param("idRol") Integer idRol);

    // Activar el empleado
    @Modifying
    @Query(value = "UPDATE EmEmpleados em SET em.fechaBaja = null, em.fechaBajaCia = null  WHERE em.idCiaEmpleado = :idCiaEmpleado")
    void activeEmpleado(@Param("idCiaEmpleado") Integer idCiaEmpleado);

    @Query(value = "SELECT em FROM EmEmpleados em WHERE em.email = :email AND  em.fechaBajaCia = null")
    List<EmEmpleados> getEmpleadosActivosByEmail(@Param("email") String email);

    @Query("SELECT e FROM EmEmpleados e WHERE e.tarjeta = :cardNumber")
    List<EmEmpleados> findByCardNumber(@Param("cardNumber") String cardNumber);

    @Query("SELECT e.idOficina FROM EmEmpleados e WHERE e.idCiaEmpleado = :idCiaEmpleado")
    int getIdOficina(@Param("idCiaEmpleado") Integer idOficina);

    /*@Query("""
            SELECT d.idTipoDia FROM CtTiposDia d\
            JOIN CaCalendarios c\
            ON d.idTipoDia = c.idTipoDia\
            JOIN CaTiposJornadas j\
            ON c.idTipoJornada = j.idTipoJornada\
            WHERE c.fechaCalendario = :fecha\
            AND j.idOficina = :idOficina\
          """)
    List<Integer> getIdTipoDia(@Param("fecha") LocalDate fecha,
                     @Param("idOficina") int idOficina);*/


    @Query(value = """
     SELECT d.idTipoDia FROM INTRANET_V3.CT_TIPOS_DIA d
     LEFT JOIN INTRANET_V3.CA_CALENDARIOS c
     ON d.idTipoDia = c.idTipoDia
     LEFT JOIN INTRANET_V3.CA_TIPOS_JORNADAS j
     ON c.idTipoJornada = j.idTipoJornada
     WHERE c.fechaCalendario = :fecha
     AND j.idOficina = :idOficina
    """, nativeQuery = true)
    Integer getIdTipoDiaNativa(@Param("fecha") Date fecha,
                               @Param("idOficina") int idOficina);


    /**
     * Informa si el empleado tiene alguno de los puestos indicados en la query.
     * Con ello comprobaremos si el puesto del empleado está exento de validación
     * por parte de su PL en una Solicitud de Vacaciones
     *
     * @param idCiaEmpleado el id del Empleado
     * @return true si tiene uno de los puestos indicados en la query, false en caso contrario.
     */
    @Query(value = "SELECT (COUNT(e) > 0) FROM EmEmpleados e WHERE e.idCiaEmpleado = :idCiaEmpleado " +
            "AND e.idPuesto IN (" + EmpleadoConstants.ROL_JEFE_PROYECTO + ", " +
                                    EmpleadoConstants.RRHH + ", " + EmpleadoConstants.DIRECTOR + ", " +
                                    EmpleadoConstants.JEFE_ADMINISTRACION + ", " + EmpleadoConstants.TAM + ", " +
                                    EmpleadoConstants.SDM + ", " + EmpleadoConstants.KTM + ", " +
                                    EmpleadoConstants.DIRECTOR_DESARROLLO_NEGOCIO + ", " + EmpleadoConstants.DIRECTOR_PROYECTOS_PRODUCCION + ")")
    boolean puestoExento(@Param("idCiaEmpleado") Integer idCiaEmpleado);

}