package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.*;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import es.futurespace.intranet.service.rentabilidad.EstadosRentabilidadService;
import es.futurespace.intranet.service.rentabilidad.RentabilidadService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import io.swagger.annotations.Api;
import org.apache.logging.log4j.Logger;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.ParseException;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class RentabilidadController {

    private static final String FINALLY_RESPONSE = "[{}] Response {}";

    private final RentabilidadService rentabilidadService;

    private final EstadosRentabilidadService estadosRentabilidadService;

    private final EjecucionesService ejecucionesService;

    private static final Logger log = FsLogManager.getLogger(RentabilidadController.class);

    public RentabilidadController(RentabilidadService rentabilidadService,
                                  EstadosRentabilidadService estadosRentabilidadService,
                                  EjecucionesService ejecucionesService) {
        this.rentabilidadService = rentabilidadService;
        this.estadosRentabilidadService = estadosRentabilidadService;
        this.ejecucionesService = ejecucionesService;
    }
    /**
     * Método que devuelve una lista de DTO de rentabilidad de proyectos usando query dinamica del repository
     *
     * @param originView            vista origen
     * @param fechaInicio fecha donde comineza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idCiaEmpleado identificador del empleado
     * @param idsProjects una lista de ids de los proyectos a consultar
     * @param idsUnits    una lista de ids de las unidades de ejecución
     * @param idsRT       una lista con los ids de los responsable técnicos
     * @param idsRC       una lista con los ids de los responsables comerciales
     * @param idsCliente  una lista con los ids de los clientes
     * @return una lista con proyectos con datos de rentabilidad y otra lista con proyectos sin datos de rentabilidad
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.COMERCIAL + "')" +
            " OR hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "') OR hasRole('" + AuthoritiesConstants.DIRECTOR + "')")
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> getByDinamicQuery(@PathVariable String originView,
                                                                                                                @RequestParam Date fechaInicio,
                                                                                                                @RequestParam Date fechaFin,
                                                                                                                @RequestParam(required = false) Integer idCiaEmpleado,
                                                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                                                @RequestParam(required = false) List<Integer> idsUnits,
                                                                                                                @RequestParam(required = false) List<Integer> idsRT,
                                                                                                                @RequestParam(required = false) List<Integer> idsRC,
                                                                                                                @RequestParam(required = false) List<Integer> idsCliente) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentProject(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects,
                    idsUnits, idsRT, idsRC, idsCliente);
            return new ResponseEntity<>(list, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }
    }

//    NO UTILIZADO
//    /**
//     * Consulta Rentabilidad Administracion
//     **/
//    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERPROYECTOSADMIN_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> getByDinamicQuery(@RequestParam Date fechaInicio,
//                                                                                                                @RequestParam Date fechaFin,
//                                                                                                                @RequestParam(required = false) List<Integer> idsProjects,
//                                                                                                                @RequestParam(required = false) List<Integer> idsUnits,
//                                                                                                                @RequestParam(required = false) List<Integer> idsRT,
//                                                                                                                @RequestParam(required = false) List<Integer> idsRC,
//                                                                                                                @RequestParam(required = false) List<Integer> idsCliente) throws IntranetException {
//
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//
//        try {
//            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentProjectAdmin(fechaInicio, fechaFin, idsProjects,
//                    idsUnits, idsRT, idsRC, idsCliente);
//            return new ResponseEntity<>(list, httpStatus);
//
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        }
//
//    }
    /**
     * Metodo que devuelve el ModelAndView del Excel de las consultas de rentabilidad
     *
     * @param originView            vista origen
     * @param fechaInicio fecha donde comineza la búsqueda
     * @param fechaFin    fecha donde acaba la búsqueda
     * @param idCiaEmpleado identificador del empleado
     * @param idsProjects una lista de ids de los proyectos a consultar
     * @param idsUnits    una lista de ids de las unidades de ejecución
     * @param idsRT       una lista con los ids de los responsable técnicos
     * @param idsRC       una lista con los ids de los responsables comerciales
     * @param idsCliente  una lista con los ids de los clientes
     * @return una lista con proyectos con datos de rentabilidad y otra lista con proyectos sin datos de rentabilidad
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.COMERCIAL + "')" +
            " OR hasRole('" + AuthoritiesConstants.JEFE_PROYECTO + "') OR hasRole('" + AuthoritiesConstants.DIRECTOR + "')")
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExcelRentabilidad(@PathVariable String originView,
                                             @RequestParam Date fechaInicio,
                                             @RequestParam Date fechaFin,
                                             @RequestParam(required = false) Integer idCiaEmpleado,
                                             @RequestParam(required = false) List<Integer> idsProjects,
                                             @RequestParam(required = false) List<Integer> idsUnits,
                                             @RequestParam(required = false) List<Integer> idsRT,
                                             @RequestParam(required = false) List<Integer> idsRC,
                                             @RequestParam(required = false) List<Integer> idsCliente,
                                             HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get rent projects excel request query", userLogged, RequestMethod.POST);
            return estadosRentabilidadService.exportConsultaRent(originView, fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsUnits,
                    idsRT, idsRC, idsCliente, response);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

//    NO UTILIZADO
//    /**
//     * Consulta para exportar a excel la consulta de rentabilidad admin y director
//     **/
//    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOSADMIN_PATH,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getExcelRentabilidadAdminYDirector(@RequestParam Date fechaInicio,
//                                                           @RequestParam Date fechaFin,
//                                                           @RequestParam List<Integer> idsProjects,
//                                                           @RequestParam List<Integer> idsUnits,
//                                                           @RequestParam List<Integer> idsRT,
//                                                           @RequestParam List<Integer> idsRC,
//                                                           @RequestParam List<Integer> idsCliente,
//                                                           HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        try {
//            log.info("[{}] {} - Get rent projects excel request query AdminAndDirector", userLogged, RequestMethod.POST);
//
//
//            ModelAndView result = estadosRentabilidadService.exportConsultaRentAdminYDirector(fechaInicio, fechaFin, idsProjects, idsUnits,
//                    idsRT, idsRC, idsCliente, response);
//            return result;
//
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//
//    }

