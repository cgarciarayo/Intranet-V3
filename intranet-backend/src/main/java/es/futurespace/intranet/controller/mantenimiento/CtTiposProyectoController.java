package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.CtTiposProyectoCreateDTO;
import es.futurespace.intranet.dto.mantenimiento.CtTiposProyectoUpdateDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CtTiposProyectoService;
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
@RequestMapping(ApiConstants.API_PATH + "/tipos-proyecto-Dataverso")
@Log4j2
public class CtTiposProyectoController {

    private final CtTiposProyectoService tiposProyectoService;

    public CtTiposProyectoController(CtTiposProyectoService tiposProyectoService) {
        this.tiposProyectoService = tiposProyectoService;
    }

    /**
     * GET /tipos-proyecto-Dataverso/{id} : Obtiene un tipo de proyecto por su ID.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param id El ID del tipo de proyecto.
     * @return ResponseEntity con status 200 y el tipo de proyecto, o 404 si no existe.
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> getTipoProyectoById(@RequestParam Integer userLoggedSecure, @PathVariable Integer id) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en getTipoProyectoById por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }
        log.info("Petición GET para CtTiposProyecto con id: {}", id);
        Optional<CtTiposProyecto> tipoProyectoOpt = tiposProyectoService.getById(id);

        return tipoProyectoOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("CtTiposProyecto con id {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    /**
     * GET /tipos-proyecto-Dataverso : Obtiene una página de tipos de proyecto.
     * Permite filtrar por estado activo/inactivo y soporta paginación/ordenación.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param soloActivos Indica si buscar solo tipos activos (true) o todos (false).
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de tipos de proyecto y status 200 OK.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtTiposProyecto>> getAllTiposProyecto(@RequestParam Integer userLoggedSecure,
            @RequestParam(defaultValue = "true") boolean soloActivos, // Default a true para buscar solo activos por defecto
            Pageable pageable) throws IntranetException  {

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en getAllTiposProyecto por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }

        log.info("Petición GET para página de CtTiposProyecto. Solo activos: {}, Paginación: {}", soloActivos, pageable);
        Page<CtTiposProyecto> paginaTipos = tiposProyectoService.getAll(soloActivos, pageable);

        log.info("Encontrados {} elementos en la página {} de {} (Total: {})",
                paginaTipos.getNumberOfElements(), paginaTipos.getNumber() + 1, paginaTipos.getTotalPages(), paginaTipos.getTotalElements());
        return ResponseEntity.ok(paginaTipos);
    }

    /**
     * POST /tipos-proyecto-Dataverso : Crea un nuevo tipo de proyecto.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param createDTO DTO con los datos del nuevo tipo de proyecto.
     * @return ResponseEntity con status 201 Created, Location header y el tipo de proyecto creado.
     * @throws IntranetException Si ya existe el nombre o hay un error.
     */
    @PostMapping(value = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> createTipoProyecto(@RequestParam Integer userLoggedSecure,@Valid @RequestBody CtTiposProyectoCreateDTO createDTO) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en createTipoProyecto por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        log.info("Petición POST para crear nuevo CtTiposProyecto con datos del DTO.");
        try {
            CtTiposProyecto createdTipoProyecto = tiposProyectoService.create(createDTO);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(createdTipoProyecto.getIdTipoProyecto())
                    .toUri();

            log.info("Nuevo CtTiposProyecto creado con ID: {}", createdTipoProyecto.getIdTipoProyecto());
            return ResponseEntity.created(location).body(createdTipoProyecto); // Devuelve 201 Created

        } catch (IntranetException e) {
            log.error("Error de negocio al crear CtTiposProyecto: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al crear CtTiposProyecto: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * PATCH /tipos-proyecto-Dataverso/{id} : Actualiza parcialmente un tipo de proyecto.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param id El ID del tipo de proyecto a actualizar.
     * @param updateDTO DTO con los campos a modificar.
     * @return ResponseEntity con status 200 OK y el tipo de proyecto actualizado.
     * @throws IntranetException si no se encuentra, nombre duplicado, o error.
     */
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> patchTipoProyecto(@RequestParam Integer userLoggedSecure, @PathVariable Integer id, @RequestBody CtTiposProyectoUpdateDTO updateDTO) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en patchTipoProyecto por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        log.info("Petición PATCH para CtTiposProyecto con id: {}", id);
        try {
            CtTiposProyecto updatedTipoProyecto = tiposProyectoService.patch(id, updateDTO);
            log.info("CtTiposProyecto con id {} actualizado correctamente.", id);
            return ResponseEntity.ok(updatedTipoProyecto);
        } catch (IntranetException e) {
            log.error("Error de negocio al actualizar CtTiposProyecto con id {}: {}", id, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al actualizar CtTiposProyecto con id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /tipos-proyecto-Dataverso/{id} : Realiza la baja lógica de un tipo de proyecto.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param id El ID del tipo de proyecto a dar de baja.
     * @return ResponseEntity con status 200 OK y el tipo de proyecto actualizado (con fechaBaja).
     * @throws IntranetException si no se encuentra o hay error.
     */
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> deactivateTipoProyecto(@RequestParam Integer userLoggedSecure, @PathVariable Integer id) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en deactivateTipoProyecto por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        log.info("Petición DELETE (baja lógica) para CtTiposProyecto con id: {}", id);
        try {
            CtTiposProyecto deactivatedTipoProyecto = tiposProyectoService.deactivate(id);
            log.info("CtTiposProyecto con id {} dado de baja lógicamente.", id);
            return ResponseEntity.ok(deactivatedTipoProyecto);
        } catch (IntranetException e) {
            log.error("Error de negocio al dar de baja CtTiposProyecto con id {}: {}", id, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al dar de baja CtTiposProyecto con id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * PUT /tipos-proyecto-Dataverso/{id}/activate : Activa un tipo de proyecto dado de baja lógicamente.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param id El ID del tipo de proyecto a activar.
     * @return ResponseEntity con status 200 OK y el tipo de proyecto actualizado (sin fechaBaja).
     * @throws IntranetException si no se encuentra o hay error.
     */
    @PutMapping(value = "/{id}/activate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> activateTipoProyecto(@RequestParam Integer userLoggedSecure, @PathVariable Integer id) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en activateTipoProyecto por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        log.info("Petición PUT (activar) para CtTiposProyecto con id: {}", id);
        try {
            CtTiposProyecto activatedTipoProyecto = tiposProyectoService.activate(id);
            log.info("CtTiposProyecto con id {} activado.", id);
            return ResponseEntity.ok(activatedTipoProyecto);
        } catch (IntranetException e) {
            log.error("Error de negocio al activar CtTiposProyecto con id {}: {}", id, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al activar CtTiposProyecto con id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /tipos-proyecto-Dataverso/por-usuario-alta : Busca una página de tipos de proyecto por el usuario que los dio de alta.
     * Soporta paginación y ordenación.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param usuarioAltaId El ID del usuario que dio de alta (obligatorio).
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de tipos de proyecto.
     * @throws IntranetException si el usuario no existe o hay error.
     */
    @GetMapping(value = "/por-usuario-alta", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtTiposProyecto>> findByUsuarioAlta(
            @RequestParam Integer userLoggedSecure,
            @RequestParam Integer usuarioAltaId,
            Pageable pageable
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findByUsuarioAlta por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        log.info("Petición GET paginada para CtTiposProyecto por usuarioAltaId: {} con paginación: {}", usuarioAltaId, pageable);
        try {
            Page<CtTiposProyecto> resultadoPage = tiposProyectoService.findByIdCiaUsuarioAlta(usuarioAltaId, pageable);
            log.info("Encontrados {} elementos en la página {} de {} por usuarioAltaId {}.",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), usuarioAltaId);
            return ResponseEntity.ok(resultadoPage);
        } catch (IntranetException e) {
            log.error("Error de negocio buscando por usuarioAltaId {}: {}", usuarioAltaId, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado buscando por usuarioAltaId {}: {}", usuarioAltaId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /tipos-proyecto-Dataverso/por-usuario-modi : Busca una página de tipos de proyecto por el último usuario que los modificó.
     * Soporta paginación y ordenación.
     *
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @param usuarioModiId El ID del último usuario que modificó (obligatorio).
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de tipos de proyecto.
     * @throws IntranetException si el usuario no existe o hay error.
     */
    @GetMapping(value = "/por-usuario-modi", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtTiposProyecto>> findByUsuarioModi(
            @RequestParam Integer userLoggedSecure,
            @RequestParam Integer usuarioModiId,
            Pageable pageable
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findByUsuarioModi por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        log.info("Petición GET paginada para CtTiposProyecto por usuarioModiId: {} con paginación: {}", usuarioModiId, pageable);
        try {
            Page<CtTiposProyecto> resultadoPage = tiposProyectoService.findByIdCiaUsuarioModi(usuarioModiId, pageable);
            log.info("Encontrados {} elementos en la página {} de {} por usuarioModiId {}.",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), usuarioModiId);
            return ResponseEntity.ok(resultadoPage);
        } catch (IntranetException e) {
            log.error("Error de negocio buscando por usuarioModiId {}: {}", usuarioModiId, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado buscando por usuarioModiId {}: {}", usuarioModiId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /tipos-proyecto-Dataverso/por-fecha-modificacion : Busca tipos de proyecto modificados paginados.
     * Se puede buscar "después de" una fecha o "entre" dos fechas.
     * Al menos uno de los parámetros de fecha (modificadoDespues o modificadoInicio+modificadoFin) es requerido.
     *
     * @param modificadoDespues Fecha para buscar modificados después de esta (opcional).
     * @param modificadoInicio Fecha de inicio para buscar modificados en un rango (opcional).
     * @param modificadoFin Fecha de fin para buscar modificados en un rango (opcional, requiere modificadoInicio si se usa).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con la lista de tipos de proyecto modificados encontrados y status 200 (OK).
     * @throws IntranetException Si ocurre un error o los parámetros de fecha son inválidos.
     */
    @GetMapping(value = "/por-fecha-modificacion", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtTiposProyecto>> findTiposProyectoPorFechaModificacion(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date modificadoDespues,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date modificadoInicio,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date modificadoFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findTiposProyectoPorFechaModificacion por usuario ID {}", userIdCiaSecure);
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        Page<CtTiposProyecto> resultadoPage;

        try {
            if (modificadoInicio != null && modificadoFin != null && modificadoDespues == null) {
                if (modificadoInicio.after(modificadoFin)) {
                    log.warn("Fecha de inicio ({}) posterior a fecha de fin ({}) en búsqueda por fecha modificación.", modificadoInicio, modificadoFin);
                    throw new IntranetException("La fecha de inicio no puede ser posterior a la fecha de fin.");
                }
                resultadoPage = tiposProyectoService.findByFechaModiBetween(modificadoInicio, modificadoFin, pageable);
            } else if (modificadoDespues != null && modificadoInicio == null && modificadoFin == null) {
                resultadoPage = tiposProyectoService.findByFechaModiAfter(modificadoDespues, pageable);
            } else if ((modificadoInicio != null  && modificadoFin == null) ||(modificadoInicio == null && modificadoFin != null) ) {
                log.warn("Se proporcionó modificadoInicio pero no modificadoFin.");
                throw new IntranetException("Para búsqueda por rango de fechas de modificación, si se proporciona 'modificadoInicio', también se requiere 'modificadoFin'.");
            } else {
                log.warn("No se proporcionaron parámetros de fecha para la búsqueda por fecha de modificación.");
                throw new IntranetException("Se requiere solamente un filtro de fecha ('modificadoDespues' o 'modificadoInicio' y 'modificadoFin'). Y el formato de la fecha es: yyyy-MM-dd ");
            }

            log.info("Encontrados {} tipos de proyecto paginados (página {} de {}).",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages());
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la búsqueda paginada de tipos de proyecto por fecha de modificación: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada de tipos de proyecto por fecha de modificación: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}