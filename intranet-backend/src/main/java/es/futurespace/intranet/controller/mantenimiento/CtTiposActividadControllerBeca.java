package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.service.mantenimiento.empleados.CtTiposActividadBecaService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@CrossOrigin
@Log4j2
@RequestMapping(ApiConstants.API_PATH)
public class CtTiposActividadControllerBeca {

    @Autowired
    private CtTiposActividadBecaService ctTiposActividadBecaService;

    /**
     * Endpoint GET para obtener todos los tipos de actividad de manera paginada.
     * Los parámetros 'page' y 'size' son opcionales y se usan para la paginación.
     *
     * @param page Número de página (por defecto 0, la primera página).
     * @param size Tamaño de la página (por defecto 10, número de elementos por página).
     * @return Una respuesta HTTP que contiene un objeto Page con la lista de tipos de actividad.
     */
    @GetMapping("/todosTipos") // Mapea a /api/tipos-actividad
    public ResponseEntity<Page<CtTiposActividad>> getAllTiposActividad(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Solicitud GET para obtener tipos de actividad paginados. Página: {}, Tamaño: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<CtTiposActividad> tiposActividadPage = ctTiposActividadBecaService.getAllTiposActividad(pageable);
        return ResponseEntity.ok(tiposActividadPage);
    }

    /**
     * Endpoint GET para obtener tipos de actividad filtrados por una fecha de alta específica.
     * La fecha se recibe como LocalDate (YYYY-MM-DD) y se usa para buscar todos los registros de ese día.
     *
     * @param fechaAltaLocal La fecha de alta a buscar, en formato YYYY-MM-DD.
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de actividad filtrados.
     */
    @GetMapping("/by-fecha-alta")
    public ResponseEntity<Page<CtTiposActividad>> getByFechaAlta(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaAltaLocal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Convertir LocalDate a java.util.Date para el inicio del día (00:00:00.000)
        Date startDate = Date.from(fechaAltaLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Convertir LocalDate a java.util.Date para el fin del día (23:59:59.999)
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate); // Partimos del inicio del día
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();

        log.info("Solicitud GET para tipos de actividad por fechaAlta: {}. Buscando entre {} y {}. Página: {}, Tamaño: {}",
                fechaAltaLocal, startDate, endDate, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<CtTiposActividad> tiposActividadPage = ctTiposActividadBecaService.getByFechaAltaBetween(startDate, endDate, pageable);
        return ResponseEntity.ok(tiposActividadPage);
    }

    /**
     * Endpoint GET para obtener tipos de actividad filtrados por el ID de la compañía del usuario que los dio de alta.
     * @param idCia El ID de la compañía del usuario de alta.
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de actividad filtrados.
     */
    @GetMapping("/by-cia-usuario-alta")
    public ResponseEntity<Page<CtTiposActividad>> getByIdCiaUsuarioAlta(
            @RequestParam("idCia") Integer idCia, // Recibe el Integer directamente
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Solicitud GET para obtener tipos de actividad por idCiaUsuarioAlta: {}. Página: {}, Tamaño: {}",
                idCia, page, size);
        Pageable pageable = PageRequest.of(page, size);

        Page<CtTiposActividad> tiposActividadPage = ctTiposActividadBecaService.getByIdCiaUsuarioAlta(idCia, pageable);
        return ResponseEntity.ok(tiposActividadPage);
    }

    /**
     * Endpoint GET para obtener tipos de actividad filtrados por una fecha de modificación específica.
     * La fecha se recibe como LocalDate (YYYY-MM-DD) y se usa para buscar todos los registros de ese día.
     *
     * @param fechaModiLocal La fecha de modificación a buscar, en formato YYYY-MM-DD.
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de actividad filtrados.
     */
    @GetMapping("/by-fecha-modi")
    public ResponseEntity<Page<CtTiposActividad>> getByFechaModi(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaModiLocal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Convertir LocalDate a java.util.Date para el inicio del día (00:00:00.000)
        Date startDate = Date.from(fechaModiLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Convertir LocalDate a java.util.Date para el fin del día (23:59:59.999)
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate); // Partimos del inicio del día
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endDate = calendar.getTime();

        log.info("Solicitud GET para tipos de actividad por fechaModi: {}. Buscando entre {} y {}. Página: {}, Tamaño: {}",
                fechaModiLocal, startDate, endDate, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<CtTiposActividad> tiposActividadPage = ctTiposActividadBecaService.getByFechaModiBetween(startDate, endDate, pageable);
        return ResponseEntity.ok(tiposActividadPage);
    }

    /**
     * Endpoint para actualizar parcialmente un tipo de actividad existente.
     * Permite actualizar campos específicos de un tipo de actividad.
     * @param idTipoActividad El ID del tipo de actividad a actualizar.
     * @param updates Un mapa JSON con los campos a actualizar y sus nuevos valores.
     * @return El tipo de actividad actualizado.
     */
    @PatchMapping("/actualizarTipoAct/{idTipoActividad}")
    public ResponseEntity<CtTiposActividad> patchTipoActividad(
            @PathVariable Integer idTipoActividad,
            @RequestBody Map<String, Object> updates) {
        log.info("Solicitud PATCH para actualizar tipo de actividad con ID: {}", idTipoActividad);
        try {
            CtTiposActividad updatedActividad = ctTiposActividadBecaService.patchTipoActividad(idTipoActividad, updates);
            log.info("Tipo de actividad con ID {} actualizado correctamente.", idTipoActividad);
            return ResponseEntity.ok(updatedActividad);
        } catch (NoSuchElementException e) {
            log.warn("Error al actualizar: Tipo de actividad con ID {} no encontrado. Mensaje: {}", idTipoActividad, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Not Found
        } catch (IllegalArgumentException e) {
            log.warn("Error de argumento al actualizar tipo de actividad con ID {}: {}", idTipoActividad, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // 400 Bad Request
        } catch (Exception e) {
            log.error("Error inesperado al realizar PATCH para el tipo de actividad con ID {}: {}", idTipoActividad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    /**
     * Endpoint para crear un nuevo tipo de actividad.
     * Recibe el objeto CtTiposActividad en el cuerpo de la petición.
     * @param nuevoTipoActividad El objeto CtTiposActividad con los datos a crear.
     * @return ResponseEntity con el tipo de actividad creado y el estado HTTP 201 Created.
     */
    @PostMapping("/nuevoTipoAct")
    public ResponseEntity<CtTiposActividad> createTipoActividad(@RequestBody CtTiposActividad nuevoTipoActividad) {
        log.info("Solicitud POST para crear un nuevo tipo de actividad.");
        try {
            CtTiposActividad createdActividad = ctTiposActividadBecaService.createTipoActividad(nuevoTipoActividad);
            log.info("Nuevo tipo de actividad creado con ID: {}", createdActividad.getIdTipoActividad());
            return new ResponseEntity<>(createdActividad, HttpStatus.CREATED); // 201 Created
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear tipo de actividad: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // 400 Bad Request
        } catch (Exception e) {
            log.error("Error inesperado al crear tipo de actividad: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

}
