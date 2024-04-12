package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.dto.proyectos.ProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Data
@RestController
@RequestMapping("/api/proyecto")
@Log4j2
public class ProyectoController {

    @Autowired
    private ProyectoService proyectoService;

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DIRECTOR') or hasRole('ROLE_JEFE_PROYECTO') or hasRole('ROLE_RESP_COMERCIAL') or hasRole('ROLE_MANAGER')")
    @PostMapping(value="/create-and-migrate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProyectoDTO> createAndMigrateProyecto(@RequestBody ProyectoDTO proyectoDTO) {
        try {
            if (proyectoDTO == null) {
                throw new IntranetException("Datos del proyecto inválidos o incompletos.");
            }
            ProyectoDTO creado = proyectoService.createAndMigrateProyecto(proyectoDTO);
            return ResponseEntity.ok(creado);
        } catch (IntranetException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error al crear el proyecto: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", e);
        }
    }
}