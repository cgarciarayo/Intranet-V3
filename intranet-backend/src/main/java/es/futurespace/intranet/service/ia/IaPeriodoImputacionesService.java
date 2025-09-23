package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public interface IaPeriodoImputacionesService {

    List<IAsPasadasDTO> getData(Integer idCiaEmpleado, Date fechaInicio,
                                Date fechaFin, List<Integer> estadosIAs) throws IntranetException;

    List<IaPeriodoImputaciones> getAll();

    List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) throws IntranetException;

    List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion) throws IntranetException;

    List<List<Date>> getPeriodosWithImputaciones(Date fechaInicio, Date fechaFin, List<Integer> estadosImputacion, String vistaOrigen) throws IntranetException;

    Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputacionesByPeriodAndState(Date fechaInicio, Date fechaFin, Integer idEstadoImputacion, String vistaOrigen) throws IntranetException;

    Map<String, Map<String, Map<String, List<List<ValidacionIAsHorasDTO>>>>> getImputacionesPendientesValidar(String vistaOrigen) throws IntranetException;

    void validateIAByIdImputacionProyecto(List<Integer> idImputacionProyecto, boolean estado, String comentario) throws IntranetException;


    Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputationOtherProjectsInfo(Date fechaInicio, Date fechaFin, String vistaOrigen) throws IntranetException;

    void createIaVacia() throws IntranetException;

    /**
     * Obtiene un IaPeriodoImputaciones por su ID.
     * @param id El ID del periodo de imputación a buscar.
     * @return Un Optional conteniendo el IaPeriodoImputaciones si se encuentra, o vacío si no.
     */
    Optional<IaPeriodoImputaciones> findById(Integer id);

    /**
     * Actualiza parcialmente un IaPeriodoImputaciones existente usando datos de un DTO.
     * Solo los campos presentes (no null) en el DTO se usarán para actualizar la entidad.
     * @param id El ID del periodo a actualizar parcialmente.
     * @param periodoUpdateDTO DTO con los campos a modificar. Los campos null en el DTO se ignoran.
     * @return El IaPeriodoImputaciones actualizado.
     * @throws IntranetException Si el periodo no se encuentra o hay un error de validación/negocio.
     */
    IaPeriodoImputaciones patch(Integer id, IaPeriodoImputacionesUpdateDTO periodoUpdateDTO) throws IntranetException;

    /**
     * Crea un nuevo IaPeriodoImputaciones.
     * Establece automáticamente los campos de auditoría de creación.
     * Los campos no proporcionados en el DTO (y que permiten null) serán null.
     *
     * @param createDTO DTO con los datos para la creación.
     * @return El IaPeriodoImputacion recien creado.
     * @throws IntranetException Si hay errores de valicación o negocio.
     */
    IaPeriodoImputaciones create(IaPeriodoImputacionesCreateDTO createDTO) throws IntranetException;

    /**
     * Busca todos los periodos de imputación para un empleado específico.
     * @param idCiaEmpleado El ID del empleado.
     * @param pageable Información de paginación y ordenación.
     * @return Lista de periodos de imputación del empleado.
     * @throws IntranetException Si ocurre algún error.
     */
    Page<IaPeriodoImputaciones> findByIdCiaEmpleadoPage(Integer idCiaEmpleado, Pageable pageable) throws IntranetException;

    /**
     * Busca periodos de imputación modificados después de una fecha específica.
     * @param fecha La fecha límite.
     * @param pageable Información de paginación y ordenación.
     * @return Lista de periodos de imputación modificados después de la fecha.
     * @throws IntranetException Si ocurre algún error.
     */
    Page<IaPeriodoImputaciones> findByFechaModiAfter(java.util.Date fecha, Pageable pageable) throws IntranetException;

    /**
     * Busca periodos de imputación modificados entre dos fechas específicas.
     * @param fechaInicio Fecha de inicio del rango.
     * @param fechaFin Fecha de fin del rango.
     * @param pageable Información de paginación y ordenación.
     * @return Lista de periodos de imputación modificados dentro del rango.
     * @throws IntranetException Si ocurre algún error.
     */
    Page<IaPeriodoImputaciones> findByFechaModiBetween(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;

    /**
     * Encuentra periodos por fechaInicio (comparación de día), con paginación.
     * @param fechaInicio La fecha de inicio a buscar (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     */
    Page<IaPeriodoImputaciones> findByFechaInicio(java.util.Date fechaInicio, Pageable pageable) throws IntranetException ;

    /**
     * Encuentra periodos por idCiaValidador, con paginación.
     * @param idCiaValidador El ID del validador.
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     */
    Page<IaPeriodoImputaciones> findByIdCiaValidador(Integer idCiaValidador, Pageable pageable) throws IntranetException;

    /**
     * Busca todos los periodos de imputación paginados para un empleado con fechas de inicio y fin exactas.
     * @param idCiaEmpleado El ID del empleado.
     * @param fechaInicio La fecha de inicio (YYYY-MM-DD).
     * @param fechaFin La fecha de fin (YYYY-MM-DD).
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     * @throws IntranetException Si faltan parámetros obligatorios o ocurre un error.
     */
    Page<IaPeriodoImputaciones> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(Integer idCiaEmpleado, java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;

    /**
     * Busca todos los periodos de imputación paginados con fechas de inicio y fin exactas.
     * Recibe fechas como java.util.Date y las convierte a java.sql.Date para la búsqueda.
     * @param fechaInicio La fecha de inicio (YYYY-MM-DD, como java.util.Date).
     * @param fechaFin La fecha de fin (YYYY-MM-DD, como java.util.Date).
     * @param pageable Información de paginación y ordenación.
     * @return Página de periodos.
     * @throws IntranetException Si faltan parámetros obligatorios o ocurre un error.
     */
    Page<IaPeriodoImputaciones> findByFechaInicioAndFechaFin(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;

    /**
     * Actualiza campos específicos de múltiples periodos de imputación
     * encontrados por idCiaEmpleado y un rango de fechaModi.
     * @param empleadoId ID del empleado.
     * @param fechaModiInicio Fecha de inicio del rango de fechaModi (YYYY-MM-DD).
     * @param fechaModiFin Fecha de fin del rango de fechaModi (YYYY-MM-DD).
     * @param updateDTO DTO con los campos a modificar en los registros encontrados.
     * @return Lista de los periodos que fueron actualizados.
     * @throws IntranetException Si faltan parámetros, formato de fecha inválido, empleado no existe, o hay un error.
     */
    List<IaPeriodoImputaciones> batchPatchByEmpleadoAndFechaModi(Integer empleadoId, java.util.Date fechaModiInicio, java.util.Date fechaModiFin, IaPeriodoImputacionesUpdateDTO updateDTO) throws IntranetException;
}

