package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.ia.CtEstadosImputacionesService;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.*;

@RestController
@RequestMapping(ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_PATH)
public class ImputacionesActividadController {

    private static final Logger log = LogManager.getLogger(ImputacionesActividadController.class);
    private static final String FINALLY_RESPONSE = "[{}] Response {}";
    private static final String ENTITY_NAME_IMPUTACIONES = "IA_IMPUTACIONES_ACTIVIDAD";

    private final ImputacionesActividadService imputacionesActividadService;

    private final EmpleadosService empleadosService;

    private final EmpleadosRepository empleadosRepository;

    private final ProyectoRepository proyectoRepository;

    private final CtEstadosImputacionesService ctEstadosImputacionesService;

    private final IaPeriodoImputacionesService iaPeriodoImputacionesService;

    private final IaImputacionesHorasService iaImputacionesHorasService;

    private final EmailService emailService;

    @Autowired
    public ImputacionesActividadController(ImputacionesActividadService imputacionesActividadService, EmpleadosService empleadosService,
                                           EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository, CtEstadosImputacionesService ctEstadosImputacionesService, IaPeriodoImputacionesService iaPeriodoImputacionesService, IaImputacionesHorasService iaImputacionesHorasService, EmailService emailService) {
        this.imputacionesActividadService = imputacionesActividadService;
        this.empleadosService = empleadosService;
        this.empleadosRepository = empleadosRepository;
        this.proyectoRepository = proyectoRepository;
        this.ctEstadosImputacionesService = ctEstadosImputacionesService;
        this.iaPeriodoImputacionesService = iaPeriodoImputacionesService;
        this.iaImputacionesHorasService = iaImputacionesHorasService;
        this.emailService = emailService;
    }

