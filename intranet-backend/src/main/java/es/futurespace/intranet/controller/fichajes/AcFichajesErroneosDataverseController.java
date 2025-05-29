package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesErroneosCreateDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesErroneosUpdateDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.AcFichajesErroneosDataverseService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;

import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping(ApiConstants.API_PATH + "/fichajes-erroneos")
@Log4j2
public class AcFichajesErroneosDataverseController {

    private final AcFichajesErroneosDataverseService fichajesErroneosService;

    public AcFichajesErroneosDataverseController(AcFichajesErroneosDataverseService fichajesErroneosService) {
        this.fichajesErroneosService = fichajesErroneosService;
    }


    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajesErroneos> getFichajeErroneoById(
            @PathVariable Integer id,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Petición GET para AcFichajesErroneos con id: {}", id);
        return fichajesErroneosService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> getAllFichajesErroneos(
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Petición GET para página de AcFichajesErroneos. Paginación: {}", pageable);
        return ResponseEntity.ok(fichajesErroneosService.getAll(pageable));
    }

    @PostMapping(value = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajesErroneos> createFichajeErroneo(
            @Valid @RequestBody AcFichajesErroneosCreateDTO createDTO,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Petición POST para crear nuevo AcFichajesErroneos para usuario ID: {}", createDTO.getIdUsuario());
        try {
            AcFichajesErroneos createdFichaje = fichajesErroneosService.create(createDTO);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                    .buildAndExpand(createdFichaje.getIdFichajeErroneo()).toUri();
            return ResponseEntity.created(location).body(createdFichaje);
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                log.warn("Error de validación al crear fichaje: {}", e.getMessage());
                return ResponseEntity.notFound().build();
            }
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al crear AcFichajesErroneos: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajesErroneos> patchFichajeErroneo(
            @PathVariable Integer id,
            @Valid @RequestBody AcFichajesErroneosUpdateDTO updateDTO,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Petición PATCH para AcFichajesErroneos con id: {}", id);
        try {
            AcFichajesErroneos updatedFichaje = fichajesErroneosService.patch(id, updateDTO);
            return ResponseEntity.ok(updatedFichaje);
        } catch (IntranetException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al actualizar AcFichajesErroneos con id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/por-usuario", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorUsuario(
            @RequestParam Integer idUsuario,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        log.info("Buscando fichajes erróneos paginados por idUsuario: {} con paginación: {}", idUsuario, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByIdUsuario(idUsuario, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())) return ResponseEntity.badRequest().body(null);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) return ResponseEntity.notFound().build();
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-tipo-fichaje", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorTipoFichaje(
            @RequestParam Integer tipoFichajeId,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Buscando fichajes erróneos paginados por tipoFichajeId: {} con paginación: {}", tipoFichajeId, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByTipoFichaje(tipoFichajeId, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getMessage(), "ID de Tipo de Fichaje es obligatorio.")) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-tarjeta", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorTarjeta(
            @RequestParam String tarjeta,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        log.info("Buscando fichajes erróneos paginados por tarjeta: {} con paginación: {}", tarjeta, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByTarjeta(tarjeta, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getMessage(),"El número de tarjeta es obligatorio.")) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-tipo-procedencia", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorTipoProcedencia(
            @RequestParam Integer tipoProcedenciaId,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Buscando fichajes erróneos paginados por tipoProcedenciaId: {} con paginación: {}", tipoProcedenciaId, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByTipoProcedencia(tipoProcedenciaId, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getMessage(), "ID de Tipo de Procedencia es obligatorio.")) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-hora-fichaje-rango", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorHoraFichajeRango(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") Date horaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") Date horaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Buscando fichajes erróneos paginados por horaFichaje entre {} y {} con paginación: {}", horaInicio, horaFin, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByHoraFichajeBetween(horaInicio, horaFin, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getMessage(), "Las fechas de inicio y fin son obligatorias.") || Objects.equals(e.getMessage(), "Fecha de inicio no puede ser posterior a fecha de fin.")) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-fecha-fichaje-despues", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorHoraFichajeDespues(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Buscando fichajes erróneos paginados por horaFichaje después del día {} con paginación: {}", fecha, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByHoraFichajeAfter(fecha, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getMessage(),  "La fecha es obligatoria.")) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-fecha-fichaje-antes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajesErroneos>> findFichajesPorHoraFichajeAntes(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Buscando fichajes erróneos paginados por fecha antes del día {} con paginación: {}", fecha, pageable);
        try {
            return ResponseEntity.ok(fichajesErroneosService.findByHoraFichajeBefore(fecha, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getMessage(),  "La fecha es obligatoria.")) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }
}
