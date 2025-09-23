package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CtTiposProyectoCreateDTO;
import es.futurespace.intranet.dto.mantenimiento.CtTiposProyectoUpdateDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date; // Para campos de fecha
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del nuevo servicio de TipoProyecto (implementación con paginación y PATCH)
 */
public interface CtTiposProyectoService {

    /**
     * Crea un nuevo tipo de proyecto.
     * @param createDTO DTO con los datos del nuevo tipo de proyecto.
     * @return El tipo de proyecto creado.
     * @throws IntranetException si ya existe un tipo con el mismo nombre o hay un error.
     */
    CtTiposProyecto create(CtTiposProyectoCreateDTO createDTO) throws IntranetException;

    /**
     * Obtiene un tipo de proyecto por su ID.
     * @param id El ID del tipo de proyecto.
     * @return Optional conteniendo el tipo de proyecto si existe.
     */
    Optional<CtTiposProyecto> getById(Integer id);

    /**
     * Obtiene una página de tipos de proyecto.
     * @param soloActivos Si true, solo incluye tipos donde fechaBaja es null. Si false, incluye todos.
     * @param pageable Información de paginación y ordenación.
     * @return Página de tipos de proyecto.
     */
    Page<CtTiposProyecto> getAll(boolean soloActivos, Pageable pageable);

    /**
     * Actualiza parcialmente un tipo de proyecto existente.
     * Solo los campos presentes en el DTO se actualizan.
     * @param id El ID del tipo de proyecto a actualizar.
     * @param updateDTO DTO con los campos a modificar.
     * @return El tipo de proyecto actualizado.
     * @throws IntranetException si no se encuentra el tipo, el nombre ya existe, o hay un error.
     */
    CtTiposProyecto patch(Integer id, CtTiposProyectoUpdateDTO updateDTO) throws IntranetException;

    /**
     * Realiza la baja lógica de un tipo de proyecto.
     * Establece fechaBaja y idCiaUsuarioBaja.
     * @param id El ID del tipo de proyecto a dar de baja.
     * @return El tipo de proyecto dado de baja.
     * @throws IntranetException si no se encuentra el tipo o hay un error.
     */
    CtTiposProyecto deactivate(Integer id) throws IntranetException;

    /**
     * Activa un tipo de proyecto dado de baja lógicamente.
     * Establece fechaBaja y idCiaUsuarioBaja a null, y actualiza campos de modificación.
     * @param id El ID del tipo de proyecto a activar.
     * @return El tipo de proyecto activado.
     * @throws IntranetException si no se encuentra el tipo o hay un error.
     */
    CtTiposProyecto activate(Integer id) throws IntranetException;

    /**
     * Busca una página de tipos de proyecto por idCiaUsuarioAlta.
     * @param idCiaUsuarioAlta El ID del usuario que dio de alta.
     * @param pageable Información de paginación y ordenación.
     * @return Página de tipos de proyecto.
     * @throws IntranetException si el usuario no existe o hay un error.
     */
    Page<CtTiposProyecto> findByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable) throws IntranetException;

    /**
     * Busca una página de tipos de proyecto por idCiaUsuarioModi.
     * @param idCiaUsuarioModi El ID del último usuario que modificó.
     * @param pageable Información de paginación y ordenación.
     * @return Página de tipos de proyecto.
     * @throws IntranetException si el usuario no existe o hay un error.
     */
    Page<CtTiposProyecto> findByIdCiaUsuarioModi(Integer idCiaUsuarioModi, Pageable pageable) throws IntranetException;

    /**
     * Busca tipos de proyecto modificados después de una fecha específica.
     * @param fecha La fecha límite.
     * @param pageable Información de paginación y ordenación.
     * @return Página de tipos de proyecto modificados después de la fecha.
     * @throws IntranetException Si ocurre algún error.
     */
    Page<CtTiposProyecto> findByFechaModiAfter(java.util.Date fecha, Pageable pageable) throws IntranetException;

    /**
     * Busca tipos de proyecto modificados entre dos fechas específicas.
     * @param fechaInicio Fecha de inicio del rango.
     * @param fechaFin Fecha de fin del rango.
     * @param pageable Información de paginación y ordenación.
     * @return Página de tipos de proyecto modificados dentro del rango.
     * @throws IntranetException Si ocurre algún error.
     */
    Page<CtTiposProyecto> findByFechaModiBetween(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException;

}
