package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.service.mantenimiento.empleados.CtTipoGestorDocumentalService;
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
public class CtTipoGestorDocumentalController {

    @Autowired
    private CtTipoGestorDocumentalService ctTipoGestorDocumentalService;

    /**
     * Endpoint GET para obtener todos los tipos de gestor documental.
     * @return Una respuesta HTTP que contiene una lista de objetos CtTiposGestorDocumentacion.
     */
    @GetMapping("/tipos")
    public ResponseEntity<List<CtTiposGestorDocumentacion>> getAllTiposGestorDocumental() {
        log.info("Solicitud GET para obtener todos los tipos de gestor documental.");
        List<CtTiposGestorDocumentacion> tiposGestorDocumental = ctTipoGestorDocumentalService.getAllTiposGestorDocumental();
        return ResponseEntity.ok(tiposGestorDocumental);
    }

    /**
     * Endpoint GET para obtener un tipo de gestor documental específico por su ID.
     * @param idTipoGestorDocumental El ID del tipo de gestor documental a buscar.
     * @return Una respuesta HTTP que contiene el objeto CtTiposGestorDocumentacion si se encuentra,
     * o un estado 404 Not Found si no existe.
     */
    @GetMapping("/idTipo/{idTipoGestorDocumental}") // Mapea a /api/tipos-gestor-documental/{id}
    public ResponseEntity<CtTiposGestorDocumentacion> getByIdTipoGestorDocumental(
            @PathVariable Integer idTipoGestorDocumental) {

        log.info("Solicitud GET para obtener tipo de gestor documental con ID: {}", idTipoGestorDocumental);
        Optional<CtTiposGestorDocumentacion> tipoGestorDocumental = ctTipoGestorDocumentalService.getByIdTipoGestorDocumental(idTipoGestorDocumental);

        if (tipoGestorDocumental.isPresent()) {
            log.info("Tipo de gestor documental con ID {} encontrado.", idTipoGestorDocumental);
            return ResponseEntity.ok(tipoGestorDocumental.get());
        } else {
            log.warn("Tipo de gestor documental con ID {} no encontrado.", idTipoGestorDocumental);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Not Found
        }
    }

    /**
     * Endpoint para crear un nuevo tipo de gestor documental.
     * @param nuevoTipoGestorDocumental El objeto CtTiposGestorDocumentacion con los datos a crear.
     * @return ResponseEntity con el tipo de gestor documental creado y el estado HTTP 201 Created.
     */
    @PostMapping("/nuevoTipo")
    public ResponseEntity<CtTiposGestorDocumentacion> createTipoGestorDocumental(@RequestBody CtTiposGestorDocumentacion nuevoTipoGestorDocumental) {
        log.info("Solicitud POST para crear un nuevo tipo de gestor documental.");
        try {
            CtTiposGestorDocumentacion createdGestorDocumental = ctTipoGestorDocumentalService.createTipoGestorDocumental(nuevoTipoGestorDocumental);
            log.info("Nuevo tipo de gestor documental creado con ID: {}", createdGestorDocumental.getIdTipoGestorDocumental());
            return new ResponseEntity<>(createdGestorDocumental, HttpStatus.CREATED); // 201 Created
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear tipo de gestor documental: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // 400 Bad Request
        } catch (Exception e) {
            log.error("Error inesperado al crear tipo de gestor documental: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    /**
     * Endpoint para actualizar parcialmente un tipo de gestor documental existente.
     * Permite actualizar la descripción de un tipo de gestor documental.
     * @param idTipoGestorDocumental El ID del tipo de gestor documental a actualizar.
     * @param updates Un mapa JSON con los campos a actualizar y sus nuevos valores (solo 'descripcion').
     * @return El tipo de gestor documental actualizado.
     */
    @PatchMapping("/actualizarTipoGestor/{idTipoGestorDocumental}")
    public ResponseEntity<CtTiposGestorDocumentacion> patchTipoGestorDocumental(
            @PathVariable Integer idTipoGestorDocumental,
            @RequestBody Map<String, Object> updates) {
        log.info("Solicitud PATCH para actualizar tipo de gestor documental con ID: {}", idTipoGestorDocumental);
        try {
            CtTiposGestorDocumentacion updatedGestorDocumental = ctTipoGestorDocumentalService.patchTipoGestorDocumental(idTipoGestorDocumental, updates);
            log.info("Tipo de gestor documental con ID {} actualizado correctamente.", idTipoGestorDocumental);
            return ResponseEntity.ok(updatedGestorDocumental);
        } catch (NoSuchElementException e) {
            log.warn("Error al actualizar: Tipo de gestor documental con ID {} no encontrado. Mensaje: {}", idTipoGestorDocumental, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Not Found
        } catch (IllegalArgumentException e) {
            log.warn("Error de argumento al actualizar tipo de gestor documental con ID {}: {}", idTipoGestorDocumental, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // 400 Bad Request
        } catch (Exception e) {
            log.error("Error inesperado al realizar PATCH para el tipo de gestor documental con ID {}: {}", idTipoGestorDocumental, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

}
