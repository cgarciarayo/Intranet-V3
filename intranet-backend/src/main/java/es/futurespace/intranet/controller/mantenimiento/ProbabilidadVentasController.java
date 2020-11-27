package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.ProbabilidadVentasService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProbabilidadVentasController {
    private static final Logger log = LogManager.getLogger(ProbabilidadVentasController.class);
    private static final String PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME = "Probabilidad Ventas Controller";

    @Autowired
    private ProbabilidadVentasService probabilidadVentasService;



    /**
     * POST  /probabilidadVentas :Crear una nueva probabilidad de ventas
     * Devuelve UNAUTHORIZED si no hay un usuario logeado <br>
     * Devuelve BAD_REQUEST si la probabilidad de ventas que intenta crear tiene la probabilidad null
     * @param ctProbabilidadVentas probabilidad de ventas a crear
     * @return ResponseEntity con la probabilidad de ventas creado
     */
    @PostMapping(value = "/probabilidadVentas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtProbabilidadVentas> createProbabilidadVentas(@RequestBody CtProbabilidadVentas ctProbabilidadVentas) throws URISyntaxException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.CREATED;
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] {} - create probabilidadVentas", userLoggedIn, RequestMethod.POST);
        try{
            // If the logged user doesnt exist, we throw a custom exception that will result in an UNAUTHORIZED response to the front
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // In other case, we create the new type, calling the service class
            CtProbabilidadVentas result = probabilidadVentasService.createProbabilidadVentas(userLoggedIn, ctProbabilidadVentas);
            // If everything went good, we return the new object and a 201 response
            return ResponseEntity.created(new URI("/api/probabilidadVentas/" + result.getIdProbabilidadVentas()))
                    .headers(HeaderUtil.createEntityCreationAlert(PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME, result.getIdProbabilidadVentas().toString()))
                    .body(result);

        }catch(IntranetException e){
            ResponseEntity<CtProbabilidadVentas> response = handleException(e);
            httpStatus = response.getStatusCode();
            return response;
        }catch (Exception e) {
            // Any other error
            log.error("Exception - {} Throw returning 500", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }

    }

    /**
     * GET  /probabilidadVentas : Devuelve todas las probabilidades de ventas de la cache <br>
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas los probabilidades
     */
    @GetMapping(value = "/probabilidadVentas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    @ResponseBody
    public List<CtProbabilidadVentas> getAllProbabilidadVentas(@RequestParam boolean filterActive){
        // We measure the execution time of this petition
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - get probabilidadVentas", userLoggedIn, RequestMethod.GET);
        // We call the service that will get us the filtered sell probabilities
        List<CtProbabilidadVentas> results = probabilidadVentasService.getAllProbabilidadVentas(userLoggedIn, filterActive);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis()-startTime);
        return results;
    }


    /**
     * PUT  /probabilidadVentas : Actualizar probabilidades de ventas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la probabilidad no existe en la BBDD
     * @param ctProbabilidadVentas probabilidad de ventas existente con datos nuevos
     * @return ResponseEntity con el probabilidad de ventas creado y/o la respuesta pertinente
     */
    @PutMapping(value = "/probabilidadVentas",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtProbabilidadVentas> updateProbabilidadVentas(@RequestBody CtProbabilidadVentas ctProbabilidadVentas){
        // Variables for the logs
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - update probabilidadVentas", userLoggedIn, RequestMethod.PUT);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // The service will check the object
            CtProbabilidadVentas result = probabilidadVentasService.updateProbabilidadVentas(userLoggedIn, ctProbabilidadVentas);
            // In case everything went ok, we return ok
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME, result.getIdProbabilidadVentas().toString()))
                    .body(result);
        }catch(IntranetException e){
            ResponseEntity<CtProbabilidadVentas> response = handleException(e);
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
     * GET  /probabilidadVentas/:id :Devuelve un probabilidad de ventas <br>
     * Devuelve un OK con el proyecto si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar un proyecto con ese id <br>
     * @param idProbabilidadVentas id del probabilidad de ventas a encontrar
     * @return ResponseEntity con el probabilidad de ventas y/o la respuesta pertinente
     */
    @GetMapping(value = "/probabilidadVentas/{idProbabilidadVentas}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<CtProbabilidadVentas> getProbabilidadVentas(@PathVariable Integer idProbabilidadVentas){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info("[{}] {} - get probabilidadVentas", userLoggedIn, RequestMethod.GET);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // We call the service to give us the project type
            CtProbabilidadVentas ctProbabilidadVentas = probabilidadVentasService.getProbabilidadVentas(userLoggedIn, idProbabilidadVentas);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ctProbabilidadVentas, httpStatus);
        }catch(IntranetException e){
            // The service didnt found the project type and threw an exception
            ResponseEntity<CtProbabilidadVentas> response = handleException(e);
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
     * DELETE  /probabilidadVentas/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si el proyecto que se intento dar de baja no existe <br>
     * @param idProbabilidadVentas id del probabilidad de ventas a dar de baja
     * @return ResponseEntity con el probabilidad de ventas dado de baja y/o la respuesta pretinente
     *
     */
    @DeleteMapping(value = "/probabilidadVentas/{idProbabilidadVentas}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<CtProbabilidadVentas> bajaProbabilidadVentas(@PathVariable Integer idProbabilidadVentas){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - delete probabilidadVentas", userLoggedIn, RequestMethod.DELETE);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // The service will do the comprobations of the object
            CtProbabilidadVentas result = probabilidadVentasService.bajaProbabilidadVentas(userLoggedIn, idProbabilidadVentas);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME, result.toString())).build();
        }catch(IntranetException e){
            // Necesario refactorizar tambien el status
            ResponseEntity<CtProbabilidadVentas> response = handleException(e);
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
    private ResponseEntity<CtProbabilidadVentas> handleException(IntranetException e){
        HttpStatus httpStatus;
        if(e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_PROBABILITY_NULL.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS.getCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
            // We catch the exception
        }
        else if(e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE.getCode())) {
            httpStatus = HttpStatus.NOT_FOUND;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        }else {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        }
    }
}
