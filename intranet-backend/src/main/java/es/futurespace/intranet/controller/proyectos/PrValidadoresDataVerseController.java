package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.PrValidadoresCreateDTO;
import es.futurespace.intranet.dto.proyectos.PrValidadoresUpdateDTO;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.PrValidadoresDataVerseService;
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
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@RestController
@RequestMapping(ApiConstants.API_PATH + "/validadores") // /api/validadores
@Log4j2
public class PrValidadoresDataVerseController {

    private final PrValidadoresDataVerseService prValidadoresService;

    public PrValidadoresDataVerseController(PrValidadoresDataVerseService prValidadoresService) {
        this.prValidadoresService = prValidadoresService;
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrValidadores> getValidadorById(
            @PathVariable Integer id,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        return prValidadoresService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> getAllValidadores(
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        return ResponseEntity.ok(prValidadoresService.getAll(pageable));
    }

    @PostMapping(value = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrValidadores> createValidador(
            @Valid @RequestBody PrValidadoresCreateDTO createDTO,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        try {
            PrValidadores createdValidador = prValidadoresService.create(createDTO);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(createdValidador.getIdValidador()).toUri();
            return ResponseEntity.created(location).body(createdValidador);
        } catch (IntranetException e) { throw e; }
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrValidadores> patchValidador(
            @PathVariable Integer id,
            @RequestBody PrValidadoresUpdateDTO updateDTO,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        try {
            PrValidadores updatedValidador = prValidadoresService.patch(id, updateDTO);
            return ResponseEntity.ok(updatedValidador);
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) return ResponseEntity.notFound().build();
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-empleado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorEmpleado(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        try { return ResponseEntity.ok(prValidadoresService.findByIdCiaEmpleado(idCiaEmpleado, pageable)); }
        catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode()))
                return ResponseEntity.notFound().build();
            throw e;
        }catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-proyecto", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorProyecto(
            @RequestParam Integer idProyecto,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        try { return ResponseEntity.ok(prValidadoresService.findByIdProyecto(idProyecto, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.NOT_PROJECTS_FOUNDS.getCode())) return ResponseEntity.notFound().build(); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-fecha-inicio", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorFechaInicio(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        try { return ResponseEntity.ok(prValidadoresService.findByFechaInicio(fechaInicio, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-fecha-fin", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorFechaFin(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByFechaFin(fechaFin, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_FIN_NULL.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-rango-fechas-exactas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorRangoFechasExactas(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");

        log.info("Petición GET paginada para PrValidadores por fechaInicio: {} y fechaFin: {} con paginación: {}", fechaInicio, fechaFin, pageable);
        try {
            return ResponseEntity.ok(prValidadoresService.findByFechaInicioAndFechaFin(fechaInicio, fechaFin, pageable));
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_ACTUAL.getCode())) return ResponseEntity.badRequest().body(null);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado buscando PrValidadores por rango de fechas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/por-empleado-fecha-modi", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorEmpleadoYFechaModi(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");

        log.info("Petición GET paginada para PrValidadores por empleado {}, fechaModi entre {} y {} con paginación: {}",
                idCiaEmpleado, modificadoInicio, modificadoFin, pageable);
        try {
            Page<PrValidadores> resultadoPage = prValidadoresService.findByIdCiaEmpleadoAndFechaModiBetween(
                    idCiaEmpleado, modificadoInicio, modificadoFin, pageable);
            return ResponseEntity.ok(resultadoPage);
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_ACTUAL.getCode())) return ResponseEntity.badRequest().body(null);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) return ResponseEntity.notFound().build();
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado buscando PrValidadores por empleado y fecha de modificación: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/por-fecha-alta", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorFechaAlta(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaAlta,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByFechaAlta(fechaAlta, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.INVALID_DATES.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-fecha-modificacion-despues", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorFechaModificacionDespues(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoDespues,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByFechaModiAfter(modificadoDespues, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.INVALID_DATES.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-fecha-modificacion-rango", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorFechaModificacionRango(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByFechaModiBetween(modificadoInicio, modificadoFin, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_FINAL.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-usuario-alta", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorUsuarioAlta(
            @RequestParam Integer idCiaUsuarioAlta,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByIdCiaUsuarioAlta(idCiaUsuarioAlta, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-usuario-modi", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorUsuarioModi(
            @RequestParam Integer idCiaUsuarioModi,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByIdCiaUsuarioModi(idCiaUsuarioModi, pageable)); }
        catch (IntranetException e) { if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())) return ResponseEntity.badRequest().body(null); throw e;}
        catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-empleado-proyecto-fechas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorEmpleadoProyectoFechas(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam Integer idProyecto,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try { return ResponseEntity.ok(prValidadoresService.findByIdCiaEmpleadoAndIdProyectoAndFechaInicioAndFechaFin(
                idCiaEmpleado, idProyecto, fechaInicio, fechaFin, pageable)); }
        catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_FINAL.getCode())) return ResponseEntity.badRequest().body(null);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode()) || Objects.equals(e.getErrorKey(), ErroresEnum.PROJECT_TYPE_NOT_FOUND.getCode())) return ResponseEntity.notFound().build();
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @PatchMapping(value = "/batch", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PrValidadores>> batchPatchValidadores(
            @RequestParam Integer empleadoId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoFin,
            @RequestBody PrValidadoresUpdateDTO updateDTO,
            @RequestParam Integer userLoggedSecure
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) throw new IntranetException("Acceso no autorizado");
        try {
            List<PrValidadores> updatedValidadores = prValidadoresService.batchPatchByEmpleadoAndFechaModi(
                    empleadoId, modificadoInicio, modificadoFin, updateDTO);
            return ResponseEntity.ok(updatedValidadores);
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_FIN_NULL.getCode()) || Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode()) || Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_FINAL.getCode()) ) return ResponseEntity.badRequest().build();
            if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())) return ResponseEntity.notFound().build();
            throw e;
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); }
    }

    @GetMapping(value = "/por-empleado-fechas-exactas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PrValidadores>> findValidadoresPorEmpleadoYFechasExactas(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findValidadoresPorEmpleadoYFechasExactas por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Petición GET paginada por empleado: {}, fechaInicio: {}, fechaFin: {} con paginación: {}",
                idCiaEmpleado, fechaInicio, fechaFin, pageable);
        try {
            Page<PrValidadores> resultadoPage = prValidadoresService.findByIdCiaEmpleadoAndFechaInicioAndFechaFin(idCiaEmpleado, fechaInicio, fechaFin, pageable);
            log.info("Encontrados {} validadores paginados para empleado {}, fechaInicio {}, fechaFin {}.",
                    resultadoPage.getNumberOfElements(), idCiaEmpleado, fechaInicio, fechaFin);
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la búsqueda paginada por empleado y rango de fechas exactas: {}", e.getMessage(), e);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_FIN_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_FINAL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                return ResponseEntity.notFound().build();
            }
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada por empleado y rango de fechas exactas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}