package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.service.mantenimiento.calendario.CaTiposJornadasService;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class CaTiposJornadasBeca {

    @Autowired
    private CaTiposJornadasService caTiposJornadasService;

    /**
     * Endpoint para obtener todos los tipos de jornada de manera paginada.
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de jornada.
     */
    @GetMapping("/todasJornadas")
    public ResponseEntity<Page<CaTiposJornadas>> getAllTiposJornadas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Solicitud GET para obtener tipos de jornada. Página: {}, Tamaño: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<CaTiposJornadas> tiposJornadasPage = caTiposJornadasService.getAllTiposJornadas(pageable);
        return ResponseEntity.ok(tiposJornadasPage);
    }

    /**
     * Endpoint para obtener tipos de jornada filtrados por idCiaUsuarioAlta y fechaAlta.
     * La fecha se recibe como String (YYYY-MM-DD) y se usa para definir un rango de 24h.
     * @param idCiaUsuarioAlta ID de la compañía del usuario que dio de alta.
     * @param fechaStr Fecha de alta en formato String (ej. "yyyy-MM-dd").
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de jornada filtrados.
     */
    @GetMapping("/by-cia-and-fecha-alta")
    public ResponseEntity<Page<CaTiposJornadas>> getByIdCiaUsuarioAltaAndFechaAlta(
            @RequestParam("idCia") Integer idCiaUsuarioAlta,
            @RequestParam("fecha") String fechaStr,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws ParseException {

        // Formato para parsear la fecha de entrada (solo el día)
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd");
        Date fechaDia = parser.parse(fechaStr);

        Calendar calendar = Calendar.getInstance();

        // Inicio del día (00:00:00)
        calendar.setTime(fechaDia);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date fechaInicio = calendar.getTime();

        // Fin del día (23:59:59.999)
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date fechaFin = calendar.getTime();

        Pageable pageable = PageRequest.of(page, size);
        Page<CaTiposJornadas> result = caTiposJornadasService.findByIdCiaUsuarioAltaAndFechaAltaBetween(
                idCiaUsuarioAlta,
                fechaInicio,
                fechaFin,
                pageable
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint para obtener tipos de jornada cuya fecha de modificación sea mayor o igual que la fecha especificada.
     * La fecha se recibe como LocalDate (YYYY-MM-DD) y se convierte a java.util.Date al inicio de ese día.
     * @param fechaModiLocal Fecha mínima de modificación.
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de jornada filtrados.
     */
    @GetMapping("/by-fecha-modificacion-desde")
    public ResponseEntity<Page<CaTiposJornadas>> getByFechaModificacionGreaterThanEqual(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaModiLocal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {


        Date fechaParaBuscar = Date.from(fechaModiLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());

        log.info("Buscando tipos de jornada con fechaModi mayor o igual que {} (convertido a Date: {}). Página: {}, Tamaño: {}",
                fechaModiLocal, fechaParaBuscar, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<CaTiposJornadas> result = caTiposJornadasService.findByFechaModiGreaterThanEqual(
                fechaParaBuscar,
                pageable
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint para actualizar parcialmente un tipo de jornada existente.
     * Permite actualizar campos específicos de un tipo de jornada.
     * @param idTipoJornada El ID del tipo de jornada a actualizar.
     * @param updates Un mapa JSON con los campos a actualizar y sus nuevos valores.
     * @return El tipo de jornada actualizado.
     */
    @PatchMapping("/actualizarTipoJornada/{idTipoJornada}")
    public ResponseEntity<CaTiposJornadas> patchTipoJornada(
            @PathVariable Integer idTipoJornada,
            @RequestBody Map<String, Object> updates) {
        log.info("Solicitud PATCH para actualizar tipo de jornada con ID: {}", idTipoJornada);
        try {
            CaTiposJornadas updatedJornada = caTiposJornadasService.patchTipoJornada(idTipoJornada, updates);
            log.info("Tipo de jornada con ID {} actualizado correctamente.", idTipoJornada);
            return ResponseEntity.ok(updatedJornada);
        } catch (NoSuchElementException e) {
            log.warn("Error al actualizar: Tipo de jornada con ID {} no encontrado. Mensaje: {}", idTipoJornada, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Not Found
        } catch (IllegalArgumentException e) {
            log.warn("Error de argumento al actualizar tipo de jornada con ID {}: {}", idTipoJornada, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // 400 Bad Request
        } catch (Exception e) {
            log.error("Error inesperado al realizar PATCH para el tipo de jornada con ID {}: {}", idTipoJornada, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    /**
     * Endpoint para obtener tipos de jornada filtrados por el periodo de aplicación.
     * @param periodoAplicacion El valor del periodo de aplicación a buscar.
     * @param page Número de página (por defecto 0).
     * @param size Tamaño de la página (por defecto 10).
     * @return Una respuesta HTTP que contiene un objeto Page con los tipos de jornada filtrados.
     */
    @GetMapping("/by-periodo-aplicacion")
    public ResponseEntity<Page<CaTiposJornadas>> getByPeriodoAplicacion(
            @RequestParam("periodo") Integer periodoAplicacion, // Recibe el Integer directamente
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Solicitud GET para obtener tipos de jornada por periodoAplicacion: {}. Página: {}, Tamaño: {}",
                periodoAplicacion, page, size);
        Pageable pageable = PageRequest.of(page, size);

        try {
            Page<CaTiposJornadas> result = caTiposJornadasService.findByPeriodoAplicacion(periodoAplicacion, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al buscar tipos de jornada por periodoAplicacion {}: {}", periodoAplicacion, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint para crear un nuevo tipo de jornada.
     * Recibe el objeto CaTiposJornadas en el cuerpo de la petición.
     * @param nuevoTipoJornada El objeto CaTiposJornadas con los datos a crear.
     * @return ResponseEntity con el tipo de jornada creado y el estado HTTP 201 Created.
     */
    @PostMapping("/nuevaJornada")
    public ResponseEntity<CaTiposJornadas> createTipoJornada(@RequestBody CaTiposJornadas nuevoTipoJornada) {
        log.info("Solicitud POST para crear un nuevo tipo de jornada.");
        try {
            CaTiposJornadas createdJornada = caTiposJornadasService.createTipoJornada(nuevoTipoJornada);
            log.info("Nuevo tipo de jornada creado con ID: {}", createdJornada.getIdTipoJornada());
            return new ResponseEntity<>(createdJornada, HttpStatus.CREATED); // 201 Created
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear tipo de jornada: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // 400 Bad Request
        } catch (Exception e) {
            log.error("Error inesperado al crear tipo de jornada: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

}


