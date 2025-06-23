package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.service.mantenimiento.empleados.CtRolesService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class CtRolesController {

    @Autowired
    private CtRolesService ctRolesService;

    /**
     * Endpoint GET para obtener todos los roles.
     * @return Una ResponseEntity que contiene una lista de todos los CtRoles.
     */
    @GetMapping("/todosRoles")
    public ResponseEntity<List<CtRoles>> getAllRoles() {
        log.info("Solicitud recibida para obtener todos los roles.");
        List<CtRoles> roles = ctRolesService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    /**
     * Endpoint GET para obtener un único rol por su ID.
     * @param idRol El ID del rol a recuperar.
     * @return Una ResponseEntity que contiene el objeto CtRoles si se encuentra (200 OK), o 404 Not Found.
     */
    @GetMapping("rolId/{idRol}")
    public ResponseEntity<CtRoles> getRoleById(@PathVariable Integer idRol) {
        log.info("Solicitud recibida para obtener rol por ID: {}", idRol);
        Optional<CtRoles> role = ctRolesService.getRoleById(idRol);
        return role.map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Rol con ID {} no encontrado.", idRol);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
                });
    }

    /**
     * Endpoint POST para crear un nuevo rol.
     * @param newRole El objeto CtRoles a crear, recibido en el cuerpo de la solicitud.
     * @return Una ResponseEntity con el objeto CtRoles creado y el estado 201 Created.
     */
    @PostMapping("/nuevoRol")
    public ResponseEntity<CtRoles> createRole(@RequestBody CtRoles newRole) {
        log.info("Solicitud recibida para crear un nuevo rol: {}", newRole.getNombre());
        try {
            CtRoles createdRole = ctRolesService.createRole(newRole);
            log.info("Rol creado con éxito con ID: {}", createdRole.getIdRol());
            return new ResponseEntity<>(createdRole, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación durante la creación del rol: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (Exception e) {
            log.error("Error inesperado durante la creación del rol: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint PATCH para actualizar parcialmente un rol existente.
     * @param idRol El ID del rol a actualizar.
     * @param updates Un mapa de campos a actualizar, recibido en el cuerpo de la solicitud.
     * @return Una ResponseEntity con el objeto CtRoles actualizado (200 OK).
     */
    @PatchMapping("/modificarRolPorId/{idRol}")
    public ResponseEntity<CtRoles> patchRole(
            @PathVariable Integer idRol,
            @RequestBody Map<String, Object> updates) {
        log.info("Solicitud recibida para actualizar parcialmente el rol con ID: {}", idRol);
        try {
            CtRoles updatedRole = ctRolesService.patchRole(idRol, updates);
            log.info("Rol con ID {} actualizado parcialmente con éxito.", idRol);
            return ResponseEntity.ok(updatedRole);
        } catch (NoSuchElementException e) {
            log.warn("Rol con ID {} no encontrado para PATCH. Mensaje: {}", idRol, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            log.warn("Argumento inválido para PATCH del rol con ID {}: {}", idRol, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (Exception e) {
            log.error("Error inesperado durante el PATCH para el rol con ID {}: {}", idRol, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
