package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.excel.EmpleadosPorManagerExcelView;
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
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

/**
 * REST controller for managing EmEmpleados.
 */
@RestController
@RequestMapping("/api")
public class EmpleadosController {

    private static final Logger log = LogManager.getLogger(EmpleadosController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String EMPLOYEES = "EmEmpleados";

    @Autowired
    EmpleadosService empleadosService;

    @Autowired
    EmpleadosRepository empleadosRepository;

    @Autowired
    private EmpleadosPorManagerExcelView empleadosDeManagerExcelView;


    //////////////////////////////////////////////// Revisado //////////////////////////////////////

    @GetMapping(value = "/empleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployees (@RequestParam boolean actives)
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

    @GetMapping(value = "/empleados/managers",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllManagers() throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info("[{}] {} -  get all managers", userLoggedIn, RequestMethod.GET);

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

    /////////////////////////////////////////////////////////////////////////////////////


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


    // TODO: REVISAR Y REORDENAR
    @RequestMapping(value = "/empleados/rol",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<EmEmpleados> getEmpleadoWithRol(@RequestParam Integer idRol) {
        log.debug("REST request to get EmEmpleados by rol");
        List<EmEmpleados> empleado;
        try{
            empleado = empleadosRepository.findEmpleadosWithIdRol(idRol);
        } catch (Exception e){
            log.error(e);
            throw e;
        }
        return empleado;

    }


    // ELIMINAR, SE SUSTITUYE por 'getAllManagers' ESTÁ EN REVISADOS
    /**
     * GET / empleadosDeManager / Manager
     * @return Manager de la base de datos
     * @throws IntranetException
     */
    @GetMapping(value = "/empleadosDeManager/manager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllManager() throws IntranetException {
        try {
            HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            List<EmEmpleados> manager = empleadosService.getAllManager();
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
        String RESPONSE = "[{}] Response {}";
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
            log.info(RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET/empleadosDeManager/ManagerId
     * @param manager del que quedemos obtener los empleados
     * @return  empleados de manager
     * @throws IntranetException
     */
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

        List<Integer> idMan = new ArrayList<>();
        List<Integer> idsEmpManager=new ArrayList<>();
        List<EmEmpleados> listaTodosManager;

        Integer user = SecurityUtils.getCurrentUserUidCia();

        if (user == null) {
            return null;
        }

        if (!idsEmpleadosManager.isEmpty()) { //Si se ha filtrado por algún manager
            for (Integer id : idsEmpleadosManager) {
                idMan.add(empleadosRepository.findByIdCiaEmpleado(id).getIdCiaEmpleado()); // carga los ID de los manager
            }
        }else{ //En el caso de no filtrar por ningún manager, se devuelven todos.
            listaTodosManager = empleadosRepository.findEmpleadosWithIdRol(6); //Carga los idCia de todos los manager
            for(EmEmpleados e: listaTodosManager){
                idsEmpManager.add(e.getIdCiaEmpleado());
            }
            for (Integer id : idsEmpManager) {
                idMan.add(empleadosRepository.findByIdCiaEmpleado(id).getIdCiaEmpleado()); // carga los ID de todos los manager
            }
        }
        List <Integer> idEmpleadosaux;
        List <Integer> idEmpleados= new ArrayList<>();
        List<EmEmpleados> empleados = new ArrayList<>() ;
        for(Integer id: idMan){
            idEmpleadosaux=empleadosRepository.findEmpleadoByIdCiaManager(id);
            for(Integer idEmpleado: idEmpleadosaux){
                idEmpleados.add(idEmpleado);
            }
        }
        for(Integer idEmpleado: idEmpleados){
            empleados.add(empleadosRepository.findByIdCiaEmpleado(idEmpleado));
        }
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("manager", idMan);
        mapa.put("empleados", empleados);

        response.setHeader("Content-Disposition", "attachment; filename=\"empleadosPorManager.xls\"");
        return new ModelAndView(empleadosDeManagerExcelView, mapa);
    }

    @PostMapping(value = "/empleadosDeManager/managerById",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getManagerById(@RequestBody Integer manager) throws IntranetException {
        try {
            HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            EmEmpleados managers=empleadosRepository.findByIdCiaEmpleado(manager);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            "Manager"))
                    .body(managers);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info("[{}] Response {}",
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }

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
        pendingVacations = empleadosService.findNumPendingVacationsByEmpleado();
        vacationsConsumed = vacationsTotalAvailable - pendingVacations;
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return vacationsConsumed;
    }


}
