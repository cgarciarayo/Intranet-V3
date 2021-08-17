package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.dto.vacaciones.SolicitudesVacacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.net.URI;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing VC_SOLICITUDES_VACACIONES.
 */
@RestController
@RequestMapping("/api")
public class VacacionesController {
    private static final Logger log = FsLogManager.getLogger(VacacionesController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String ENTITY_NAME = "VC_SOLICITUDES_VACACIONES";
    private static final String URI_BASE = "/vacaciones/";


    @Autowired
    private VacacionesService vacacionesService;

    @Autowired
    private EmpleadosService empleadosService;

    @Autowired
    private EquiposTrabajoService equiposTrabajoService;

    @Autowired
    private CalendarioService calendarioService;

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////SOLICITUDES/////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     * GET  /vacaciones/calendario
     * Devuelve el calendario correspondiente al usuario logueado
     * @return
     *  - ResponseEntity con status 201 (Created) y body con CalendarioDTO,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el CalendarioDTO
     */
    @GetMapping(value = "/vacaciones/calendario",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CaCalendarios>> getVacationCalendar(){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();

        try{
            log.info("[{}] {} - Get vacation calendar", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<CaCalendarios> result = calendarioService.getCalendarByIdOfficeAndYear(userIdOffice, LocalDate.now().getYear());

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * GET  /vacaciones/solicitud
     * Devuelve lista de SolicitudesVacacionesDTO correspondiente al usuario logueado. Cada DTO consta de una solicitud
     * de vacaciones y una lista de Project Leaders que todavia no han validado dicha solicitud.
     * @return
     *  - ResponseEntity con status 201 (Created) y body con List<SolicitudesVacacionesDTO>,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver la lista
     */
    @GetMapping(value = "/vacaciones/solicitud",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SolicitudesVacacionesDTO>> getVacationRequests() {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try{
            log.info("[{}] {} - Get vacation Requests", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<SolicitudesVacacionesDTO> result = vacacionesService.getUserVacationRequests(userUidCia);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * POST  /vacaciones/solicitud
     * Guarda las solicitudes de la lista de solicitudes de vacaciones
     * @return
     *  - ResponseEntity con status 201 (Created) Si se pudieron crear las solicitudes y guardarlas,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error) si no se pudieron crear las solicitudes
     */
    @PostMapping(value = "/vacaciones/solicitud",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VcSolicitudesVacaciones>> createVacationRequests(@RequestBody List<VcSolicitudesVacaciones> solicitudesVacaciones) {
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try{
            log.info("[{}] {} - Create {} vacation requests",
                    userLogin, RequestMethod.POST, solicitudesVacaciones.size());

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<VcSolicitudesVacaciones> result = vacacionesService.saveUserVacationRequests(userUidCia, solicitudesVacaciones);

            return ResponseEntity.created(new URI(URI_BASE + result.size()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            String.valueOf(result.size())))
                    .body(null);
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT  /vacaciones/solicitudes/{idSolicitudVacaciones}
     * Cancela una solicitud de vacaciones dada por su id. Devolviendole los dias consumidos al usuario correspondiente
     * a la solicitud
     * @return
     *  - ResponseEntity con status 201 (Created) ,
     * 	- ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * 	- ResponseEntity con status 500 (Internal Server Error)
     */
    @PutMapping(value = "/vacaciones/solicitud/{idSolicitudVacaciones}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<VcSolicitudesVacaciones> cancelVacationRequest(@PathVariable Integer idSolicitudVacaciones){
        HttpStatus httpStatus= HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        try{
            log.info("[{}] {} - Canceling vacation request with id: {}",
                    userLogin,
                    RequestMethod.PUT,
                    idSolicitudVacaciones);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            VcSolicitudesVacaciones deletedVacationRequest = vacacionesService.cancelVacationRequest(idSolicitudVacaciones, userUidCia);

            return ResponseEntity.created(new URI(URI_BASE + deletedVacationRequest.getIdSolicitudVacaciones()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            String.valueOf(deletedVacationRequest.getIdSolicitudVacaciones())))
                    .body(null);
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////CONSULTA////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     *
     * @param periodo Rango de fecha el cual el usuario desea consultar
     * @param idsCiaEmpleados Empleado o lista de empleado que se desea que consultar
     * @param idsCiaManagers Contiene el id del manager en caso de que se desee consutlar por manager
     * @param estadoDevacacionesAbreviado Estado en que se encuentran las vacaciones que se desean consultar  ejemplo: aprovado, pendiente etc
     * @return vacanciones consultadas
     */
    @GetMapping(value = "/consulta/getPeticionesVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesString(@RequestParam String periodo,
                                                                @RequestParam List<Integer> idsCiaEmpleados,
                                                                @RequestParam List<Integer> idsCiaManagers,
                                                                @RequestParam char estadoDevacacionesAbreviado) {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);
        log.info("Requiest  getPeticionesVacaciones (administrator), by user {}", userLoggedIn);
        try{
            List<Long> idsEstados = vacacionesService.getIdsEstadosDeVacaciones(estadoDevacacionesAbreviado); /* recuperamos los codigos de estado para la contulta */

            if(!idsCiaEmpleados.isEmpty()){  //Si la consulta en en funcion de los empleados
                log.info("Requiest vacations by employees findPeticionesByDateAndByEmployees, by user {}", userLoggedIn);
                peticiones.addAll(vacacionesService.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados,userLoggedIn));

            } else if(!idsCiaManagers.isEmpty()){ //Si se ha seleccionado uno o varios manager  en el filtro

                log.info("Requiest vacations by Mananger findIdsCiaEmpleadoManagerByIdCiaManager, by user {}", userLoggedIn);
                List<Integer> idsCiaEmpleadosaConsultar;
                //Carga empleados de manager a consultar
                idsCiaEmpleadosaConsultar= empleadosService.findIdsCiaEmpleadoManagerByIdCiaManager(idsCiaManagers);

                if(!idsCiaEmpleadosaConsultar.isEmpty()) { //Si los manager tienen empleados asociados
                    log.info("Requiest vacations by Mananger findIdsCiaEmpleadoManagerByIdCiaManager only in case " +
                            "if has ids Cia of Employees, by user {}", userLoggedIn);

                    peticiones.addAll(vacacionesService.findPeticionesByDateAndByEmployees
                            (idsCiaEmpleadosaConsultar, fechaInicio, fechaFin, idsEstados,userLoggedIn)); //Carga las peticiones de los empleados cargados anteriormente
                }
            }
            else{ //En el caso de no seleccionar ningún filtro, carga los datos de todos los empleados
                peticiones.addAll(vacacionesService.findAllPeticionesOfAllEmployeesByDate(fechaInicio, fechaFin, idsEstados,userLoggedIn));
            }

            if (!peticiones.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(vacacionesService.serializaPeticionVacaciones(peticiones, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
            }

        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally{
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
        return null;
    }




    /**
     *
     * @param periodo Rango de fechas que se desea consultar
     * @param idsCiaEmpleados identificador interno de los empleados
     * @param idsProyectos id proyectos si la consulta fue hecha por proyecto
     * @param estadoDevacacionesAbreviado estados devacaciones ej: rechazado, pendiente...
     * @return mapa serializado con el resultado
     * @throws IntranetException
     */
    @GetMapping(value = "/consulta/getPeticionesVacacionesPL",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesPLString(@RequestParam String periodo,
                                                                  @RequestParam List<Integer> idsCiaEmpleados,
                                                                  @RequestParam List<Integer> idsProyectos,
                                                                  @RequestParam char estadoDevacacionesAbreviado)
            throws IntranetException {

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        Integer userLoggedInCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedName = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN)
                &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.JEFE_PROYECTO))
                &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.VALIDADOR)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String[] fechas = periodo.split(" ");

        if (null == fechas[0] || null == fechas[1])
            return null;
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        List<Long> idsEstados = vacacionesService.getIdsEstadosDeVacaciones(estadoDevacacionesAbreviado);
        /**
         * Acontinuacion se evaluaran las tres casuisticas existentes 1) cuando se realiza una consulta por
         * id empleado 2) Cuando se realiza una consutla por proyecto 3) cuando se realiza
         * una consulta sin proyecto y sin emplados
         */
        /*
        NOTA IMPORTANTE: SI EN FRONT EL USUARIO NO ELIGE NI PROYECTO NI EMPLEADOS SE DEBEN ENVIAR TODOS LOS EMPLADOS
        DESDE FRONT DE LOS QUE SE ES PROJECT LIDER
         */
        //TODO: Cuando el usuario eliga un rango de fechas en el front se deben mostrar unicamente los emeplados
        // activos en ese rango
        try {
            if (!idsCiaEmpleados.isEmpty()) {
                log.info("Requiest vacations by employees findPeticionesByDateAndByEmployees, by user {}", userLoggedInCia);
                peticiones.addAll(vacacionesService.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados, userLoggedName));

            } else if (!idsProyectos.isEmpty()) {
                log.info("Requiest vacations by employees findPeticionesByDateAndByEmployees, by user {}", userLoggedInCia);
                peticiones.addAll(vacacionesService.findPeticionesByProjectID(fechaInicio, fechaFin, idsProyectos, idsEstados, userLoggedName));
            }
            // todos los proyectos de los que soy PL
            List<PrEquiposTrabajo> pe = equiposTrabajoService.findByIds(idsProyectos, SecurityUtils.getCurrentUserLogin());


            if (!peticiones.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(vacacionesService.serializaPeticionVacacionesPL(peticiones,
                        pe, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
            }
        }catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedName, httpStatus);
        }

        return null;
    }
    /**
     * *********** DIAS DE VACACIONES DE EMPLEADOS DEL MANANGER **********
     * @param periodo RANGO DE FECHAS QUE SE DESEA CONSULTAR
     * @param idsCiaEmpleados Lista de empleados del manager que se desea consultar (solo si ha seleccionado uno o algono)
     * @return retorna un objeto json con los dias de vacaciones
     */
    @GetMapping(value = "/consulta/getDiasVacacionesManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getDiasVacacionesManager(@RequestParam String periodo, @RequestParam List<Integer> idsCiaEmpleados){

        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.MANAGER))) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        log.info("Requiest  getDiasVacacionesManager, by user {}", userLoggedIn);
        String[] fechas = periodo.split(" ");

        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);

        if (null == fechaInicio || null == fechaFin)
            return null;

        List<EmEmpleados> empleadosDeManager;
        try {
            /*
        NOTA IMPORTANTE: SI EN FRONT EL USUARIO NO ELIGE EMPLEADOS SE DEBEN ENVIAR TODOS LOS EMPLADOS
        DESDE FRONT DE LOS QUE SE ES PROJECT MANANGER
         */
            if (idsCiaEmpleados == null || idsCiaEmpleados.isEmpty()) {
                List<Integer> idsCiaMangerList = new ArrayList<>();
                idsCiaMangerList.add(SecurityUtils.getCurrentUserUidCia());
                log.info("Requiest  getAllActiveEmployeesOnDateRangeByManager, by user {}", userLoggedIn);
                empleadosDeManager = empleadosService.getAllActiveEmployeesOnDateRangeByManager
                        (Date.valueOf(fechas[0]), Date.valueOf(fechas[1]), idsCiaMangerList);
            } else {
                log.info("Requiest  getAllActiveEmployeesOnDateRangeByIdCIa with a list of idCia, by user {}", userLoggedIn);
                empleadosDeManager = empleadosService.getAllActiveEmployeesOnDateRangeByIdCIa
                        (idsCiaEmpleados, fechaInicio, fechaFin);
            }


            if (!empleadosDeManager.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(vacacionesService.serializaDiasVacacionesManager
                        (empleadosDeManager)), HttpStatus.OK);
            }
        }catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;

            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            return new ResponseEntity<>(httpStatus);

        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
        return null;
    }

    /**
     *
     * @param periodo Rango en de fechas que se desea consultar
     * @param idsCiaEmpleados ids de los empleados de los que se es Project Manager
     * @param estadoAbrev  filtro de estado de vacaciones
     * @return devuelve un json con los resultados
     * @throws IntranetException execpcion en caso que la fecha llegue null
     */
    @GetMapping(value = "/consulta/getPeticionesVacacionesManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPeticionesVacacionesManagerString(@RequestParam String periodo,
                                                                       @RequestParam List<Integer> idsCiaEmpleados,
                                                                       @RequestParam char estadoAbrev)  throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();
        String userLoggedInName = SecurityUtils.getCurrentUserLogin();
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&
                !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.MANAGER)) ) {
            log.info("El usuario no esta logeado o no tiene permisos de admin o manager");
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        /*
        NOTA IMPORTANTE: SI EN FRONT EL USUARIO  NO ELIJE EMPLEADOS SE DEBEN ENVIAR TODOS LOS EMPLADOS
        DESDE FRONT DE LOS QUE SE ES MANAGER
         */

        log.info("peticion a getPeticionesVacacionesManager, por el usuario con cia {}  y nombre {} ",
                userLoggedIn,userLoggedInName);
        String[] fechas = periodo.split(" ");

        if (null == fechas[0] || null == fechas[1])
            return null;
        try {
            if (idsCiaEmpleados == null || idsCiaEmpleados.isEmpty()) {
                List<Integer> idsCiaMangerList = new ArrayList<>();
                idsCiaMangerList.add(SecurityUtils.getCurrentUserUidCia());
                log.info("Requiest  getAllActiveEmployeesOnDateRangeByManager, by user {}", userLoggedIn);
                idsCiaEmpleados = empleadosService.findIdsCiaEmpleadoManagerByIdCiaManager
                        (idsCiaMangerList);
            }
            List<VcSolicitudesVacaciones> peticiones =
                    vacacionesService.getPeticionesVacacionesManager(periodo, idsCiaEmpleados, estadoAbrev);

            if (!peticiones.isEmpty()) {
                return new ResponseEntity<>(String.valueOf(vacacionesService.serializaPeticionVacacionesManager(peticiones,
                        Date.valueOf(fechas[0]), Date.valueOf(fechas[1]))), HttpStatus.OK);
            }
            }catch (IntranetException e) {
                httpStatus = HttpStatus.BAD_REQUEST;

                return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                        (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);

            } catch (Exception e) {
                httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

                return new ResponseEntity<>(httpStatus);

            } finally {
                log.info(FINALLY_RESPONSE, userLoggedInName, httpStatus);
            }
        return null;
    }
    /*funcion que devuelve excel*/

    //TODO: Controlar errores, agregar try catch, agregar logs en todas las funciones exportar a excel
    @GetMapping(value = "/consulta/getPeticionesVacacionesExcel",
            produces = MediaType.APPLICATION_JSON_VALUE)
   // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA + "," + AuthoritiesConstants.DIRECTOR + "')")
    public ModelAndView getPeticionesVacacionesExcel(HttpServletResponse response, @RequestParam String periodo,
                                                     @RequestParam List<Integer> idsEmpleados, @RequestParam List<Integer> idsEmpleadosManager,
                                                     @RequestParam char estadoAbrev) throws IntranetException {

        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.DIRECTOR))) {
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<VcSolicitudesVacaciones> peticiones = vacacionesService.getPeticionesVacaciones(periodo, idsEmpleados, idsEmpleadosManager, estadoAbrev);


        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
       //return new ModelAndView(peticionesVacacionesExcelView, mapa);
         return vacacionesService.RetornarModelAndView(periodo, peticiones,estadoAbrev);
    }


    @GetMapping(value = "/consulta/getPeticionesVacacionesPLExcel",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getPeticionesVacacionesPLExcel(HttpServletResponse response, @RequestParam String periodo,
                                                       @RequestParam List<Integer> idsEmpleados, @RequestParam List<Integer> idsProyectos,
                                                       @RequestParam char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();

        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.JEFE_PROYECTO)) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.VALIDADOR)) {
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<VcSolicitudesVacaciones> peticiones = vacacionesService.getPeticionesVacacionesPL(periodo, idsEmpleados, idsProyectos, estadoAbrev);


        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
        return vacacionesService.RetornarModelAndView(periodo, peticiones,estadoAbrev);

    }

    @RequestMapping(value = "/consulta/getPeticionesVacacionesManagerExcel",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.MANAGER+"')")
    public ModelAndView getPeticionesVacacionesManagerExcel(HttpServletResponse response, @RequestParam String periodo,
                                                            @RequestParam List<Integer> idsEmpleados,
                                                            @RequestParam char estadoAbrev) throws IntranetException {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado
        if ((!SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.ADMIN) &&  !SecurityUtils.isCurrentUserInRole(AuthoritiesConstants.MANAGER)) ) {
            log.info("El usuario no esta logeado o no tiene permisos de admin o manager");
            return null;
        }

        String[] fechas = periodo.split(" ");
        if (null == fechas[0] || null == fechas[1])
            return null;

        List<VcSolicitudesVacaciones> peticiones = vacacionesService.getPeticionesVacacionesManager(periodo, idsEmpleados, estadoAbrev);


        //TODO: Cambiar por el nuevo método del serviceImple de empleados
        List<EmEmpleados> empleados = vacacionesService.getEmpleadosManager(idsEmpleados, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]));


        response.setHeader("Content-Disposition", "attachment; filename=\"peticionesVacaciones" + fechas[0] + "-" + fechas[1] + ".xlsx\"");
        return vacacionesService.RetornarModelAndView(periodo, peticiones,estadoAbrev);
    }


    /************************** VALIDACION **************************/

    @GetMapping(value = "/vacaciones/validacionVacaciones",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VcSolicitudesVacaciones>> getValidateByPL() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - getValidateByPL", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            List<VcSolicitudesVacaciones> result = vacacionesService.getValidateByPL(SecurityUtils.getCurrentUserUidCia());

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(result);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    @GetMapping(value = "/vacaciones/validacionVacacionesManager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VcSolicitudesVacaciones>> getValidateByManager() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - getValidateByManager", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            //findIdsCiaEmpleadoManagerByIdCiaManager
            List<Integer> empleados = empleadosService.getEmpleadosByManager(SecurityUtils.getCurrentUserUidCia());

            List<VcSolicitudesVacaciones> result = vacacionesService.getValidateByManager(empleados);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(result);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    @GetMapping(value = "/vacaciones/validacionVacacionesRRHH",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, List<VcSolicitudesVacaciones>>> getValidateByRRHH() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - getValidateByRRHH", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }
            List<VcSolicitudesVacaciones> result = vacacionesService.getValidateByRRHH();


            List<VcSolicitudesVacaciones> listaEstado10 = new ArrayList<VcSolicitudesVacaciones>();
            List<VcSolicitudesVacaciones> listaEstado11 = new ArrayList<VcSolicitudesVacaciones>();
            List<VcSolicitudesVacaciones> listaEstado12 = new ArrayList<VcSolicitudesVacaciones>();
            List<VcSolicitudesVacaciones> listaEstado16 = new ArrayList<VcSolicitudesVacaciones>();
            List<VcSolicitudesVacaciones> listaEstado18 = new ArrayList<VcSolicitudesVacaciones>();

            for (VcSolicitudesVacaciones vc : result) {
                if (vc!=null && vc.getIdEstadoVacaciones()!=null){
                    Integer estado = vc.getIdEstadoVacaciones();

                    switch (estado){
                        case 10:
                            listaEstado10.add(vc);
                            break;
                        case 11:
                            listaEstado11.add(vc);
                            break;
                        case 12:
                            listaEstado12.add(vc);
                            break;
                        case 16:
                            listaEstado16.add(vc);
                            break;
                        case 18:
                            listaEstado18.add(vc);
                            break;
                    }
                }
            }
            Map<Integer, List<VcSolicitudesVacaciones>> mapResult = new HashMap<Integer, List<VcSolicitudesVacaciones>>();
            mapResult.put(10,listaEstado10);
            mapResult.put(11,listaEstado11);
            mapResult.put(12,listaEstado12);
            mapResult.put(16,listaEstado16);
            mapResult.put(18,listaEstado18);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(mapResult);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    @PutMapping(value = "/vacaciones/validar/{idSolicitudVacaciones}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> setHollidaysValidated(@PathVariable Integer idSolicitudesVacaciones, @PathVariable Integer idProyecto) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - HollidaysToValidate", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            Integer idEstadoVacaciones = getEstadoValidado(idSolicitudesVacaciones, idProyecto);
            Boolean result = vacacionesService.setHollidaysValidated(idSolicitudesVacaciones, idEstadoVacaciones, SecurityUtils.getCurrentUserUidCia());

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(result);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    @PutMapping(value = "/vacaciones/rechazar/{idSolicitudVacaciones}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> setHollidaysRejected(@PathVariable Integer idSolicitudesVacaciones, @PathVariable String motivo) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - HollidaysToValidate", userLogin, RequestMethod.GET);

            /* Check current user */
            if (userLogin == null) {
                throw new IntranetException(ErroresEnum.FORBIDDEN);
            }

            Integer idEstadoVacaciones = getEstadoRechazado(idSolicitudesVacaciones);
            Boolean result = vacacionesService.setHollidaysRejected(idSolicitudesVacaciones, idEstadoVacaciones, SecurityUtils.getCurrentUserUidCia(), motivo);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME))
                    .body(result);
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
            log.info("[{}] Response {}", userLogin, httpStatus);
        }
    }

    private Integer getEstadoValidado(Integer idSolicitudesVacaciones, Integer idProyecto) {
        Integer nuevoEstado = EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones();

        VcSolicitudesVacaciones emSolicitudesVacaciones = vacacionesService.getSolicitudesVacaciones(idSolicitudesVacaciones);
        Integer anteriorEstado = emSolicitudesVacaciones.getIdEstadoVacaciones();

        if(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones().equals(anteriorEstado)) {
            //Comprobación que todos los PL han validado las vacaciones
            boolean todoValidado = vacacionesService.todoValidadoPL(idSolicitudesVacaciones, idProyecto);
            if(todoValidado)
                nuevoEstado = EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones();
        }
        else if(EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones().equals(anteriorEstado)) {
            nuevoEstado = EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones();
        }
        else if(EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones().equals(anteriorEstado)) {
            nuevoEstado = EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones();
        }
        else if(EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones().equals(anteriorEstado)) {
            nuevoEstado = EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones();
        }
        return nuevoEstado;
    }

    private Integer getEstadoRechazado(Integer idSolicitudesVacaciones) {
        Integer nuevoEstado;

        VcSolicitudesVacaciones emSolicitudesVacaciones = vacacionesService.getSolicitudesVacaciones(idSolicitudesVacaciones);
        Integer anteriorEstado = emSolicitudesVacaciones.getIdEstadoVacaciones();

        if(EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones().equals(anteriorEstado)) {
            nuevoEstado = EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones();
        }
        else if(EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones().equals(anteriorEstado)) {
            nuevoEstado = EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones();
        }
        //else if(EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones().equals(anteriorEstado) || EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones().equals(anteriorEstado)) {
        else {
            nuevoEstado = EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones();
        }

        return nuevoEstado;
    }

}