    /**
     * GET /api/ia/ia-por-semana
     * Devuelve los proyectos y las horas imputadas por día de un empleado en una semana concreta
     *
     * @param fechaInicio   fecha de inicio de la consulta
     * @param fechaFin      fecha de fin de la consulta
     * @param idCiaEmpleado id del empleado a consultar
     * @return - ResponseEntity con status 201 (Created) y body Array con proyectos y horas imputadas,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.USER + "')")
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IAPorSemanaDTO> getIAPorSemana(@RequestParam Date fechaInicio,
                                                         @RequestParam Date fechaFin,
                                                         @RequestParam Integer idCiaEmpleado)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        List<String> listRoles = SecurityUtils.getCurrentUser().getRoles().stream().map(r -> r.getNombre()).collect(Collectors.toList());

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        } else if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error("Sólo puede consultar su propia IA semanal {}", ImputacionesActividadController.class.getSimpleName());
            throw new IntranetException("No puede consultar la ia semanal de otro empleado" + ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get weekly ia on date range: {}/{}. With Employee:{} ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);

        try {
            IAPorSemanaDTO iaSemanal = imputacionesActividadService.getIAPorSemana
                    (fechaInicio, fechaFin, idCiaEmpleado);
            return new ResponseEntity<>(iaSemanal, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.toString(), e.getStackTrace()[0].getLineNumber());
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET /api/ia/ia-rechazada.
     * Devuelve las ias rechazadas de un empleado
     *
     * @param idCiaEmpleado id del empleado a consultar
     * @return - ResponseEntity con status 201 (Created) y body Array con proyectos y horas imputadas,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASRECHAZADAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IAPorSemanaDTO> getIARechazada(@RequestParam Date fechaInicio, @RequestParam Date fechaFin, @RequestParam Integer idCiaEmpleado)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            IAPorSemanaDTO iaRechazada = imputacionesActividadService.getIARechazada(idCiaEmpleado, fechaInicio, fechaFin);
            return new ResponseEntity<>(iaRechazada, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * POST  /ia/save-ia
     * Guarda las IA Semanales
     *
     * @return - ResponseEntity con status 201 (Created) Si se pudieron guardar las IA,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudieron guardar las IA
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIASEMANAL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> saveIA(@RequestBody ImputacionActividadDTO imputaciones, @RequestParam Integer controlVista) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin;
        userLogin = SecurityUtils.getCurrentUserLogin();
        log.info(controlVista);
        log.info("[{}] {} - Save IA", userLogin, RequestMethod.POST);


        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            boolean saveIA = imputacionesActividadService.saveIA(imputaciones, controlVista);
            return new ResponseEntity<>(saveIA, httpStatus);

        } catch (IntranetException e) {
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
     * POST  /ia/save-iaLargoPlazo
     * Guarda las imputaciones de Largo Plazo en un periodo de tiempo sin incluir los fines de semana
     *
     * @return - ResponseEntity con status 201 (Created) si se pudieron guardar las IA,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudieron guardar las IA
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIALARGOPLAZO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> saveIALargoPlazo(@RequestBody ImputacionLargoPlazoDTO imputacionLargoPlazo) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin;
        userLogin = SecurityUtils.getCurrentUserLogin();

        log.info("[{}] {} - Save IA Largo Plazo", userLogin, RequestMethod.POST);

        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            boolean saveIALargoPlazo = imputacionesActividadService.saveIALargoPlazo(imputacionLargoPlazo);
            return new ResponseEntity<>(saveIALargoPlazo, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error("No se ha podido imputar a Largo Plazo", e);
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLogin, httpStatus);
        }
    }

    /**
     * POST /api/ia/estadosImputacionesEmpleados
     * Devuelve los estados de las imputaciones
     *
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @param estado      estado a consultar
     * @param data        id del empleado a consultar
     * @return - ResponseEntity con status 201 (Created) y body Array con proyectos y horas imputadas,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ConsultaEstadoDTO>> getEstadosImputacionesEmpleados(@RequestParam Date fechaInicio,
                                                                                   @RequestParam Date fechaFin,
                                                                                   @RequestParam Integer estado,
                                                                                   @RequestBody List<Integer> data)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LOG_INFO + GET_WEEKLY_IA_ON_DATE_RANGE,
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), estado);

        try {
            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                    (fechaInicio, fechaFin, estado, data);
            return new ResponseEntity<>(consultaEstado, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.toString(), e.getStackTrace()[0].getLineNumber());
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * POST /api/ia/estadosImputacionesManager
     * Devuelve los estados de las imputaciones de los empleados de un mánager determinado
     *
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @param estado      estado a consultar
     * @param data        id del manager consultar
     * @return - ResponseEntity con status 201 (Created) y body Array con proyectos y horas imputadas,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ConsultaEstadoDTO>> getEstadosImputacionesManager(@RequestParam Date fechaInicio,
                                                                                 @RequestParam Date fechaFin,
                                                                                 @RequestParam Integer estado,
                                                                                 @RequestBody List<Integer> data)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get weekly ia on date range: {}/{}. With Status:{} ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), estado);

        try {
            List<Integer> idEmpleadosPorManager = new ArrayList<>();
            List<List<EmEmpleados>> empleadosPorManager = empleadosService.getAllEmpleadoPorManager(data);
            for (List<EmEmpleados> empleados : empleadosPorManager) {
                for (EmEmpleados empleado : empleados) {
                    idEmpleadosPorManager.add(empleado.getIdCiaEmpleado());
                }
            }
            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                    (fechaInicio, fechaFin, estado, idEmpleadosPorManager);
            return new ResponseEntity<>(consultaEstado, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.toString(), e.getStackTrace()[0].getLineNumber());
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * POST /api/ia/estadosImputacionesRt
     * Devuelve los estados de las imputaciones de los empleados de un rt determinado
     *
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @param estado      estado a consultar
     * @param data        id del rt consultar
     * @return - ResponseEntity con status 201 (Created) y body Array con proyectos y horas imputadas,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PostMapping(value = "/ia/estadosImputacionesRt", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ConsultaEstadoDTO>> getEstadosImputacionesRt(@RequestParam Date fechaInicio,
                                                                            @RequestParam Date fechaFin,
                                                                            @RequestParam Integer estado,
                                                                            @RequestBody List<Integer> data)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get weekly ia on date range: {}/{}. With Status:{} ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), estado);

        try {
            List<Integer> idEmpleadosPorRt = new ArrayList<>();
            List<EmEmpleados> empleadosPorRt = empleadosService.getAllEmpleadoPorRt(data);
            for (EmEmpleados empleado : empleadosPorRt) {
                idEmpleadosPorRt.add(empleado.getIdCiaEmpleado());
            }
            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                    (fechaInicio, fechaFin, estado, idEmpleadosPorRt);
            return new ResponseEntity<>(consultaEstado, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.toString(), e.getStackTrace()[0].getLineNumber());
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @GetMapping(value = "/ia/informes-productividad", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<InformesProductividadDTO>> getInformeProductividad(@RequestParam Date fechaInicio,
                                                                                  @RequestParam Date fechaFin,
                                                                                  @RequestParam(required = false)
                                                                                          List<Integer> idsCiaEmpleados,
                                                                                  @RequestParam(required = false)
                                                                                          List<Integer> idsProyectos,
                                                                                  @RequestParam(required = false)
                                                                                          List<Integer> idsUnidadesEjecucion,
                                                                                  @RequestParam boolean conActividad,
                                                                                  @RequestParam(required = false)
                                                                                          List<Integer> idsTiposActividad)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get productivity report on date range: {}/{}. With Activity:{} ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), conActividad);

        try {
            List<InformesProductividadDTO> informes = imputacionesActividadService.getProductivityReportOnDateRange
                    (fechaInicio, fechaFin, idsCiaEmpleados, idsProyectos, idsUnidadesEjecucion, conActividad,
                            idsTiposActividad);
            return new ResponseEntity<>(informes, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @GetMapping(value = "/ia/informes-productividad-exportar", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView exportInformesProductividad(@RequestParam Date fechaInicio,
                                                    @RequestParam Date fechaFin,
                                                    @RequestParam(required = false)
                                                            List<Integer> idsCiaEmpleados,
                                                    @RequestParam(required = false)
                                                            List<Integer> idsProyectos,
                                                    @RequestParam(required = false)
                                                            List<Integer> idsUnidadesEjecucion,
                                                    @RequestParam boolean conActividad,
                                                    @RequestParam(required = false)
                                                            List<Integer> idsTiposActividad,
                                                    HttpServletResponse response)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - get productivity report on date range: {}/{}. With Activity:{} ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), conActividad);

        try {
            List<InformesProductividadDTO> informes = imputacionesActividadService.getProductivityReportOnDateRange
                    (fechaInicio, fechaFin, idsCiaEmpleados, idsProyectos, idsUnidadesEjecucion, conActividad,
                            idsTiposActividad);
            return imputacionesActividadService.exportInformesProductividad(informes, fechaInicio, fechaFin, conActividad, response);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @GetMapping(value = "/ia/consulta-estado-exportar", produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView exportConsultaEstado(@RequestParam(required = false) List<Integer> idsCiaEmpleados,
                                             @RequestParam(required = false) List<String> nombreEmpleados,
                                             @RequestParam Date fechaInicio,
                                             @RequestParam Date fechaFin,
                                             @RequestParam(required = false) Integer idEstado,
                                             @RequestParam(required = false) String estado,
                                             HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - export Consulta Estado: {}/{}. ",
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate());

        try {
            List<Integer> idsEmpleados = idsCiaEmpleados;
            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                    (fechaInicio, fechaFin, idEstado, idsEmpleados);
            return imputacionesActividadService.exportConsultaEstado(consultaEstado, fechaInicio, fechaFin, idsCiaEmpleados, nombreEmpleados, estado, response);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /ia/consultas/admin
     * Devuelve las imputaciones de los empleados para que sean consultadas por un administrador
     *
     * @param idEmpleadoList        listado de ids de los empleados de los que se quiere hacer la consulta
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idManagerList         listado de ids de Managers
     * @param idRTList              listado de ids de Responsables Técnicos
     * @param idUnidadEjecucionList listado de ids de Unidades de Ejecución
     * @return - ResponseEntity con status 200 (OK) y body Map<String, List<ImputacionesProyectoDTO>>
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = "/ia/consultas/admin",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> getActivityAllocationRequestQueryAdmin(@RequestParam List<Integer> idEmpleadoList,
                                                                                                             @RequestParam java.sql.Date fechaInicio,
                                                                                                             @RequestParam java.sql.Date fechaFin,
                                                                                                             @RequestParam List<Integer> idManagerList,
                                                                                                             @RequestParam List<Integer> idRTList,
                                                                                                             @RequestParam List<Integer> idUnidadEjecucionList) {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get activity allocation request query admin", userLoggedIn, RequestMethod.GET);

            checkCurrentUser(userLoggedIn);

            Map<String, List<ImputacionesProyectoDTO>> result = imputacionesActividadService.getActivityAllocationRequestQueryAdmin(idEmpleadoList, fechaInicio, fechaFin, idManagerList, idRTList, idUnidadEjecucionList);

            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_IMPUTACIONES)).body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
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
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones por un administrador
     *
     * @param idEmpleadosList       listado de ids de los empleados de los que se quiere hacer la consulta
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idManagerList         listado de ids de Managers
     * @param idRTList              listado de ids de Responsables Técnicos
     * @param idUnidadEjecucionList listado de ids de Unidades de Ejecución
     * @param response              El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @PostMapping(value = "/ia/consultas/admin/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsAdminExcel(@RequestParam List<Integer> idEmpleadosList,
                                                 @RequestParam java.sql.Date fechaInicio,
                                                 @RequestParam java.sql.Date fechaFin,
                                                 @RequestParam List<Integer> idManagerList,
                                                 @RequestParam List<Integer> idRTList,
                                                 @RequestParam List<Integer> idUnidadEjecucionList,
                                                 @RequestBody List<String> managerAndRTNames,
                                                 HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get activity allocation excel request query admin", userLogged, RequestMethod.POST);

            checkCurrentUser(userLogged);

            return imputacionesActividadService.getConsultaAdminExcel(idEmpleadosList,
                    fechaInicio, fechaFin, idManagerList, idRTList, idUnidadEjecucionList, managerAndRTNames, response, userLogged);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas los estado de las validaciones
     *
     * @param fechaInicio   fecha de inicio de la consulta
     * @param fechaFin      fecha de fin de la consulta
     * @param idManagerList listado de ids de Managers
     * @param idRTList      listado de ids de Responsables Técnicos
     * @param response      El response entity
     * @return The modelAndView of the Excel
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @PostMapping(value = "/ia/consultas/estadoValidaciones/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsEstadoValidacionesExcel(@RequestParam java.sql.Date fechaInicio,
                                                              @RequestParam java.sql.Date fechaFin,
                                                              @RequestParam List<Integer> idManagerList,
                                                              @RequestParam List<Integer> idRTList,
                                                              HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get activity allocation excel request query admin", userLogged, RequestMethod.POST);
            checkCurrentUser(userLogged);
            return imputacionesActividadService.getStatusValidationsExcel(fechaInicio, fechaFin, idManagerList, idRTList, response, userLogged);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * GET  /ia/consultas/manager
     * Devuelve las imputaciones de los empleados para que sean consultadas por un manager
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return - ResponseEntity con status 200 (OK) y body Map<String, List<ImputacionesProyectoDTO>>
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.MANAGER + "') ")
    @GetMapping(value = "/ia/consultas/manager",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> getActivityAllocationRequestQueryManager(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                                                                                               @RequestParam java.sql.Date fechaInicio,
                                                                                                               @RequestParam java.sql.Date fechaFin,
                                                                                                               @RequestParam(required = false) List<Integer> idProyectoList,
                                                                                                               @RequestParam(required = false) List<Integer> idUnidadEjecucionList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get activity allocation request query manager", userLoggedIn, RequestMethod.GET);

            checkCurrentUser(userLoggedIn);

            Map<String, List<ImputacionesProyectoDTO>> result = imputacionesActividadService.getActivityAllocationRequestQueryManager(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);

            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_IMPUTACIONES)).body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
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
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones por un manager
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @param response              El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.MANAGER + "') ")
    @PostMapping(value = "/ia/consultas/manager/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsManagerExcel(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                                   @RequestParam java.sql.Date fechaInicio,
                                                   @RequestParam java.sql.Date fechaFin,
                                                   @RequestParam(required = false) List<Integer> idProyectoList,
                                                   @RequestParam(required = false) List<Integer> idUnidadEjecucionList,
                                                   HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get activity allocation excel request query manager", userLogged, RequestMethod.POST);

            checkCurrentUser(userLogged);

            return imputacionesActividadService.getConsultaManagerExcel(idEmpleadoList,
                    fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList, response, userLogged);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * GET  /ia/consultas/RT
     * Devuelve las imputaciones de los empleados para que sean consultadas por un responsable técnico
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return - ResponseEntity con status 200 (OK) y body Map<Integer, List<ImputacionesProyectoDTO>>
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "') ")
    @GetMapping(value = "/ia/consultas/RT",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> getActivityAllocationRequestQueryRT(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                                                                                          @RequestParam java.sql.Date fechaInicio,
                                                                                                          @RequestParam java.sql.Date fechaFin,
                                                                                                          @RequestParam(required = false) List<Integer> idProyectoList,
                                                                                                          @RequestParam(required = false) List<Integer> idUnidadEjecucionList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get activity allocation request query RT", userLoggedIn, RequestMethod.GET);

            checkCurrentUser(userLoggedIn);

            Map<String, List<ImputacionesProyectoDTO>> result = imputacionesActividadService.getActivityAllocationRequestQueryRT(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);

            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_IMPUTACIONES)).body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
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
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones por un responsable técnico
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @param response              El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "') ")
    @PostMapping(value = "/ia/consultas/RT/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsRTExcel(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                              @RequestParam java.sql.Date fechaInicio,
                                              @RequestParam java.sql.Date fechaFin,
                                              @RequestParam(required = false) List<Integer> idProyectoList,
                                              @RequestParam(required = false) List<Integer> idUnidadEjecucionList,
                                              HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get activity allocation excel request query RT", userLogged, RequestMethod.POST);

            checkCurrentUser(userLogged);

            return imputacionesActividadService.getConsultaRTExcel(idEmpleadoList,
                    fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList, response, userLogged);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * GET  /ia/consultas/RC
     * Devuelve las imputaciones de los empleados para que sean consultadas por un responsable comercial
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return - ResponseEntity con status 200 (OK) y body Map<Integer, List<ImputacionesProyectoDTO>>
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.COMERCIAL + "') ")
    @GetMapping(value = "/ia/consultas/RC", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> getActivityAllocationRequestQueryRC(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                                                                                          @RequestParam java.sql.Date fechaInicio,
                                                                                                          @RequestParam java.sql.Date fechaFin,
                                                                                                          @RequestParam(required = false) List<Integer> idProyectoList,
                                                                                                          @RequestParam(required = false) List<Integer> idUnidadEjecucionList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get activity allocation request query RC", userLoggedIn, RequestMethod.GET);

            checkCurrentUser(userLoggedIn);

            Map<String, List<ImputacionesProyectoDTO>> result = imputacionesActividadService.getActivityAllocationRequestQueryRC(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);

            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_IMPUTACIONES)).body(result);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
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
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones por un responsable comercial
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @param response              El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.COMERCIAL + "') ")
    @PostMapping(value = "/ia/consultas/RC/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsRCExcel(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                              @RequestParam java.sql.Date fechaInicio,
                                              @RequestParam java.sql.Date fechaFin,
                                              @RequestParam(required = false) List<Integer> idProyectoList,
                                              @RequestParam(required = false) List<Integer> idUnidadEjecucionList,
                                              HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get activity allocation excel request query RC", userLogged, RequestMethod.POST);

            checkCurrentUser(userLogged);

            return imputacionesActividadService.getConsultaRCExcel(idEmpleadoList,
                    fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList, response, userLogged);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

    /**
     * GET  /ia/consultas/validador
     * Devuelve las imputaciones de los empleados para que sean consultadas por un validador
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @return - ResponseEntity con status 200 (OK) y body Map<String, List<ImputacionesProyectoDTO>>
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.VALIDADOR + "') ")
    @GetMapping(value = "/ia/consultas/validador",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> getActivityAllocationRequestQueryValidador(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                                                                                                 @RequestParam java.sql.Date fechaInicio,
                                                                                                                 @RequestParam java.sql.Date fechaFin,
                                                                                                                 @RequestParam(required = false) List<Integer> idProyectoList,
                                                                                                                 @RequestParam(required = false) List<Integer> idUnidadEjecucionList) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get activity allocation request query manager", userLoggedIn, RequestMethod.GET);
            checkCurrentUser(userLoggedIn);
            Map<String, List<ImputacionesProyectoDTO>> result = imputacionesActividadService.getActivityAllocationRequestQueryValidador(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList);
            return ResponseEntity.ok().headers(HeaderUtil.createAlert(ENTITY_NAME_IMPUTACIONES)).body(result);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas de validador
     *
     * @param idEmpleadoList        lista con los empleados de los que se desea obtener información
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idProyectoList        lista con los proyectos sobre los que se desea realizar la consulta
     * @param idUnidadEjecucionList lista con las unidades de ejecución sobre las que se desea realizar la consulta
     * @param response              El response entity
     * @return The modelAndView of the Excel
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.VALIDADOR + "') ")
    @PostMapping(value = "/ia/consultas/validador/exportarInforme",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsValidadorExcel(@RequestParam(required = false) List<Integer> idEmpleadoList,
                                                     @RequestParam java.sql.Date fechaInicio,
                                                     @RequestParam java.sql.Date fechaFin,
                                                     @RequestParam(required = false) List<Integer> idProyectoList,
                                                     @RequestParam(required = false) List<Integer> idUnidadEjecucionList,
                                                     HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get activity allocation excel request query Validator", userLogged, RequestMethod.POST);

            checkCurrentUser(userLogged);

            return imputacionesActividadService.exportConsultaValidador(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList, response);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }


    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////  CHECKS  //////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    private void checkCurrentUser(String userLogin) throws IntranetException {
        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
    }


    /**
     * Consulta Estado IAs
     **/
    @GetMapping(value = "/ia/getEstados", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtEstadosImputaciones>> getEstados() throws IntranetException {


        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<CtEstadosImputaciones> estados = ctEstadosImputacionesService.getAll();
            return new ResponseEntity<>(estados, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * /** Consulta IAs empleado con estado
     **/
    @GetMapping(value = "/ia/IAempleadosEstado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IAsPasadasDTO>> getIaEstados(@RequestParam Integer idCiaEmpleado,
                                                            @RequestParam java.sql.Date fechaInicio,
                                                            @RequestParam java.sql.Date fechaFin,
                                                            @RequestParam List<Integer> estadosIAs) throws IntranetException {


        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer userIdCia = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;
        //comprueba que el empleado que ha iniciado consulta su propia IA
        if (userIdCia == null || userIdCia != idCiaEmpleado.intValue()) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<IAsPasadasDTO> ias = iaPeriodoImputacionesService.getData(idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }


    /**
     * /** Consulta IAs empleado con estado
     **/
    @GetMapping(value = "/ia/AllIAempleadosEstado", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IaPeriodoImputaciones>> getAllIaEstados(@RequestParam List<Integer> estadosIAs) throws IntranetException {


        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            List<IaPeriodoImputaciones> ias = iaPeriodoImputacionesService.getDataWithOutDates(idCiaEmpleado, estadosIAs);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * Método para devolver los estados de las validaciones por Managers
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idsManagers una lista con los ids de los managers
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = "/ia/status/validationsManagers", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<EstadoValidacionManagerDTO>> getSatusManagers(@RequestParam Date fechaInicio,
                                                                      @RequestParam Date fechaFin,
                                                                      @RequestParam List<Integer> idsManagers) throws IntranetException {

        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (empleadoLogeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<EstadoValidacionManagerDTO> ias = imputacionesActividadService.getValidationsManagers(fechaInicio, fechaFin, idsManagers);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    @GetMapping(value = "/ia/periodos/managers", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<LinkedHashSet<String>> getFechassManagers(@RequestParam Date fechaInicio,
                                                             @RequestParam Date fechaFin) throws IntranetException {

        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (empleadoLogeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            LinkedHashSet<String> fechas = imputacionesActividadService.getPeriodosValidaciones(fechaInicio, fechaFin);
            return new ResponseEntity<>(fechas, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * Método para devolver los estados de las validaciones por Responsables Técnicos
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idsRT       una lista con los ids de los responsables técnicos
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = "/ia/status/validationsRT", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<EstadoValidacionRTDTO>> getSatusRT(@RequestParam Date fechaInicio,
                                                           @RequestParam Date fechaFin,
                                                           @RequestParam List<Integer> idsRT) throws IntranetException {

        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (empleadoLogeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<EstadoValidacionRTDTO> ias = imputacionesActividadService.getValidationsRT(fechaInicio, fechaFin, idsRT);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }


    ///////////////////////////////////////Migración///////////////////////////////////////////

    /**
     * GET  /ia/migracion
     * Activa el proceso de migracion de los datos de ia
     */
    @GetMapping(value = "/ia/migracion",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> migracionV2() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - V2 IA migration called", userLogin, RequestMethod.GET);
            Integer result = imputacionesActividadService.migrarDatosV2();
            return new ResponseEntity<>(HttpStatus.OK);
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

    /////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Consulta IAs empleado con estado
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') ")
    @GetMapping(value = "/ia/AllIAsEmployeesStateAdmin", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ImputacionesProyectoDTO>> allIAsEmployeesStateAdmin(
            @RequestParam java.sql.Date fechaInicio,
            @RequestParam java.sql.Date fechaFin,
            @RequestParam(required = false) List<Integer> estadosIAs) throws IntranetException {

        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        HttpStatus httpStatus = HttpStatus.OK;

        if (empleadoLogeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            List<ImputacionesProyectoDTO> ias = iaPeriodoImputacionesService.getIaAdmin(fechaInicio, fechaFin, estadosIAs);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * GET api/ia/pendientesValidarPasado
     * método para recuperar las IAs pendientes de periodos anteriores
     */
    @GetMapping(value = "/ia/imputacionesPendientesManager", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, Map<Integer, Map<String, List<ValidacionIAsHorasDTO>>>>> getAllIAsFromPastManager(@RequestParam Integer idEstadoImputacion,
                                                                                                                         String vistaOrigen) throws IntranetException {
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            Map<Integer, Map<Integer, Map<String, List<ValidacionIAsHorasDTO>>>> ias = iaPeriodoImputacionesService.getImputacionesPendientesValidar(idEstadoImputacion, vistaOrigen);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * GET /api/ia/consultas/getImputationOtherProjects
     * método para consultar las IAs pendientes de validar en un período
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @GetMapping(value = "/ia/consultas/infoOtherProjects", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> getImputationOtherProjects(@RequestParam Date fechaInicio,
                                                                                                              @RequestParam Date fechaFin,
                                                                                                              String vistaOrigen) throws IntranetException {

        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> iasOtherProjects = iaPeriodoImputacionesService.getImputationOtherProjectsInfo(fechaInicio, fechaFin, vistaOrigen);
            return new ResponseEntity<>(iasOtherProjects, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }


    /**
     * GET /api/ia/validacionDeImputaciones
     * método para consultar las IAs pendientes de validar en un período
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @GetMapping(value = "/ia/validacionDeImputaciones", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> getAllIAsForValidationByWeek(@RequestParam java.sql.Date fechaInicio,
                                                                                                                @RequestParam java.sql.Date fechaFin,
                                                                                                                @RequestParam Integer idEstadoImputacion, String vistaOrigen) throws IntranetException {


        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> ias = iaPeriodoImputacionesService.getImputacionesByPeriodAndState(fechaInicio, fechaFin, idEstadoImputacion, vistaOrigen);
            return new ResponseEntity<>(ias, httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, idCiaEmpleado, httpStatus);
        }
    }

    /**
     * POST /api/ia/validarImputacion
     * método para actualizar el estado de una imputacion a proyecto a validada o rechazada
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PostMapping(value = "/ia/validarImputacion", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> validateIA(@RequestBody List<IaImputacionesHoras> ias, @RequestParam Boolean estado, @RequestParam String comentario)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<Integer> listaIdImputacion = new ArrayList<>();
            for (IaImputacionesHoras ia : ias) {
                if (!listaIdImputacion.contains(ia.getIdImputacionProyecto())) {
                    listaIdImputacion.add(ia.getIdImputacionProyecto());
                }
            }

            iaPeriodoImputacionesService.validateIAByIdImputacionProyecto(listaIdImputacion, estado, comentario);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.toString(), e.getStackTrace()[0].getLineNumber());
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * /** Consulta empleados que no han imputado esta semana a un proyecto pero sí en las dos anteriores
     **/
    @GetMapping(value = "/ia/empleadosSinImputacion", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosSinImputacion(@RequestParam Integer idProyecto,
                                                                       @RequestParam String fechaInicio,
                                                                       @RequestParam String fechaFin) throws IntranetException {


        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            List<EmEmpleados> empleadosSinImputacion = iaImputacionesHorasService.getEmpleadosSinImputacion(idProyecto, fechaInicio, fechaFin);
            return new ResponseEntity<>(empleadosSinImputacion, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * /** Método que envía un correo al empleado que seleccione el PL para recordarle realizar una imputación
     **/
    @GetMapping(value = "/ia/enviarEmailRecordatorio", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> enviarEmailRecordatorio(@RequestParam Integer idCiaEmpleado,
                                                              @RequestParam Integer idProyecto,
                                                              @RequestParam String fechaInicio,
                                                              @RequestParam String fechaFin) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleadoLoggeado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleadoLoggeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
            PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
            emailService.emailRecordatorioRellenarIA(userLoggedIn, empleado, proyecto, fechaInicio, fechaFin);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * /** Método que envía un correo de aviso a un empleado al que se le ha rechazo una imputación
     **/
    @GetMapping(value = "/ia/enviarEmailAvisoRechazo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> enviarEmailAvisoRechazo(@RequestParam Integer idCiaEmpleado,
                                                              @RequestParam Integer idProyecto,
                                                              @RequestParam String fechaInicio,
                                                              @RequestParam String fechaFin,
                                                              @RequestParam String motivoRechazo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleadoLoggeado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleadoLoggeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
            PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
            emailService.emailAvisoRechazoIA(userLoggedIn, empleado, proyecto, fechaInicio, fechaFin, motivoRechazo);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }

    /**
     * /** Método que envía un correo de aviso al mánager o RT de que el empleado ha modificado una IA Rechazada
     **/
    @GetMapping(value = "/ia/enviarEmailAvisoIARechazadaEditada", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> enviarEmailAvisoIARechazadaEditada(@RequestParam Integer idCiaManager,
                                                                         @RequestParam List<Integer> idsProyectos,
                                                                         @RequestParam String fechaInicio,
                                                                         @RequestParam String fechaFin) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogeado = SecurityUtils.getCurrentUser();
        Integer idCiaEmpleadoLoggeado = empleadoLogeado.getIdCiaEmpleado();
        HttpStatus httpStatus = HttpStatus.OK;

        if (idCiaEmpleadoLoggeado == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            EmEmpleados empleadoManager = empleadosRepository.findByIdCiaEmpleado(idCiaManager);
            for (Integer idProyecto : idsProyectos) {
                PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
                if (idProyecto == 0) {
                    emailService.emailAvisoManagerRtIARechazadaEditada(userLoggedIn, empleadoManager, proyecto, fechaInicio, fechaFin);
                } else {
                    emailService.emailAvisoManagerRtIARechazadaEditada(userLoggedIn, proyecto.getResponsableTecnico(), proyecto, fechaInicio, fechaFin);
                    emailService.emailAvisoManagerRtIARechazadaEditada(userLoggedIn, empleadoManager, proyecto, fechaInicio, fechaFin);
                }

            }
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, empleadoLogeado, httpStatus);
        }
    }
}
