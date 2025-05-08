package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.dto.EmpleadosLoginDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing EmEmpleados.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class EmpleadosController {

    private final EmpleadosService empleadosService;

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
    public ResponseEntity<EmpleadosLoginDTO> getLoggedInEmployee() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            EmEmpleados empleado = empleadosService.obtenerEmpleadoAutenticado();
            log.info(LogConstants.LOG_EMPLEADOCONECTADO,userLoggedIn,RequestMethod.GET);
            EmpleadosLoginDTO empleadoDTO = new EmpleadosLoginDTO(empleado.getIdCiaEmpleado(), empleado.getNombre(),
                    empleado.getPrimerApellido(), empleado.getSegundoApellido(), empleado.getEmail(),
                    empleado.getRoles(), empleado.getOficina(), empleado.getPuesto(), empleado.getDiasVacacionesPasado(),
                    empleado.getDiasVacacionesPresente(), empleado.getDiasVacacionesTotal(), empleado.getDiasSobreesfuerzo(),
                    empleado.isVacacionesPasadoNoCaducan());
            return Optional.of(empleadoDTO)
                    .map(result -> new ResponseEntity<>(
                            result,
                            HttpStatus.OK))
                    .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //////////////////////////////////////////////// Empleados \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método que obtiene la lista de empleados activos o no activos dependiendo se la vista*
     * (*) En caso de que la llamada se haga desde una vista diferente al panel de "mantenimiento de empleados",
     * los datos que se mandan de un empleado son: idCia, nombre, apellidos e email
     *
     * @return devuelve una lista de empleados según las condiciones de la petición
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @GetMapping(value = ApiConstants.EMPLEADOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> getEmpleados(Pageable pageable, @RequestParam(required = false, defaultValue = "")
    String userTextFilter, Boolean activos,@RequestParam Integer userLogged) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return new ResponseEntity<>(empleadosService.getEmpleados(pageable, activos, userTextFilter), HttpStatus.OK);
    }

    @GetMapping(value = "/empleados/findEmployeesPlMngDir",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmEmpleados>> findEmployeesPlMngDir(Pageable pageable, @RequestParam(required = false, defaultValue = "")
    String userTextFilter, Boolean activos,@RequestParam Integer userLogged) throws IntranetException{
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        return new ResponseEntity<>(empleadosService.findEmployeesPlMngDir(pageable, activos, userTextFilter), HttpStatus.OK);
    }

    /**
     * Método get para el selector de proyectos
     *
     * @param userTextFilter userTextFilter
     * @param activos        activos
     * @param originView     originView
     * @param page           page
     * @return Page<EmpleadoManagerSelectorDTO>
     * @throws IntranetException IntranetException
     */
    @GetMapping(value = "/empleados/getSelectorEmpleados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmpleadoManagerSelectorDTO>> getEmpleadosSelector(Pageable page,
                                                                                 @RequestParam(required = false, defaultValue = "") String userTextFilter,
                                                                                 @RequestParam Boolean activos,
                                                                                 @RequestParam(required = false) String originView,
                                                                                 @RequestParam(required = false) Integer idCiaEmpleado,
                                                                                 @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESELECTOR, userLoggedIn,RequestMethod.GET);
            Page<EmpleadoManagerSelectorDTO> empleados = empleadosService.getEmpleados(activos, originView, page, userTextFilter, idCiaEmpleado);
            return ResponseEntity.ok().body(empleados);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENEREMPLEADOIDCIA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> getEmpleadosByIdCia(@RequestParam Integer idCia, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EMPLOYEEWITHPOSITIONIDCIA,userLoggedIn, RequestMethod.GET, idCia);
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCia);
            return new ResponseEntity<>(empleado, HttpStatus.OK);
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<EmEmpleados> newEmployee(@RequestBody EmEmpleados empleado, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            String nuevoEmpleado = empleado.getNombre() + ' ' + empleado.getPrimerApellido();
            log.info(LogConstants.LOG_NEW_EMPLOYEE, userLoggedIn, RequestMethod.POST, nuevoEmpleado);

            EmEmpleados result = empleadosService.newEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.ok().body(result);
        }catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

//    /**
//     * Método para dar de alta un nuevo empleado
//     *
//     * @param id idCia del empleado
//     * @return devuelve el resultado de la operación
//     * @throws IntranetException salta una excepción cuando el usuario no está conectado
//     *                           o su sesión ha caducado
//     */
//    @DeleteMapping(value = ApiConstants.EMPLEADOSCONTROLLER_BAJAEMPLEADO_PATH,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Void> bajaEmpleado(@PathVariable Integer id) throws IntranetException {
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//
//        try {
//            Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
//            log.info(LogConstants.LOG_UNSUBSCRIBE_EMPLOYEE,userLoggedIn,RequestMethod.DELETE,id);
//            empleadosService.bajaEmpleado(id, userUidCia, userLoggedIn);
//            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(EmEmpleados.class.getName(),
//                    StringUtils.EMPTY)).build();
//        } catch (IntranetException e) {
//            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
//            throw e;
//        }
//    }
    /**
     * Método que devuelve un booleano si el email pasado por parametro ya existe
     *
     * @param email String del email en cuestion
     * @return devuelve un booleano si existe (true) o no (false)
     */
    @GetMapping(value = "/empleados/buscarEmail", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> existsByEmail(@RequestParam String email){
        return new ResponseEntity<>(empleadosService.existsByEmail(email), HttpStatus.OK);
    };

    /**
     * Método para actualizar los datos de un empleado
     *
     * @param empleado Objeto con los datos a actualizar
     * @return devuelve el resultado de la operación
     * @throws IntranetException salta una excepción cuando el usuario no está conectado
     *                           o su sesión ha caducado
     */
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> updateEmployee(@RequestBody EmEmpleados empleado,@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_EMPLOYEE, userLoggedIn, RequestMethod.POST, empleado.getIdCiaEmpleado());

            EmEmpleados result = empleadosService.updateEmployee(empleado, userUidCia, userLoggedIn);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(EmEmpleados.class.getName(), result.getIdCiaEmpleado().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_ACTUALIZAREMPLEADOMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmEmpleados> updateIdCiaManagerEmployee(@RequestParam Integer idCiaEmpleado, @RequestParam Integer idCiaManager, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_EMPLOYEE, userLoggedIn, RequestMethod.POST, idCiaEmpleado);

            EmEmpleados result = empleadosService.updateIdCiaManagerEmployee(idCiaEmpleado, idCiaManager, userUidCia, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert
                    (EmEmpleados.class.getName(), result.getIdCiaEmpleado().toString())).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByPuesto(@RequestParam Integer idPuesto, @RequestParam Integer userLogged)
            throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESWITHPOSITIONID, userLoggedIn, RequestMethod.GET, idPuesto);
            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuesto(idPuesto);
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<EmEmpleados>> getEmpleadosByPuestoTamSdm(@RequestParam Integer userLogged)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESWITHPOSITIONID, userLoggedIn, RequestMethod.GET," 15 & 21");

            List<EmEmpleados> empleados = empleadosService.findEmpleadoByIdPuestoTamSdm();
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<EmEmpleados>> getEmpleadoWithRol(@RequestParam Integer idRol, @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLEMPLOYEESWITHROLID, userLoggedIn, RequestMethod.GET, idRol);
            List<EmEmpleados> empleados = empleadosService.findEmpleadosWithIdRol(idRol);
            return new ResponseEntity<>(empleados, HttpStatus.OK);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTAMANAGERS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmpleadosDTO>> getAllManagers(@RequestParam Boolean managersActive, @RequestParam Integer userLogged)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_ALLMANAGERS, userLoggedIn, RequestMethod.GET);

            List<EmpleadosDTO> managers = empleadosService.getAllManager(managersActive);
            return new ResponseEntity<>(managers, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<Integer>> getCountEmpleadosAssigned2Manager(@RequestBody List<Integer> idCiaManagers, @RequestParam Integer userLogged)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_NUMEMPLOYEESASIGNEDTOMANAGER, userLoggedIn, RequestMethod.GET, idCiaManagers);

            List<Integer> haveManagerRoleList = empleadosService.getCountEmployeesAssigned2Managers(idCiaManagers);
            return new ResponseEntity<>(haveManagerRoleList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<EmEmpleados>> getEmployeesByRTList(@RequestParam List<Integer> idRTList, @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EMPLOYEESBYRT, userLoggedIn, RequestMethod.GET, idRTList);

            List<EmEmpleados> empleadosList = empleadosService.getEmployeesByRTList(idRTList);
            return new ResponseEntity<>(empleadosList, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<List<EmEmpleados>>> getAllEmpleadosPorManager(@RequestBody List<Integer> idManager, @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_EMPLOYEESBYMANAGER,userLoggedIn,RequestMethod.POST,idManager);
            List<List<EmEmpleados>> empleados = empleadosService.getAllEmpleadoPorManager(idManager);
            return ResponseEntity.ok().body(empleados);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
                                                         HttpServletResponse response, @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_EXPORT_EMPLOYEESTOEXCEL, userLoggedIn, RequestMethod.POST, idsEmpleadosManager);

            ModelAndView modelAndView = empleadosService.getEmpleadosIdDeManagerExcelView(idsEmpleadosManager, response);
            modelAndView.setStatus(HttpStatus.OK);
            return modelAndView;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<List<EmEmpleados>> getRts(@RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_RTS_BYEMPLOYEE,userLoggedIn,RequestMethod.GET,userUidCia);
            return ResponseEntity.ok().body(empleadosService.getRts());
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET : obtiene una lista con los RCs de los proyectos a los que tiene acceso el usuario
     *
     * @return devuelve una lista con todos los RCs
     */
    @GetMapping(value = ApiConstants.EMPLEADOSCONTROLLER_OBTENERLISTARC_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getRcs(@RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_RCS_BYEMPLOYEE,userLoggedIn,RequestMethod.GET,userUidCia);
            return ResponseEntity.ok().body(empleadosService.getRcs());
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET : devuelve los dias a pagar a un empleado que ha sido dado de baja
     *
     * @return devuelve un numero que representa los dias a pagar
     */
    @GetMapping(value = ApiConstants.DIASAPAGAREMPLEADOBAJA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<int[]> diasAPagarEmpleadoBaja(@RequestParam Integer idEmpleado, java.sql.Date fechaBajaCia, @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_DIASAPAGAR_EMPLOYEEBAJAR,userLoggedIn,RequestMethod.GET,idEmpleado);
            return ResponseEntity.ok(empleadosService.calculaDiasAPagarAEmpleadoDadoDeBaja(idEmpleado,fechaBajaCia));
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.EMPLEADOSCONTROLLER_ACTIVAREMPLEADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public EmEmpleados active(@RequestBody EmEmpleados empleado, @RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_EMPLOYEE, userLoggedIn, RequestMethod.POST, empleado.getIdEmpleado());

            empleadosService.activarEmpleado(empleado.getIdCiaEmpleado());
            return empleado;
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
