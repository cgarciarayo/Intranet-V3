package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.config.IntranetProperties;
import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.alarma.AlarmaService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api")
public class AlarmaController {
    private static final Logger log = LogManager.getLogger(AlarmaController.class);
    private static final String ALARMA_CONTROLLER_ENTITY_NAME = "Alarma Controller";

    private static final String BUSCAR_HILOS = "Buscar Hilo: ";
    private static final String INTERRUMPIR_HILOS = "Interrumpir Hilo: ";


    @Autowired
    private AlarmaService alarmaService;

    /**
     * Metodo que acepta la peticion REST de POST para crear una nueva alarma en la base de datos
     * @param alAlarmas la alarma recibida de front
     * @return Un ResponseEntity con la alarma creada o el error correspondiente
     */
    @PostMapping(value = "/alarmas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlAlarmas> createAlarm(@RequestBody AlAlarmas alAlarmas){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.CREATED;
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] {} - create probabilidadesVenta", userLoggedIn, RequestMethod.POST);

        try{
            // If the logged user doesnt exist, we throw a custom exception that will result in an UNAUTHORIZED response to the front
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            AlAlarmas result = alarmaService.createAlarma(userLoggedIn, alAlarmas);
            return ResponseEntity.created(new URI("/api/alarmas/" + result.getIdAlarma()))
                    .headers(HeaderUtil.createEntityCreationAlert(ALARMA_CONTROLLER_ENTITY_NAME, result.getIdAlarma().toString()))
                    .body(result);
        }catch(IntranetException e){
            ResponseEntity<AlAlarmas> response = handleException(e);
            httpStatus = response.getStatusCode();
            return response;
        }catch (Exception e) {
            // Any other error
            log.error("Exception - {} Throw returning 500", e.getMessage());
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /alarmas : Devuelve todas las alarmas <br>
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas los probabilidades
     */
    @GetMapping(value = "/alarmas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    @ResponseBody
    public List<AlAlarmas> getAllAlarmas(@RequestParam boolean filterActive){
        // We measure the execution time of this petition
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - get alarmas", userLoggedIn, RequestMethod.GET);
        // We call the service that will get us the filtered sell probabilities
        List<AlAlarmas> results = alarmaService.getAllAlarmas(userLoggedIn, filterActive);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis()-startTime);
        return results;
    }

    /**
     * PUT  /alarmas : Actualizar alarmas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la alarma no existe en la BBDD
     * @param alAlarmas alarma existente con datos nuevos
     * @return ResponseEntity con la alarma creado y/o la respuesta pertinente
     */
    @PutMapping(value = "/alarmas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<AlAlarmas> updateAlarma(@RequestBody AlAlarmas alAlarmas){
        // Variables for the logs
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - update alarmas", userLoggedIn, RequestMethod.PUT);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // The service will check the object
            AlAlarmas result = alarmaService.updateAlarma(userLoggedIn, alAlarmas);
            // In case everything went ok, we return ok
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(ALARMA_CONTROLLER_ENTITY_NAME, result.getIdAlarma().toString()))
                    .body(result);
        }catch(IntranetException e){
            /*ResponseEntity<AlAlarmas> response = handleException(e);
            httpStatus = response.getStatusCode();
            return response;
             */

            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(), e.getDefaultMessage()))
                    .body(null);
        }catch (Exception e) {
            // Something unexpectd happened
            log.error("Exception - {} Throw returning 500", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }

    }

    /**
     * GET  /alarmas/:id :Devuelve una alarma dado su id <br>
     * Devuelve un OK con la alarma si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar una alarma con ese id <br>
     * @param idAlarma id de la alarma a encontrar
     * @return ResponseEntity con la alarma y/o la respuesta pertinente
     */
    @GetMapping(value = "/alarmas/{idAlarma}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<AlAlarmas> getAlarma(@PathVariable Integer idAlarma){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info("[{}] {} - get alarmas", userLoggedIn, RequestMethod.GET);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // We call the service to give us the project type
            AlAlarmas result = alarmaService.getAlarma(userLoggedIn, idAlarma);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(result, httpStatus);
        }catch(IntranetException e){
            // The service didnt found the project type and threw an exception
            ResponseEntity<AlAlarmas> response = handleException(e);
            httpStatus = response.getStatusCode();
            return response;
        }catch (Exception e) {
            // Something unexpectd happened
            log.error("Exception - {} Throw returning 500", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /alarmas/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si la alarma que se intento dar de baja no existe <br>
     * @param idAlarma id del probabilidad de ventas a dar de baja
     * @return ResponseEntity con la alarma dado de baja y/o la respuesta pretinente
     *
     */
    @DeleteMapping(value = "/alarmas/{idAlarma}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<AlAlarmas> deleteAlarma(@PathVariable Integer idAlarma){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - delete alarmas", userLoggedIn, RequestMethod.DELETE);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // The service will do the comprobations of the object
            AlAlarmas result = alarmaService.deleteAlarma(userLoggedIn, idAlarma);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(ALARMA_CONTROLLER_ENTITY_NAME, result.toString())).build();
        }catch(IntranetException e){
            // Necesario refactorizar tambien el status
            ResponseEntity<AlAlarmas> response = handleException(e);
            httpStatus = response.getStatusCode();
            return response;
        }catch (Exception e) {
            log.error("Exception - {} Throw returning 500", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


    /**
     * Metodo que maneja la excepcion de IntranetExcepcion, y cambia el httpStatus en funcion de que error de, retornando la respuesta pertinente
     * @param e La IntranetExcepcion encontrada
     * @return ResponseEntity con el error que marcaba la intranetException
     */
    private ResponseEntity<AlAlarmas> handleException(IntranetException e){
        HttpStatus httpStatus;
        if(e.getErrorKey().equals(ErroresEnum.INVALID_ALARM_PARAMETERS.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.ALARM_ALREADY_EXISTS.getCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
            // We catch the exception
        }
        else if(e.getErrorKey().equals(ErroresEnum.ALARM_NOT_FOUND.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.ALARM_NOT_FOUND_TO_UPDATE.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.ALARM_NOT_FOUND_TO_DELETE.getCode())) {
            httpStatus = HttpStatus.NOT_FOUND;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        }
        else if(e.getErrorKey().equals(ErroresEnum.ALARM_THREAD_NOT_FOUND.getCode())){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        }
        else {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        }
    }

}
