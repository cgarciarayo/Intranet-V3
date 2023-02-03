package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.EmpleadosLoginDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.IAuthenticationFacade;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;


/**
 * REST controller for managing EmEmpleados.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class EmpleadosController {

    private IAuthenticationFacade principal;
    private static final String EMPLOYEES = "EmEmpleados";


    private final EmpleadosService empleadosService;

    @Autowired
    public EmpleadosController(EmpleadosService empleadosService, IAuthenticationFacade principal) {
        this.empleadosService = empleadosService;
        this.principal = principal;
    }

    ////////////////////////////////////////////////// Login \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene el empleado conectado
     *
     * @return devuelve el empleado conectado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERCONECTADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmpleadosLoginDTO> getLoggedInEmployee() throws IntranetException {
        EmpleadosLoginDTO empleadoDTO = null;
        try {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(principal.getLoggedIdCia());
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
            throw new IntranetException(EmEmpleados.class);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEES, userLoggedIn, RequestMethod.GET, active, originView);

            List<EmEmpleados> empleados = empleadosService.getAllEmployees(active, originView);
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }

    }

    /**
     * Método get para el selector de proyectos
     *
     * @param userTextFilter
     * @param activos
     * @param originView
     * @param page
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = "/empleados/getSelectorEmpleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmpleadoManagerSelectorDTO>> getEmpleados(Pageable page,
                                                                         @RequestParam(value = "userTextFilter", required = false, defaultValue = "") String userTextFilter,
                                                                         @RequestParam Boolean activos,
                                                                         @RequestParam(required = false) String originView,
                                                                         @RequestParam(required = false) Integer idCiaEmpleado) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info("[{}] - Getting all employees to set information into employee selector", userLoggedIn);

            Page<EmpleadoManagerSelectorDTO> empleados = empleadosService.getEmpleados(activos, originView, page, userTextFilter, idCiaEmpleado);
            return ResponseEntity.ok().body(empleados);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            List<String> listRoles = SecurityUtils.getCurrentUser().getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList());
            if (listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_DIRECTOR") && !listRoles.contains("ROLE_ADMIN")
                    && !listRoles.contains("ROLE_JEFE_PROYECTO") && !listRoles.contains("ROLE_MANAGER") && !listRoles.contains("ROLE_RESP_COMERCIAL")
                    && userUidCia != idCia.intValue()) {
                log.error(LogConstants.LOG_ERROR_ACCESOSINPRIVILEGIO,
                        EmpleadosController.class.getSimpleName());
                throw new IntranetException("Un usuario sin privilegios no puede acceder a la informacion de otro empleado " + ErroresEnum.UNAUTHORIZED);
            }
            log.info(LogConstants.LOG_GET_EMPLOYEEWITHPOSITIONIDCIA, userLoggedIn, RequestMethod.GET, userUidCia);

            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCia);
            return new ResponseEntity<>(empleado, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            String nuevoEmpleado = empleado.getNombre() + ' ' + empleado.getPrimerApellido();
            log.info(LogConstants.LOG_NEW_EMPLOYEE, userLoggedIn, RequestMethod.POST, nuevoEmpleado);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            EmEmpleados result = empleadosService.newEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(EmEmpleados.class.getName(),
                            result.getIdCiaEmpleado().toString())).body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * Método para dar de alta un nuevo empleado
     *
     * @param id idCia del empleado
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @DeleteMapping(value = ApiConstants.EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaEmpleado(@PathVariable Integer id) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            empleadosService.bajaEmpleado(id, userUidCia, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(EmEmpleados.class.getName(),
                    StringUtils.EMPTY)).build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_EMPLOYEE, userLoggedIn, RequestMethod.POST, empleado.getIdCiaEmpleado());

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            EmEmpleados result = empleadosService.updateEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(EmEmpleados.class.getName(), result.getIdCiaEmpleado().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_EMPLOYEE, userLoggedIn, RequestMethod.POST, idCiaEmpleado);

            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
            EmEmpleados result = empleadosService.updateIdCiaManagerEmployee(idCiaEmpleado, idCiaManager, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert
                            (EmEmpleados.class.getName(), result.getIdCiaEmpleado().toString())).body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESWITHPOSITIONID, userLoggedIn, RequestMethod.GET, idPuesto);
            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuesto(idPuesto);
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESWITHPOSITIONID, userLoggedIn, RequestMethod.GET);

            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuestoTamSdm();
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESWITHROLID, userLoggedIn, RequestMethod.GET, idRol);

            List<EmEmpleados> empleados = empleadosService.findEmpleadosWithIdRol(idRol);
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getAllManagers(@RequestParam Boolean managersActive)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALLMANAGERS, userLoggedIn, RequestMethod.GET);

            List<EmpleadosDTO> managers = empleadosService.getAllManager(managersActive);
            return new ResponseEntity<>(managers, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_NUMEMPLOYEESASIGNEDTOMANAGER, userLoggedIn, RequestMethod.GET, idCiaManagers);

            List<Integer> haveManagerRoleList = empleadosService.getCountEmployeesAssigned2Managers(idCiaManagers);
            return new ResponseEntity<>(haveManagerRoleList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSIDCIAMANAGER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmployeesByIdCiaManager(@RequestParam Integer idCiaManager)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EMPLOYEESBYMANAGER, userLoggedIn, RequestMethod.GET, idCiaManager);

            List<EmEmpleados> empleadosList = empleadosService.getEmployeeByIdCiaManager(idCiaManager);
            return new ResponseEntity<>(empleadosList, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * @param idRTList una lista con los id de los responsable técnicos
     * @return devuelve una lista de empleados de los managers en la lista
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAEMPLEADOSRT_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmployeesByRTList(@RequestParam List<Integer> idRTList) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_EMPLOYEESBYRT, userLoggedIn, RequestMethod.GET, idRTList);

            List<EmEmpleados> empleadosList = empleadosService.getEmployeesByRTList(idRTList);
            return new ResponseEntity<>(empleadosList, HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_MANAGER_USER, userLoggedIn, RequestMethod.GET);
            return new ResponseEntity<>(empleadosService.getManagerUser(), HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(EmEmpleados.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    public ResponseEntity<List<List<EmEmpleados>>> getAllEmpleadosPorManager(@RequestBody List<Integer> idManager) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            List<List<EmEmpleados>> empleados = empleadosService.getAllEmpleadoPorManager(idManager);
            return ResponseEntity.ok().body(empleados);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    public ModelAndView getEmpleadosIdDeManagerExcelView(@RequestBody List<Integer> idsEmpleadosManager,
                                                         HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_EXPORT_EMPLOYEESTOEXCEL, userLoggedIn, RequestMethod.POST, idsEmpleadosManager);

            ModelAndView modelAndView = empleadosService.getEmpleadosIdDeManagerExcelView(idsEmpleadosManager, response);
            modelAndView.setStatus(HttpStatus.OK);
            return modelAndView;
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    public ResponseEntity<List<EmEmpleados>> getRts() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            return ResponseEntity.ok().body(empleadosService.getRts());
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * GET : obtiene una lista con los RCs de los proyectos a los que tiene acceso el usuario
     *
     * @return devuelve una lista con todos los RCs
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getRcs() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            return ResponseEntity.ok().body(empleadosService.getRcs());
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }

    /**
     * GET : devuelve los dias a pagar a un empleado que ha sido dado de baja
     *
     * @return devuelve un numero que representa los dias a pagar
     */
    @GetMapping(value = ApiConstants.DIASAPAGAREMPLEADOBAJA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> diasAPagarEmpleadoBaja(@RequestParam Integer idEmpleado) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            return ResponseEntity.ok(empleadosService.calculaDiasAPagarAEmpleadoDadoDeBaja(idEmpleado));
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }
}
