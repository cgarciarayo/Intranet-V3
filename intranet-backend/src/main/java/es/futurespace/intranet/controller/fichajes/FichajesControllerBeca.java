
package es.futurespace.intranet.controller.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.fichajes.FichajesBecaService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.futurespace.intranet.utils.SecurityUtils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api-beca/fichajes")
@Log4j2
public class FichajesControllerBeca {

    @Autowired
    private final FichajesBecaService fichajesService;

    public FichajesControllerBeca(FichajesBecaService fichajesService) {
        this.fichajesService = fichajesService;
    }

    @GetMapping
    public ResponseEntity<Page<AcFichajes>> getAllFichajesPaginated(
            @RequestParam Integer userLogged,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<AcFichajes> fichajesPage = fichajesService.getAllFichajes(pageable);

        log.info("Usuario {} ha solicitado todos los fichajes paginados (page={}, size={})", userLogin, page, size);
        return ResponseEntity.ok(fichajesPage);
    }





    /**
     * GET /api-beca/fichajes/{id}
     * Devuelve un fichaje según su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AcFichajes> getFichajeById(@PathVariable Integer id, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado el fichaje con ID {}", userLogin, id);
        return fichajesService.getFichajeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api-beca/fichajes/empleado/{idCiaEmpleado}
     * Devuelve los fichajes de un empleado por su ID.
     */
    @GetMapping("/empleado/{idCiaEmpleado}")
    public ResponseEntity<List<AcFichajes>> getFichajesByEmpleado(@PathVariable Integer idCiaEmpleado, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado los fichajes del empleado {}", userLogin, idCiaEmpleado);
        return ResponseEntity.ok(fichajesService.getByIdCiaEmpleado(idCiaEmpleado));
    }

    /**
     * GET /api-beca/fichajes/rango-fecha-empleado
     * Devuelve los fichajes de un empleado entre dos fechas (inclusive).
     */
    @GetMapping("/rango-fecha-empleado")
    public ResponseEntity<List<AcFichajes>> getFichajesByEmployeeAndDateRange(
            @RequestParam Integer idCiaEmpleado,
            @RequestParam java.sql.Date from,
            @RequestParam java.sql.Date to,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado los fichajes del empleado {} entre {} y {}", userLogin, idCiaEmpleado, from, to);
        List<AcFichajes> result = fichajesService.findByidCiaEmpleadoAndHoraFichajeBetween(idCiaEmpleado, from, to);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api-beca/fichajes/modified
     * Devuelve todos los fichajes con fecha de fichaje posterior a una fecha específica.
     */
    @GetMapping("/modified")
    public ResponseEntity<List<AcFichajes>> getFichajesModifiedAfter(
            @RequestParam java.sql.Date since,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado los fichajes con fecha de fichaje posterior a {}", userLogin, since);
        List<AcFichajes> result = fichajesService.findByHoraFichajeAfter(since);
        return ResponseEntity.ok(result);
    }

    /**
     * POST /api-beca/fichajes
     * Crea un nuevo fichaje.
     */
    @PostMapping
    public ResponseEntity<AcFichajes> createFichaje(@RequestBody AcFichajes newFichaje, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        newFichaje.setHoraFichaje(new Date());
        log.info("Usuario {} está creando un nuevo fichaje", userLogin);
        AcFichajes saved = fichajesService.save(newFichaje);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * PUT /api-beca/fichajes/{id}
     * Actualiza un fichaje específico por su ID.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFichaje(@PathVariable Integer id, @RequestBody AcFichajes updatedData, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} está actualizando el fichaje con ID {}", userLogin, id);
        return fichajesService.updateFichaje(id, updatedData)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * PATCH /api-beca/fichajes/{id}
     * Actualiza campos específicos de un fichaje por su ID.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchFichaje(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> updates,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} está aplicando un PATCH al fichaje con ID {}", userLogin, id);

        return fichajesService.patchFichaje(id, updates)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}