//    NO UTILIZADO
//    /**
//     * Consulta para exportar a excel la consulta de rentabilidad por RT
//     **/
//    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOSRT_PATH,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getExcelRentabilidadRt(@RequestParam Date fechaInicio,
//                                               @RequestParam Date fechaFin,
//                                               @RequestParam List<Integer> idsProjects,
//                                               @RequestParam Integer idCiaEmpleado,
//                                               @RequestParam List<Integer> idsCliente,
//                                               HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        try {
//            log.info("[{}] {} - Get rent projects excel request query RT", userLogged, RequestMethod.POST);
//
//
//            ModelAndView result = estadosRentabilidadService.exportConsultaRt(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsCliente, response);
//            return result;
//
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//
//    }

//    NO UTILIZADO
//    /**
//     * Consulta para exportar a excel la consulta de rentabilidad por RT
//     **/
//    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOSRC_PATH,
//            produces = MediaType.APPLICATION_JSON_VALUE)
//    public ModelAndView getExcelRentabilidadRc(@RequestParam Date fechaInicio,
//                                               @RequestParam Date fechaFin,
//                                               @RequestParam List<Integer> idsProjects,
//                                               @RequestParam Integer idCiaEmpleado,
//                                               @RequestParam List<Integer> idsCliente,
//                                               HttpServletResponse response) {
//
//        String userLogged = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        try {
//            log.info("[{}] {} - Get rent projects excel request query RC", userLogged, RequestMethod.POST);
//
//
//            ModelAndView result = estadosRentabilidadService.exportConsultaRc(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsCliente, response);
//            return result;
//
//        } catch (IntranetException e) {
//            httpStatus = HttpStatus.UNAUTHORIZED;
//            return null;
//        } finally {
//            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
//        }
//
//    }

    /**
     * Consulta para exportar a excel la consulta de calidad proyecto
     **/
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARPROYECTOSCALIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getExcelCalidadProyecto(@RequestParam Date fechaInicio,
                                                @RequestParam Date fechaFin,
                                                @RequestParam List<Integer> idsProjects,
                                                @RequestParam List<Integer> idsRT,
                                                @RequestParam List<String> rtNames,
                                                @RequestParam List<String> proNames,
                                                HttpServletResponse response) {

        String userLogged = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info("[{}] {} - Get rent projects excel request query Quality", userLogged, RequestMethod.POST);
            return estadosRentabilidadService.exportConsultaCalidad(fechaInicio, fechaFin, idsProjects, idsRT, rtNames, proNames, response);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLogged, httpStatus);
        }
    }

