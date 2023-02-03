package es.futurespace.intranet.controller.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.solicitudes.SolicitudesService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(ApiConstants.SOLICITUDESCONTROLLER_PATH)
public class SolicitudesController {

    private static final Logger log = LogManager.getLogger(SolicitudesController.class);
    private static final String ADMINISTRACION = "administraciónRRHH";
    private static final String MANAGER = "manager";
    private final SolicitudesService solicitudesService;

    @Autowired
    public SolicitudesController(SolicitudesService solicitudesService) {
        this.solicitudesService = solicitudesService;
    }

    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoValidacion() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTFORVALIDATION,
                userLoggedIn, RequestMethod.GET);

        try {
            List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = solicitudesService.getSolicitudesSobreesfuerzoPendienteValidar();
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, httpStatus);

        } catch (Exception e) {
            throw new IntranetException(EmDiasSobreesfuerzo.class);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoConsulta(@PathVariable String originView,
                                                                                         Pageable pageable,
                                                                                         String textFilter
    ) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        Page<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = null;

        if (textFilter == null) {
            textFilter = "";
        }

        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTFORVALIDATION,
                userLoggedIn, RequestMethod.GET);
        try {
            switch (originView) {
                case ADMINISTRACION:
                    solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByAdmin(pageable, textFilter);
                    break;
                case MANAGER:
                    solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByManager(pageable, textFilter);
                    break;
                default:
                    break;
            }
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, httpStatus);
        } catch (Exception e) {
            throw new IntranetException(EmDiasSobreesfuerzo.class);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Actualiza el estado de la solicitud tras validacion de admin o rechazo del manager
     **/
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PutMapping(value = ApiConstants.SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<EmDomiciliosEmpleado> setSolicitudSobreesfuerzoValidacion(@RequestBody EmDiasSobreesfuerzo solicitudSobreesfuerzo, @RequestParam(required = false) String motivoRechazo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        log.info(LogConstants.LOG_CREATE_OVEREXERTIONREQUESTVALIDATION,
                userLoggedIn, RequestMethod.PUT);
        if (motivoRechazo == null) {
            motivoRechazo = "";
        }
        try {
            solicitudesService.validarSolicitudSobreesfuerzo(solicitudSobreesfuerzo, motivoRechazo);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            throw new IntranetException(EmDiasSobreesfuerzo.class);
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    @PostMapping(value = ApiConstants.SOLICITUDESCONTROLLER_CREAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Object> saveSobreesfuerzo(@RequestBody EmDiasSobreesfuerzo solicitudSobreesfuerzo)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        log.info(LogConstants.LOG_CREATE_OVEREXERTIONREQUESTVALIDATION,
                userLoggedIn, RequestMethod.POST);
        try {
            solicitudesService.save(solicitudSobreesfuerzo);
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            throw new IntranetException(EmDiasSobreesfuerzo.class, solicitudSobreesfuerzo);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
}
