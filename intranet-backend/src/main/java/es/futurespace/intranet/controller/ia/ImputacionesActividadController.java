package es.futurespace.intranet.controller.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.ia.CtEstadosImputacionesService;
import es.futurespace.intranet.service.ia.IaImputacionesHorasService;
import es.futurespace.intranet.service.ia.IaPeriodoImputacionesService;
import es.futurespace.intranet.service.ia.ImputacionesActividadService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.*;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.*;
import static es.futurespace.intranet.utils.enums.ErroresEnum.EMPLOYEE_NOT_FOUND;

@RestController
@RequestMapping(ApiConstants.IACONTROLLER_PATH)
@Log4j2
public class ImputacionesActividadController {

    private final ImputacionesActividadService imputacionesActividadService;
    private final EmpleadosService empleadosService;
    private final EmpleadosRepository empleadosRepository;
    private final ProyectoRepository proyectoRepository;
    private final CtEstadosImputacionesService ctEstadosImputacionesService;
    private final IaPeriodoImputacionesService iaPeriodoImputacionesService;
    private final IaImputacionesHorasService iaImputacionesHorasService;
    private final EmailService emailService;

    public ImputacionesActividadController(ImputacionesActividadService imputacionesActividadService, EmpleadosService empleadosService,
                                           EmpleadosRepository empleadosRepository, ProyectoRepository proyectoRepository,
                                           CtEstadosImputacionesService ctEstadosImputacionesService, IaPeriodoImputacionesService iaPeriodoImputacionesService,
                                           IaImputacionesHorasService iaImputacionesHorasService, EmailService emailService) {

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
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMANAL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IAPorSemanaDTO> getIAPorSemana(@RequestParam Date fechaInicio,
                                                         @RequestParam Date fechaFin,
                                                         @RequestParam Integer idCiaEmpleado,
                                                         @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        List<String> listRoles = SecurityUtils.getCurrentUser().getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LOG_ERROR_CONSULTAIA, userLoggedIn,RequestMethod.GET,ImputacionesActividadController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_NO_PUEDE_CONSULTAR_IA + ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_WEEKLYIAONRANGE,
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);

        log.info(LogConstants.LOG_GET_WEEKLYIAONRANGE, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);
        IAPorSemanaDTO iaSemanal = imputacionesActividadService.getIAPorSemana(fechaInicio, fechaFin, idCiaEmpleado);



        /**** OJO A ESTO --> se consigue el "idImputacionProyecto" para poder pasarlo a "saveIA" *******************/
        //iaSemanal.setIdPeriodoImputacion(iaSemanal.getImputacionesProyectos().get(0).getIdImputacionProyecto());
        /**********************************************************************************************************/



        return new ResponseEntity<>(iaSemanal, HttpStatus.OK);
    }

