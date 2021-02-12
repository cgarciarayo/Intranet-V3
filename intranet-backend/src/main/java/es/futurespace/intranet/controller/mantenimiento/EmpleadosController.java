package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Date;
import java.util.*;

/**
 * REST controller for managing EmEmpleados.
 */
@RestController
@RequestMapping("/api")
public class EmpleadosController {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EmpleadosController.class);
    private static final String LOG_INFO = "[{}] {} -";
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String EMPLOYEES = "EmEmpleados";

    @Autowired
    EmpleadosService empleadosService;

    ////////////////////////////////////////////////// Login \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene el empleado conectado
     * @return devuelve el empleado conectado
     */
    @GetMapping(value = "/empleados/loggedIn",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getLoggedInEmployee() {
        log.debug("REST request to get the logged in employee");
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        return Optional.ofNullable(empleado)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    //////////////////////////////////////////////// Empleados \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene la lista de empleados activos o no activos dependiendo se la vista*
     * (*) En caso de que la llamada se haga desde una vista diferente al panel de "mantenimiento de empleados",
     * los datos que se mandan de un empleado son: idCia, nombre, apellidos e email
     * @param active indica si se deben mostrar solo los activos
     * @param originView indica desde que vista se realiza la petición para, en función de esta, mandar los datos
     *                   de los empleados capados o no
     * @return devuelve una lista de empleados según las condiciones de la petición
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = "/empleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployees (@RequestParam boolean active,
                                                              @RequestParam String originView) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get all employees. Active:{}, Origin View:{}",
                userLoggedIn, RequestMethod.GET, active, originView);

        try{
            List<EmEmpleados> empleados = empleadosService.getAllEmployees(active, originView);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }


    @GetMapping(value = "/empleados/activos/rangoFechas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllActivesEmployeesOnDateRange (@RequestParam Date fechaInicio,
                                                                                @RequestParam Date fechaFin)
            throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO+"get all active employees on date range: {} - {}",
                userLoggedIn, RequestMethod.GET, fechaInicio, fechaFin);

        try{
            List<EmEmpleados> empleados = empleadosService.getAllActiveEmployeesOnDateRange(fechaInicio, fechaFin,
                    userUidCia, userLoggedIn);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Método para dar de alta un nuevo empleado
     * @param empleado objeto con los datos del empleado
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = "/empleados/new",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity <EmEmpleados> newEmployee (@RequestBody EmEmpleados empleado) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nuevoEmpleado = empleado.getNombre()+' '+empleado.getPrimerApellido();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_INFO+"new employee: {}", userLoggedIn, RequestMethod.POST, nuevoEmpleado);

            EmEmpleados result = empleadosService.newEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/empleados/new" + result.getIdCiaEmpleado()))
                    .headers(HeaderUtil.createEntityCreationAlert(EMPLOYEES, result.getIdCiaEmpleado().toString()))
                    .body(result);

        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para actualizar los datos de un empleado
     * @param empleado Objeto con los datos a actualizar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = "/empleado/update",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity <EmEmpleados> updateEmployee(@RequestBody EmEmpleados empleado) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();

        if (userUidCia == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info("[{}] {} - update employee with idCia:{}", userLoggedIn, RequestMethod.POST, idCiaEmpleado);

            EmEmpleados result = empleadosService.updateEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/empleado/update" + result.getIdCiaEmpleado()))
                    .headers(HeaderUtil.createEntityUpdateAlert
                            (EMPLOYEES, result.getIdCiaEmpleado().toString()))
                    .body(result);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    //////////////////////////////////////////////// Puestos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener los empleados con un puesto determinado
     * @param idPuesto id del puesto por el que se ha filtrado
     * @return la lista de empleados que tienen ese puesto y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = "/empleados/puesto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByPuesto(@RequestParam Integer idPuesto)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] {} - get all employees with position id:{}", userLoggedIn, RequestMethod.GET, idPuesto);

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

    //////////////////////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    @GetMapping(value = "/empleados/rol",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadoWithRol(@RequestParam Integer idRol) throws IntranetException{

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] {} - get all employees with role id:{}", userLoggedIn, RequestMethod.GET, idRol);

        try{
            List<EmEmpleados> empleados = empleadosService.findEmpleadosWithIdRol(idRol);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /////////////////////////////////////////// Empleados de manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     *Método que obtiene los empleados que son manager y tienen empleados asignados
     * @return devuelve una lista de empleados que son manager y tienen empleados a su cargo
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = "/empleados/managers",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllManagersWithAssignedEmployees() throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] {} - get all managers", userLoggedIn, RequestMethod.GET);

        try {
            List<EmEmpleados> managers = empleadosService.getAllManager();
            return  new ResponseEntity<>(managers,httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn,httpStatus);
        }
    }

    /**
     * GET/empleadosDeManager
     * @param idManager Array con los manager seleccionados para obtener sus empleados
     * @return Empleados de los managers
     * @throws IntranetException
     */
    @PostMapping(value = "/empleadosDeManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer,List<EmEmpleados>>> getAllEmpleadosPorManager(@RequestBody List<Integer> idManager){
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                httpStatus= HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }
            Map<Integer,List<EmEmpleados>> empleados = empleadosService.getAllEmpleadoPorManager(idManager);
            httpStatus= HttpStatus.OK;
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/empleadosdeManager/exportarInforme
     * @param idsEmpleadosManager empleados de manager
     * @return excel con los datos de los empleados que queremos en funcion de los managers
     * @throws URISyntaxException
     */

    @PostMapping(value = "/empleadosDeManager/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@ResponseBody
    public ModelAndView getEmpleadosIdDeManagerExcelView(@RequestBody List<Integer> idsEmpleadosManager, HttpServletResponse response) {
        log.debug("REST request to get list  Empleado with Manager id ");
        return empleadosService.getEmpleadosIdDeManagerExcelView(idsEmpleadosManager,response);

    }

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * GET  /empleados/diasVacaciones
     * Devuelve una lista con los dias de vacaciones del empleado logueado,
     * en cada posicion se guarda un contador de dias diferente correspondiente al campo en BD
     * [0] diasVacacionesPasado: dias por consumir del año anterior
     * [1] diasVacacionesPresenta: dias por consumir del año en curso
     * [2] diasVacacionesTotal: dias de vacaciones totales del año en curso
     * @return List<Integer> lista con los dias de vacaciones
     */
    @GetMapping(value = "/empleados/diasVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getVacationDays() {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try{
            log.info("[{}] {} - getVacationDays", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            EmEmpleados employee = empleadosService.findEmpleadoByIdCia(userUidCia);
            List<Integer> result = new ArrayList<>();

            result.add(0, employee.getDiasVacacionesPasado());
            result.add(1, employee.getDiasVacacionesPresente());
            result.add(2, employee.getDiasVacacionesTotal());

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(EMPLOYEES))
                    .body(result);
        }

        catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        }
        catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
        finally{
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    // TODO v: revise uses of this method
    /**
     * GET /empleados/vacacionesDisponibles
     *
     * @return vacationsTotalAvailable el numero de vacaciones total disponible anualmente por el empleado
     */
    @RequestMapping(value = "/empleados/vacacionesDisponibles",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Integer getNumTotalVacationsAvailable() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all numTotalVacacionesAvailable", userLoggedIn, RequestMethod.GET);
        Integer vacationsTotalAvailable;
        vacationsTotalAvailable = empleadosService.findNumTotalVacationsAvailableByEmpleado();
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return vacationsTotalAvailable;
    }

    // TODO v: revise uses of this method
    /**
     * GET /empleados/vacacionesConsumidas
     *
     * @return vacationsConsumed el numero de vacaciones consumidas por el empleado
     */
    @RequestMapping(value = "/empleados/vacacionesConsumidas",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Integer getNumVacationsConsumed() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all numVacacionesAvailable", userLoggedIn, RequestMethod.GET);
        Integer vacationsConsumed;
        Integer vacationsTotalAvailable;
        Integer pendingVacations;
        vacationsTotalAvailable = empleadosService.findNumTotalVacationsAvailableByEmpleado();
        log.info("numTotalVacations: " + vacationsTotalAvailable);
        pendingVacations = empleadosService.findNumPendingVacationsByEmpleado();
        log.info("numPendingVacations: " + pendingVacations);
        vacationsConsumed = vacationsTotalAvailable - pendingVacations;
        log.info("vacationsConsumed: " + vacationsConsumed);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return vacationsConsumed;
    }


}
