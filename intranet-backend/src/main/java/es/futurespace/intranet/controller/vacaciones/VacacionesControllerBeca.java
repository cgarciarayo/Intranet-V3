package es.futurespace.intranet.controller.vacaciones;


import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.service.vacaciones.PeriodosVacacionesService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.GrantedAuthority;

import es.futurespace.intranet.utils.SecurityUtils;

import java.util.*;

@RestController
@RequestMapping("/api-beca/periodo")
@Log4j2
public class VacacionesControllerBeca {

    @Autowired
    private final VacacionesService vacacionesService;

    @Autowired
    private final CalendarioService calendarioService;

    @Autowired
    private final EmpleadosService empleadosService;

    @Autowired
    private final PeriodosVacacionesService periodosService;

    public VacacionesControllerBeca(VacacionesService vacacionesService,
                                    CalendarioService calendarioService,
                                    EmpleadosService empleadosService,
                                    PeriodosVacacionesService periodosService) {
        this.vacacionesService = vacacionesService;
        this.calendarioService = calendarioService;
        this.empleadosService = empleadosService;
        this.periodosService = periodosService;
    }

    /**
     * GET /api-beca/periodo
     * Devuelve todos los periodos de vacaciones (solo para admins, actualmente desactivado).
     */
    @GetMapping
    public ResponseEntity<List<VcPeriodosVacaciones>> getAllPeriodos(@RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        // Validación de rol admin desactivada por petición del desarrollador.
        // List<String> userRoles = SecurityUtils.getCurrentUser().getAuthorities()
        //         .stream().map(GrantedAuthority::getAuthority).toList();
        //
        // if (!userRoles.contains("ROLE_ADMIN")) {
        //     log.error("Acceso no autorizado a todos los periodos de vacaciones por el usuario {}", userLogin);
        //     throw new IntranetException("Acceso no autorizado");
        // }

        log.info("Usuario {} ha solicitado todos los periodos de vacaciones", userLogin);
        return ResponseEntity.ok(periodosService.getAllPeriodos());
    }

    /**
     * GET /api-beca/periodo/{id}
     * Devuelve un periodo de vacaciones según su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<VcPeriodosVacaciones> getPeriodoById(@PathVariable Integer id, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado el periodo con ID {}", userLogin, id);
        return periodosService.getPeriodoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api-beca/periodo/empleado/{idCiaEmpleado}
     * Devuelve los periodos de vacaciones de un empleado por su ID.
     */
    @GetMapping("/empleado/{idCiaEmpleado}")
    public ResponseEntity<List<VcPeriodosVacaciones>> getPeriodosByEmpleado(@PathVariable Integer idCiaEmpleado, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        // Validación de rol admin desactivada temporalmente.
        // List<String> userRoles = SecurityUtils.getCurrentUser().getAuthorities()
        //         .stream().map(GrantedAuthority::getAuthority).toList();
        //
        // if (!userRoles.contains("ROLE_ADMIN") && !userUidCia.equals(idCiaEmpleado)) {
        //     log.error("Acceso no autorizado a periodos por empleado ID {}", idCiaEmpleado);
        //     throw new IntranetException("Acceso no autorizado");
        // }

        log.info("Usuario {} ha solicitado los periodos de vacaciones del empleado {}", userLogin, idCiaEmpleado);
        return ResponseEntity.ok(periodosService.getByIdCiaEmpleado(idCiaEmpleado));
    }

    /**
     * PUT /api-beca/periodo/{id}
     * Actualiza un periodo de vacaciones específico.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePeriodo(@PathVariable Integer id, @RequestBody VcPeriodosVacaciones updatedData, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} está actualizando el periodo con ID {}", userLogin, id);
        return periodosService.updatePeriodo(id, updatedData)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api-beca/periodo
     * Crea un nuevo periodo de vacaciones.
     */
    @PostMapping
    public ResponseEntity<VcPeriodosVacaciones> createPeriodo(@RequestBody VcPeriodosVacaciones newPeriodo, @RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        newPeriodo.setFechaAlta(new java.util.Date());
        log.info("Usuario {} está creando un nuevo periodo de vacaciones", userLogin);
        VcPeriodosVacaciones saved = periodosService.save(newPeriodo);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * GET /api-beca/periodo/solicitud/{idSolicitud}
     * Devuelve todos los periodos asociados a una solicitud de vacaciones específica.
     */
    @GetMapping("/solicitud/{idSolicitud}")
    public ResponseEntity<List<VcPeriodosVacaciones>> getPeriodosBySolicitud(
            @PathVariable Integer idSolicitud,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado los periodos vinculados a la solicitud {}", userLogin, idSolicitud);
        List<VcPeriodosVacaciones> result = periodosService.getByIdSolicitud(idSolicitud);
        return ResponseEntity.ok(result);
    }


    /**
     * GET /api-beca/periodo/rango
     * Devuelve todos los periodos de vacaciones entre dos fechas (inclusive).
     */
    @GetMapping("/rango")
    public ResponseEntity<List<VcPeriodosVacaciones>> getPeriodosByDateRange(
            @RequestParam java.sql.Date from,
            @RequestParam java.sql.Date to,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado los periodos entre {} y {}", userLogin, from, to);
        List<VcPeriodosVacaciones> result = periodosService.findByFechaBetween(from, to);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api-beca/periodo/modified
     * Devuelve todos los periodos modificados después de una fecha específica.
     */
    @GetMapping("/modified")
    public ResponseEntity<List<VcPeriodosVacaciones>> getPeriodosModificados(
            @RequestParam java.sql.Date since,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} ha solicitado los periodos modificados después de {}", userLogin, since);
        List<VcPeriodosVacaciones> result = periodosService.findByFechaModiAfter(since);
        return ResponseEntity.ok(result);
    }

    /**
     * Patch /api-beca/periodo/
     *  Actualiza campos especificos
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchPeriodo(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> updates,
            @RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLogin = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }

        log.info("Usuario {} está aplicando un PATCH al periodo con ID {}", userLogin, id);

        return periodosService.patchPeriodo(id, updates)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }



}
