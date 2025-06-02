package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesCreateDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesUpdateDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.AcFichajesBecaService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping(ApiConstants.API_PATH_FICHAJES_BECA)
@Log4j2
public class FichajesControllerBeca {

    private final AcFichajesBecaService fichajesService;

    @Autowired
    public FichajesControllerBeca(AcFichajesBecaService fichajesService) {
        this.fichajesService = fichajesService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajes>> getAllFichajesPaginated(
            @RequestParam Integer userLogged,
            Pageable pageable) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} solicitando todos los fichajes paginados: {}", SecurityUtils.getCurrentUserLogin(), pageable);
        Page<AcFichajes> fichajesPage = fichajesService.getAllFichajes(pageable);
        return ResponseEntity.ok(fichajesPage);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> getFichajeById(
            @PathVariable Integer id,
            @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} solicitando fichaje con ID {}", SecurityUtils.getCurrentUserLogin(), id);
        return fichajesService.getFichajeById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/empleado/{idCiaEmpleado}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AcFichajes>> getFichajesByEmpleado(
            @PathVariable Integer idCiaEmpleado,
            @RequestParam Integer userLogged,
            Pageable pageable) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} solicitando fichajes paginados del empleado {}: {}", SecurityUtils.getCurrentUserLogin(), idCiaEmpleado, pageable);
        try {
            Page<AcFichajes> resultadoPage = fichajesService.findByIdCiaEmpleado(idCiaEmpleado, pageable);
            return ResponseEntity.ok(resultadoPage);
        } catch (IntranetException e) {
            if (e.getMessage() != null && e.getMessage().contains("Empleado con ID") && e.getMessage().contains("no encontrado")) {
                return ResponseEntity.notFound().build();
            }
            throw e;
        }
    }

    @GetMapping(value = "/rango-fecha-empleado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getFichajesByEmployeeAndDateRange(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam java.time.LocalDate from,
            @RequestParam java.time.LocalDate to,
            @RequestParam Integer userLogged,
            Pageable pageable) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} solicitando fichajes paginados del empleado {} entre {} y {}: {}",
                SecurityUtils.getCurrentUserLogin(), idCiaEmpleado, from, to, pageable);
        try {
            Page<AcFichajes> resultPage = fichajesService.findByIdCiaEmpleadoAndHoraFichajeBetween(idCiaEmpleado, from, to, pageable);
            return ResponseEntity.ok(resultPage);
        } catch (IntranetException e) {
            if (e.getMessage() != null && e.getMessage().contains("Empleado con ID") && e.getMessage().contains("no encontrado")) {
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage() != null && e.getMessage().contains("Empleado, fecha desde y fecha hasta son obligatorios.")) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
            if (e.getMessage() != null && e.getMessage().contains("Fecha 'desde' no puede ser posterior a fecha 'hasta'.")) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
            throw e;
        }
    }

    @GetMapping(value = "/despues-fecha-fichaje", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getFichajesModifiedAfter(
            @RequestParam java.time.LocalDate since,
            @RequestParam Integer userLogged,
            Pageable pageable) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} solicitando fichajes paginados con horaFichaje posterior a {}: {}",
                SecurityUtils.getCurrentUserLogin(), since, pageable);
        try {
            Page<AcFichajes> resultPage = fichajesService.findByHoraFichajeAfter(since, pageable);
            return ResponseEntity.ok(resultPage);
        } catch (IntranetException e) {
            if (e.getMessage() != null && e.getMessage().contains("Fecha 'desde' es obligatoria..")) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
            throw e;
        }
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> createFichaje(
            @Valid @RequestBody AcFichajesCreateDTO createDTO,
            @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} creando nuevo fichaje para empleado {}", SecurityUtils.getCurrentUserLogin(), createDTO.getIdCiaEmpleado());
        try {
            AcFichajes savedFichaje = fichajesService.createFichaje(createDTO);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                    .buildAndExpand(savedFichaje.getIdFichaje()).toUri();
            return ResponseEntity.created(location).body(savedFichaje);
        } catch (IntranetException e) {
            if (e.getMessage() != null && e.getMessage().contains("Empleado con ID") && e.getMessage().contains("no encontrado")) {
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage() != null && e.getMessage().contains("Tipo de Fichaje con ID") && e.getMessage().contains("no encontrado")) {
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage() != null && e.getMessage().contains("Tipo de Procedencia con ID") && e.getMessage().contains("no encontrado")) {
                return ResponseEntity.notFound().build();
            }
            throw e;
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> updateFichaje(
            @PathVariable Integer id,
            @Valid @RequestBody AcFichajesUpdateDTO updateDTO,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} actualizando (PUT) fichaje con ID {}", SecurityUtils.getCurrentUserLogin(), id);
        return fichajesService.updateFichaje(id, updateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AcFichajes> patchFichaje(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> updates,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);

        log.info("Usuario {} aplicando PATCH al fichaje con ID {}", SecurityUtils.getCurrentUserLogin(), id);
        return fichajesService.patchFichaje(id, updates)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}