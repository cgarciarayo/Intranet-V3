package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.service.ia.IaImputacionesHorasBecaService;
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
import java.util.List;

/**
 * Controlador para gestionar las imputaciones de horas.
 */
@RestController
@RequestMapping("/api")
@Log4j2
public class IaImputacionesHorasBecaController {

    @Autowired
    private IaImputacionesHorasBecaService iaImputacionesHorasBecaService;

    /**
     * Consulta todas las imputaciones de horas con paginación.
     *
     * @param page Número de la página a consultar (por defecto es 0).
     * @param size Tamaño de la página (por defecto es 10).
     * @return Página de imputaciones de horas.
     */
    @GetMapping("/all")
    public Page<IaImputacionesHoras> consulta(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return iaImputacionesHorasBecaService.all(pageable);
    }

    /**
     * Consulta las imputaciones de horas entre dos fechas.
     *
     * @param startDate Fecha de inicio en formato YYYY-MM-DD.
     * @param endDate Fecha de fin en formato YYYY-MM-DD.
     * @return Lista de imputaciones de horas entre las fechas especificadas.
     */
    @GetMapping("/selectFechas/{startDate}/{endDate}")
    public List<IaImputacionesHoras> consultarFechas(@PathVariable("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                     @PathVariable("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return iaImputacionesHorasBecaService.consultarFechas(startDate, endDate);
    }

    /**
     * Consulta las imputaciones de horas cuya fecha de modificación (fechaModi) sea mayor o igual que la fecha especificada.
     *
     * @param fechaModi Fecha de modificación en formato YYYY-MM-DD.
     * @return Lista de imputaciones de horas cuya fechaModi sea mayor o igual que la fecha especificada.
     */
    @GetMapping("/selectFechaModi/{fechaModi}")
    public List<IaImputacionesHoras> consultarPorFechaModiMayorOIgual(@PathVariable("fechaModi") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaModi) {
        return iaImputacionesHorasBecaService.consultarPorFechaModiMayorOIgual(fechaModi);
    }


    /**
     * Obtiene una imputación de horas por su ID.
     *
     * @param idImputacion ID de la imputación.
     * @return La imputación de horas correspondiente al ID, o un estado 404 si no se encuentra.
     */
    @GetMapping("/select/{idImputacion}")
    public ResponseEntity<IaImputacionesHoras> obtenerImputacionPorId(@PathVariable Integer idImputacion) {
        IaImputacionesHoras imputacion = iaImputacionesHorasBecaService.obtenerPorId(idImputacion);
        if (imputacion != null) {
            return ResponseEntity.ok(imputacion);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Modifica una imputación de horas existente.
     *
     * @param imputacionModificada La imputación de horas modificada.
     * @return Respuesta indicando el éxito o fracaso de la operación.
     */
    @PatchMapping("/modifyImputacion")
    public ResponseEntity<?> modificarImputacionPropio(@RequestBody IaImputacionesHoras imputacionModificada) {
        try {
            iaImputacionesHorasBecaService.modificarImputacion(imputacionModificada);
            return ResponseEntity.ok("Imputación modificada exitosamente en la base de datos local");
        } catch (Exception e) {
            log.error("Error al modificar la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al modificar la imputación");
        }
    }

    @PatchMapping("/modifyImputacion/{idImputacion}")
    public ResponseEntity<?> modificarImputacionPorId(@PathVariable int idImputacion, @RequestBody IaImputacionesHoras imputacionModificada) {
        try {
            iaImputacionesHorasBecaService.modificarImputacionId(idImputacion, imputacionModificada);
            return ResponseEntity.ok("Imputación modificada exitosamente en la base de datos local");
        } catch (Exception e) {
            log.error("Error al modificar la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al modificar la imputación");
        }
    }

    /**
     * Crea una nueva imputación de horas.
     *
     * @param nuevaImputacion La nueva imputación de horas.
     * @return La imputación de horas creada y un estado 201 Created, o un estado 500 en caso de error.
     */
    @PostMapping("/newImputacion")
    public ResponseEntity<?> crearImputacion(@RequestBody IaImputacionesHoras nuevaImputacion) {
        try {
            IaImputacionesHoras imputacionCreada = iaImputacionesHorasBecaService.crearImputacion(nuevaImputacion);
            return new ResponseEntity<>(imputacionCreada, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error al crear la imputación en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear la imputación");
        }
    }
}