//    NO UTILIZADO
//    /**
//     * Consulta Rentabilidad Director
//     **/
//    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERDIRECTOR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> rentByDirector(@RequestParam Date fechaInicio,
//                                                                                                             @RequestParam Date fechaFin,
//                                                                                                             @RequestParam(required = false) List<Integer> idsProjects,
//                                                                                                             @RequestParam(required = false) List<Integer> idsUnits,
//                                                                                                             @RequestParam(required = false) List<Integer> idsRT,
//                                                                                                             @RequestParam(required = false) List<Integer> idsRC,
//                                                                                                             @RequestParam(required = false) List<Integer> idsCliente) throws IntranetException {
//
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//
//        try {
//            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentDirector(fechaInicio, fechaFin, idsProjects,
//                    idsUnits, idsRT, idsRC, idsCliente);
//            return new ResponseEntity<>(list, httpStatus);
//
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        }
//
//    }

//    NO UTILIZADO
//    /**
//     * Consulta Rentabilidad Responsable Comercial
//     **/
//    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERRC_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> rentByRC(@RequestParam Date fechaInicio,
//                                                                                                       @RequestParam Date fechaFin,
//                                                                                                       @RequestParam Integer idCiaEmpleado,
//                                                                                                       @RequestParam(required = false) List<Integer> idsProjects,
//                                                                                                       @RequestParam(required = false) List<Integer> idsClientes) throws IntranetException {
//
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//
//        try {
//            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentRC(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsClientes);
//            return new ResponseEntity<>(list, httpStatus);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        }
//    }

