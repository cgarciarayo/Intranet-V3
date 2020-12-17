package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Clase Controller para gestionar los roles de los usuarios
 */
@RestController
@RequestMapping("/api")
public class RolesController {

    private static final Logger log = FsLogManager.getLogger(RolesController.class);

    private static final String RESPONSE = "[{}] Response {}";

    @Autowired
    private RolesService rolesService;

    /**
     * GET  api/rolesEmpleadosExcept
     */
    @GetMapping(value = "/rolesEmpleadosExcept",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAlRolesEmpleadosExcept(@RequestParam("idRol") Integer idRol) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmEmpleados> empleados = rolesService.getAllRolesEmpleadosExcept(idRol, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);

        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/assignRoleToEmployees
     */
    @PostMapping(value = "/roles/assignRoleToEmployees/{idRol}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRoleToEmpleados(@PathVariable Integer idRol, @RequestBody List<Integer> idCiasEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - assign a role to several Empleados", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRoleToEmpleados(idRol, idCiasEmpleado, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(rolesEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/assignRolesToAnEmployee
     */
    @PostMapping(value = "/roles/assignRolesToEmployee/{idCiaEmpleado}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRolesToEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - assign roles to an Empleado", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRolesToAnEmpleados(idCiaEmpleado, idRoles, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(rolesEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/deleteRolesFromEmployee
     */
    @DeleteMapping(value = "/roles/deleteRolesFromEmployee/{idCiaEmpleado}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> deleteRolesFromAnEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - delete roles from an Empleado", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            rolesService.deleteRolesFromAnEmpleado(idCiaEmpleado, idRoles, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(RESPONSE, userLoggedIn, httpStatus);
        }
    }


}
