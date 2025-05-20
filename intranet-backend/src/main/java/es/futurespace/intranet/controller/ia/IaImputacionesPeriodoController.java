package es.futurespace.intranet.controller.ia;


import es.futurespace.intranet.dto.ia.IaPeriodoImputacionesCreateDTO;
import es.futurespace.intranet.dto.ia.IaPeriodoImputacionesUpdateDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.utils.constants.*;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.*;

@RestController
@RequestMapping(ApiConstants.IACONTROLLER_PATH)
@Log4j2
public class IaImputacionesPeriodoController {


        private final IaPeriodoImputacionesService iaPeriodoImputacionesService;

        public IaImputacionesPeriodoController(IaPeriodoImputacionesService iaPeriodoImputacionesService) {
            this.iaPeriodoImputacionesService = iaPeriodoImputacionesService;
        }

    /**
     * GET /api/ia/periodos-imputaciones/{id} : Obtiene un periodo de imputación por su ID.
     * Esta ruta permite obtener los detalles de un periodo de imputación específico.
     * Ruta definida en ApiConstants.PERIODO_IMPUTACIONES_PATH
     *
     * @param id el ID del IaPeriodoImputaciones que se desea obtener.
     * @param userLoggedSecure Parámetro de seguridad para verificar la autenticidad del usuario.
     * @return ResponseEntity con status 200 (OK) y el IaPeriodoImputaciones correspondiente,
     *         o 404 si no se encuentra, 403 si no autorizado.
     * @throws IntranetException en caso de que el usuario no esté autorizado a acceder a este recurso.
     */
        @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
        public ResponseEntity<IaPeriodoImputaciones> getPeriodoImputacionById(
                @PathVariable Integer id
                ,
                @RequestParam Integer userLoggedSecure)
                throws IntranetException {
            Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
            if (!userIdCiaSecure.equals(userLoggedSecure)) {
                log.warn("Acceso no autorizado intento en getPeriodoImputacionById por usuario ID {}", userIdCiaSecure);
                throw new IntranetException("Acceso no autorizado");
            }

            log.info("Petición GET para IaPeriodoImputaciones con id: {}", id);
            Optional<IaPeriodoImputaciones> periodoOpt = iaPeriodoImputacionesService.findById(id);

            return periodoOpt
                    .map(periodo -> {
                        log.info("Encontrado IaPeriodoImputaciones con id: {}", id);
                        return ResponseEntity.ok(periodo);
                    })
                    .orElseGet(() -> {
                        log.warn("IaPeriodoImputaciones con id {} no encontrado.", id);
                        return ResponseEntity.notFound().build();
                    });
        }