    /**
     * Método que devuelve una lista de objetos del tipo "IAPorSemanaDTO" para conocer las vacaciones por semana.
     * @param fechaInicio
     * @param fechaFin
     * @param idCiaEmpleado
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVACACIONESIASEMANAL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public List <IAPorSemanaDTO> getIAVacacionesPorSemana(@RequestParam Date fechaInicio,
                                                          @RequestParam Date fechaFin,
                                                          @RequestParam Integer idCiaEmpleado,
                                                          @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<String> listRoles = SecurityUtils.getCurrentUser().getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

        if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LOG_ERROR_CONSULTAIA, userLoggedIn,RequestMethod.GET,ImputacionesActividadController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_NO_PUEDE_CONSULTAR_IA + ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_WEEKLYIAONRANGE,
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);

        log.info(LogConstants.LOG_GET_WEEKLYIAONRANGE, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);
        return imputacionesActividadService.getIAVacacionesPorSemana(fechaInicio, fechaFin, idCiaEmpleado);
    }

    /**
     * Método que devuelve una lista de objetos del tipo "IAPorSemanaDTO" para conocer los permisos por semana.
     * @param fechaInicio
     * @param fechaFin
     * @param idCiaEmpleado
     * @return
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERMISOSIASEMANAL_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public List <IAPorSemanaDTO> getIAPermisosPorSemana(@RequestParam Date fechaInicio,
                                                        @RequestParam Date fechaFin,
                                                        @RequestParam Integer idCiaEmpleado,
                                                        @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<String> listRoles = SecurityUtils.getCurrentUser().getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

        if (!listRoles.contains("ROLE_ADMIN") && userUidCia != idCiaEmpleado.intValue()) {
            log.error(LOG_ERROR_CONSULTAIA, userLoggedIn,RequestMethod.GET,ImputacionesActividadController.class.getSimpleName());
            throw new IntranetException(ErrorConstants.MSGERROR_NO_PUEDE_CONSULTAR_IA + ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_WEEKLYIAONRANGE,
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);

        log.info(LogConstants.LOG_GET_WEEKLYIAONRANGE, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), idCiaEmpleado);
        return imputacionesActividadService.getIAPermisosPorSemana(fechaInicio, fechaFin, idCiaEmpleado);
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
    public ResponseEntity<IAPorSemanaDTO> getIARechazada(@RequestParam Date fechaInicio, @RequestParam Date fechaFin, @RequestParam Integer idCiaEmpleado,@RequestParam Integer userLoggedSecure)
            throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        IAPorSemanaDTO iaRechazada = imputacionesActividadService.getIARechazada(idCiaEmpleado, fechaInicio, fechaFin);
        return new ResponseEntity<>(iaRechazada, HttpStatus.OK);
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
    public ResponseEntity<Boolean> saveIA(@RequestBody ImputacionActividadDTO imputaciones, @RequestParam Integer controlVista,@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_SAVE_IA, userLoggedIn, RequestMethod.POST);
            Boolean saveIA = imputacionesActividadService.saveIA(imputaciones, controlVista);
            return new ResponseEntity<>(saveIA, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    public ResponseEntity<Boolean> saveIALargoPlazo(@RequestBody ImputacionLargoPlazoDTO imputacionLargoPlazo,@RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_SAVE_IALARGOPLAZO, userLoggedIn, RequestMethod.POST);
            boolean saveIALargoPlazo = imputacionesActividadService.saveIALargoPlazo(imputacionLargoPlazo);
            return new ResponseEntity<>(saveIALargoPlazo, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
                                                                                   @RequestBody List<Integer> data,
                                                                                   @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        log.info(LOG_INFO + GET_WEEKLY_IA_ON_DATE_RANGE,
                userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), estado);
        List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                (fechaInicio, fechaFin, estado, data);
        return new ResponseEntity<>(consultaEstado, HttpStatus.OK);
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
                                                                                 @RequestBody List<Integer> data,
                                                                                 @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_GET_WEEKLYIAONRANGE_STATUS, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), estado);

            List<Integer> idEmpleadosPorManager = new ArrayList<>();
            List<List<EmEmpleados>> empleadosPorManager = empleadosService.getAllEmpleadoPorManager(data);
            for (List<EmEmpleados> empleados : empleadosPorManager) {
                for (EmEmpleados empleado : empleados) {
                    idEmpleadosPorManager.add(empleado.getIdCiaEmpleado());
                }
            }

            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.
                    getEstadosImputacionesEmpleados(fechaInicio, fechaFin, estado, idEmpleadosPorManager);
            return new ResponseEntity<>(consultaEstado, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOSIMPUTACIONESRT_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ConsultaEstadoDTO>> getEstadosImputacionesRt(@RequestParam Date fechaInicio,
                                                                            @RequestParam Date fechaFin,
                                                                            @RequestParam Integer estado,
                                                                            @RequestBody List<Integer> data,
                                                                            @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_GET_WEEKLYIAONRANGE_STATUS, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), estado);

            List<Integer> idEmpleadosPorRt = new ArrayList<>();
            List<EmEmpleados> empleadosPorRt = empleadosService.getAllEmpleadoPorRt(data);
            for (EmEmpleados empleado : empleadosPorRt) {
                idEmpleadosPorRt.add(empleado.getIdCiaEmpleado());
            }

            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                    (fechaInicio, fechaFin, estado, idEmpleadosPorRt);
            return new ResponseEntity<>(consultaEstado, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERINFORMESPRODUCTIVIDAD_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<InformesProductividadDTO>> getInformeProductividad(@RequestParam Date fechaInicio,
                                                                                  @RequestParam Date fechaFin,
                                                                                  @RequestParam(required = false) List<Integer> idsCiaEmpleados,
                                                                                  @RequestParam(required = false) List<Integer> idsProyectos,
                                                                                  @RequestParam(required = false) List<Integer> idsUnidadesEjecucion,
                                                                                  @RequestParam(required = false) List<Integer> lineasNegocio,
                                                                                  @RequestParam boolean conActividad,
                                                                                  @RequestParam(required = false) List<Integer> idsTiposActividad,
                                                                                  @RequestParam Integer userLoggedSecure) throws IntranetException {

        /*************************************************************
         * Modificación: se ha añadido el campo de Línea de Negocio. *
         *************************************************************/
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        log.info(LOG_GET_PRODUCTIVITYONRANGE, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), conActividad);
        List<InformesProductividadDTO> informes = imputacionesActividadService.getProductivityReportOnDateRange
                (fechaInicio, fechaFin, idsCiaEmpleados, idsProyectos, idsUnidadesEjecucion, lineasNegocio, conActividad,
                        idsTiposActividad);
        return new ResponseEntity<>(informes, HttpStatus.OK);
    }

    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARINFORMESPRODUCTIVIDAD_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView exportInformesProductividad(@RequestParam Date fechaInicio,
                                                    @RequestParam Date fechaFin,
                                                    @RequestParam(required = false) List<Integer> idsCiaEmpleados,
                                                    @RequestParam(required = false) List<Integer> idsProyectos,
                                                    @RequestParam(required = false) List<Integer> idsUnidadesEjecucion,
                                                    @RequestParam(required = false) List<Integer> lineasNegocio,
                                                    @RequestParam boolean conActividad,
                                                    @RequestParam(required = false) List<Integer> idsTiposActividad,
                                                    HttpServletResponse response,
                                                    @RequestParam Integer userLoggedSecure) throws IntranetException {

        /*************************************************************
         * Modificación: se ha añadido el campo de Línea de Negocio. *
         *************************************************************/
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        log.info(LOG_GET_PRODUCTIVITYONRANGE, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate(), conActividad);

        List<InformesProductividadDTO> informes = imputacionesActividadService.getProductivityReportOnDateRange
                (fechaInicio, fechaFin, idsCiaEmpleados, idsProyectos, idsUnidadesEjecucion, lineasNegocio, conActividad,
                        idsTiposActividad);
        return imputacionesActividadService.exportInformesProductividad(informes, fechaInicio, fechaFin, conActividad, response);
    }

    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARCONSULTAESTADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView exportConsultaEstado(@RequestParam(required = false) List<Integer> idsCiaEmpleados,
                                             @RequestParam(required = false) List<String> nombreEmpleados,
                                             @RequestParam Date fechaInicio,
                                             @RequestParam Date fechaFin,
                                             @RequestParam(required = false) Integer idEstado,
                                             @RequestParam(required = false) String estado,
                                             HttpServletResponse response,
                                             @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_EXPORT_CONSULTAESTADO, userLoggedIn, RequestMethod.GET, fechaInicio.toLocalDate(), fechaFin.toLocalDate());

            List<ConsultaEstadoDTO> consultaEstado = imputacionesActividadService.getEstadosImputacionesEmpleados
                    (fechaInicio, fechaFin, idEstado, idsCiaEmpleados);
            return imputacionesActividadService.exportConsultaEstado(consultaEstado, fechaInicio, fechaFin, idsCiaEmpleados, nombreEmpleados, estado, response);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * GET  /ia/consultas/{originView}
     * Devuelve las imputaciones de los empleados para que sean consultadas
     *
     * @param originView            vista origen
     * @param idEmpleadoList        listado de ids de los empleados de los que se quiere hacer la consulta
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idManagerList         listado de ids de Managers
     * @param idRTList              listado de ids de Responsables Técnicos
     * @param idProyectoList        listado de ids de Proyectos
     * @param idUnidadEjecucionList listado de ids de Unidades de Ejecución
     * @return - ResponseEntity con status 200 (OK) y body Map<String, List<ImputacionesProyectoDTO>>
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet Exception,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, List<ImputacionesProyectoDTO>>> getActivityAllocationRequestQuery(@PathVariable String originView,
                                                                                                        @RequestParam(required = false) List<Integer> idEmpleadoList,
                                                                                                        @RequestParam java.sql.Date fechaInicio,
                                                                                                        @RequestParam java.sql.Date fechaFin,
                                                                                                        @RequestParam(required = false) List<Integer> idManagerList,
                                                                                                        @RequestParam(required = false) List<Integer> idRTList,
                                                                                                        @RequestParam(required = false) List<Integer> idProyectoList,
                                                                                                        @RequestParam(required = false) List<Integer> idUnidadEjecucionList,
                                                                                                        @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_ACTIVITYALLOCATION_REQ, userLoggedIn, RequestMethod.GET);
            Map<String, List<ImputacionesProyectoDTO>> result = imputacionesActividadService.getActivityAllocationRequestQuery(originView,
                    idEmpleadoList, fechaInicio, fechaFin, idManagerList, idRTList, idProyectoList, idUnidadEjecucionList);
            return ResponseEntity.ok().headers(HeaderUtil.createAlert(IasConstants.ENTITY_NAME_IMPUTACIONES)).body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas de imputaciones
     *
     * @param originView            vista origen
     * @param idEmpleadosList       listado de ids de los empleados de los que se quiere hacer la consulta
     * @param fechaInicio           fecha de inicio de la consulta
     * @param fechaFin              fecha de fin de la consulta
     * @param idManagerList         listado de ids de Managers
     * @param idRTList              listado de ids de Responsables Técnicos
     * @param idProyectoList        listado de ids de Proyectos
     * @param idUnidadEjecucionList listado de ids de Unidades de Ejecución
     * @param managerAndRTNames     listado del nombre de manager y rts
     * @param response              El response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARIMPUTACIONESEMPLEADOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsExcel(@PathVariable String originView,
                                            @RequestParam(required = false) List<Integer> idEmpleadosList,
                                            @RequestParam java.sql.Date fechaInicio,
                                            @RequestParam java.sql.Date fechaFin,
                                            @RequestParam(required = false) List<Integer> idManagerList,
                                            @RequestParam(required = false) List<Integer> idRTList,
                                            @RequestParam(required = false) List<Integer> idProyectoList,
                                            @RequestParam(required = false) List<Integer> idUnidadEjecucionList,
                                            @RequestBody(required = false) List<String> managerAndRTNames,
                                            HttpServletResponse response,
                                            @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_ACTIVITYALLOCATION_EXCEL_REQ, userLoggedIn, RequestMethod.POST);
            return imputacionesActividadService.getConsultaExcel(originView, idEmpleadosList,
                    fechaInicio, fechaFin, idManagerList, idRTList, idProyectoList, idUnidadEjecucionList, managerAndRTNames, response, userLoggedIn);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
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
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_EXPORTARESTADOVALIDACIONES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getConsultaIAsEstadoValidacionesExcel(@RequestParam java.sql.Date fechaInicio,
                                                              @RequestParam java.sql.Date fechaFin,
                                                              @RequestParam List<Integer> idManagerList,
                                                              @RequestParam List<Integer> idRTList,
                                                              HttpServletResponse response,
                                                              @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        try {
            log.info(LOG_ACTIVITYALLOCATION_EXCEL_REQ_ADMIN, userLogged, RequestMethod.POST);
            return imputacionesActividadService.getStatusValidationsExcel(fechaInicio, fechaFin, idManagerList,
                    idRTList, response, userLogged);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Consulta Estado IAs
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOIAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtEstadosImputaciones>> getEstados(@RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }

        return new ResponseEntity<>(ctEstadosImputacionesService.getAll(), HttpStatus.OK);
    }

    /**
     * /** Consulta IAs empleado con estado
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIASEMPLEADOESTADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IAsPasadasDTO>> getIaEstados(@RequestParam Integer idCiaEmpleado,
                                                            @RequestParam java.sql.Date fechaInicio,
                                                            @RequestParam java.sql.Date fechaFin,
                                                            @RequestParam List<Integer> estadosIAs) throws IntranetException {

        Integer userIdCia = SecurityUtils.getCurrentUserUidCia();
        if (userIdCia != idCiaEmpleado.intValue()) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<IAsPasadasDTO> ias = iaPeriodoImputacionesService.getData(idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
            return new ResponseEntity<>(ias, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        }
    }


    /**
     * /** Consulta IAs empleado con estado
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERTODASIASEMPLEADOESTADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IaPeriodoImputaciones>> getAllIaEstados(@RequestParam List<Integer> estadosIAs,@RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(iaPeriodoImputacionesService.getDataWithOutDates(SecurityUtils.getCurrentUserUidCia(), estadosIAs));
    }

    /**
     * Método para devolver los estados de las validaciones por Managers
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idsManagers una lista con los ids de los managers
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONESMANAGERS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<EstadoValidacionManagerDTO>> getSatusManagers(@RequestParam Date fechaInicio,
                                                                      @RequestParam Date fechaFin,
                                                                      @RequestParam List<Integer> idsManagers,
                                                                      @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(imputacionesActividadService.getValidationsManagers(fechaInicio, fechaFin, idsManagers));
    }

    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSMANAGERS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<LinkedHashSet<String>> getFechasManagers(@RequestParam Date fechaInicio,
                                                            @RequestParam Date fechaFin) {
        return ResponseEntity.ok(imputacionesActividadService.getPeriodosValidaciones(fechaInicio, fechaFin));
    }

    /**
     * Método para devolver los estados de las validaciones por Responsables Técnicos
     *
     * @param fechaInicio fecha donde comienza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idsRT       una lista con los ids de los responsables técnicos
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERESTADOVALIDACIONRT_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<EstadoValidacionRTDTO>> getSatusRT(@RequestParam Date fechaInicio,
                                                           @RequestParam Date fechaFin,
                                                           @RequestParam List<Integer> idsRT,
                                                           @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(imputacionesActividadService.getValidationsRT(fechaInicio, fechaFin, idsRT));
    }

    /////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Consulta IAs empleado con estado
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERCONSULTAIASEMPLEADOSESTADO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ImputacionesProyectoDTO>> allIAsEmployeesStateAdmin(
            @RequestParam java.sql.Date fechaInicio,
            @RequestParam java.sql.Date fechaFin,
            @RequestParam(required = false) List<Integer> estadosIAs,
            @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(iaPeriodoImputacionesService.getIaAdmin(fechaInicio, fechaFin, estadosIAs));
    }

    /**
     * GET api/ia/pendientesValidarPasado
     * método para recuperar las IAs pendientes de periodos anteriores
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESPENDIENTES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Map<String, Map<String, List<List<ValidacionIAsHorasDTO>>>>>> getAllIAsFromPastManager(
            String vistaOrigen,@RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(iaPeriodoImputacionesService.getImputacionesPendientesValidar(vistaOrigen));
    }

    /**
     * GET /api/ia/consultas/getImputationOtherProjects
     * método para consultar las IAs pendientes de validar en un período
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERIMPUTACIONESOTROSPROYECTOS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> getImputationOtherProjects(@RequestParam Date fechaInicio,
                                                                                                              @RequestParam Date fechaFin,
                                                                                                              String vistaOrigen,
                                                                                                              @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(iaPeriodoImputacionesService.getImputationOtherProjectsInfo(fechaInicio, fechaFin, vistaOrigen));
    }

    /**
     * GET /api/ia/periodosConImputaciones
     * @param fechaInicio fecha inicio para el filtro
     * @param fechaFin fecha fin para el filtro
     * @param idEstadosImputacion estados imputacion a buscar
     * @param vistaOrigen vista desde la que se está haciendo la peticion
     * @return lista de pares fechaInicio fechaFin
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERPERIODOSCONIMPUTACIONES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<List<Date>>> getPeriodsWithIas(@RequestParam java.sql.Date fechaInicio,
                                                              @RequestParam java.sql.Date fechaFin,
                                                              @RequestParam List<Integer> idEstadosImputacion,
                                                              @RequestParam String vistaOrigen,
                                                              @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(iaPeriodoImputacionesService.getPeriodosWithImputaciones(fechaInicio, fechaFin, idEstadosImputacion, vistaOrigen));
    }

    /**
     * GET /api/ia/validacionDeImputaciones
     * método para consultar las IAs pendientes de validar en un período
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     * TODO: Añadir PreAuthorize
     */
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENERVALIDACIONIMPUTACIONES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> getAllIAsForValidationByWeek(@RequestParam java.sql.Date fechaInicio,
                                                                                                                @RequestParam java.sql.Date fechaFin,
                                                                                                                @RequestParam Integer idEstadoImputacion, String vistaOrigen,
                                                                                                                @RequestParam Integer userLoggedSecure) throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        return ResponseEntity.ok(iaPeriodoImputacionesService.getImputacionesByPeriodAndState(fechaInicio, fechaFin, idEstadoImputacion, vistaOrigen));
    }

    /**
     * POST /api/ia/validarImputacion
     * método para actualizar el estado de una imputacion a proyecto a validada o rechazada
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> validateIA(@RequestBody List<IaImputacionesHoras> ias, @RequestParam Boolean estado, @RequestParam String comentario,@RequestParam Integer userLoggedSecure)
            throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<Integer> listaIdImputacion = new ArrayList<>();
        for (IaImputacionesHoras ia : ias) {
            if (!listaIdImputacion.contains(ia.getIdImputacionProyecto())) {
                listaIdImputacion.add(ia.getIdImputacionProyecto());
            }
        }

        iaPeriodoImputacionesService.validateIAByIdImputacionProyecto(listaIdImputacion, estado, comentario);
        return ResponseEntity.ok().build();
    }

    /**
     * POST /api/ia/validarTodasLasImputaciones
     * método para actualizar el estado de todas las imputaciones a proyectos a validada
     *
     * @return - ResponseEntity con status 201 (Created),
     * - ResponseEntity con status 400 (Bad Request),
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo devolver el objeto con la información
     */
    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_GUARDARIMPUTACIONES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> validateAllIAs(@RequestBody List<IaImputacionesHoras> imputaciones,@RequestParam Integer userLoggedSecure)
            throws IntranetException {
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        List<Integer> listaIdImputacion = new ArrayList<>();

        for (IaImputacionesHoras ia : imputaciones) {
            if (ia.getIdImputacion()!=null && !listaIdImputacion.contains(ia.getIdImputacionProyecto())) {
                listaIdImputacion.add(ia.getIdImputacionProyecto());
            }
        }

        iaPeriodoImputacionesService.validateIAByIdImputacionProyecto(listaIdImputacion, true, StringUtils.EMPTY);
        return ResponseEntity.ok().build();
    }

    /**
     * /** Consulta empleados que no han imputado esta semana a un proyecto pero sí en las dos anteriores
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSSINIMPUTACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmEmpleados>> getEmpleadosSinImputacion(@RequestParam Integer idProyecto,
                                                                       @RequestParam String fechaInicio,
                                                                       @RequestParam String fechaFin
    ) {
        return ResponseEntity.ok(iaImputacionesHorasService.getEmpleadosSinImputacion(idProyecto, fechaInicio, fechaFin));
    }

    /**
     * /** Método que envía un correo al empleado que seleccione el PL para recordarle realizar una imputación
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_ENVIARRECORDATORIO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> enviarEmailRecordatorio(@RequestParam Integer idCiaEmpleado,
                                                              @RequestParam Integer idProyecto,
                                                              @RequestParam String fechaInicio,
                                                              @RequestParam String fechaFin,
                                                              @RequestParam Integer userLoggedSecure) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
            emailService.emailRecordatorioRellenarIA(SecurityUtils.getCurrentUserLogin(), empleado, proyecto, fechaInicio, fechaFin);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(ImputacionesActividadController.class);
        }
    }

    /**
     * /** Método que envía un correo de aviso a un empleado al que se le ha rechazo una imputación
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILRECHAZO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> enviarEmailAvisoRechazo(@RequestParam Integer idCiaEmpleado,
                                                              @RequestParam Integer idProyecto,
                                                              @RequestParam String fechaInicio,
                                                              @RequestParam String fechaFin,
                                                              @RequestParam String motivoRechazo,
                                                              @RequestParam Integer userLoggedSecure) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado)
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
            emailService.emailAvisoRechazoIA(SecurityUtils.getCurrentUserLogin(), empleado,proyecto,fechaInicio,fechaFin, motivoRechazo);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(ImputacionesActividadController.class);
        }
    }

    /**
     * /** Método que envía un correo de aviso al mánager o RT de que el empleado ha modificado una IA Rechazada
     **/
    @GetMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_ENVIAREMAILMANAGERAVISOIARECHAZADAMODIFICADA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> enviarEmailAvisoIARechazadaEditada(@RequestParam Integer idCiaManager,
                                                                         @RequestParam List<Integer> idsProyectos,
                                                                         @RequestParam String fechaInicio,
                                                                         @RequestParam String fechaFin,
                                                                         @RequestParam Integer userLoggedSecure) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            EmEmpleados empleadoManager = empleadosRepository.findByIdCiaEmpleado(idCiaManager)
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            for (Integer idProyecto : idsProyectos) {
                PrProyectos proyecto = proyectoRepository.findProyectoById(idProyecto);
                if (idProyecto == 0) {
                    emailService.emailAvisoManagerRtIARechazadaEditada(userLoggedIn, empleadoManager, proyecto, fechaInicio, fechaFin);
                } else {
                    emailService.emailAvisoManagerRtIARechazadaEditada(userLoggedIn, proyecto.getResponsableTecnico(), proyecto, fechaInicio, fechaFin);
                    emailService.emailAvisoManagerRtIARechazadaEditada(userLoggedIn, empleadoManager, proyecto, fechaInicio, fechaFin);
                }
            }
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(ImputacionesActividadController.class);
        }
    }

    @PostMapping(value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_EMPTY_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> createEmptyIa()
            throws IntranetException {
        iaPeriodoImputacionesService.createIaVacia();
        return ResponseEntity.ok().build();
    }


    /**
     * GET /api/ia/empleadosNoPL
     * Devuelve las imputaciones del periodo agrupadas por proyecto y empleado
     * para aquellos proyectos donde el usuario logado NO es PL.
     *
     * Estructura devuelta:
     *   { idProyecto -> { idCiaEmpleado -> [ValidacionIAsHorasDTO, ...] } }
     */
    @GetMapping(
            value = ApiConstants.IMPUTACIONESACTIVIDADCONTROLLER_OBTENEREMPLEADOSNOPL_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>>> getIAsEmpleadosNoPL(
            @RequestParam java.sql.Date fechaInicio,
            @RequestParam java.sql.Date fechaFin,
            @RequestParam Integer userLoggedSecure
    ) throws IntranetException {

        // Seguridad: misma validación que el resto del controller
        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLoggedSecure)) {
            throw new IntranetException("Acceso no autorizado");
        }

        // Usuario logado
        Integer userLoggedId = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[IA] getIAsEmpleadosNoPL - user={} rango={}..{}",
                    userLoggedIn, fechaInicio.toLocalDate(), fechaFin.toLocalDate());

            // IMPORTANTE: esto lo implementas en service/capa que toque
            Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> result =
                    iaPeriodoImputacionesService.getImputacionesEmpleadosNoPL(fechaInicio, fechaFin, userLoggedId);

            return ResponseEntity.ok(result);

        } catch (IntranetException e) {
            log.error("[IA] Error getIAsEmpleadosNoPL - user={} msg={}", userLoggedIn, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("[IA] Error inesperado getIAsEmpleadosNoPL - user={}", userLoggedIn, e);
            throw new IntranetException(ImputacionesActividadController.class);
        }
    }

}