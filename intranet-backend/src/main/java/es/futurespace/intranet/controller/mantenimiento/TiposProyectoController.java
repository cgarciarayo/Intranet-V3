package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;

import es.futurespace.intranet.service.mantenimiento.TiposProyectoService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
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
public class TiposProyectoController {
    private static final Logger log = LogManager.getLogger(TiposProyectoController.class);
    private static final String TIPOPROYECTOCONTROLLER_ENTITY_NAME = "Tipo Proyecto Controller";

    @Autowired
    private TiposProyectoService tiposProyectoService;



    /**
     * POST  /tiposProyecto :Crear un nuevo tipo de proyecto
     * Devuelve UNAUTHORIZED si no hay un usuario logeado <br>
     * Devuelve BAD_REQUEST si el tipo de proyecto que intenta crear tiene el nombre null
     * @param tiposProyecto tipo de proyecto a crear
     * @return ResponseEntity con el tipo de proyecto creado
     */
    @PostMapping(value = "/tiposProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTiposProyecto> createTipoProyecto(@RequestBody CtTiposProyecto tiposProyecto) throws URISyntaxException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.CREATED;
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] {} - create tiposProyecto", userLoggedIn, RequestMethod.POST);
        try{
            // If the logged user doesnt exist, we throw a custom exception that will result in an UNAUTHORIZED response to the front
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // In other case, we create the new type, calling the service class
            CtTiposProyecto result = tiposProyectoService.createTipoProyectos(tiposProyecto, userLoggedIn);
            // If evrything went good, we return the new object and a 201 response
            return ResponseEntity.created(new URI("/api/tiposProyecto/" + result.getIdTipoProyecto()))
                    .headers(HeaderUtil.createEntityCreationAlert(TIPOPROYECTOCONTROLLER_ENTITY_NAME, result.getIdTipoProyecto().toString()))
                    .body(result);

        }catch(IntranetException e){
            ResponseEntity<CtTiposProyecto> response = handleException(e);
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
     * GET  /tiposProyecto : Devuelve todos los tipos de proyecto de la cache <br>
     * @param filterActive indica si se cogen todos los tipos o solo los activos
     * @return ResponseEntity con la lista de todos los tipos
     */
    @GetMapping(value = "/tiposProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    @ResponseBody
    public List<CtTiposProyecto> getAllTiposProyecto(@RequestParam boolean filterActive){
        // We measure the execution time of this petition
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - get tiposProyecto", userLoggedIn, RequestMethod.GET);
        // We call the service that will get us the filtered project types
        List<CtTiposProyecto> results = tiposProyectoService.getAllTipoProyectos(userLoggedIn,filterActive);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis()-startTime);
        return results;
    }


    /**
     * PUT  /tiposProyecto : Actualizar tipos de proyecto <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id del tipo no existe en la BBDD
     * @param tiposProyecto tipo de proyecto existente con datos nuevos
     * @return ResponseEntity con el tipo de proyecto creado y/o la respuesta pertinente
     */
    @PutMapping(value = "/tiposProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTiposProyecto> updateTipoProyecto(@RequestBody CtTiposProyecto tiposProyecto){
        // Variables for the logs
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - update tiposProyecto", userLoggedIn, RequestMethod.PUT);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // The service will do the comprobations of the object
            CtTiposProyecto result = tiposProyectoService.updateTipoProyectos(tiposProyecto, userLoggedIn);
            // In case evrything went ok, we return ok
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(TIPOPROYECTOCONTROLLER_ENTITY_NAME, result.getIdTipoProyecto().toString()))
                    .body(result);
        }catch(IntranetException e){
            ResponseEntity<CtTiposProyecto> response = handleException(e);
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
     * GET  /tiposProyecto/:id :Devuelve un tipo de proyecto <br>
     * Devuelve un OK con el proyecto si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar un proyecto con ese id <br>
     * @param idTipoProyecto id del tipo de proyecto a encontrar
     * @return ResponseEntity con el tipo de proyecto y/o la respuesta pertinente
     */
    @GetMapping(value = "/tiposProyecto/{idTipoProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<CtTiposProyecto> getTipoProyecto(@PathVariable Integer idTipoProyecto){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info("[{}] {} - get tiposProyecto", userLoggedIn, RequestMethod.GET);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // We call the service to give us the project type
            CtTiposProyecto ctTiposProyecto = tiposProyectoService.getTipoProyectos(idTipoProyecto, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ctTiposProyecto, httpStatus);
        }catch(IntranetException e){
            ResponseEntity<CtTiposProyecto> response = handleException(e);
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
     * DELETE  /tiposProyecto/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si el proyecto que se intento dar de baja no existe <br>
     * @param idTipoProyecto id del tipo de proyecto a dar de baja
     * @return ResponseEntity con el tipo de proyecto dado de baja y/o la respuesta pretinente
     *
     */
    @DeleteMapping(value = "/tiposProyecto/{idTipoProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<CtTiposProyecto> BajaTiposProyecto(@PathVariable Integer idTipoProyecto){
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - delete tiposProyecto", userLoggedIn, RequestMethod.DELETE);
        try{
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            if(idCiaUserLogged == null){
                throw new IntranetException(HttpStatus.UNAUTHORIZED);
            }
            // The service will do the comprobations of the object
            CtTiposProyecto result = tiposProyectoService.bajaTipoProyectos(idTipoProyecto, userLoggedIn);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(TIPOPROYECTOCONTROLLER_ENTITY_NAME, result.toString())).build();
        }catch(IntranetException e){
            ResponseEntity<CtTiposProyecto> response = handleException(e);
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
    private ResponseEntity<CtTiposProyecto> handleException(IntranetException e){
        HttpStatus httpStatus;
        if(e.getErrorKey().equals(ErroresEnum.PROJECT_TYPE_NOMBRE_NULL.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS.getCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
            // We catch the exception
        }
        else if(e.getErrorKey().equals(ErroresEnum.PROJECT_TYPE_NOT_FOUND.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE)) {
            httpStatus = HttpStatus.NOT_FOUND;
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
