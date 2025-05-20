package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CtPuestosBecaService;
import es.futurespace.intranet.utils.SecurityUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api-puestos")
@Log4j2
public class CtPuestosBecaController {

    @Autowired
    private final CtPuestosBecaService puestosService;

    public CtPuestosBecaController(CtPuestosBecaService puestosService) {
        this.puestosService = puestosService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CtPuestos> getById(@PathVariable Integer id, @RequestParam Integer userLogged) throws IntranetException {
        validateUser(userLogged);
        log.info("Usuario {} ha solicitado el puesto con ID {}", SecurityUtils.getCurrentUserLogin(), id);
        return puestosService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/empleado/{idCiaUsuarioAlta}")
    public ResponseEntity<List<CtPuestos>> getByUsuarioAltaAndFechaInicio(
            @PathVariable Integer idCiaUsuarioAlta,
            @RequestParam Date from,
            @RequestParam Date to,
            @RequestParam Integer userLogged) throws IntranetException {

        validateUser(userLogged);
        log.info("Usuario {} ha solicitado los puestos entre {} y {} creados por {}", SecurityUtils.getCurrentUserLogin(), from, to, idCiaUsuarioAlta);
        return ResponseEntity.ok(puestosService.findByUsuarioAltaAndFechaInicioBetween(idCiaUsuarioAlta, from, to));
    }

    @GetMapping("/modificados")
    public ResponseEntity<List<CtPuestos>> getModifiedSince(@RequestParam Date since, @RequestParam Integer userLogged) throws IntranetException {
        validateUser(userLogged);
        log.info("Usuario {} ha solicitado los puestos modificados desde {}", SecurityUtils.getCurrentUserLogin(), since);
        return ResponseEntity.ok(puestosService.findByFechaModiAfter(since));
    }

    @PostMapping
    public ResponseEntity<CtPuestos> create(@RequestBody CtPuestos puesto, @RequestParam Integer userLogged) throws IntranetException {
        validateUser(userLogged);
        puesto.setFechaAlta(new java.sql.Date(System.currentTimeMillis()));
        log.info("Usuario {} está creando un nuevo puesto", SecurityUtils.getCurrentUserLogin());
        CtPuestos saved = puestosService.save(puesto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody CtPuestos updated, @RequestParam Integer userLogged) throws IntranetException {
        validateUser(userLogged);
        log.info("Usuario {} está actualizando completamente el puesto con ID {}", SecurityUtils.getCurrentUserLogin(), id);
        return puestosService.update(id, updated)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> partialUpdate(@PathVariable Integer id, @RequestBody CtPuestos partial, @RequestParam Integer userLogged) throws IntranetException {
        validateUser(userLogged);
        log.info("Usuario {} está actualizando parcialmente el puesto con ID {}", SecurityUtils.getCurrentUserLogin(), id);
        return puestosService.partialUpdate(id, partial)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private void validateUser(Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }
    }
}
