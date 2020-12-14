package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing Empleado.
 */
@RestController
@RequestMapping("/api")
public class EmpleadoController {

    private static final Logger log = FsLogManager.getLogger(EmpleadoController.class);

    @Autowired
    private EmpleadoRepository empleadoRepository;

    /**
     * GET /empleados/empleadosPM : Get al empleados that are PM
     *  @return ResponseEntity with status 200 (OK) + list of empleadosPM
     *          ResponseEntity with status 500 (Internal Server Error) or
     * */
    @RequestMapping(value = "/empleados/empleadosPM",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_MANAGER, ROLE_RESP_COMERCIAL, ROLE_VALIDADOR')")
    public ResponseEntity<List<Empleado>> getEmpleadosPM()  {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all empleadosPM", trid, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            List<Empleado> empleadosPM = empleadoRepository.findEmpleadoByIdPuesto(12);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleadosPM, httpStatus);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info("[{}] Response {}", trid, httpStatus);
        }
    }

    /**
     * GET  /empleados/email/:email : get the "idEmpleadoCia" empleado.
     *
     * @return the ResponseEntity with status 200 (OK) and with body the empleado, or with status 404 (Not Found)
     */
    @RequestMapping(value = "/empleados/logeado",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')")
    public ResponseEntity<Empleado> getEmpleadoLogeado() {
        log.debug("REST request to Empleado get Logeado");
        Empleado empleado = SecurityUtils.getCurrentUser();
        return Optional.ofNullable(empleado)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }


    /**
     * GET  /empleados/rol/
     *
     * @param role the id of the empleado to retrieve
     * @return the ResponseEntity with status 200 (OK) and with body the empleado, or with status 404 (Not Found)
     */
    @RequestMapping(value = "/empleados/byRol/{role}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.COMERCIAL + "," + AuthoritiesConstants.ADMINIQA + "')")
    public List<Empleado> getEmpleadoWithRol(@PathVariable Integer role) {
        log.debug("REST request to get Empleado by rol");
        List<Empleado> empleado;
        try{
            empleado = empleadoRepository.findEmpleadosWithRol(new Date(System.currentTimeMillis()), role);
        } catch (Exception e){
            log.error(e);
            throw e;
        }
        return empleado;

    }

}