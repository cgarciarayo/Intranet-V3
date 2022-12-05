package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.EmpleadosLoginDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.net.URI;
import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;
import static org.hibernate.id.IdentifierGenerator.ENTITY_NAME;


/**
 * REST controller for managing EmEmpleados.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class EmpleadosController {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EmpleadosController.class);
    private static final String EMPLOYEES = "EmEmpleados";

    private final EmpleadosService empleadosService;

    @Autowired
    public EmpleadosController(EmpleadosService empleadosService) {
        this.empleadosService = empleadosService;
    }

    ////////////////////////////////////////////////// Login \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene el empleado conectado
     *
     * @return devuelve el empleado conectado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmpleadosLoginDTO> getLoggedInEmployee() {
        log.debug("REST request to get the logged in employee");
        EmpleadosLoginDTO empleadoDTO = null;
        try {
            EmEmpleados empleado = SecurityUtils.getCurrentUser();
            empleadoDTO = new EmpleadosLoginDTO(empleado.getIdCiaEmpleado(), empleado.getNombre(),
                    empleado.getPrimerApellido(), empleado.getSegundoApellido(), empleado.getEmail(),
                    empleado.getRoles(), empleado.getOficina(), empleado.getPuesto(), empleado.getDiasVacacionesPasado(),
                    empleado.getDiasVacacionesPresente(), empleado.getDiasVacacionesTotal(), empleado.getDiasSobreesfuerzo(),
                    empleado.isVacacionesPasadoNoCaducan());
            return Optional.of(empleadoDTO)
                    .map(result -> new ResponseEntity<>(
                            result,
                            HttpStatus.OK))
                    .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            log.error(e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info(FINALLY_RESPONSE, "", empleadoDTO);
        }

    }

    //////////////////////////////////////////////// Empleados \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene la lista de empleados activos o no activos dependiendo se la vista*
     * (*) En caso de que la llamada se haga desde una vista diferente al panel de "mantenimiento de empleados",
     * los datos que se mandan de un empleado son: idCia, nombre, apellidos e email
     *
     * @param active     indica si se deben mostrar solo los activos
     * @param originView indica desde que vista se realiza la petición para, en función de esta, mandar los datos
     *                   de los empleados capados o no
     * @return devuelve una lista de empleados según las condiciones de la petición
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERTODOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllEmployees(@RequestParam boolean active,
                                                             @RequestParam String originView) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " get all employees. Active:{}, Origin View:{}",
                userLoggedIn, RequestMethod.GET, active, originView);

        try {
            List<EmEmpleados> empleados = empleadosService.getAllEmployees(active, originView);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Método get para el selector de proyectos
     * @param userTextFilter
     * @param activos
     * @param originView
     * @param page
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = "/empleados/getSelectorEmpleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmpleadoManagerSelectorDTO>> getEmpleados(
            Pageable page,
            @RequestParam(value = "userTextFilter", required = false,
                    defaultValue = "") String userTextFilter,
            @RequestParam Boolean activos,
            @RequestParam(required = false) String originView,
            @RequestParam(required = false) Integer idCiaEmpleado)
            throws IntranetException {

        // Comprobamos el usuario en sesion
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        String userLogged = SecurityUtils.getCurrentUserLogin();

        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] - Getting all employees to set information into employee selector", userLogged);


        try {
            if (empleadoLogeado == null || empleadoLogeado.getIdCiaEmpleado() == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            Page<EmpleadoManagerSelectorDTO> empleados = empleadosService.getEmpleados(activos, originView, page, userTextFilter, idCiaEmpleado);

            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(empleados, ENTITY_NAME);
            return ResponseEntity.ok().headers(headers).body(empleados);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
}



    /**
     * Método para obtener el empleado con un idCia determinado
     *
     * @param idCia id del empleado por el que se ha filtrado
     * @return objeto del empleado que tiene ese idCia y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_DIRECTOR') OR hasRole('ROLE_JEFE_PROYECTO')" +
            "OR hasRole('ROLE_RESP_COMERCIAL') OR hasRole('ROLE_MANAGER') or hasRole('ROLE_USER')")
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getEmpleadosByIdCia(@RequestParam Integer idCia) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_DIRECTOR") && !listRoles.contains("ROLE_ADMIN")
                && !listRoles.contains("ROLE_JEFE_PROYECTO") && !listRoles.contains("ROLE_MANAGER") && !listRoles.contains("ROLE_RESP_COMERCIAL")
                && userUidCia != idCia.intValue()) {
            log.error("Un usuario sin privilegios no puede acceder a la informacion de otro empleado, Lanzando {}",
                    EmpleadosController.class.getSimpleName());
            throw new IntranetException("Un usuario sin privilegios no puede acceder a la informacion de otro empleado " + ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employee with position idCia:{}", userLoggedIn, RequestMethod.GET, userUidCia);

        try {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCia);
            return new ResponseEntity<>(empleado, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener una lista de empleados buscados por sus ids Cia
     *
     * @param empleadosIds Lista de los idCiaEmpleado que se quieren buscar
     * @return lista de empleados que tienen esos idCia y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSBYIDCIA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByIdsCia(@RequestParam List<Integer> empleadosIds) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees with idCia:{}", userLoggedIn, RequestMethod.GET, empleadosIds);

        try {
            List<EmEmpleados> empleadosList = empleadosService.findEmpleadosByIdsCia(empleadosIds);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENEREMPLEADOSACTIVOSRANGOFECHA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getAllActivesEmployeesOnDateRange(@RequestParam Date fechaInicio,
                                                                               @RequestParam Date fechaFin)
            throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + "get all active employees on date range: {} - {}",
                userLoggedIn, RequestMethod.GET, fechaInicio, fechaFin);

        try {
            List<EmEmpleados> empleados = empleadosService.getAllActiveEmployeesOnDateRange(fechaInicio, fechaFin,
                    userUidCia, userLoggedIn);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * Método para dar de alta un nuevo empleado
     *
     * @param empleado objeto con los datos del empleado
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_INCORPORAREMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> newEmployee(@RequestBody EmEmpleados empleado) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        String nuevoEmpleado = empleado.getNombre() + ' ' + empleado.getPrimerApellido();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_INFO + "new employee: {}", userLoggedIn, RequestMethod.POST, nuevoEmpleado);

            EmEmpleados result = empleadosService.newEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.created(new URI("/api/empleados/new" + result.getIdCiaEmpleado()))
                    .headers(HeaderUtil.createEntityCreationAlert(EMPLOYEES, result.getIdCiaEmpleado().toString()))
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

    /**
     * Método para actualizar los datos de un empleado
     *
     * @param empleado Objeto con los datos a actualizar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> updateEmployee(@RequestBody EmEmpleados empleado) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();

        if (userUidCia == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_INFO + " update employee with idCia:{}", userLoggedIn, RequestMethod.POST, idCiaEmpleado);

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

    /**
     * Método para actualizar los datos de un empleado
     *
     * @param idCiaEmpleado id cia del empleado a actualizar
     * @param idCiaManager  id cia del nuevo manager del empleado
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') ")
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> updateIdCiaManagerEmployee(@RequestParam Integer idCiaEmpleado, @RequestParam Integer idCiaManager) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userUidCia == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_INFO + " update employee with idCia:{}", userLoggedIn, RequestMethod.POST, idCiaEmpleado);

            EmEmpleados result = empleadosService.updateIdCiaManagerEmployee(idCiaEmpleado, idCiaManager, userUidCia, userLoggedIn);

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
     *
     * @param idPuesto id del puesto por el que se ha filtrado
     * @return la lista de empleados que tienen ese puesto y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSMISMOPUESTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByPuesto(@RequestParam Integer idPuesto)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get all employees with position id:{}", userLoggedIn, RequestMethod.GET, idPuesto);

        try {
            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuesto(idPuesto);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener los empleados con con el puesto de TAM y de SDM
     *
     * @return la lista de empleados que tienen esos puesto
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSPUESTOTAMSDM_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByPuestoTamSdm()
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get all employees with position id:{}", userLoggedIn, RequestMethod.GET);

        try {
            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuestoTamSdm();
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    //////////////////////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener los empleados con un ROL determinado
     *
     * @param idRol id del rol por el que se ha filtrado
     * @return la lista de empleados que tienen ese rol y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSROL_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadoWithRol(@RequestParam Integer idRol) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + "get all employees with role id:{}", userLoggedIn, RequestMethod.GET, idRol);

        try {
            List<EmEmpleados> empleados = empleadosService.findEmpleadosWithIdRol(idRol);
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /////////////////////////////////////////// Empleados de manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene los empleados que son manager en activo y, opcionalmente, también los managers dados de baja
     * que aún tengan empleados asignados
     *
     * @param managersActive booleano que indica que solo devuelva los managers en activo si está a True o que devuelva
     *                       también los empleados dados de baja que aún tengan empleados asignados si está a false
     * @return devuelve una lista de empleados que son manager y tienen empleados a su cargo
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getAllManagers(@RequestParam Boolean managersActive)
            throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get all managers", userLoggedIn, RequestMethod.GET);

        try {
            List<EmpleadosDTO> managers = empleadosService.getAllManager(managersActive);
            return new ResponseEntity<>(managers, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener los empleados que se pueden asignar a un manager
     *
     * @param idCiaManager idCia del manager para el que se quiere buscar los empleados que se puede asignar
     * @return devuelve una lista de empleados
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENEREMPLEADOSASIGNABLESMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadoManagerSelectorDTO>> getEmployeesManagerCanAssign(@RequestParam Integer idCiaManager)
            throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees that manager with idCia={} can assign", userLoggedIn, RequestMethod.GET, idCiaManager);

        try {
            List<EmpleadoManagerSelectorDTO> empleadosList = empleadosService.getAllActiveEmpleadosCanBeAssigned2ThisManager(idCiaManager);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener el número de empleados asignados a cada manager
     *
     * @param idCiaManagers lista de los idCia de los empleados que se supone que son managers
     * @return devuelve una lista de enteros indicando el número de empleados asignados
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_GUARDARNUMEROEMPLEADOSMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getCountEmpleadosAssigned2Manager(@RequestBody List<Integer> idCiaManagers)
            throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get count empleados assigned to managers with idCia={}", userLoggedIn, RequestMethod.GET, idCiaManagers);

        try {
            List<Integer> haveManagerRoleList = empleadosService.getCountEmployeesAssigned2Managers(idCiaManagers);
            return new ResponseEntity<>(haveManagerRoleList, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    /**
     * GET/empleadosDeManager
     *
     * @param idManager Array con los manager seleccionados para obtener sus empleados
     * @return Empleados de los managers
     */
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_GUARDARARRAYMANAGERSEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<List<EmEmpleados>>> getAllEmpleadosPorManager(@RequestBody List<Integer> idManager) {
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        try {
            if (userLogin == null) {
                httpStatus = HttpStatus.UNAUTHORIZED;
                return new ResponseEntity<>(httpStatus);
            }
            List<List<EmEmpleados>> empleados = empleadosService.getAllEmpleadoPorManager(idManager);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(empleados, httpStatus);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * Método que devuelve una lista de empleados según el idCiaManager
     *
     * @param idCiaManager idCia del manager
     * @return devuelve una lista de empleados con el mismo idCiaManager
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmployeesByIdCiaManager(@RequestParam Integer idCiaManager)
            throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees that manager with idCia={}", userLoggedIn, RequestMethod.GET, idCiaManager);

        try {
            List<EmEmpleados> empleadosList = empleadosService.getEmployeeByIdCiaManager(idCiaManager);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * @param idManagersList una lista con los id de los managers
     * @return devuelve una lista de empleados de los managers en la lista
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENEREMPLEADOSLISTAMANAGERS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmployeesByManagerList(@RequestParam List<Integer> idManagersList) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees that managers with idCia´s={}", userLoggedIn, RequestMethod.GET, idManagersList);

        try {
            List<EmEmpleados> empleadosList = empleadosService.getEmployeesByManagers(idManagersList);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * @param idRTList una lista con los id de los responsable técnicos
     * @return devuelve una lista de empleados de los managers en la lista
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmployeesByRTList(@RequestParam List<Integer> idRTList) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees that RT with idCia´s={}", userLoggedIn, RequestMethod.GET, idRTList);

        try {
            List<EmEmpleados> empleadosList = empleadosService.getEmployeesByRTList(idRTList);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para saber si el usuario tiene el rol de MANAGER
     *
     * @return un empleado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_COMPROBAREMPLEADOESMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getManagerUser() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info("[{}] {} - Manager User", userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(empleadosService.getManagerUser(), HttpStatus.OK);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * POST/empleadosdeManager/exportarInforme
     *
     * @param idsEmpleadosManager empleados de manager
     * @return excel con los datos de los empleados que queremos en función de los managers
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */

    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_EXPORTARINFORMESEGUNMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@ResponseBody
    public ModelAndView getEmpleadosIdDeManagerExcelView(@RequestBody List<Integer> idsEmpleadosManager,
                                                         HttpServletResponse response) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        ModelAndView modelAndView = new ModelAndView();

        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + " export employees to excel. Managers list: {}",
                userLogin, RequestMethod.POST, idsEmpleadosManager);

        try {
            modelAndView = empleadosService.getEmpleadosIdDeManagerExcelView(idsEmpleadosManager, response);
            modelAndView.setStatus(httpStatus);
            return modelAndView;
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            modelAndView.setStatus(httpStatus);
            return modelAndView;
        } catch (Exception e) {
            e.printStackTrace();
            modelAndView.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
            return modelAndView;

        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }

    }

    ///////////////////////////////////////////////////Responsables////////////////////////////////////////////////////

    /**
     * GET : obtiene una lista con los RTs de los proyectos a los que tiene acceso el usuario
     *
     * @return devuelve una lista con todos los RTs
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTART_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getRts() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(empleadosService.getRts());
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET : obtiene una lista con los RCs de los proyectos a los que tiene acceso el usuario
     *
     * @return devuelve una lista con todos los RCs
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getRcs() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            return ResponseEntity.ok().body(empleadosService.getRcs());
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    ///////////////////////////////////////////////////Selectores////////////////////////////////////////////////////

    /**
     * Método para obtener una lista de empleados asignados a los proyectos de los que se es validador
     *
     * @param idCiaValidador Id Cia del empleado validador
     * @return lista de empleados y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAVALIDADORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getEmpleadosByIdCiaValidador(@RequestParam Integer idCiaValidador) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees by idCiaValidador:{}", userLoggedIn, RequestMethod.GET, idCiaValidador);

        try {
            List<EmpleadosDTO> empleadosList = empleadosService.findEmpleadosByIdCiaValidador(idCiaValidador);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método para obtener una lista de empleados asignados a los proyectos de los que se es responsable comercial
     *
     * @param idCiaRC Id Cia del empleado RC
     * @return lista de empleados y el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAASIGNADOSRC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getEmpleadosByIdCiaRC(@RequestParam Integer idCiaRC) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        log.info(LOG_INFO + " get employees by idCiaRC:{}", userLoggedIn, RequestMethod.GET, idCiaRC);

        try {
            List<EmpleadosDTO> empleadosList = empleadosService.findEmpleadosByIdCiaRC(idCiaRC);
            return new ResponseEntity<>(empleadosList, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
}
