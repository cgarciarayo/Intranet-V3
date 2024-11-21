package es.futurespace.intranet.controller.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.solicitudes.SolicitudesService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.mail.MessagingException;
import java.util.List;


@RestController
@RequestMapping(ApiConstants.SOLICITUDESCONTROLLER_PATH)
@Log4j2
public class SolicitudesController {

    private final SolicitudesService solicitudesService;

    public SolicitudesController(SolicitudesService solicitudesService) {
        this.solicitudesService = solicitudesService;
    }

    /**
     * Método envía una respuesta a una solicitud get envíando un listado de solicitudes de sobreesfuerzo en estado validadas
     * @return Devuelve una lista de objetos
     * @throws IntranetException
     */
    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERVALIDADAS_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDiasSobreesfuerzo>> getSolicitudSobreesfuerzoEstadoValidadas(@RequestParam Integer userLogged) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTSTATEVALIDATION, userLoggedIn, RequestMethod.GET);
            List<EmDiasSobreesfuerzo> solicitudSobreesfuerzoValidadas = solicitudesService.getSolicitudesSobreesfuerzoValidadas();
            return new ResponseEntity<>(solicitudSobreesfuerzoValidadas, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoValidacion(@RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTFORVALIDATION, userLoggedIn, RequestMethod.GET);
            List<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = solicitudesService.getSolicitudesSobreesfuerzoPendienteValidar();
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.SOLICITUDESCONTROLLER_OBTENERCONSULTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EmDiasSobreesfuerzo>> getSolicitudesSobreesfuerzoConsulta(@PathVariable String originView,
                                                                                         Pageable pageable,
                                                                                         String textFilter,
                                                                                         @RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            if (textFilter == null) {
                textFilter = StringUtils.EMPTY;
            }
            log.info(LogConstants.LOG_GET_OVEREXERTIONREQUESTFORVALIDATION, userLoggedIn, RequestMethod.GET);

            Page<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = null;
            switch (originView) {
                case Constants.ADMINISTRACION:
                    solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByAdmin(pageable, textFilter);
                    break;
                case Constants.MANAGER:
                    solicitudesSobreesfuerzoValidacion = solicitudesService.getAllSolicitudesSobreesfuerzoByManager(pageable, textFilter);
                    break;
                default:
                    break;
            }
            return new ResponseEntity<>(solicitudesSobreesfuerzoValidacion, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Actualiza el estado de la solicitud tras validacion de admin o rechazo del manager
     **/
    @PutMapping(value = ApiConstants.SOLICITUDESCONTROLLER_ACTUALIZARVALIDACION_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmDomiciliosEmpleado> setSolicitudSobreesfuerzoValidacion(@RequestBody EmDiasSobreesfuerzo solicitudSobreesfuerzo, @RequestParam(required = false) String motivoRechazo,@RequestParam Integer userLogged) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            if (motivoRechazo == null) {
                motivoRechazo = StringUtils.EMPTY;
            }

            log.info(LogConstants.LOG_CREATE_OVEREXERTIONREQUESTVALIDATION, userLoggedIn, RequestMethod.PUT,solicitudSobreesfuerzo.getIdSolicitudSE());
            solicitudesService.validarSolicitudSobreesfuerzo(solicitudSobreesfuerzo, motivoRechazo);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Guarda una solicitud de sobreesfuerzo realizada por el mánager y pendiente de validar por RRHH
     *
     * @param solicitudSobreesfuerzo solicitud de sobreesfuerzo
     * @return Object
     * @throws IntranetException IntranetException
     */
    @PostMapping(value = ApiConstants.SOLICITUDESCONTROLLER_CREAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> saveSobreesfuerzo(@RequestBody EmDiasSobreesfuerzo solicitudSobreesfuerzo,@RequestParam Integer userLogged)
            throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        Integer userIdCiaSecure = SecurityUtils.getCurrentUserUidCia();
        if (!userIdCiaSecure.equals(userLogged)){
            throw new IntranetException("Acceso no autorizado");
        }
        try {
            log.info(LogConstants.LOG_CREATE_OVEREXERTIONREQUESTVALIDATION, userLoggedIn, RequestMethod.POST);

            solicitudesService.saveSolicitudSobreesfuerzo(solicitudSobreesfuerzo);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(EmDiasSobreesfuerzo.class, solicitudSobreesfuerzo);
        }
    }
}
