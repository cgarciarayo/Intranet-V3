package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CtRolesService {

    /**
     * Obtiene todos los roles.
     * @return Una lista de todos los objetos CtRoles.
     */
    List<CtRoles> getAllRoles();

    /**
     * Obtiene un rol por su ID.
     * @param idRol El ID del rol a recuperar.
     * @return Un Optional que contiene el objeto CtRoles si se encuentra, o vacío si no.
     */
    Optional<CtRoles> getRoleById(Integer idRol);

    /**
     * Crea un nuevo rol.
     * @param newRole El objeto CtRoles a crear.
     * @return El objeto CtRoles recién creado con su ID generado.
     * @throws IllegalArgumentException si el nombre del rol es nulo o vacío, o si ya existe un rol con ese nombre.
     */
    CtRoles createRole(CtRoles newRole);

    /**
     * Actualiza parcialmente un rol existente.
     * @param idRol El ID del rol a actualizar.
     * @param updates Un mapa de campos a actualizar y sus nuevos valores (ej. "nombre").
     * @return El objeto CtRoles actualizado.
     * @throws java.util.NoSuchElementException si no se encuentra el rol con el ID especificado.
     * @throws IllegalArgumentException si los datos de actualización no son válidos o si el nombre ya existe.
     */
    CtRoles patchRole(Integer idRol, Map<String, Object> updates);
}
