package es.futurespace.intranet.repository.proyectos;

import es.futurespace.intranet.entity.proyectos.PrValidadores;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

@Repository
public interface PrValidadoresDataVerseRepository extends JpaRepository<PrValidadores, Integer> {

    /**
     * Busca validadores por idCiaEmpleado, con paginación.
     * @param idCiaEmpleado ID del empleado.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdCiaEmpleado(Integer idCiaEmpleado, Pageable pageable);

    /**
     * Busca validadores por idProyecto, con paginación.
     * @param idProyecto ID del proyecto.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdProyecto(Integer idProyecto, Pageable pageable);

    /**
     * Busca validadores por fechaInicio (día exacto), con paginación.
     * @param fechaInicio La fecha de inicio a buscar (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByFechaInicio(java.sql.Date fechaInicio, Pageable pageable);

    /**
     * Busca validadores por fechaFin (día exacto), con paginación.
     * @param fechaFin La fecha de fin a buscar (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByFechaFin(java.sql.Date fechaFin, Pageable pageable);

    Page<PrValidadores> findByFechaInicioAndFechaFin(java.sql.Date fechaInicio, java.sql.Date fechaFin, Pageable pageable);


    /**
     * Busca validadores por fechaAlta (considerando el día completo), con paginación.
     * @param fechaAltaInicio El inicio del día para fechaAlta (YYYY-MM-DD 00:00:00.000).
     * @param fechaAltaFin El fin del día para fechaAlta (YYYY-MM-DD 23:59:59:999).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    @Query("SELECT pv FROM PrValidadores pv WHERE pv.fechaAlta BETWEEN :fechaAltaInicio AND :fechaAltaFin")
    Page<PrValidadores> findByFechaAltaBetween(@Param("fechaAltaInicio") java.util.Date fechaAltaInicio, @Param("fechaAltaFin") java.util.Date fechaAltaFin, Pageable pageable);

    /**
     * Busca validadores por fechaModi (después de una fecha), con paginación.
     * @param fecha La fecha límite.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByFechaModiAfter(java.util.Date fecha, Pageable pageable);

    /**
     * Busca validadores por fechaModi (entre dos fechas), con paginación.
     * @param fechaInicio La fecha de inicio.
     * @param fechaFin La fecha de fin.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByFechaModiBetween(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable);

    /**
     * Busca validadores por idCiaUsuarioAlta, con paginación.
     * @param idCiaUsuarioAlta El ID del usuario de alta.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable);

    /**
     * Busca validadores por idCiaUsuarioModi, con paginación.
     * @param idCiaUsuarioModi El ID del usuario de modificación.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Pageable pageable);


    /**
     * Busca validadores por idCiaEmpleado, idProyecto, fechaInicio y fechaFin.
     * @param idCiaEmpleado ID del empleado.
     * @param idProyecto ID del proyecto.
     * @param fechaInicio Fecha de inicio (YYYY-MM-DD).
     * @param fechaFin Fecha de fin (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdCiaEmpleadoAndIdProyectoAndFechaInicioAndFechaFin(
            Integer idCiaEmpleado, Integer idProyecto, java.sql.Date fechaInicio, java.sql.Date fechaFin, Pageable pageable);

    /**
     * Busca validadores por idCiaEmpleado y rango de fechaModi (paginado).
     * @param idCiaEmpleado ID del empleado.
     * @param fechaModiInicio Fecha de inicio del rango de modificación.
     * @param fechaModiFin Fecha de fin del rango de modificación.
     * @param pageable Información de paginación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdCiaEmpleadoAndFechaModiBetween(Integer idCiaEmpleado, java.util.Date fechaModiInicio, java.util.Date fechaModiFin, Pageable pageable);

    /**
     * Busca validadores por idCiaEmpleado y rango de fechaModi (sin paginar, para batch update).
     * @param idCiaEmpleado ID del empleado.
     * @param fechaModiInicio Fecha de inicio del rango de modificación.
     * @param fechaModiFin Fecha de fin del rango de modificación.
     * @return Lista de validadores.
     */
    List<PrValidadores> findByIdCiaEmpleadoAndFechaModiBetween(Integer idCiaEmpleado, java.util.Date fechaModiInicio, java.util.Date fechaModiFin);

    /**
     * Busca validadores por idCiaEmpleado, fechaInicio y fechaFin exactas, con paginación.
     * @param idCiaEmpleado ID del empleado.
     * @param fechaInicio La fecha de inicio (YYYY-MM-DD).
     * @param fechaFin La fecha de fin (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(Integer idCiaEmpleado, java.sql.Date fechaInicio, java.sql.Date fechaFin, Pageable pageable);
}
