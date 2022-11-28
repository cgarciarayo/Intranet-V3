package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_INFO;

/**
 * Clase Controller para gestionar los roles de los empleados
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class RolesController {

    private static final Logger log = FsLogManager.getLogger(RolesController.class);

    private final RolesService rolesService;
    @Autowired
    public RolesController(RolesService rolesService) {
        this.rolesService = rolesService;
    }

    /**
     * GET  api/rolesEmpleadosWithIdRol
     * Metodo que devuelve todos aquellos empleados que tienen el rol pasado por parametro
     *
     * @param idRol id del rol a partir del que se quieren obtener los empleados que lo poseen
     * @return ResponseEntity con status 200 (OK) y body con los roles deseados
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = "/rolesEmpleadosWithIdRol",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getAllRolesEmpleados(@RequestParam("idRol") Integer idRol) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmpleadosDTO> empleados = rolesService.getAllEmpleadosWithIdRol(idRol, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  api/compruebaSiResponsable
     * Metodo que devuelve una lista un objeto EmpleadosDTO con el id del empleado y su rol
     *
     * @param idCiaEmpleado id del rol a partir del que se quieren obtener los empleados que lo poseen
     * @return ResponseEntity con status 200 (OK) y body con los roles deseados
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmpleadosDTO> getRolesFrom(@RequestParam("idCiaEmpleado") Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            EmpleadosDTO empleadoDTO = rolesService.getEmpleadoWithRoles(idCiaEmpleado);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleadoDTO, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  api/rolesEmpleadosWithoutIdRol
     * Metodo que devuelve todos aquellos empleados que no tienen el rol pasado por parametro
     *
     * @param idRol id del rol a partir del que se quieren obtener los empleados que no lo poseen
     * @return ResponseEntity con status 200 (OK) y body con los roles deseados
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getAllRolesEmpleadosExcept(@RequestParam("idRol") Integer idRol) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmpleadosDTO> empleados = rolesService.getAllEmpleadosWithoutIdRol(idRol, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * POST  /api/roles/assignRoleToEmployees/:idRol
     * Metodo que asigna el rol especificado a los empleados pasadods por parametro
     *
     * @param idCiasEmpleado ArrayList con los id de los empleados a los que asignar el rol
     * @param idRol          id del rol que se quiere asignar a los empleados
     * @return ResponseEntity con status 201 (Created) y body de los roles de empleados asignados
     * ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @PostMapping(value = ApiConstants.ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRoleToEmpleados(@PathVariable Integer idRol, @RequestBody List<Integer> idCiasEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LOG_INFO + " assign a role to several Empleados", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRoleToEmpleados(idRol, idCiasEmpleado, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(rolesEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * POST  /api/roles/assignRolesToEmployee/:idCiaEmpleado
     * Metodo que asigna los roles especificados al empleado pasado por parametro
     *
     * @param idCiaEmpleado id del empleado al que asignar los roles
     * @param idRoles       ArrayList con los id de los roles que se desean asignar al empleado
     * @return ResponseEntity con status 201 (Created) y body de los roles de empleados asignados
     * ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @PostMapping(value = ApiConstants.ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRolesToEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LOG_INFO + " assign roles to an Empleado", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRolesToAnEmpleado(idCiaEmpleado, idRoles, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(rolesEmpleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * DELETE  /api/roles/deleteRolesFromEmployee/:idCiaEmpleado
     * Metodo que borra los roles especificados al empleado pasado por parametro
     *
     * @param idCiaEmpleado id del empleado del que se desaean borrar los roles
     * @param idRoles       ArrayList con los id de los roles que se desean borrar del empleado
     * @return ResponseEntity con status 201 (Created) y body de los roles de empleados asignados
     * ResponseEntity con status 400 (Bad Request) si el puesto ya existe
     * ResponseEntity con status 500 (Internal Server Error) si el puesto no se pudo crear
     */
    @DeleteMapping(value = ApiConstants.ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> deleteRolesFromAnEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LOG_INFO + " delete roles from an Empleado", userLoggedIn, RequestMethod.POST);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            rolesService.deleteRolesFromAnEmpleado(idCiaEmpleado, idRoles, userLoggedIn);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  api/filterOptionsForRoles
     * Metodo que devuelve todos aquellos empleados que no tienen el rol pasado por parametro
     *
     * @return ResponseEntity con status 200 (OK) y body con los roles deseados
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.ROLESCONTROLLER_OBTENERFILTROPORROLES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getFilterOptions() {
        Integer currentUserUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try {
            List<Integer> filterOptionsByIdRol = rolesService.getFilterOptionsByIdCia(currentUserUidCia);
            httpStatus = HttpStatus.OK;

            return new ResponseEntity<>(filterOptionsByIdRol, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


}
