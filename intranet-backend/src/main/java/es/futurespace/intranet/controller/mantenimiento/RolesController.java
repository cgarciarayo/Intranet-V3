package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<List<EmEmpleados>> getAlRolesEmpleados() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmEmpleados> empleados = rolesService.getAllRolesEmpleados(userLoggedIn);
                httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);
//        }catch(IntranetException e){
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return new ResponseEntity<>(httpStatus);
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
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<List<EmEmpleados>> getAlRolesEmpleadosExcept(@RequestParam("idRol") Integer idRol) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmEmpleados> empleados = rolesService.getAllRolesEmpleadosExcept(idRol, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);
//        }catch(IntranetException e){
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return new ResponseEntity<>(httpStatus);
        } catch(Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }




//    /**
//     * GET  api/existingRoles
//     */
//    @RequestMapping(value = "/existingRoles",
//            method = RequestMethod.GET,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<CtRolesAux>> getAllExistingRoles() throws IntranetException {
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        log.info("[{}] {} - GET roles", userLoggedIn, RequestMethod.GET);
//        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
//        try {
//            List<CtRolesAux> roles = rolesService.getAllRolesExceptUser(userLoggedIn);
//            httpStatus = HttpStatus.OK;
//            System.out.println(roles);
//
//            return new ResponseEntity<>(roles, httpStatus);
//        } catch(Exception e){
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info("[{}] Response {}", userLoggedIn, httpStatus);
//        }
//    }

}
