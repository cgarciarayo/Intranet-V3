package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CtTipoGestorDocumentalService {

    /**
     * Obtiene una lista de todos los tipos de gestor documental sin paginación.
     * @return Una lista de objetos CtTiposGestorDocumentacion.
     */
    List<CtTiposGestorDocumentacion> getAllTiposGestorDocumental();

    /**
     * Obtiene un tipo de gestor documental por su ID.
     * @param idTipoGestorDocumental El ID del tipo de gestor documental a buscar.
     * @return Un Optional que contiene el tipo de gestor documental si se encuentra, o un Optional vacío si no.
     */
    Optional<CtTiposGestorDocumentacion> getByIdTipoGestorDocumental(Integer idTipoGestorDocumental);

    /**
     * Crea un nuevo tipo de gestor documental.
     * @param nuevoTipoGestorDocumental El objeto CtTiposGestorDocumentacion a crear.
     * @return El tipo de gestor documental creado, con su ID autogenerado.
     * @throws IllegalArgumentException Si la descripción es nula o vacía.
     */
    CtTiposGestorDocumentacion createTipoGestorDocumental(CtTiposGestorDocumentacion nuevoTipoGestorDocumental);

    /**
     * Actualiza parcialmente un tipo de gestor documental existente.
     * @param idTipoGestorDocumental El ID del tipo de gestor documental a actualizar.
     * @param updates Un mapa con los campos a actualizar y sus nuevos valores (solo 'descripcion').
     * @return El tipo de gestor documental actualizado.
     * @throws java.util.NoSuchElementException Si no se encuentra el tipo de gestor documental.
     * @throws IllegalArgumentException Si el valor de 'descripcion' no es String o está vacío.
     */
    CtTiposGestorDocumentacion patchTipoGestorDocumental(Integer idTipoGestorDocumental, Map<String, Object> updates);

}
