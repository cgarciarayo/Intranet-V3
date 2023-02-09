package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Clase Controller para gestionar los roles de los empleados
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class RolesController {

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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = "/rolesEmpleadosWithIdRol",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmpleadosDTO>> getAllRolesEmpleados(String userTextFilter, Pageable pageable, @RequestParam("idRol") Integer idRol) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            Page<EmpleadosDTO> empleados = rolesService.getAllEmpleadosWithIdRol(idRol, userLoggedIn, pageable, userTextFilter);
            return ResponseEntity.ok().body(empleados);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.ROLESCONTROLLER_OBTENERLISTARESPONSABLES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmpleadosDTO> getRolesFrom(@RequestParam("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {
        try {
            return new ResponseEntity<>(rolesService.getEmpleadoWithRoles(idCiaEmpleado), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.ROLESCONTROLLER_OBTENERLISTAEMPLEADOSSINROL_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getAllRolesEmpleadosExcept(@RequestParam("idRol") Integer idRol) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            return new ResponseEntity<>(rolesService.getAllEmpleadosWithoutIdRol(idRol, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.ROLESCONTROLLER_ASIGNARROLEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRoleToEmpleados(@PathVariable Integer idRol, @RequestBody List<Integer> idCiasEmpleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_ASSIGN_ROLETOSEVERALEMPLEADOS, userLoggedIn, RequestMethod.POST);
            return new ResponseEntity<>(rolesService.addRoleToEmpleados(idRol, idCiasEmpleado, userLoggedIn), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.ROLESCONTROLLER_ASIGNARROLESEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> assignRolesToEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_ASSIGN_ROLETOEMPLEADOS, userLoggedIn, RequestMethod.POST);
            List<EmRolesEmpleado> rolesEmpleados = rolesService.addRolesToAnEmpleado(idCiaEmpleado, idRoles, userLoggedIn);
            return new ResponseEntity<>(rolesEmpleados, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @DeleteMapping(value = ApiConstants.ROLESCONTROLLER_BORRARROLESEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmRolesEmpleado>> deleteRolesFromAnEmpleado(@PathVariable Integer idCiaEmpleado, @RequestBody List<Integer> idRoles) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_DELETE_ROLEFROMEMPLEADOS, userLoggedIn, RequestMethod.POST);
            rolesService.deleteRolesFromAnEmpleado(idCiaEmpleado, idRoles, userLoggedIn);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }
}