package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.ProbabilidadesVentaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class ProbabilidadesVentaController {
    private static final Logger log = LogManager.getLogger(ProbabilidadesVentaController.class);
    private static final String PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME = "Probabilidades Venta Controller";

    private final ProbabilidadesVentaService probabilidadesVentaService;

    @Autowired
    public ProbabilidadesVentaController(ProbabilidadesVentaService probabilidadesVentaService) {
        this.probabilidadesVentaService = probabilidadesVentaService;
    }

    /**
     * POST  /probabilidadesVenta :Crear una nueva probabilidad de ventas
     * Devuelve UNAUTHORIZED si no hay un usuario logeado <br>
     * Devuelve BAD_REQUEST si la probabilidad de ventas que intenta crear tiene la probabilidad null
     *
     * @param ctProbabilidadesVenta probabilidad de ventas a crear
     * @return ResponseEntity con la probabilidad de ventas creado
     */
    @PostMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_CREARPROBABILIDADVENTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtProbabilidadesVenta> createProbabilidadesVenta(@RequestBody CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.CREATED;
        Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
        log.info(LogConstants.LOG_CREATE_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.POST);
        try {
            // If the logged user doesnt exist, we throw a custom exception that will result in an UNAUTHORIZED response to the front
            checkCurrentUserIsLogged(idCiaUserLogged);
            // In other case, we create the new type, calling the service class
            CtProbabilidadesVenta result = probabilidadesVentaService.createProbabilidadesVenta(userLoggedIn, ctProbabilidadesVenta);
            // If everything went good, we return the new object and a 201 response
            return ResponseEntity.created(new URI("/api/probabilidadesVenta/" + result.getIdProbabilidadesVenta()))
                    .headers(HeaderUtil.createEntityCreationAlert(PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME, result.getIdProbabilidadesVenta().toString()))
                    .body(result);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtProbabilidadesVenta.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * GET  /probabilidadesVenta : Devuelve todas las probabilidades de ventas de la caché <br>
     *
     * @param filterActive indica si se cogen todas las probabilidades o solo las activas
     * @return ResponseEntity con la lista de todas los probabilidades
     */
    @GetMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    @ResponseBody
    public List<CtProbabilidadesVenta> getAllProbabilidadesVenta(@RequestParam boolean filterActive) {
        // We measure the execution time of this petition
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_GET_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.GET);

        // We call the service that will get us the filtered sell probabilities
        List<CtProbabilidadesVenta> results = probabilidadesVentaService.getAllProbabilidadesVenta(userLoggedIn, filterActive);

        log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        return results;
    }


    /**
     * PUT  /probabilidadesVenta : Actualizar probabilidades de ventas <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id de la probabilidad no existe en la BBDD
     *
     * @param ctProbabilidadesVenta probabilidad de ventas existente con datos nuevos
     * @return ResponseEntity con el probabilidad de ventas creado y/o la respuesta pertinente
     */
    @PutMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_ACTUALIZARPROBABILIDADESVENTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtProbabilidadesVenta> updateProbabilidadesVenta(@RequestBody CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {
        // Variables for the logs
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.PUT);
        try {
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            checkCurrentUserIsLogged(idCiaUserLogged);
            // The service will check the object
            CtProbabilidadesVenta result = probabilidadesVentaService.updateProbabilidadesVenta(userLoggedIn, ctProbabilidadesVenta);
            // In case everything went ok, we return ok
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityCreationAlert(PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME, result.getIdProbabilidadesVenta().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtProbabilidadesVenta.class, ctProbabilidadesVenta);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /probabilidadesVenta/:id :Devuelve un probabilidad de ventas <br>
     * Devuelve un OK con el proyecto si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar un proyecto con ese id <br>
     *
     * @param idProbabilidadesVenta id del probabilidad de ventas a encontrar
     * @return ResponseEntity con el probabilidad de ventas y/o la respuesta pertinente
     */
    @GetMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_OBTENERPROBABILIDADESVENTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // @PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<CtProbabilidadesVenta> getProbabilidadesVenta(@PathVariable Integer idProbabilidadesVenta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_GET_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.GET);
        try {
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            checkCurrentUserIsLogged(idCiaUserLogged);
            // We call the service to give us the project type
            CtProbabilidadesVenta ctProbabilidadesVenta = probabilidadesVentaService.getProbabilidadesVenta(userLoggedIn, idProbabilidadesVenta);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ctProbabilidadesVenta, httpStatus);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtProbabilidadesVenta.class, idProbabilidadesVenta);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @PutMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_ALTA_PROBABILIDAD_VENTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtProbabilidadesVenta> altaProbabilidadesVenta(@RequestBody CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ALTA_PROBABILIDAD_VENTA, userLoggedIn, RequestMethod.PUT);
        try {
            CtProbabilidadesVenta retrievedProbabilidadesVenta = probabilidadesVentaService.altaProbabilidadesVenta(ctProbabilidadesVenta, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtProbabilidadesVenta.class.getName(), ctProbabilidadesVenta.getIdProbabilidadesVenta().toString())).body(retrievedProbabilidadesVenta);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtEstadosProyecto.class, ctProbabilidadesVenta);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /probabilidadesVenta/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si el proyecto que se intento dar de baja no existe <br>
     *
     * @param idProbabilidadesVenta id del probabilidad de ventas a dar de baja
     * @return ResponseEntity con el probabilidad de ventas dado de baja y/o la respuesta pretinente
     */
    @DeleteMapping(value = ApiConstants.PROBABILIDADVENTACONTROLLER_BORRARPROBABILIDADESVENTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.MANAGER+ "," + AuthoritiesConstants.COMERCIAL+ "," + AuthoritiesConstants.VALIDADOR+"')")
    public ResponseEntity<CtProbabilidadesVenta> bajaProbabilidadesVenta(@PathVariable Integer idProbabilidadesVenta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_DELETE_PROBABILIDADESVENTACONTROLLER, userLoggedIn, RequestMethod.DELETE);
        try {
            // If the user logged doesnt exists we throw an exception
            Integer idCiaUserLogged = SecurityUtils.getCurrentUserUidCia();
            checkCurrentUserIsLogged(idCiaUserLogged);
            // The service will do the comprobations of the object
            CtProbabilidadesVenta result = probabilidadesVentaService.bajaProbabilidadesVenta(userLoggedIn, idProbabilidadesVenta);

            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(PROBABILIDAD_VENTAS_CONTROLLER_ENTITY_NAME, result.toString())).build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtProbabilidadesVenta.class, idProbabilidadesVenta);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * Método que maneja la excepción de IntranetExcepcion, y cambia el httpStatus en funcion de que error de, retornando la respuesta pertinente
     *
     * @param e La IntranetExcepcion encontrada
     * @return ResponseEntity con el error que marcaba la intranetException
     */
    private ResponseEntity<CtProbabilidadesVenta> handleException(IntranetException e) {
        HttpStatus httpStatus;
        if (e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_PROBABILITY_NULL.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS.getCode())) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
            // We catch the exception
        } else if (e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND.getCode()) ||
                e.getErrorKey().equals(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND_TO_UPDATE.getCode())) {
            httpStatus = HttpStatus.NOT_FOUND;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } else {
            httpStatus = HttpStatus.UNAUTHORIZED;
            return ResponseEntity.status(httpStatus).headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        }
    }

    private void checkCurrentUserIsLogged(Integer idCiaUsuarioAlta) throws IntranetException {
        if (idCiaUsuarioAlta == null) {
            throw new IntranetException(HttpStatus.UNAUTHORIZED);
        }
    }
}
