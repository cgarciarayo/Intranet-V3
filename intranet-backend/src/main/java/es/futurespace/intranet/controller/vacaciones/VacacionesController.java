package es.futurespace.intranet.controller.vacaciones;

import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.vacaciones.VacacionesService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.LOG_INFO;

/**
 * REST controller for managing VC_SOLICITUDES_VACACIONES.
 */
@RestController
@RequestMapping(ApiConstants.VACACIONESCONTROLLER_PATH)
public class VacacionesController {
    private static final Logger log = FsLogManager.getLogger(VacacionesController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String ENTITY_NAME_SOLICITUDES = "VC_SOLICITUDES_VACACIONES";
    private static final String ENTITY_NAME_VALIDACIONES = "VC_VALIDACIONES";
    private static final String URI_BASE = "/vacaciones/";

    private static final String NOMBRE_DIA_FUTURE = "Dia Future";
    private static final String NOMBRE_DIA_FESTIVO = "Dia Festivo";
    private static final String NOMBRE_DIA_CADUCIDAD = "Caducidad";

    private final VacacionesService vacacionesService;
    private final CalendarioService calendarioService;
    private final EmpleadosService empleadosService;

    public VacacionesController(VacacionesService vacacionesService, CalendarioService calendarioService,
                                EmpleadosService empleadosService) {
        this.vacacionesService = vacacionesService;
        this.calendarioService = calendarioService;
        this.empleadosService = empleadosService;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////////// SOLICITUDES/////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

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
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCALENDARIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Pair<Date, String>>> getVacationCalendar(@Param("year") Integer year,
                                                                        @Param("idCiaEmpleado") Integer idCiaEmpleado) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin;
        Integer userIdOffice;
        if (idCiaEmpleado == -1) {
            userLogin = SecurityUtils.getCurrentUserLogin();
            userIdOffice = SecurityUtils.getCurrentUser().getIdOficina();
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLogin = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userIdOffice = empleado.getIdOficina();
        }

        try {
            log.info("[{}] {} - Get vacation calendar", userLogin, RequestMethod.GET);

            checkCurrentUser(userLogin);

            List<CaCalendarios> calendario = calendarioService.getCalendarByIdOfficeAndYear(userIdOffice, year);
            CaCalendariosVacaciones datosVacaciones = calendarioService.getVacationDataByIdOfficeAndYear(userIdOffice,
                    year);

            List<Pair<Date, String>> result = new ArrayList<>();
            for (CaCalendarios item : calendario) {
                if (item.getTipoDia() != null) {
                    if (item.getTipoDia().getNombre().equals(NOMBRE_DIA_FUTURE)) {
                        result.add(Pair.of(item.getFechaCalendario(), NOMBRE_DIA_FUTURE));
                    }
                    if (item.getTipoDia().getNombre().equals(NOMBRE_DIA_FESTIVO)) {
                        result.add(Pair.of(item.getFechaCalendario(), NOMBRE_DIA_FESTIVO));
                    }
                }
            }
            if (datosVacaciones != null) {
                result.add(Pair.of(datosVacaciones.getFechaCaducidad(), NOMBRE_DIA_CADUCIDAD));
            }

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_SOLICITUDES))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.USER + "')")
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERSOLICITUDES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getVacationRequests(
            @Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre())
                .collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN")
                && userUidCia != idCiaEmpleado.intValue()) {
            log.error("Solo puede solicitar vacaiones el mismo empleado o un ADMIN, Lanzando {}",
                    VacacionesController.class.getSimpleName());
            throw new IntranetException(
                    "Solo puede solicitar vacaiones el mismo empleado o un ADMIN " + ErroresEnum.UNAUTHORIZED);
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLoggedIn = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userUidCia = idCiaEmpleado;
        }

        try {
            log.info("[{}] {} - Get vacation Requests", userLoggedIn, RequestMethod.GET);

            checkCurrentUser(userLoggedIn);

            List<ValidacionesVacacionesDTO> vacationRequestList = vacacionesService.getUserVacationPeriods(userUidCia);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_SOLICITUDES))
                    .body(vacationRequestList);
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.USER + "')")
    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_CREARSOLICITUD_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VcPeriodosVacaciones>> createVacationRequests(@RequestBody List<Date> diasSolicitados,
                                                                             @Param("idCiaEmpleado") Integer idCiaEmpleado) throws IntranetException {

        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre())
                .collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (listRoles.contains("ROLE_USER") && !listRoles.contains("ROLE_ADMIN")
                && userUidCia != idCiaEmpleado.intValue()) {
            log.error("Solo puede solicitar vacaciones el mismo empleado o un ADMIN, Lanzando {}",
                    VacacionesController.class.getSimpleName());
            throw new IntranetException(
                    "Solo puede solicitar vacaciones el mismo empleado o un ADMIN " + ErroresEnum.UNAUTHORIZED);
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLoggedIn = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userUidCia = idCiaEmpleado;
        }

        try {
            log.info("[{}] {} - Create vacation requests", userLoggedIn, RequestMethod.POST);

            checkCurrentUser(userLoggedIn);
            List<VcPeriodosVacaciones> result = vacacionesService.saveUserVacationPeriods(diasSolicitados, userUidCia);

            return ResponseEntity.created(new URI(URI_BASE + result.size()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME_SOLICITUDES,
                            String.valueOf(result.size())))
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
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
                                                                      @Param("idCiaEmpleado") Integer idCiaEmpleado) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin;
        Integer userUidCia;
        if (idCiaEmpleado == -1) {
            userLogin = SecurityUtils.getCurrentUserLogin();
            userUidCia = SecurityUtils.getCurrentUserUidCia();
        } else {
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            userLogin = empleado.getNombre() + empleado.getPrimerApellido() + empleado.getSegundoApellido();
            userUidCia = idCiaEmpleado;
        }

        try {
            log.info("[{}] {} - Canceling vacation request with id: {}",
                    userLogin,
                    RequestMethod.PUT,
                    idSolicitudVacaciones);

            checkCurrentUser(userLogin);

            VcSolicitudesVacaciones deletedVacationRequest = vacacionesService
                    .cancelVacationRequest(idSolicitudVacaciones, userUidCia);

            return ResponseEntity.created(new URI(URI_BASE + deletedVacationRequest.getIdSolicitudVacaciones()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME_SOLICITUDES,
                            String.valueOf(deletedVacationRequest.getIdSolicitudVacaciones())))
                    .body(null);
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

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///////////////////////////////////////////// VALIDACIÓN
    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////// /////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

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
    public ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> getVacationValidationRT() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try {
            log.info("[{}] {} - Get PL vacations pending of validation", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            List<ValidacionesVacacionesGroupByEmpleadoDTO> result = vacacionesService
                    .getSolicitudesVacacionesPendienteValidarPL(userUidCia);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
    public ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> getSolicitudesTeamWork() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get team work vacations ", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            List<ValidacionesVacacionesGroupByEmpleadoDTO> result = vacacionesService.getSolicitudesTeamWork();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
                    .body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
            @NotNull @Param("idSolicitud") Integer idSolicitud) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get overlaps", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            List<ValidacionesVacacionesConflictoDTO> result = vacacionesService.findConflictos(idSolicitud);

            return ResponseEntity.ok()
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_JEFE_PROYECTO') OR hasRole('ROLE_MANAGER')")
    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERVALIDACIONPLMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getSolicitudesVacacionesPendienteValidarPLManager() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get vacation validation ", userLogin, RequestMethod.GET);

            checkCurrentUser(userLogin);

            List<ValidacionesVacacionesDTO> result = vacacionesService
                    .getSolicitudesVacacionesPendienteValidarPLManager();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getSolicitudesVacacionesPendienteValidarRRHH() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get vacation validation", userLogin, RequestMethod.GET);

            checkCurrentUser(userLogin);

            List<ValidacionesVacacionesDTO> result = vacacionesService.getSolicitudesVacacionesPendienteValidarRRHH();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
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
    public ResponseEntity<List<ValidacionesVacacionesGroupByEmpleadoDTO>> getSolicitudesVacacionesPendienteValidarManager() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get manager vacations pending of validation", userLogin, RequestMethod.GET);

            checkCurrentUser(userLogin);

            List<ValidacionesVacacionesGroupByEmpleadoDTO> result = vacacionesService
                    .getSolicitudesVacacionesPendienteValidarByManager();

            return ResponseEntity.ok()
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * PUT /vacaciones/validacionVacacionesPL
     * Envia la respuesta a la solicitud de vacaciones que ha validado o rechazado
     * un PL o validador
     *
     * @return - ResponseEntity con status 200 (Ok) y body List<Integer>, con una
     * respuesta sobre el estado al que pasa la solicitud
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
     * Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si salta un
     * error no identificado
     */
    @PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('ROLE_VALIDADOR') OR hasRole('ROLE_JEFE_PROYECTO')")
    @PutMapping(value = ApiConstants.VACACIONESCONTROLLER_ACTUALIZARAVALIDACIONPL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> putRespuestaSolicitudesVacacionesPL(
            @RequestBody RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Put PL response to validation", userLogin, RequestMethod.PUT);

            checkCurrentUser(userLogin);
            Integer response = vacacionesService.checkResponseValidationSolicitudByPL(
                    respuestaValidacionSolicitudesDTO.getIdSolicitud(),
                    respuestaValidacionSolicitudesDTO.getIsValidada(),
                    respuestaValidacionSolicitudesDTO.getComentario());

            return ResponseEntity.ok()
                    .body(response);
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
            @RequestBody RespuestaValidacionSolicitudesDTO respuestaValidacionSolicitudesDTO) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Put manager response to validation", userLogin, RequestMethod.GET);

            checkCurrentUser(userLogin);
            vacacionesService.checkResponseValidationSolicitudByManager(
                    respuestaValidacionSolicitudesDTO.getIdSolicitud(),
                    respuestaValidacionSolicitudesDTO.getIsValidada(),
                    respuestaValidacionSolicitudesDTO.getComentario());

            return ResponseEntity.ok()
                    .body("Ok");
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
    @ResponseBody
    public ResponseEntity<List<ValidacionesVacacionesDTO>> getSolicitudVacacionesByIdEstadoSolicitud(
            @RequestParam Integer idEstadoVacaciones) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        log.info(LOG_INFO + "vacation request with vacation status id:{}", userLoggedIn, RequestMethod.GET,
                idEstadoVacaciones);

        try {
            List<ValidacionesVacacionesDTO> solicitudesVacaciones = vacacionesService
                    .findByIdEstadoVacaciones(idEstadoVacaciones);
            return new ResponseEntity<>(solicitudesVacaciones, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
            @RequestBody ValidacionesVacacionesDTO validacionesVacacionesDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - update Validation Vacation - {} ", idSolicitudVacaciones, userLoggedIn, RequestMethod.PUT);

        try {
            return new ResponseEntity<>(vacacionesService.updateValidationDTOByRRHH(validacionesVacacionesDTO),
                    httpStatus);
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

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///////////////////////////////////////////// CONSULTA
    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////// /////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     * GET /vacaciones/consulta/consultaVacacionesAdmin
     * Devuelve las solicitudes de los empleados para que sean consultadas por un
     * administrador
     *
     * @param idEmpleadosList lista con los empleados de los que se desea obtener
     *                        información
     * @param idManagersList       lista con los managers (RTs) de los que se desea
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.DIRECTOR + "')" +
            " OR hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value =ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> getVacationRequestQuery(
            @PathVariable String originView,
            @RequestParam(required = false) List<Integer> idEmpleadosList,
            @RequestParam(required = false) List<Integer> idProyectos,
            @RequestParam(required = false) List<Integer> idManagersList,
            @RequestParam java.sql.Date fechaInicio,
            @RequestParam java.sql.Date fechaFin,
            @RequestParam(required = false) String estado) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get vacation request query admin", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = vacacionesService
                    .getVacationRequestQuery(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }
//    /**
//     * GET /vacaciones/consulta/consultaVacacionesAdmin
//     * Devuelve las solicitudes de los empleados para que sean consultadas por un
//     * administrador
//     *
//     * @param idEmpleadosList lista con los empleados de los que se desea obtener
//     *                        información
//     * @param idRTsList       lista con los managers (RTs) de los que se desea
//     *                        obtener información
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          valor del estado a consultar de la consulta
//     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
//     * VcPeriodosVacaciones>,
//     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
//     * Exception,
//     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
//     * devolver el objeto con la información
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "')")
//    @GetMapping(value =ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTAADMIN_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> getVacationRequestQueryAdmin(
//            @RequestParam List<Integer> idEmpleadosList,
//            @RequestParam List<Integer> idRTsList,
//            @RequestParam java.sql.Date fechaInicio,
//            @RequestParam java.sql.Date fechaFin,
//            @RequestParam String estado) {
//        HttpStatus httpStatus = HttpStatus.OK;
//        String userLogin = SecurityUtils.getCurrentUserLogin();
//
//        try {
//            log.info("[{}] {} - Get vacation request query admin", userLogin, RequestMethod.GET);
//
//            checkCurrentUser(userLogin);
//
//            List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = vacacionesService
//                    .getVacationRequestQueryAdmin(idEmpleadosList, idRTsList, fechaInicio, fechaFin, estado);
//
//            return ResponseEntity.ok()
//                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
//                    .body(result);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return ResponseEntity.badRequest()
//                    .headers(HeaderUtil.createFailureAlert(
//                            e.getEntityName(),
//                            e.getErrorKey(),
//                            e.getDefaultMessage()))
//                    .body(null);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
//        }
//    }

    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTAPASADAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<VacacionesPasadasDTO>> getPastVacationDays(@RequestParam Integer idCiaEmpleado,
                                                                          @RequestParam List<Integer> idEmpleadosList, @RequestParam List<Integer> idRTsList) {

        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get past vacations days query admin", userLogin, RequestMethod.GET);

            checkCurrentUser(userLogin);
            checkUserCia(idCiaEmpleado);

            List<VacacionesPasadasDTO> result = vacacionesService.getPastVacationDays(idEmpleadosList, idRTsList);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES))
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
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

//    /**
//     * GET /vacaciones/consulta/consultaVacacionesDirector
//     * Devuelve las solicitudes de los empleados para que sean consultadas por un
//     * director
//     *
//     * @param idEmpleadosList lista con los empleados de los que se desea obtener
//     *                        información
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          valor del estado a consultar de la consulta
//     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
//     * VcPeriodosVacaciones>,
//     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
//     * Exception,
//     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
//     * devolver el objeto con la información
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.DIRECTOR + "')")
//    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTADIRECTOR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> getVacationRequestQueryDirector(
//            @RequestParam List<Integer> idEmpleadosList,
//            @RequestParam java.sql.Date fechaInicio,
//            @RequestParam java.sql.Date fechaFin,
//            @RequestParam String estado) {
//        HttpStatus httpStatus = HttpStatus.OK;
//        String userLogin = SecurityUtils.getCurrentUserLogin();
//
//        try {
//            log.info("[{}] {} - Get vacation request query director", userLogin, RequestMethod.GET);
//
//            checkCurrentUser(userLogin);
//
//            List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = vacacionesService
//                    .getVacationRequestQueryDirector(idEmpleadosList, fechaInicio, fechaFin, estado);
//
//            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES)).body(result);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
//                            e.getDefaultMessage()))
//                    .body(null);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
//        }
//    }

//    /**
//     * GET /vacaciones/consulta/consultaVacacionesManager
//     * Devuelve las solicitudes de los empleados para que sean consultadas por un
//     * manager
//     *
//     * @param idEmpleadosList lista con los empleados de los que se desea obtener
//     *                        información
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          valor del estado a consultar de la consulta
//     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
//     * VcPeriodosVacaciones>,
//     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
//     * Exception,
//     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
//     * devolver el objeto con la información
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.MANAGER + "')")
//    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTAMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> getVacationRequestQueryManager(
//            @RequestParam List<Integer> idEmpleadosList,
//            @RequestParam java.sql.Date fechaInicio,
//            @RequestParam java.sql.Date fechaFin,
//            @RequestParam String estado) {
//        HttpStatus httpStatus = HttpStatus.OK;
//        String userLogin = SecurityUtils.getCurrentUserLogin();
//
//        try {
//            log.info("[{}] {} - Get vacation request query director", userLogin, RequestMethod.GET);
//
//            checkCurrentUser(userLogin);
//
//            List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = vacacionesService
//                    .getVacationRequestQueryManager(idEmpleadosList, fechaInicio, fechaFin, estado);
//
//            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES)).body(result);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
//                            e.getDefaultMessage()))
//                    .body(null);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
//        }
//    }
//
//    /**
//     * GET /vacaciones/consulta/consultaVacacionesRT
//     * Devuelve las solicitudes de los empleados para que sean consultadas por un
//     * Project Leader
//     *
//     * @param idEmpleadosList lista con los empleados de los que se desea obtener
//     *                        información
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param idProyectos     lista con los proyectos de los que se desea obtener
//     *                        información
//     * @param estado          valor del estado a consultar de la consulta
//     * @return - ResponseEntity con status 201 (Created) y body Pair<EmEmpleado,
//     * VcPeriodosVacaciones>,
//     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet
//     * Exception,
//     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo
//     * devolver el objeto con la información
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "')")
//    @GetMapping(value = ApiConstants.VACACIONESCONTROLLER_OBTENERCONSULTART_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>> getVacationRequestQueryRT(
//            @RequestParam List<Integer> idEmpleadosList,
//            @RequestParam java.sql.Date fechaInicio,
//            @RequestParam java.sql.Date fechaFin,
//            @RequestParam List<Integer> idProyectos,
//            @RequestParam String estado) {
//        HttpStatus httpStatus = HttpStatus.OK;
//        String userLogin = SecurityUtils.getCurrentUserLogin();
//
//        try {
//            log.info("[{}] {} - Get vacation request query RT", userLogin, RequestMethod.GET);
//
//            checkCurrentUser(userLogin);
//
//            List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> result = vacacionesService
//                    .getVacationRequestQueryRT(idEmpleadosList, idProyectos, fechaInicio, fechaFin, estado);
//
//            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_VALIDACIONES)).body(result);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.BAD_REQUEST;
//            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
//                            e.getDefaultMessage()))
//                    .body(null);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
//        }
//    }
    /**
     * Metodo que devuelve el ModelAndView del Excel de las solicitudes de
     * vacaciones por empleados
     *
     * @param idEmpleadosList listado de ids Empleado de los que se quiere hacer la
     *                        consulta
     * @param idManagersList       listado de ids Manager
     * @param fechaInicio     fecha de inicio de la consulta
     * @param fechaFin        fecha de fin de la consulta
     * @param estado          estado de la solicitud de vacaciones
     * @param response        El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.DIRECTOR + "')" +
            " OR hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaExcel(@PathVariable String originView,
                                         @RequestParam(required = false) List<Integer> idEmpleadosList,
                                         @RequestParam(required = false) List<Integer> idProyectos,
                                         @RequestParam(required = false) List<Integer> idManagersList,
                                         @RequestParam java.sql.Date fechaInicio,
                                         @RequestParam java.sql.Date fechaFin,
                                         @RequestParam(required = false) String estado,
                                         @RequestParam(required = false) List<String> proyectos,
                                         HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            return vacacionesService.getConsultaExcel(originView, idEmpleadosList, idProyectos, idManagersList, fechaInicio, fechaFin, estado, proyectos,
                    response, userLogged);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }
//    /**
//     * Metodo que devuelve el ModelAndView del Excel de las solicitudes de
//     * vacaciones por empleados
//     *
//     * @param idEmpleadosList listado de ids Empleado de los que se quiere hacer la
//     *                        consulta
//     * @param idRTsList       listado de ids Manager
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          estado de la solicitud de vacaciones
//     * @param response        El response entity
//     * @return The modelAndView of the Excel
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "')")
//    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTAADMIN_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getConsultaHorasTotalesExcel(@RequestParam List<Integer> idEmpleadosList,
//                                                     @RequestParam List<Integer> idRTsList,
//                                                     @RequestParam java.sql.Date fechaInicio,
//                                                     @RequestParam java.sql.Date fechaFin,
//                                                     @RequestParam String estado,
//                                                     HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        try {
//            return vacacionesService.getConsultaAdminExcel(idEmpleadosList, idRTsList, fechaInicio, fechaFin, estado,
//                    response, userLogged);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//    }
//
//    /**
//     * Metodo que devuelve el ModelAndView del Excel de las solicitudes de
//     * vacaciones por empleados
//     *
//     * @param idEmpleadosList listado de ids Empleado de los que se quiere hacer la
//     *                        consulta
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          estado de la solicitud de vacaciones
//     * @param response        El response entity
//     * @return The modelAndView of the Excel
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.DIRECTOR + "')")
//    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTADIRECTOR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getConsultaVacacionesDirectorExcel(@RequestParam List<Integer> idEmpleadosList,
//                                                           @RequestParam java.sql.Date fechaInicio,
//                                                           @RequestParam java.sql.Date fechaFin,
//                                                           @RequestParam String estado,
//                                                           HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        try {
//            return vacacionesService.getConsultaDirectorExcel(idEmpleadosList, fechaInicio, fechaFin, estado, response,
//                    userLogged);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//    }
//
//    /**
//     * Metodo que devuelve el ModelAndView del Excel de las solicitudes de
//     * vacaciones por empleados
//     *
//     * @param idEmpleadosList listado de ids Empleado de los que se quiere hacer la
//     *                        consulta
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          estado de la solicitud de vacaciones
//     * @param response        El response entity
//     * @return The modelAndView of the Excel
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.MANAGER + "')")
//    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTAMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getConsultaVacacionesManagerExcel(@RequestParam List<Integer> idEmpleadosList,
//                                                          @RequestParam java.sql.Date fechaInicio,
//                                                          @RequestParam java.sql.Date fechaFin,
//                                                          @RequestParam String estado,
//                                                          HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        try {
//            return vacacionesService.getConsultaManagerExcel(idEmpleadosList, fechaInicio, fechaFin, estado, response,
//                    userLogged);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//    }
//
//    /**
//     * Metodo que devuelve el ModelAndView del Excel de las solicitudes de
//     * vacaciones por empleados
//     *
//     * @param idEmpleadosList listado de ids Empleado de los que se quiere hacer la
//     *                        consulta
//     * @param idProyectos     listado con los identificadores de los proyectos de
//     *                        los que se quiere hacer la consulta
//     * @param fechaInicio     fecha de inicio de la consulta
//     * @param fechaFin        fecha de fin de la consulta
//     * @param estado          estado de la solicitud de vacaciones
//     * @param response        El response entity
//     * @return The modelAndView of the Excel
//     */
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "')")
//    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTART_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getConsultaVacacionesRTExcel(@RequestParam List<Integer> idEmpleadosList,
//                                                     @RequestParam List<Integer> idProyectos,
//                                                     @RequestParam java.sql.Date fechaInicio,
//                                                     @RequestParam java.sql.Date fechaFin,
//                                                     @RequestParam String estado,
//                                                     @RequestParam List<String> proyectos,
//                                                     HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//        try {
//            return vacacionesService.getConsultaRTExcel(idEmpleadosList, idProyectos, fechaInicio, fechaFin, estado,
//                    proyectos, response, userLogged);
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//    }

    @PostMapping(value = ApiConstants.VACACIONESCONTROLLER_EXPORTARCONSULTAPASADAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaDiasVacacionesPasadasExcel(@RequestParam Integer idCiaEmpleado,
                                                              @RequestParam List<Integer> idEmpleadosList,
                                                              @RequestParam List<Integer> idRTsList,
                                                              HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            checkCurrentUser(userLogged);
            checkUserCia(idCiaEmpleado);
            return vacacionesService.getConsultaDiasVacacionesPasadasExcel(idEmpleadosList, idRTsList, response,
                    userLogged);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////////// CHECKS
    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////// //////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    private void checkCurrentUser(String userLogin) throws IntranetException {
        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
    }

    private void checkUserCia(int idCiaEmpleado) throws IntranetException {
        if (idCiaEmpleado != SecurityUtils.getCurrentUserUidCia())
            throw new IntranetException(ErroresEnum.USER_LOGGED_IS_NOT_MANAGER_OF_EMPLOYEE);
    }
}
