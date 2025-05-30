package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidadRent;
import es.futurespace.intranet.service.rentabilidad.RtEstadosRentabilidadRentService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class RtEstadosRentabilidadRentController {

    @Autowired
    private RtEstadosRentabilidadRentService rtEstadosRentabilidadRentService;

    @GetMapping("/todass")
    public Page<RtEstadosRentabilidadRent> consulta(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return rtEstadosRentabilidadRentService.all(pageable);
    }


    @GetMapping("/by-fecha")
    public Page<RtEstadosRentabilidadRent> getByFechaModi(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return rtEstadosRentabilidadRentService.findByFechaModiAfter(fecha, pageable);
    }

    // Nuevo método para PATCH
    @PatchMapping("/actualizar-parcial/{idProyecto}")
    public ResponseEntity<RtEstadosRentabilidadRent> patchRentabilidad(
            @PathVariable Integer idProyecto,
            @RequestBody Map<String, Object> updates) {
        try {
            RtEstadosRentabilidadRent updatedRentabilidad = rtEstadosRentabilidadRentService.patchRentabilidad(idProyecto, updates);
            return ResponseEntity.ok(updatedRentabilidad);
        } catch (RuntimeException e) {
            log.error("Error al actualizar parcialmente la rentabilidad: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Error inesperado al actualizar parcialmente la rentabilidad: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/by-fecha-alta-range")
    public Page<RtEstadosRentabilidadRent> getByFechaAltaRange(
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return rtEstadosRentabilidadRentService.findByFechaAltaBetween(fechaInicio, fechaFin, pageable);
    }

    @GetMapping("/filtrarRentabilidades")
    public ResponseEntity<Page<RtEstadosRentabilidadRent>> getByRentabilidades(
            @RequestParam("minObjetivo") BigDecimal rentabilidadMinimaObjetivo,
            @RequestParam("inicial") BigDecimal rentabilidadInicial,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        try {
            Page<RtEstadosRentabilidadRent> result = rtEstadosRentabilidadRentService.findByRentabilidadMinimaObjetivoAndRentabilidadInicial(
                    rentabilidadMinimaObjetivo,
                    rentabilidadInicial,
                    pageable
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al buscar por rentabilidadMinimaObjetivo y rentabilidadInicial: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/newEstado")
    public ResponseEntity<?> crearImputacion(@RequestBody RtEstadosRentabilidadRent nuevoEstado) {
        try {
            RtEstadosRentabilidadRent imputacionCreada = rtEstadosRentabilidadRentService.crearEstado(nuevoEstado);
            return new ResponseEntity<>(nuevoEstado, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error al crear el estado en la base de datos local: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al crear la imputación");
        }
    }



}
