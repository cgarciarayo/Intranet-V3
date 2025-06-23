package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Map;

public interface CtTiposActividadBecaService {

    /**
     * Obtiene una lista paginada de todos los tipos de actividad.
     * @param pageable Objeto Pageable con la información de paginación (número de página, tamaño, ordenación).
     * @return Un objeto Page que contiene la lista de tipos de actividad y la información de paginación.
     */
    Page<CtTiposActividad> getAllTiposActividad(Pageable pageable);

    /**
     * Obtiene una lista paginada de tipos de actividad filtrados por un rango de fecha de alta.
     * @param startDate La fecha de inicio del rango (inclusive).
     * @param endDate La fecha de fin del rango (inclusive).
     * @param pageable Objeto Pageable con información de paginación.
     * @return Un objeto Page que contiene la lista de tipos de actividad filtrados.
     */
    Page<CtTiposActividad> getByFechaAltaBetween(Date startDate, Date endDate, Pageable pageable);

    /**
     * Obtiene una lista paginada de tipos de actividad filtrados por el ID de la compañía del usuario de alta.
     * @param idCiaUsuarioAlta El ID de la compañía del usuario que dio de alta la actividad.
     * @param pageable Objeto Pageable con información de paginación.
     * @return Un objeto Page que contiene la lista de tipos de actividad filtrados.
     */
    Page<CtTiposActividad> getByIdCiaUsuarioAlta(Integer idCiaUsuarioAlta, Pageable pageable);

    /**
     * Obtiene una lista paginada de tipos de actividad filtrados por un rango de fecha de modificación.
     * @param startDate La fecha de inicio del rango (inclusive).
     * @param endDate La fecha de fin del rango (inclusive).
     * @param pageable Objeto Pageable con información de paginación.
     * @return Un objeto Page que contiene la lista de tipos de actividad filtrados.
     */
    Page<CtTiposActividad> getByFechaModiBetween(Date startDate, Date endDate, Pageable pageable);

    /**
     * Actualiza parcialmente un tipo de actividad existente.
     * @param idTipoActividad El ID del tipo de actividad a actualizar.
     * @param updates Un mapa con los campos a actualizar y sus nuevos valores.
     * @return El tipo de actividad actualizado.
     * @throws java.util.NoSuchElementException Si no se encuentra el tipo de actividad con el ID especificado.
     * @throws IllegalArgumentException Si algún valor en el mapa no es del tipo esperado o el campo no es actualizable.
     */
    CtTiposActividad patchTipoActividad(Integer idTipoActividad, Map<String, Object> updates);

    /**
     * Crea un nuevo tipo de actividad en la base de datos.
     * Los campos de auditoría (fechaAlta) se establecerán automáticamente por el servicio.
     * @param nuevoTipoActividad El objeto CtTiposActividad con los datos a crear.
     * @return El tipo de actividad recién creado, con su ID autogenerado y campos de auditoría.
     * @throws IllegalArgumentException Si algún campo obligatorio no se proporciona o es inválido.
     */
    CtTiposActividad createTipoActividad(CtTiposActividad nuevoTipoActividad);

}
