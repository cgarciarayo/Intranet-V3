package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.*;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.sql.Date;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller for managing VC_SOLICITUDES_VACACIONES.
 */
@RestController
@RequestMapping(ApiConstants.VACACIONESCONTROLLER_PATH)
@Log4j2
public class VacacionesController {
	
	@Autowired
    private final VacacionesService vacacionesService;
	
	@Autowired
    private final CalendarioService calendarioService;
	
	@Autowired
    private final EmpleadosService empleadosService;

    
    public VacacionesController(VacacionesService vacacionesService, CalendarioService calendarioService,
                                EmpleadosService empleadosService) {
        this.vacacionesService = vacacionesService;
        this.calendarioService = calendarioService;
        this.empleadosService = empleadosService;
    }

    /**
     * GET /vacaciones/calendario
     * Devuelve el calendario correspondiente al usuario logueado
     *
     * @return - ResponseEntity con status 201 (Created) y body con CalendarioDTO,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el CalendarioDTO
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCALENDARIO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Pair<Date, String>>> getVacationCalendar(@Param("year") Integer year,
                                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                        @RequestParam Integer userLogged)
            throws IntranetException {

        String userLogin;
        Integer userIdOffice;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)) {
            throw new IntranetException("Acceso no autorizado");
        }
        if (idCiaEmpleado == -1) {
            userLogin = SecurityUtils.getCurrentUserLogin();
            EmEmpleados loggedEmpleado = empleadosService.findEmpleadoByIdCia(SecurityUtils.getCurrentUserUidCia());
            userIdOffice = loggedEmpleado.getIdOficina();
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLogin = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userIdOffice = empleado.getIdOficina();
        }

        try {
            log.info(LogConstants.LOG_GET_CALENDARIOVACACIONES, userLogin, RequestMethod.GET, year, idCiaEmpleado);

            // Obtenemos los registros de calendario y los datos de vacaciones
            List<CaCalendarios> calendario = calendarioService.getCalendarByIdOfficeAndYear(userIdOffice, year);
            CaCalendariosVacaciones datosVacaciones =
                    calendarioService.getVacationDataByIdOfficeAndYear(userIdOffice, year);
            CaCalendariosVacaciones caducidadSiguiente = calendarioService.getVacationDataByIdOfficeAndYear(userIdOffice, year+1);


            // Map para priorizar los días
            Map<Date, String> prioritizedDays = new HashMap<>();

            for (CaCalendarios item : calendario) {
                Date fecha = item.getFechaCalendario();

                if (item.getTipoDia() != null) {
                    if (Constants.NOMBRE_DIA_FESTIVO.equals(item.getTipoDia().getNombre())) {
                        prioritizedDays.put(fecha, Constants.NOMBRE_DIA_FESTIVO);
                    } else if (Constants.NOMBRE_DIA_FUTURE.equals(item.getTipoDia().getNombre())
                            && !prioritizedDays.containsKey(fecha)) {
                        prioritizedDays.put(fecha, Constants.NOMBRE_DIA_FUTURE);
                    }
                }

                if (item.getTipoJornada() != null
                        && "Jornada Especial".equals(item.getTipoJornada().getNombre())
                        && !prioritizedDays.containsKey(fecha)) {
                    prioritizedDays.put(fecha, "Jornada Especial");
                }
            }

            // Añadimos la caducidad, si existe, con menor prioridad
            if (datosVacaciones != null && datosVacaciones.getFechaCaducidad() != null) {
                prioritizedDays.putIfAbsent(datosVacaciones.getFechaCaducidad(), VacacionesConstants.NOMBRE_DIA_CADUCIDAD);
            }

            if(caducidadSiguiente != null && caducidadSiguiente.getFechaCaducidad() != null){
                prioritizedDays.putIfAbsent(caducidadSiguiente.getFechaCaducidad(), VacacionesConstants.NOMBRE_DIA_CADUCIDAD);
            }

            // Convertimos el mapa a una lista de pares
            List<Pair<Date, String>> result = prioritizedDays.entrySet().stream()
                    .map(entry -> Pair.of(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_SOLICITUDES))
                    .body(result);

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    e.getClass().getSimpleName(),
                    e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/solicitud
     * Devuelve lista de SolicitudesVacacionesDTO correspondiente al usuario
     * logueado. Cada DTO consta de una solicitud
     * de vacaciones y una lista de Project Leaders que todavia no han validado
     * dicha solicitud.
     *
     * @return - ResponseEntity con status 201 (Created) y body con
     * List<SolicitudesVacacionesDTO>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver la lista
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_SOLICITUD_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getVacationRequests(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam Integer userLogged
    ) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        List<String> listRoles = SecurityUtils.getCurrentUser().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LogConstants.LOG_ERROR_SOLICITUDVACACIONES, userLoggedIn, RequestMethod.GET,
                    VacacionesController.class.getSimpleName());
            throw new IntranetException(LogConstants.LOG_ERROR_UNAUTHORIZED_VACATION_REQUEST + " " + ErroresEnum.UNAUTHORIZED);
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLoggedIn = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userUidCia = idCiaEmpleado;
        }

        try {
            log.info(LogConstants.LOG_GET_VACACIONESREQUEST, userLoggedIn, RequestMethod.GET,idCiaEmpleado);

            List<ValidacionesVacacionesDTO> vacationRequestList = vacacionesService.getUserVacationPeriods(userUidCia);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_SOLICITUDES))
                    .body(vacationRequestList);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_SOLICITUDES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getVacationRequestsEstado(
            @Param("idCiaEmpleado") Integer idCiaEmpleado,
            @RequestParam(required = false) Integer idEstadoVacaciones,
            @RequestParam Integer userLogged
    ) throws IntranetException {


        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<String> listRoles = SecurityUtils.getCurrentUser().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LogConstants.LOG_ERROR_SOLICITUDVACACIONES,userLoggedIn,RequestMethod.GET,
                    VacacionesController.class.getSimpleName());
            throw new IntranetException(
                    "Solo puede solicitar vacaiones el mismo empleado o un ADMIN " + ErroresEnum.UNAUTHORIZED);
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLoggedIn = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userUidCia = idCiaEmpleado;
        }


        try {
            log.info(LogConstants.LOG_GET_VACACIONESREQUEST, userLoggedIn, RequestMethod.GET,userLoggedIn);

            List<ValidacionesVacacionesDTO> vacationRequestList = vacacionesService.getUserVacationPeriodsEstado(userUidCia, idEstadoVacaciones);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_SOLICITUDES))
                    .body(vacationRequestList);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * POST /vacaciones/solicitud
     * Guarda las solicitudes de la lista de solicitudes de vacaciones
     *
     * @return - ResponseEntity con status 201 (Created) Si se pudieron crear las
     * solicitudes y guardarlas,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se
     * pudieron crear las solicitudes
     */
    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_SOLICITUD_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VcPeriodosVacaciones>> createVacationRequests(@RequestBody List<Date> diasSolicitados,
                                                                             @Param("idCiaEmpleado") Integer idCiaEmpleado,@Param("vista") String vista,@RequestParam Integer userLogged) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try{
            Integer userUidCia = idCiaEmpleado != null ? idCiaEmpleado : SecurityUtils.getCurrentUserUidCia();
            log.info(LogConstants.LOG_CREATE_VACACIONESREQUEST,userLoggedIn,RequestMethod.POST,idCiaEmpleado);
            return ResponseEntity.ok(vacacionesService.saveUserVacationPeriods(diasSolicitados, userUidCia,vista));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * PUT /vacaciones/solicitudes/{idSolicitudVacaciones}
     * Cancela una solicitud de vacaciones dada por su id. Devolviendole los dias
     * consumidos al usuario correspondiente
     * a la solicitud
     *
     * @return - ResponseEntity con status 201 (Created) ,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.VACACIONESCONTROLLER_CANCELARSOLICITUD_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<VcPeriodosVacaciones> cancelVacationRequest(@PathVariable Integer idSolicitudVacaciones,
                                                                      @Param("idCiaEmpleado") Integer idCiaEmpleado,
                                                                      @RequestParam Integer userLogged) throws IntranetException {
        String userLogin;
        Integer userUidCia;
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        if (idCiaEmpleado == -1) {
            userLogin = SecurityUtils.getCurrentUserLogin();
            userUidCia = SecurityUtils.getCurrentUserUidCia();
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLogin = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userUidCia = idCiaEmpleado;
        }


        try {
            log.info(LogConstants.LOG_CANCEL_VACACIONESREQUESTID,
                    userLogin,
                    RequestMethod.PUT,
                    idSolicitudVacaciones);

            VcSolicitudesVacaciones deletedVacationRequest = vacacionesService
                    .cancelVacationRequest(idSolicitudVacaciones, userUidCia);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(VacacionesConstants.ENTITY_NAME_SOLICITUDES,
                    String.valueOf(deletedVacationRequest.getIdSolicitudVacaciones()))).body(null);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * GET /vacaciones/validacion
     * Devuelve las vacaciones a validar donde el empleado es RT
     *
     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
     * VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> getVacationValidationRT(@RequestParam Integer userLogged) throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        String userLogin = SecurityUtils.getCurrentUserLogin();


        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PLVACATIONSPENDINGOFVALIDATION, userLogin, RequestMethod.GET,userUidCia);
            List<ValidacionesVacacionesGroupByEmpleadoDTO> result = vacacionesService
                    .getSolicitudesVacacionesPendienteValidarPL(userUidCia);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES))
                    .body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/solicitudesTeamWork
     * Devuelve las solicitudes de vacaciones de los empleados relacionados con la
     * solicitud de vacaciones dada
     *
     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
     * VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSOLICITUDESTEAMWORK_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> getSolicitudesTeamWork(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_TEAMWORKVACATIONS, userLogin, RequestMethod.GET);
            List<ValidacionesVacacionesGroupByEmpleadoDTO> result = vacacionesService.getSolicitudesTeamWork();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES))
                    .body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/findOverlaps
     * Devuelve los solapes detectados entre la solicitud a validar y las demas
     *
     * @return - ResponseEntity con status 200 (OK) y la lista de solapes
     * encontrados
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSOLAPES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesConflictoDTO>> getOverlaps(
            @NotNull @Param("idSolicitud") Integer idSolicitud,
            @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_OVERLAPS, userLogin, RequestMethod.GET,idSolicitud);
            List<ValidacionesVacacionesConflictoDTO> result = vacacionesService.findConflictos(idSolicitud);
            return ResponseEntity.ok().body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/validacionVacacionesPLManager
     * Devuelve las vacaciones a validar por el PL y el Manager
     *
     * @return - ResponseEntity con status 201 (Created) y body
     * List<VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSOLAPESPROYECTOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Integer>> getProyectosRt(
            @NotNull @Param("idSolicitud") Integer idSolicitud,
            @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_OVERLAPS, userLogin, RequestMethod.GET, idSolicitud);
            List<Integer> result = vacacionesService.findProyectos(idSolicitud);
            return ResponseEntity.ok().body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/validacionVacacionesPLManager
     * Devuelve las vacaciones a validar por el PL y el Manager
     *
     * @return - ResponseEntity con status 201 (Created) y body
     * List<VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getSolicitudesVacacionesPendienteValidarPLManager(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_VACATIONVALIDATION, userLogin, RequestMethod.GET);

            List<ValidacionesVacacionesDTO> result = vacacionesService.getSolicitudesVacacionesPendienteValidarPLManager();
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES)).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/validacionVacacionesRRHH
     * Devuelve las vacaciones a validar por RRHH
     *
     * @return - ResponseEntity con status 201 (Created) y body
     * List<VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERVALIDACIONRRHH_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getSolicitudesVacacionesPendienteValidarRRHH(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_VACATIONVALIDATION, userLogin, RequestMethod.GET);

            List<ValidacionesVacacionesDTO> result = vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH();
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES)).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/validacionVacacionesManager
     * Devuelve las vacaciones a validar por el Manager que tiene la sesión iniciada
     *
     * @return - ResponseEntity con status 200 (Ok) y body
     * List<ValidacionesVacacionesDTO>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERVALIDACIONMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> getSolicitudesVacacionesPendienteValidarManager(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_MANAGERVACATIONSPENDINGOFVALIDATION, userLogin, RequestMethod.GET,userUidCia);

            List<ValidacionesVacacionesGroupByEmpleadoDTO> result = vacacionesService
                    .getSolicitudesVacacionesPendienteValidarByManager();

            return ResponseEntity.ok().body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/VacacionesEmpleadosDeManager
     * Devuelve las vacaciones de los empleados de los que se es manager
     *
     * @return - ResponseEntity con status 200 (Ok) y body
     * List<ValidacionesVacacionesDTO>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSOLICITUDESVACACIONESMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PeriodosVacacionesDTO>> getSolicitudesVacacionesEmpleadosPorManager(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        if (!userUidCia.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_MANAGERVACATIONSPENDINGOFVALIDATION, userLogin, RequestMethod.GET,userUidCia);

            List<PeriodosVacacionesDTO> result = vacacionesService
                    .getSolicitudesVacacionesEmpleadosPorManager();

            return ResponseEntity.ok().body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * PUT /vacaciones/validacionVacacionesPL
     * Envía la respuesta a la solicitud de vacaciones que ha validado o rechazado
     * un PL o validador
     *
     * @return - ResponseEntity con status 200 (Ok) y body List<Integer>, con una
     * respuesta sobre el estado al que pasa la solicitud
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si salta un
     * error no identificado
     */
    @PutMapping(value = ApiConstants.VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> putRespuestaSolicitudesVacacionesPL(
            @RequestBody RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO,@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_PUT_PLRESPONSETOVALIDATION, userLogin, RequestMethod.PUT,respuestaValidacionSolicitudesDTO.getIdSolicitud());

            Integer response = vacacionesService.checkResponseValidationSolicitudByPL(
                    respuestaValidacionSolicitudesDTO.getIdSolicitud(),
                    respuestaValidacionSolicitudesDTO.getIsValidada(),
                    respuestaValidacionSolicitudesDTO.getComentario());

            return ResponseEntity.ok().body(response);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * PUT /vacaciones/validacionVacacionesManager
     * Devuelve las vacaciones a validar por el Manager que tiene la sesión iniciada
     *
     * @return - ResponseEntity con status 200 (Ok) y body
     * List<ValidacionesVacacionesDTO>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @PutMapping(value = ApiConstants.VACACIONESCONTROLLER_ACTUALIZARVALIDACIONMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> putRespuestaSolicitudesVacacionesPendienteValidarManager(
            @RequestBody RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO,@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_PUT_MANAGERRESPONSETOVALIDATION, userLogin, RequestMethod.GET,respuestaValidacionSolicitudesDTO.getIdSolicitud());

            vacacionesService.checkResponseValidationSolicitudByManager(
                    respuestaValidacionSolicitudesDTO.getIdSolicitud(),
                    respuestaValidacionSolicitudesDTO.getIsValidada(),
                    respuestaValidacionSolicitudesDTO.getComentario());

            return ResponseEntity.ok().body(Constants.OK_STRING);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/idEstadoVacaciones
     * Devuelve las vacaciones segun el estado de la solicitud
     *
     * @param idEstadoVacaciones id del estado actual de la solicitud
     * @return * - ResponseEntity con status 201 (Created) y body
     * List<VcPeriodosVacaciones>,
     * * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * * - ResponseEntity con status 500 (Internal Server Error) si no se
     * pudo devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getSolicitudVacacionesByIdEstadoSolicitud(
            @RequestParam Integer idEstadoVacaciones,
            @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_VACATIONREQUESTWITHVACATIONSTATUSID, userLogin, RequestMethod.GET,
                    idEstadoVacaciones);
            List<ValidacionesVacacionesDTO> solicitudesVacaciones = vacacionesService
                    .findByIdEstadoVacaciones(idEstadoVacaciones);
            return new ResponseEntity<>(solicitudesVacaciones, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/idEstadoVacaciones
     * Devuelve las vacaciones segun el estado de la solicitud con paginacion
     *
     * @param pageable el objeto con los datos de la pagina a obtener
     * @param idEstadoVacaciones id del estado actual de la solicitud
     * @return * - ResponseEntity con status 201 (Created) y body
     * List<VcPeriodosVacaciones>,
     * * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * * - ResponseEntity con status 500 (Internal Server Error) si no se
     * pudo devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSEGUNESTADO_PAGEABLE_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ValidacionesVacacionesDTO>> getSolicitudVacacionesByIdEstadoSolicitud(Pageable pageable,
                                                                                                     @RequestParam Integer idEstadoVacaciones,
                                                                                                     @RequestParam String filter,
                                                                                                     @RequestParam Integer userLogged)
            throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_VACATIONREQUESTWITHVACATIONSTATUSID, userLogin, RequestMethod.GET,
                    idEstadoVacaciones);
            return new ResponseEntity<>(vacacionesService.findByIdEstadoVacacionesPageable(pageable, idEstadoVacaciones, filter), HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT /vacaciones/{idSolicitudVacaciones}
     *
     * @param idSolicitudVacaciones     id de la solicitud de vacaciones
     * @param validacionesVacacionesDTO contiene la solicitud con sus respectivos
     *                                  periodos de vacaciones
     * @return devuelve la solicitud de vacaciones actualizada
     * @throws IntranetException si hay un error en el proceso
     */
    @PutMapping(value = ApiConstants.VACACIONESCONTROLLER_SOLICITUDACTUALIZADA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ValidacionesVacacionesDTO> updateValidationDTOByRRHH(
            @PathVariable Integer idSolicitudVacaciones,
            @RequestBody ValidacionesVacacionesDTO validacionesVacacionesDTO,@RequestParam Integer userLogged) throws IntranetException {


        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_UPDATE_VALIDATIONVACATION, userLogin, RequestMethod.PUT,idSolicitudVacaciones);
            return new ResponseEntity<>(vacacionesService.updateValidationDTOByRRHH(validacionesVacacionesDTO),
                    HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * GET /vacaciones/consulta/consultaVacacionesAdmin
     * Devuelve las solicitudes de los empleados para que sean consultadas por un
     * administrador
     *
     * @param idEmpleadosList lista con los empleados de los que se desea obtener
     *                        información
     * @param idManagersList  lista con los managers (RTs) de los que se desea
     *                        obtener información
     * @param fechaInicio     fecha de inicio de la consulta
     * @param fechaFin        fecha de fin de la consulta
     * @param estado          valor del estado a consultar de la consulta
     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
     * VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> getVacationRequestQuery(
            @PathVariable String originView,
            @RequestParam(required = false) List<Integer> idEmpleadosList,
            @RequestParam(required = false) List<Integer> idProyectos,
            @RequestParam(required = false) List<Integer> idManagersList,
            @RequestParam java.sql.Date fechaInicio,
            @RequestParam java.sql.Date fechaFin,
            @RequestParam(required = false) String estado,
            @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_VACATIONREQUESTQUERY, userLogin, RequestMethod.GET,originView);
            List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = vacacionesService
                    .getVacationRequestQuery(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado);
            return ResponseEntity.ok().headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES)).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET /vacaciones/consulta/consultaVacacionesAdmin
     * Devuelve las solicitudes de los empleados para que sean consultadas por un
     * administrador
     *
     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
     * VcPeriodosVacaciones>,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
     * devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_VACACIONES_VALIDADAS_EMPLEADO, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>>  getVacacionesValidadasEmpleado(@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        log.info(LogConstants.LOG_GET_VACATIONREQUESTQUERY, userLogin, RequestMethod.GET,idCiaEmpleado);
        List<ValidacionesVacacionesDTO> result = vacacionesService.getVacacionesValidadasEmpleado();

        return ResponseEntity.ok().headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES)).body(result);
    }

    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VacacionesPasadasDTO>> getPastVacationDays(@RequestParam Integer idCiaEmpleado,
                                                                          @RequestParam List<Integer> idEmpleadosList, @RequestParam List<Integer> idRTsList,@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_PASTVACATIONSDAYSQUERYADMIN, userLogin, RequestMethod.GET);
            List<VacacionesPasadasDTO> result = vacacionesService.getPastVacationDays(idEmpleadosList, idRTsList);
            return ResponseEntity.ok().headers(HeaderUtil.createAlert(VacacionesConstants.ENTITY_NAME_VALIDACIONES)).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las solicitudes de
     * vacaciones por empleados
     *
     * @param idEmpleadosList listado de ids Empleado de los que se quiere hacer la
     *                        consulta
     * @param idManagersList  listado de ids Manager
     * @param fechaInicio     fecha de inicio de la consulta
     * @param fechaFin        fecha de fin de la consulta
     * @param estado          estado de la solicitud de vacaciones
     * @param response        El response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(@PathVariable String originView,
                                         @RequestParam(required = false) List<Integer> idEmpleadosList,
                                         @RequestParam(required = false) List<Integer> idProyectos,
                                         @RequestParam(required = false) List<Integer> idManagersList,
                                         @RequestParam java.sql.Date fechaInicio,
                                         @RequestParam java.sql.Date fechaFin,
                                         @RequestParam(required = false) String estado,
                                         @RequestParam(required = false) List<String> proyectos,
                                         HttpServletResponse response,
                                         @RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            return vacacionesService.getConsultaExcel(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado, proyectos,
                    response, userLogin);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Mëtodo que devuelve un archivo Excel con los datos de las vacaciones pendientes de disfrutar (pasadas, actuales
     * y presentes) de los empleados asignados a un manager.
     */
    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTA_VACACIONES_RESTANTES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView exportVacacionesRestantes(@RequestBody List<LinkedHashMap<String, String>> itemVacacionesRestantes,
                                                  @PathVariable String originView,
                                                  HttpServletResponse response,
                                                  @RequestParam Integer userLogged) throws IntranetException, IOException {

        String userLogin = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        List <VacacionesRestantesDTO> listaVacacionesRestantes = new ArrayList<>();

        //Se recorre la lista de objetos tipo "HashMap" para con cada uno, formar un objeto del tipo "VacacionesRestantesDTO"...
        //...y con estos nuevos objetos, se forma una lista para poder realizar el archivo Excel.

        for (LinkedHashMap<String, String> itemVacacionesRestante : itemVacacionesRestantes) {
            List<String> list = new ArrayList<>(itemVacacionesRestante.values());

            VacacionesRestantesDTO vacacionesRestantesDTO = new VacacionesRestantesDTO(Integer.valueOf(list.get(0)),
                    list.get(1),
                    list.get(2),
                    Integer.valueOf(list.get(3)),
                    Integer.valueOf(list.get(4)), Integer.valueOf(list.get(5)));
            listaVacacionesRestantes.add(vacacionesRestantesDTO);
        }

        try {
            return vacacionesService.getConsultaExcelVacacionesRestantes(listaVacacionesRestantes, response, userLogin);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaDiasVacacionesPasadasExcel(@RequestParam Integer idCiaEmpleado,
                                                              @RequestParam List<Integer> idEmpleadosList,
                                                              @RequestParam List<Integer> idRTsList,
                                                              HttpServletResponse response,@RequestParam Integer userLogged) throws IntranetException {

        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            return vacacionesService.getConsultaDiasVacacionesPasadasExcel(idEmpleadosList, idRTsList, response,
                    userLogin);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