        /**
         * PATCH /api/ia/periodos-imputaciones/{id} : Actualiza un periodo de imputación.
         * Solo los campos incluidos en el body de la petición serán modificados.
         * Ruta definida en ApiConstants.PERIODO_IMPUTACIONES_PATH
         *
         * @param id el ID del IaPeriodoImputaciones a actualizar.
         * @param periodoUpdateDTO DTO con los campos a modificar (los campos no presentes).
         * @param userLoggedSecure Parámetro de seguridad.
         * @return ResponseEntity con status 200 (OK) y el IaPeriodoImputaciones actualizado,
         *         o 404 si no se encuentra, 400 si la entrada es inválida, 403 si no autorizado.
         * @throws IntranetException para errores de negocio no manejados explícitamente aquí.
         */
        @PatchMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/{id}",
                produces = MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
        public ResponseEntity<IaPeriodoImputaciones> patchPeriodoImputacion(
                @PathVariable Integer id,
                @RequestBody IaPeriodoImputacionesUpdateDTO periodoUpdateDTO
                ,@RequestParam Integer userLoggedSecure
                ) throws IntranetException {

            Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
            if (!userIdCiaSecure.equals(userLoggedSecure)) {
                log.warn("Acceso no autorizado intento en patchPeriodoImputacion por usuario ID {}", userIdCiaSecure);
                throw new IntranetException("Acceso no autorizado");
            }

            log.info("Petición PATCH para actualizar IaPeriodoImputaciones con id: {} usando DTO", id);
            try {
                // Llama al método del servicio patch
                IaPeriodoImputaciones updatedPeriodo = iaPeriodoImputacionesService.patch(id, periodoUpdateDTO);
                return ResponseEntity.ok(updatedPeriodo);
            } catch (IntranetException e) {
                if (e.getMessage() != null) {
                    log.warn("Intento de actualizar (PATCH) IaPeriodoImputaciones con id {} fallido: No encontrado.", id);
                    return ResponseEntity.notFound().build();
                } else {
                    log.error("Error de negocio al actualizar (PATCH) IaPeriodoImputaciones con id {}: {}", id, e.getMessage(), e);
                    throw e;
                }
            } catch (Exception e) {
                log.error("Error inesperado al actualizar (PATCH) IaPeriodoImputaciones con id {}: {}", id, e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }

    /**
     * POST /api/ia/periodos-imputaciones : Crea un nuevo periodo de imputación.
     * Los campos no proporcionados en el DTO (y que permiten null) serán null.
     * Los campos de auditoría se establecen automáticamente.
     * Ruta definida en ApiConstants.PERIODO_IMPUTACIONES_PATH
     *
     * @param createDTO DTO con los datos para la creación.
     * @param userLoggedSecure Parámetro de seguridad.
     * @return ResponseEntity con status 201 (Created), Location header y el nuevo recurso en el body.
     *         o 400 si la entrada es inválida, 403 si no autorizado, 500 error interno.
     * @throws IntranetException para errores de negocio no manejados explícitamente aquí.
     */
    @PostMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH, // POST a /api/ia/periodos-imputaciones
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IaPeriodoImputaciones> createPeriodoImputacion(
            @Valid @RequestBody IaPeriodoImputacionesCreateDTO createDTO,
            @RequestParam Integer userLoggedSecure
    ) throws IntranetException {

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en createPeriodoImputacion por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Petición POST para crear nuevo IaPeriodoImputaciones con datos: {}", createDTO);
        try {
            IaPeriodoImputaciones createdPeriodo = iaPeriodoImputacionesService.create(createDTO);

            // Construir la URI del nuevo recurso para el Location header
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest() // Empieza desde /api/ia/periodos-imputaciones
                    .path("/{id}") // Añade el path variable para el ID
                    .buildAndExpand(createdPeriodo.getIdPeriodoImputacion()) // Reemplaza {id} con el ID real
                    .toUri();

            log.info("Nuevo periodo creado con ID {}. Location: {}", createdPeriodo.getIdPeriodoImputacion(), location);

            // Devolver 201 Created con el Location header y el objeto creado en el body
            return ResponseEntity.created(location).body(createdPeriodo);

        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                log.warn("Intento de buscar periodos fallido: Empleado no encontrado.");
                return ResponseEntity.notFound().build();
            }
            log.error("Error de negocio al crear IaPeriodoImputaciones: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al crear IaPeriodoImputaciones: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * GET /api/ia/periodos-imputaciones/por-empleado : Busca periodos de imputación para un empleado específico.
     * Soporta parámetros de paginación y ordenación estándar (page, size, sort).
     *
     * @param empleadoId ID del empleado para filtrar (obligatorio).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con la lista de periodos encontrados y status 200 (OK).
     * @throws IntranetException Si ocurre un error o el empleadoId no se proporciona.
     */
    @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/por-empleado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<IaPeriodoImputaciones>> findPeriodosPorEmpleado(
            @RequestParam Integer empleadoId,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findPeriodosPorEmpleado por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Buscando periodos por empleadoId: {}", empleadoId);
        try {
            Page<IaPeriodoImputaciones> resultadoPage = iaPeriodoImputacionesService.findByIdCiaEmpleadoPage(empleadoId, pageable);
            log.info("Encontrados {} periodos paginados (página {} de {} para el empleado {}.", resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), empleadoId);
            return ResponseEntity.ok(resultadoPage);
        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                log.warn("Intento de buscar periodos para empleadoId {} fallido: Empleado no encontrado.", empleadoId);
                return ResponseEntity.notFound().build();
            }
            log.error("Error de negocio durante la búsqueda de periodos por empleado {}: {}", empleadoId, e.getMessage(),e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda de periodos por empleado {}: {}", empleadoId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/ia/periodos-imputaciones/por-fecha-modificacion : Busca periodos modificados paginados.
     * Se puede buscar "después de" una fecha o "entre" dos fechas.
     * Al menos uno de los parámetros de fecha (modificadoDespues o modificadoInicio+modificadoFin) es requerido.
     *
     * @param modificadoDespues Fecha para buscar periodos modificados después de esta (opcional).
     * @param modificadoInicio Fecha de inicio para buscar periodos modificados en un rango (opcional).
     * @param modificadoFin Fecha de fin para buscar periodos modificados en un rango (opcional, requiere modificadoInicio si se usa).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con la lista de periodos encontrados y status 200 (OK).
     * @throws IntranetException Si ocurre un error o los parámetros de fecha son inválidos.
     */
    @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/por-fecha-modificacion", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<IaPeriodoImputaciones>> findPeriodosPorFechaModificacion(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date modificadoDespues,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date modificadoInicio,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date modificadoFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findPeriodosPorFechaModificacion por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }
        Page<IaPeriodoImputaciones> resultadoPage;

        try {
            if (modificadoInicio != null && modificadoFin != null && modificadoDespues == null) {
                if (modificadoInicio.after(modificadoFin)) {
                    log.warn("Fecha de inicio ({}) posterior a fecha de fin ({}) en búsqueda por fecha modificación.", modificadoInicio, modificadoFin);
                    throw new IntranetException("La fecha de inicio no puede ser posterior a la fecha de fin.");
                }
                resultadoPage = iaPeriodoImputacionesService.findByFechaModiBetween(modificadoInicio, modificadoFin, pageable);
            } else if (modificadoDespues != null && modificadoInicio == null && modificadoFin == null) {
                resultadoPage = iaPeriodoImputacionesService.findByFechaModiAfter(modificadoDespues, pageable);
            } else if ((modificadoInicio != null  && modificadoFin == null) ||(modificadoInicio == null && modificadoFin != null) ) {
                log.warn("Se proporcionó modificadoInicio pero no modificadoFin.");
                throw new IntranetException("Para búsqueda por rango de fechas de modificación, si se proporciona 'modificadoInicio', también se requiere 'modificadoFin'.");
            } else {
                log.warn("No se proporcionaron parámetros de fecha para la búsqueda por fecha de modificación.");
                throw new IntranetException("Se requiere solamente un filtro de fecha ('modificadoDespues' o 'modificadoInicio' y 'modificadoFin'). Y el formato de la fecha es: yyyy-MM-dd ");
            }

            log.info("Encontrados {} periodos paginados (página {} de {}).",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages());
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la búsqueda paginada de periodos por fecha de modificación: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada de periodos por fecha de modificación: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/ia/periodos-imputaciones/por-fecha-inicio : Busca periodos paginados con una fecha de inicio específica.
     * Busca solo por el día (ignora la hora). Fecha debe enviarse en formato YYYY-MM-DD.
     * Soporta parámetros de paginación y ordenación estándar (page, size, sort).
     *
     * @param fechaInicio La fecha de inicio a buscar (YYYY-MM-DD, obligatorio).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de periodos encontrados y status 200 (OK).
     * @throws IntranetException Si ocurre un error, la fecha no se proporciona o el formato es inválido.
     */
    @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/por-fecha-inicio", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<IaPeriodoImputaciones>> findPeriodosPorFechaInicio(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {
        // Control de seguridad
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findPeriodosPorFechaInicio por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Buscando periodos paginados por fechaInicio (dia): {} con paginación: {}", fechaInicio, pageable);
        try {
            Page<IaPeriodoImputaciones> resultadoPage = iaPeriodoImputacionesService.findByFechaInicio(fechaInicio, pageable);

            log.info("Encontrados {} periodos paginados (página {} de {}) con fecha inicio {}.",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), fechaInicio);
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la búsqueda paginada de periodos por fechaInicio {}: {}", fechaInicio, e.getMessage(), e);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode())) {
                log.error("La fecha de inicio no puede ser null");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada de periodos por fechaInicio {}: {}", fechaInicio, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/ia/periodos-imputaciones/por-validador : Busca periodos paginados validados por un empleado específico.
     * Soporta parámetros de paginación y ordenación estándar (page, size, sort).
     *
     * @param validadorId ID del empleado validador para filtrar (obligatorio).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de periodos encontrados y status 200 (OK).
     * @throws IntranetException Si ocurre un error, el validadorId no se proporciona, o el validador no existe.
     */
    @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/por-validador", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<IaPeriodoImputaciones>> findPeriodosPorValidador(
            @RequestParam Integer validadorId,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {
        // Control de seguridad
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findPeriodosPorValidador por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Buscando periodos paginados por validadorId: {} con paginación: {}", validadorId, pageable);
        try {
            Page<IaPeriodoImputaciones> resultadoPage = iaPeriodoImputacionesService.findByIdCiaValidador(validadorId, pageable);
            log.info("Encontrados {} periodos paginados (página {} de {}) validados por {}.",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), validadorId);
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())){
                log.error("El ID CIA Validador no puede ser null");
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                log.warn("Intento de buscar periodos paginados por validadorId {} fallido: Validador no encontrado.", validadorId);
                return ResponseEntity.notFound().build();
            }
            log.error("Error de negocio durante la búsqueda paginada de periodos por validador {}: {}", validadorId, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada de periodos por validador {}: {}", validadorId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/ia/periodos-imputaciones/por-empleado-rango-fechas : Busca periodos paginados para un empleado con fechas de inicio y fin exactas.
     * Las fechas deben enviarse en formato YYYY-MM-DD.
     * Soporta parámetros de paginación y ordenación estándar (page, size, sort).
     *
     * @param empleadoId ID del empleado (obligatorio).
     * @param fechaInicio La fecha de inicio exacta a buscar (YYYY-MM-DD, obligatorio).
     * @param fechaFin La fecha de fin exacta a buscar (YYYY-MM-DD, obligatorio).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de periodos encontrados y status 200 (OK).
     * @throws IntranetException Si faltan parámetros obligatorios, el formato de fecha es inválido, el empleado no existe, o hay un error.
     */
    @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/por-empleado-rango-fechas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<IaPeriodoImputaciones>> findPeriodosPorEmpleadoYRangoFechas(
            @RequestParam Integer empleadoId, // Obligatorio
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findPeriodosPorEmpleadoYRangoFechas por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Petición GET paginada por empleado: {}, fechaInicio: {}, fechaFin: {} con paginación: {}",
                empleadoId, fechaInicio, fechaFin, pageable);
        try {
            Page<IaPeriodoImputaciones> resultadoPage = iaPeriodoImputacionesService.findByIdCiaEmpleadoAndFechaInicioAndFechaFin(empleadoId, fechaInicio, fechaFin, pageable);

            log.info("Encontrados {} periodos paginados (página {} de {}) para empleado {}, fechaInicio {}, fechaFin {}.",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), empleadoId, fechaInicio, fechaFin);
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la búsqueda paginada por empleado y rango de fechas: {}", e.getMessage(), e);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_FIN_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                log.warn("Empleado con idCiaEmpleado {} no encontrado para búsqueda por rango de fechas.", empleadoId);
                return ResponseEntity.notFound().build();
            }
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada por empleado y rango de fechas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/ia/periodos-imputaciones/por-rango-fechas : Busca periodos paginados con fechas de inicio y fin exactas.
     * Las fechas deben enviarse en formato YYYY-MM-DD.
     * Soporta parámetros de paginación y ordenación estándar (page, size, sort).
     *
     * @param fechaInicio La fecha de inicio exacta a buscar (YYYY-MM-DD, obligatorio).
     * @param fechaFin La fecha de fin exacta a buscar (YYYY-MM-DD, obligatorio).
     * @param userLoggedSecure Parámetro de seguridad.
     * @param pageable Información de paginación y ordenación.
     * @return ResponseEntity con una página de periodos encontrados y status 200 (OK).
     * @throws IntranetException Si faltan parámetros obligatorios, el formato de fecha es inválido, o hay un error.
     */
    @GetMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/por-rango-fechas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<IaPeriodoImputaciones>> findPeriodosPorRangoFechasExactas(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fechaFin,
            @RequestParam Integer userLoggedSecure,
            Pageable pageable
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en findPeriodosPorRangoFechasExactas por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Petición GET paginada por fechaInicio: {} y fechaFin: {} con paginación: {}",
                fechaInicio, fechaFin, pageable);
        try {
            Page<IaPeriodoImputaciones> resultadoPage = iaPeriodoImputacionesService.findByFechaInicioAndFechaFin(fechaInicio, fechaFin, pageable);

            log.info("Encontrados {} periodos paginados (página {} de {}) con fecha inicio {} y fecha fin {}.",
                    resultadoPage.getNumberOfElements(), resultadoPage.getNumber() + 1, resultadoPage.getTotalPages(), fechaInicio, fechaFin);
            return ResponseEntity.ok(resultadoPage);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la búsqueda paginada por rango de fechas: {}", e.getMessage(), e);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_FIN_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.ID_CIA_EMPLOYEE_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la búsqueda paginada por rango de fechas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * PATCH /api/ia/periodos-imputaciones/batch : Actualiza masivamente periodos de imputación
     * encontrados por idCiaEmpleado y un rango de fechaModi.
     * Los campos a actualizar se especifican en el cuerpo de la petición.
     * Devuelve el número de registros que fueron modificados.
     *
     * @param empleadoId ID del empleado (obligatorio).
     * @param modificadoInicio Fecha de inicio del rango de fechaModi (YYYY-MM-DD, obligatorio).
     * @param modificadoFin Fecha de fin del rango de fechaModi (YYYY-MM-DD, obligatorio).
     * @param updateDTO DTO con los campos a modificar.
     * @param userLoggedSecure Parámetro de seguridad.
     * @return ResponseEntity con la lista de los periodos que fueron actualizados (200 ok).
     * @throws IntranetException Si faltan parámetros, formato de fecha inválido, empleado no existe, o hay un error.
     */
    @PatchMapping(value = ApiConstants.PERIODO_IMPUTACIONES_PATH + "/batch",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IaPeriodoImputaciones>> batchPatchPeriodos(
                                                       @RequestParam Integer empleadoId,
                                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoInicio,
                                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date modificadoFin,
                                                       @RequestBody IaPeriodoImputacionesUpdateDTO updateDTO,
                                                       @RequestParam Integer userLoggedSecure
    ) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            log.warn("Acceso no autorizado intento en batchPatchPeriodos por usuario ID {}", userIdCiaSecure);
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Petición PATCH masiva para periodos de empleado: {}, fechaModi: {} - {}",
                empleadoId, modificadoInicio, modificadoFin);
        try {
            List<IaPeriodoImputaciones> updatedPeriodos = iaPeriodoImputacionesService.batchPatchByEmpleadoAndFechaModi(
                    empleadoId, modificadoInicio, modificadoFin, updateDTO);

            log.info("Actualización masiva completada. Número de periodos modificados: {}", updatedPeriodos.size());
            return ResponseEntity.ok(updatedPeriodos);

        } catch (IntranetException e) {
            log.error("Error de negocio durante la actualización masiva de periodos: {}", e.getMessage(), e);
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_FIN_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.FECHA_INICIO_NULL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.INIT_DATE_AFTER_FINAL.getCode())) {
                return ResponseEntity.badRequest().build();
            }
            if (Objects.equals(e.getErrorKey(), ErroresEnum.EMPLOYEE_NOT_FOUND.getCode())) {
                log.warn("Empleado con idCiaEmpleado {} no encontrado para actualización masiva.", empleadoId);
                return ResponseEntity.notFound().build();
            }
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante la actualización masiva de periodos: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



}
