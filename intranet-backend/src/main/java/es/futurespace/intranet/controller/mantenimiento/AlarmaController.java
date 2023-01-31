package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class AlarmaController {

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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_ALARMA, userLoggedIn, RequestMethod.POST);
            AlAlarmas result = alarmaService.createAlarma(userLoggedIn, alAlarmas);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn);
        }
    }

    /**
     * GET  /alarmas : Devuelve todas las alarmas <br>
     *
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas las probabilidades
     */
    @GetMapping(value = ApiConstants.ALARMACONTROLLER_OBTENERTODASALARMAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<AlAlarmas> getAllAlarmas(@RequestParam boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        // We measure the execution time of this petition
        long startTime = System.currentTimeMillis();
        log.info(LogConstants.LOG_GET_ALARMA, userLoggedIn, RequestMethod.GET);
        // We call the service that will get us the filtered sell probabilities
        List<AlAlarmas> results = alarmaService.getAllAlarmas(userLoggedIn, filterActive);
        log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_ALARMA_ELAPSEDTIME, userLoggedIn, System.currentTimeMillis() - startTime);
        return results;
    }

    /**
     * PUT  /alarmas: Actualizar alarmas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la alarma no existe en la BBDD
     *
     * @param alAlarmas alarma existente con datos nuevos
     * @return ResponseEntity con la alarma creado y/o la respuesta pertinente
     */
    @PutMapping(value = ApiConstants.ALARMACONTROLLER_ACTUALIZARALARMAS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> updateAlarma(@RequestBody AlAlarmas alAlarmas) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_ALARMA, userLoggedIn, RequestMethod.PUT);

            AlAlarmas result = alarmaService.updateAlarma(userLoggedIn, alAlarmas);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(Constants.ALARMA_CONTROLLER_ENTITY_NAME, result.getIdAlarma().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    public ResponseEntity<AlAlarmas> getAlarma(@PathVariable Integer idAlarma) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_ALARMA, userLoggedIn, RequestMethod.GET);

            AlAlarmas result = alarmaService.getAlarma(userLoggedIn, idAlarma);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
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
    public ResponseEntity<AlAlarmas> deleteAlarma(@PathVariable Integer idAlarma) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_ALARMA, userLoggedIn, RequestMethod.DELETE);

            AlAlarmas result = alarmaService.deleteAlarma(userLoggedIn, idAlarma);
            return ResponseEntity.ok().headers(
                    HeaderUtil.createEntityDeletionAlert(Constants.ALARMA_CONTROLLER_ENTITY_NAME, result.toString()))
                    .build();
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } finally {
            log.info(LogConstants.FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        }
    }
}
