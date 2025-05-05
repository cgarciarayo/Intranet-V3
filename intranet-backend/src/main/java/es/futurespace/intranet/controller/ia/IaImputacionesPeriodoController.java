package es.futurespace.intranet.controller.ia;


import es.futurespace.intranet.dto.ia.IaPeriodoImputacionesUpdateDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.utils.constants.*;
import lombok.extern.log4j.Log4j2;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PatchMapping;

import java.util.Optional;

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

    }