//    NO UTILIZADO
//    /**
//     * Consulta Rentabilidad Responsable Técnico
//     **/
//    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERRT_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>> rentByRT(@RequestParam Date fechaInicio,
//                                                                                                       @RequestParam Date fechaFin,
//                                                                                                       @RequestParam Integer idCiaEmpleado,
//                                                                                                       @RequestParam(required = false) List<Integer> idsProjects,
//                                                                                                       @RequestParam(required = false) List<Integer> idsClientes) throws IntranetException {
//
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//
//        try {
//            Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> list = estadosRentabilidadService.getRentRT(fechaInicio, fechaFin, idCiaEmpleado, idsProjects, idsClientes);
//            return new ResponseEntity<>(list, httpStatus);
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        }
//    }

    ///////////////////////////////////////////////Obtener y guardar ejecuciones////////////////////////////////////////

    /**
     * Método que devuelve los datos de ejecución de un proyecto
     *
     * @param idProyecto id del proyecto
     */
    @Transactional(rollbackFor = Exception.class)
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENEREJECUCIONPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EjecucionesProyectoDTO> getEjecucionesByIdProyecto(@Param("idProyecto") Integer idProyecto) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get ejecuciones", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            EjecucionesProyectoDTO result = ejecucionesService.getEjecucionesByIdProyecto(idProyecto);
            return ResponseEntity.ok()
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
     * Método para eliminar ejecuciones de un proyecto
     */

    @DeleteMapping(value = ApiConstants.RENTABILIDADCONTROLLER_BORRAREJECUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteEjecution(@RequestParam List<Date> meses, Integer idProyecto) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            log.info(LOG_ERROR_RESPONSE + " - delete execution date:{}",
                    userLoggedIn, getClass().getSimpleName(), RequestMethod.DELETE, idProyecto);

            rentabilidadService.deleteEjecution(meses, idProyecto);

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método que guarda los datos de ejecución de un proyecto
     *
     * @param ejecucionesProyectoDTO datos de ejecución a guardar
     * @param valorOferta            valor de oferta del proyecto
     */
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_GUARDAREJECUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> saveEjecuciones(@RequestBody EjecucionesProyectoDTO ejecucionesProyectoDTO, Double valorOferta) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Post ejecuciones", userLogin, RequestMethod.POST);
            checkCurrentUser(userLogin);
            rentabilidadService.saveEjecucionesAndUpdateRentabilidad(ejecucionesProyectoDTO, valorOferta);
            return ResponseEntity.ok()
                    .body(1);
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
     * Método que devuelve el coste por hora de cada puesto
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERCOSTEPUESTOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CostePuestosDTO> getCostePuestos() {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get Coste Puestos", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            CostePuestosDTO result = ejecucionesService.getCostePuestos();
            return ResponseEntity.ok()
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

    ///////////////////////////////////////Obtener y guardar estados de rentabilidad///////////////////////////////////

    /**
     * Método que devuelve los estados de rentabilidad de un proyecto
     *
     * @param idProyecto id del proyecto
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERESTADOSRENTABILIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EstadoRentabilidadDTO> getEstadosRentabilidadByIdProyecto(@Param("idProyecto") Integer idProyecto) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Get ejecuciones", userLogin, RequestMethod.GET);
            checkCurrentUser(userLogin);
            EstadoRentabilidadDTO result = estadosRentabilidadService.getEstadosRentabilidadByIdProyecto(idProyecto);
            return ResponseEntity.ok()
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
     * Método que guarda los estados de rentabilidad de un proyecto
     *
     * @param estadoRentabilidadDTO estados de rentabilidad a guardar
     */
    @PostMapping(value =ApiConstants.RENTABILIDADCONTROLLER_GUARDARESTADOSRENTABILIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Integer> saveEstadosRentabilidad(@RequestBody EstadoRentabilidadDTO estadoRentabilidadDTO) {
        HttpStatus httpStatus = HttpStatus.OK;
        String userLogin = SecurityUtils.getCurrentUserLogin();

        try {
            log.info("[{}] {} - Put estados rentabilidad", userLogin, RequestMethod.PUT);
            checkCurrentUser(userLogin);
            rentabilidadService.saveEstadosRentabilidadAndUpdateDistribucionesAndCostes(estadoRentabilidadDTO.getIdProyecto(),
                    estadoRentabilidadDTO.getValorOferta(), estadoRentabilidadDTO.getRentabilidadInicial(),
                    estadoRentabilidadDTO.getRentabilidadMinimaObjetivo());
            return ResponseEntity.ok()
                    .body(1);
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
     * Método que checkea que el usuario está loggeado
     *
     * @param userLogin usuario loggeado
     */
    private void checkCurrentUser(String userLogin) throws IntranetException {
        if (userLogin == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }
    }

    ////////////////////////// DISTRIBUCION MENSUAL DE INGRESOS ///////////////////////

    /**
     * Método para la consulta de Rentabilidad - distribución de mensual de ingresos
     **/
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERDISTRIBUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DistribucionRentabilidadDTO>> getAllDistribution(@RequestParam Date fechaInicio,
                                                                                @RequestParam Date fechaFin,
                                                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                                                @RequestParam(required = false) List<Integer> idsUnit,
                                                                                @RequestParam(required = false) List<Integer> idsCostumers) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        try {
            List<DistribucionRentabilidadDTO> results = ejecucionesService.getAllProjectsExecution(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers);
            return new ResponseEntity<>(results, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }

    }

    /**
     * Metodo que devuelve el ModelAndView del Excel de la consulta de Rentabilidad - distribución de mensual de ingresos
     *
     * @param fechaInicio  fecha de inicio de la consulta
     * @param fechaFin     fecha de fin de la consulta
     * @param idsProjects  ids de los proyectos sobre los que se quiere hacer la consulta
     * @param idsUnit      ids de las unidades de ejecución sobre las que se quiere hacer la consulta
     * @param idsCostumers ids de los clientes sobre las que se quiere hacer la consulta
     * @param response     El response entity
     * @return The modelAndView of the Excel
     */
    @PostMapping(value = ApiConstants.RENTABILIDADCONTROLLER_EXPORTARDISTRIBUCION_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ModelAndView getAllDistributionExcel(@RequestParam Date fechaInicio,
                                                @RequestParam Date fechaFin,
                                                @RequestParam(required = false) List<Integer> idsProjects,
                                                @RequestParam(required = false) List<Integer> idsUnit,
                                                @RequestParam(required = false) List<Integer> idsCostumers,
                                                HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        try {
            log.info("[{}] {} - Get rent mensual incomes distribution excel request query", userLoggedIn, RequestMethod.POST);

            return estadosRentabilidadService.getMensualIncomesDistributionExcel(fechaInicio, fechaFin, idsProjects, idsUnit, idsCostumers, response);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return null;
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    ////////////////////////// CALIDAD ///////////////////////

    /**
     * Método para la consulta calidad
     **/
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERCALIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CalidadDTO>> getCalidad(@RequestParam Date fechaInicio,
                                                       @RequestParam Date fechaFin,
                                                       @RequestParam(required = false) List<Integer> idsProjects,
                                                       @RequestParam(required = false) List<Integer> idsRT) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        try {
            List<CalidadDTO> results = estadosRentabilidadService.getCalidadProject(fechaInicio, fechaFin, idsProjects, idsRT);
            return new ResponseEntity<>(results, httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        }

    }

    //////////////////////////////////// REST RENTABILIDAD ///////////////////////////////////////////////////////////////////

    /**
     * Rest que se lanza para volcar los datos de las IA's en las horas correspondientes del contenedor de rentabilidad.
     * Ejemplo de petición sin idsProyectos: <a href="http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01">...</a>
     * Ejemplo de petición con idsProyectos: <a href="http://localhost:8080/api/batchIntegracionIAsRentabilidad?fechaInicioRango=2020-08-01&fechaFinRango=2020-09-01&idsProyecto=21,34,56">...</a>
     */
    @GetMapping(value = ApiConstants.RENTABILIDADCONTROLLER_OBTENERINTEGRACIONIA_PATH)
    public void integrarIAsRentabilidad(@RequestParam String fechaInicioRango,
                                        @RequestParam String fechaFinRango,
                                        @RequestParam(required = false) List<Integer> idsProyecto) throws ParseException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - integrarIAsRentabilidad", userLoggedIn, RequestMethod.GET);
        ejecucionesService.integrarIAsRentabilidad(fechaInicioRango, fechaFinRango, idsProyecto);
    }

    /**
     * Cron que se lanza semanalmente para iniciar el volcado de IAs en Rentabilidad
     */
    @Scheduled(cron = "${integracion.rentabilidad.ias.semanal}")
    public void integrarIAsRentabilidadCron() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - integrarIAsRentabilidadCron", userLoggedIn, RequestMethod.GET);
        ejecucionesService.integrarIAsRentabilidadCron();
    }

    /**
     * Cron que se lanza semanalmente para actualizar la rentabilidad de los proyectos padre
     */
    @GetMapping(value = "/batchRentabilidadProyectosPadre")
    public void actualizarRentabilidadProyectosPadre() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - actualizarRentabilidadProyectosPadre", userLoggedIn, RequestMethod.GET);
        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
    }

    /**
     * Cron que se lanza semanalmente para actualizar la rentabilidad de los proyectos padre
     */
    @Scheduled(cron = "${integracion.rentabilidad.rentabilidadPadre}")
    public void actualizarRentabilidadProyectosPadreCron() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - actualizarRentabilidadProyectosPadreCron", userLoggedIn, RequestMethod.GET);
        rentabilidadService.getProyectosHijosToUpdateProyectoPadre();
    }

}
