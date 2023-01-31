package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class AlarmaController {
    private static final Logger log = LogManager.getLogger(AlarmaController.class);

    private final AlarmaService alarmaService;

    /**
     * Constructor del controlador
     * @param alarmaService alarmaService
     */
    @Autowired
    public AlarmaController(AlarmaService alarmaService) {
        this.alarmaService = alarmaService;
    }

    /**
     * Metodo que acepta la peticion REST de POST para crear una nueva alarma en la base de datos
     *
     * @param alAlarmas la alarma recibida de front
     * @return Un ResponseEntity con la alarma creada o el error correspondiente
     */
    @PostMapping(value = ApiConstants.ALARMACONTROLLER_CREARALARMA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> createAlarm(@RequestBody AlAlarmas alAlarmas) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        log.info(LogConstants.LOG_CREATE_PROBABILIDADESVENTA, userLoggedIn, RequestMethod.POST);
        checkCurrentUserIsLogged(idCiaUserLogged);

        try {
            AlAlarmas result = alarmaService.createAlarma(userLoggedIn, alAlarmas);
            return ResponseEntity.created(new URI("/api/alarmas/" + result.getIdAlarma()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ALARMA_CONTROLLER_ENTITY_NAME,
                            result.getIdAlarma().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(AlAlarmas.class, alAlarmas);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn);
        }
    }

    /**
     * GET  /alarmas : Devuelve todas las alarmas <br>
     *
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas los probabilidades
     */
    @GetMapping(value = ApiConstants.ALARMACONTROLLER_OBTENERTODASALARMAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    @ResponseBody
    public List<AlAlarmas> getAllAlarmas(@RequestParam boolean filterActive) throws IntranetException {
        // We measure the execution time of this petition
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        checkCurrentUserIsLogged(idCiaUserLogged);
        log.info(LogConstants.LOG_GET_ALARMA, userLoggedIn, RequestMethod.GET);
        // We call the service that will get us the filtered sell probabilities
        List<AlAlarmas> results = alarmaService.getAllAlarmas(userLoggedIn, filterActive);
        log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_ALARMA_ELAPSEDTIME, userLoggedIn, System.currentTimeMillis() - startTime);
        return results;
    }

    /**
     * PUT  /alarmas : Actualizar alarmas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la alarma no existe en la BBDD
     *
     * @param alAlarmas alarma existente con datos nuevos
     * @return ResponseEntity con la alarma creado y/o la respuesta pertinente
     */
    @PutMapping(value = ApiConstants.ALARMACONTROLLER_ACTUALIZARALARMAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<AlAlarmas> updateAlarma(@RequestBody AlAlarmas alAlarmas) throws IntranetException {
        // Variables for the logs
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_ALARMA, userLoggedIn, RequestMethod.PUT);
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        checkCurrentUserIsLogged(idCiaUserLogged);

        try {
            // The service will check the object
            AlAlarmas result = alarmaService.updateAlarma(userLoggedIn, alAlarmas);
            // In case everything went ok, we return ok
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(Constants.ALARMA_CONTROLLER_ENTITY_NAME, result.getIdAlarma().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(AlAlarmas.class, alAlarmas);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * GET  /alarmas/:id :Devuelve una alarma dado su id <br>
     * Devuelve un OK con la alarma si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar una alarma con ese id <br>
     *
     * @param idAlarma id de la alarma a encontrar
     * @return ResponseEntity con la alarma y/o la respuesta pertinente
     */
    @GetMapping(value = ApiConstants.ALARMACONTROLLER_OBTENERALARMAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<AlAlarmas> getAlarma(@PathVariable Integer idAlarma) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_GET_ALARMA, userLoggedIn, RequestMethod.GET);
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        checkCurrentUserIsLogged(idCiaUserLogged);
        try {
            // We call the service to give us the project type
            AlAlarmas result = alarmaService.getAlarma(userLoggedIn, idAlarma);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(result, httpStatus);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(AlAlarmas.class, idAlarma);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /alarmas/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si la alarma que se intento dar de baja no existe <br>
     *
     * @param idAlarma id del probabilidad de ventas a dar de baja
     * @return ResponseEntity con la alarma dado de baja y/o la respuesta pretinente
     */
    @DeleteMapping(value = ApiConstants.ALARMACONTROLLER_BORRARALARMAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<AlAlarmas> deleteAlarma(@PathVariable Integer idAlarma) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_DELETE_ALARMA, userLoggedIn, RequestMethod.DELETE);
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        checkCurrentUserIsLogged(idCiaUserLogged);
        try {
            // The service will do the comprobations of the object
            AlAlarmas result = alarmaService.deleteAlarma(userLoggedIn, idAlarma);
            return ResponseEntity.ok().headers(
                    HeaderUtil.createEntityDeletionAlert(
                            Constants.ALARMA_CONTROLLER_ENTITY_NAME,
                            result.toString()))
                    .build();
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(AlAlarmas.class, idAlarma);
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Check if current user is logged
     */
    private void checkCurrentUserIsLogged(Integer idCiaUserLogged) throws IntranetException {
        if (idCiaUserLogged == null) {
            throw new IntranetException(HttpStatus.UNAUTHORIZED);
        }
    }

}
