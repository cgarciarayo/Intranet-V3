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

    @Autowired
    private RolesService rolesService;

    /**
     * GET  api/rolesEmpleados
     */
    @RequestMapping(value = "/rolesEmpleados",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAlRolesEmpleados() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmEmpleados> empleados = rolesService.getAllRolesEmpleados(userLoggedIn);
                httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);
        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }



    /**
     * GET  api/rolesEmpleadosExcept
     */
    @RequestMapping(value = "/rolesEmpleadosExcept",
            method = RequestMethod.GET,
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
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/assignRoleToEmployees
     */
    @RequestMapping(value = "/roles/assignRoleToEmployees/{idRol}",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRoleToEmpleados(@PathVariable Integer idRol, @RequestBody List<Integer> idCiasEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRoleToEmpleados(idRol, idCiasEmpleado, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(rolesEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/assignRolesToAnEmployee
     */
    @RequestMapping(value = "/roles/assignRolesToAnEmployee/{idCiaEmpleado}",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRolesToAnEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRolesToAnEmpleados(idCiaEmpleado, idRoles, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(rolesEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/deleteRolesFromAnEmpleado
     */
    @RequestMapping(value = "/roles/deleteRolesFromAnEmpleado/{idCiaEmpleado}",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> deleteRolesFromAnEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            rolesService.deleteRolesFromAnEmpleado(idCiaEmpleado, idRoles, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


}
