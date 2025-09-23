package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.PrValidadoresCreateDTO; // Nuevo DTO
import es.futurespace.intranet.dto.proyectos.PrValidadoresUpdateDTO; // Nuevo DTO
import es.futurespace.intranet.entity.proyectos.PrValidadores; // Entidad
import es.futurespace.intranet.exception.IntranetException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Optional;


public interface PrValidadoresDataVerseService {

    /**
     * Crea un nuevo registro de validador
     * @param createDTO DTO con todos los campos.
     * @return El validador creado.
     * @throws IntranetException si hay errores de validación o DB.
     */
    PrValidadores create(PrValidadoresCreateDTO createDTO) throws IntranetException;

    /**
     * Obtiene un validador por su ID.
     * @param id El ID del validador.
     * @return Optional conteniendo el validador si existe.
     */
    Optional<PrValidadores> getById(Integer id);

    /**
     * Obtiene una página de todos los validadores.
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     */
    Page<PrValidadores> getAll(Pageable pageable);

    /**
     * Actualiza parcialmente un validador existente.
     * @param id El ID del validador a actualizar.
     * @param updateDTO DTO con los campos a modificar.
     * @return El validador actualizado.
     * @throws IntranetException si no se encuentra o hay un error.
     */
    PrValidadores patch(Integer id, PrValidadoresUpdateDTO updateDTO) throws IntranetException;

    Page<PrValidadores> findByIdCiaEmpleado(Integer idCiaEmpleado, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByIdProyecto(Integer idProyecto, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByFechaInicio(java.util.Date fechaInicio, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByFechaFin(java.util.Date fechaFin, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByFechaInicioAndFechaFin(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByFechaAlta(java.util.Date fechaAlta, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByFechaModiAfter(java.util.Date fecha, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByFechaModiBetween(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable) throws IntranetException;
    Page<PrValidadores> findByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Pageable pageable) throws IntranetException;

    /**
     * Busca validadores por idCiaEmpleado, idProyecto, fechaInicio y fechaFin.
     * @param idCiaEmpleado ID del empleado.
     * @param idProyecto ID del proyecto.
     * @param fechaInicio La fecha de inicio (YYYY-MM-DD, util.Date).
     * @param fechaFin La fecha de fin (YYYY-MM-DD, util.Date).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     * @throws IntranetException Si faltan parámetros obligatorios o ocurre un error.
     */
    Page<PrValidadores> findByIdCiaEmpleadoAndIdProyectoAndFechaInicioAndFechaFin(
            Integer idCiaEmpleado, Integer idProyecto, java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;

    Page<PrValidadores> findByIdCiaEmpleadoAndFechaModiBetween(Integer idCiaEmpleado, java.util.Date fechaModiInicio, java.util.Date fechaModiFin, Pageable pageable) throws IntranetException;
    /**
     * Actualiza campos específicos de múltiples validadores
     * encontrados por idCiaEmpleado y un rango de fechaModi.
     * @param empleadoId ID del empleado.
     * @param fechaModiInicio Fecha de inicio del rango de fechaModi (YYYY-MM-DD).
     * @param fechaModiFin Fecha de fin del rango de fechaModi (YYYY-MM-DD).
     * @param updateDTO DTO con los campos a modificar en los registros encontrados.
     * @return Lista de los validadores que fueron actualizados.
     * @throws IntranetException Si faltan parámetros, formato de fecha inválido, empleado no existe, o hay un error.
     */
    List<PrValidadores> batchPatchByEmpleadoAndFechaModi(Integer empleadoId, java.util.Date fechaModiInicio, java.util.Date fechaModiFin, PrValidadoresUpdateDTO updateDTO) throws IntranetException;

    /**
     * Busca validadores paginados por idCiaEmpleado, fechaInicio y fechaFin exactas.
     * @param idCiaEmpleado ID del empleado.
     * @param fechaInicio La fecha de inicio (YYYY-MM-DD, como java.util.Date).
     * @param fechaFin La fecha de fin (YYYY-MM-DD, como java.util.Date).
     * @param pageable Información de paginación y ordenación.
     * @return Página de validadores.
     * @throws IntranetException Si faltan parámetros obligatorios o ocurre un error.
     */
    Page<PrValidadores> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(Integer idCiaEmpleado, java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;
}
