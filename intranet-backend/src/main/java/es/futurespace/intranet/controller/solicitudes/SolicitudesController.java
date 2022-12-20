package es.futurespace.intranet.controller.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.solicitudes.SolicitudesService;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.ADMINISTRACION;


@RestController
@RequestMapping(ApiConstants.SOLICITUDESCONTROLLER_PATH)
public class SolicitudesController {

    private static final Logger log = LogManager.getLogger(SolicitudesController.class);
    private final SolicitudesService solicitudesService;

    public SolicitudesController(SolicitudesService solicitudesService) {
        this.solicitudesService = solicitudesService;
    }

    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoValidacion() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTFORVALIDATION,
                userLoggedIn, RequestMethod.GET);

        try {
            List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = solicitudesService.getSolicitudesSobreesfuerzoPendienteValidar();
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoConsulta(@PathVariable String originView, Pageable pageable) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        Page<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = null;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTFORVALIDATION,
                userLoggedIn, RequestMethod.GET);
        try {
            switch (originView){
                case Constants.ADMINISTRACION_CONTROLLER:
                    solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByFechaAlta(pageable);
                    break;
                case Constants.MANAGER_CONTROLLER:
                    solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByManager(pageable);
                    break;
                default: break;
            }
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(solicitudesSobreesfuerzoValidacion, "EmDiasSobreesfuerzo");
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, headers, httpStatus);

        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.MANAGER + "')")
//    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERCONSULTAMANAGER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<List<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoConsultaManager() throws IntranetException {
//
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//        log.info("[{}] {} -  Get overexertion request for validation",
//                userLoggedIn, RequestMethod.GET);
//
//        try {
//            List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByManager();
//            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, httpStatus);
//
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
//        }
//    }
//
//    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "')")
//    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERCONSULTAADMIN_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Page<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoConsultaAdmin(Pageable pageable) throws IntranetException {
//
//        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
//        HttpStatus httpStatus = HttpStatus.OK;
//
//        if (userLoggedIn == null) {
//            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
//        }
//        log.info("[{}] {} -  Get overexertion request for validation",
//                userLoggedIn, RequestMethod.GET);
//
//        try {
//            Page<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByFechaAlta(pageable);
//            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(solicitudesSobreesfuerzoValidacion, "EmDiasSobreesfuerzo");
//            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, headers, httpStatus);
//
//        } catch (Exception e) {
//            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//            return new ResponseEntity<>(httpStatus);
//        } finally {
//            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
//        }
//    }

    /**
     * Actualiza el estado de la solicitud tras validacion de admin o rechazo del manager
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PutMapping(value = ApiConstants.SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<EmDomiciliosEmpleado> setSolicitudSobreesfuerzoValidacion(@RequestBody EmDiasSobreesfuerzo solicitudSobreesfuerzo, @RequestParam(required = false) String motivoRechazo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_CREATE_OVEREXERTIONREQUESTVALIDATION,
                userLoggedIn, RequestMethod.PUT);
        if (motivoRechazo == null) {
            motivoRechazo = "";
        }
        try {
            solicitudesService.validarSolicitudSobreesfuerzo(solicitudSobreesfuerzo, motivoRechazo);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Guarda una solicitud de sobreesfuerzo realizada por el mánager y pendiente de validar por RRHH
     *
     * @param solicitudSobreesfuerzo
     * @return
     * @throws IntranetException
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PostMapping(value = ApiConstants.SOLICITUDESCONTROLLER_CREAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Object> saveSobreesfuerzo(@RequestBody EmDiasSobreesfuerzo solicitudSobreesfuerzo)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_CREATE_OVEREXERTIONREQUESTVALIDATION,
                userLoggedIn, RequestMethod.POST);
        try {
            solicitudesService.save(solicitudSobreesfuerzo);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            log.error(StringUtils.EMPTY, e);
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

}
