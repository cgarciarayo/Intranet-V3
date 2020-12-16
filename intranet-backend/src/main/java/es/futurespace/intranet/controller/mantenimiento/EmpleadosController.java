package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.service.mantenimiento.EmpleadosService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST controller for managing EmEmpleados.
 */
@RestController
@RequestMapping("/api")
public class EmpleadosController {

    private static final Logger log = LogManager.getLogger(EmpleadosController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    @Autowired
    EmpleadosService empleadosService;

    @Autowired
    private EmpleadosRepository empleadosRepository;


    //////////////////////////////////////////////////////////////////////////////////////

    @GetMapping(value = "/empleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployees (@RequestParam Boolean actives)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} -  get all employees. Actives:{}", userLoggedIn, RequestMethod.GET, actives);

        try{
            List<EmEmpleados> empleados = empleadosService.getAllEmployees(actives);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }



    @GetMapping(value = "/empleados/puesto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByPuesto(@RequestParam Integer idPuesto)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] {} - all employees with position id:{}", userLoggedIn, idPuesto, RequestMethod.GET);

        try{
            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuesto(idPuesto);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }




    /////////////////////////////////////////////////////////////////////////////////////




    /**
     * GET /empleados/empleadosPM : Get al empleados that are PM
     *  @return ResponseEntity with status 200 (OK) + list of empleadosPM
     *          ResponseEntity with status 500 (Internal Server Error) or
     * */
    @RequestMapping(value = "/empleados/empleadosPM",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('ROLE_ADMIN, ROLE_JEFE_PROYECTO, ROLE_DIRECTOR, ROLE_MANAGER, ROLE_RESP_COMERCIAL, ROLE_VALIDADOR')")
    public ResponseEntity<List<EmEmpleados>> getEmpleadosPM()  {
        String trid = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all empleadosPM", trid, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        try{
            List<EmEmpleados> empleadosPM = empleadosRepository.findEmpleadoByIdPuesto(12);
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
    public ResponseEntity<EmEmpleados> getEmpleadoLogeado() {
        log.debug("REST request to EmEmpleados get Logeado");
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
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
    public List<EmEmpleados> getEmpleadoWithRol(@PathVariable Integer role) {
        log.debug("REST request to get EmEmpleados by rol");
        List<EmEmpleados> empleado;
        try{
            empleado = empleadosRepository.findEmpleadosWithRol(new Date(System.currentTimeMillis()), role);
        } catch (Exception e){
            log.error(e);
            throw e;
        }
        return empleado;

    }
    //SIRVE PARA OBTENER SOLO LOS MANAGERS
    @GetMapping(value = "/empleadosDeManager/manager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllManager() throws IntranetException {
        try {
            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.info("[{}] {} - GET manager", userLoggedIn, RequestMethod.GET);
            HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            log.info("cogemos los managers");
            List<EmEmpleados> manager = empleadosService.getAllManager();
            log.info("el numero de managers es",manager.size());
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            "Manager"))
                    .body(manager);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }
    @GetMapping(value = "/empleadosDeManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String,List<EmEmpleados>>> getAllEmpleadosPorManager(List<EmEmpleados> manager) throws IntranetException {
        try {
            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.info("[{}] {} - GET manager", userLoggedIn, RequestMethod.GET);
            HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Map<String,List<EmEmpleados>> empleados = empleadosService.getAllEmpleadoPorManager(manager);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            "Empleados"))
                    .body(empleados);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }
    @GetMapping(value = "/empleadosDeManager/ManagerById",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByIdManager(Integer manager) throws IntranetException {
        try {
            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            log.info("[{}] {} - GET manager", userLoggedIn, RequestMethod.GET);
            HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            List<EmEmpleados> empleados = empleadosService.getAllEmpleadosManagerById(manager);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            "Empleados"))
                    .body(empleados);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }


}