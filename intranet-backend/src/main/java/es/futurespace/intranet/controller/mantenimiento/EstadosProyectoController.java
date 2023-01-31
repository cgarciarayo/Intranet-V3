package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.EstadosProyectoService;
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

/**
 * Rest controller for managing CtEstadosProyecto.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class EstadosProyectoController {

    private static final Logger log = LogManager.getLogger(EstadosProyectoController.class);

    private final EstadosProyectoService estadosProyectoService;

    @Autowired
    public EstadosProyectoController(EstadosProyectoService estadosProyectoService) {
        this.estadosProyectoService = estadosProyectoService;
    }

    /**
     * GET /estadosProyecto: metodo que devuelve todos los estados Proyecto
     *
     * @param filterActive parametro booleano que define si se devuelven todos los EstadosProyecto o solo los activos
     * @return la lista de todos los estados proyecro
     * @throws IntranetException si el usuario loggeado es null
     */
    @GetMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<CtEstadosProyecto> getAllEstadosProyecto(boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);
        return estadosProyectoService.getAllEstadosProyecto(userLoggedIn, filterActive);
    }

    /**
     * GET /estadosProyectoForActiveOrAllProjects: Método que devuelve una lista con los estados de proyecto que
     * corresponden a un proyecto activo o a cualquier proyecto
     *
     * @param filterActive booleano para indicar si se quieren solo los estados para proyectos activos (true) o los
     *                     estados para todos los proyectos (false).
     * @return la lista de estadosProyecto
     * @throws IntranetException si el usuario loggeado es null
     */
    @GetMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_OBTENERESTADOSPROYECTOLISTAACTIVOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtEstadosProyecto>> getEstadosProyectoForActiveProjectsOrAllProjects(boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            List<CtEstadosProyecto> resultList;
            resultList = estadosProyectoService.getEstadosProyectoForActiveProjectsOrAllProjects(userLoggedIn, filterActive);
            return new ResponseEntity<>(resultList, httpStatus);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosProyecto.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }

    /**
     * POST  /estadosProyecto :Crear un nuevo estado de proyecto
     *
     * @param estadosProyecto el estado proyecto a crear
     * @return el ResponseEntity con statuys 201 (Created) y el cuerpo del estado proyecto creado
     * o status 400 (Bad Request) su el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException IntranetException si el usuario loggeado es null
     */
    @PostMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_CREARESTADOPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<CtEstadosProyecto> createEstadosProyecto(@RequestBody CtEstadosProyecto estadosProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);
        try {
            CtEstadosProyecto retrievedES = estadosProyectoService.createEstadosProyecto(estadosProyecto, userLoggedIn);
            return ResponseEntity.created(new URI("/api/ctEstadosProyecto/" + retrievedES.getIdEstadoProyecto()))
                    .headers(HeaderUtil.createEntityCreationAlert("ctEstadosProyecto",
                            retrievedES.getIdEstadoProyecto().toString())).body(retrievedES);
        } catch (IntranetException e) {
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosProyecto.class);
        }
    }

    /**
     * PUT  /estadosProyecto : Actualizar un estados proyecto existente
     *
     * @param estadosProyecto el estado proyecto que se va a actualizar
     * @return el ResponseEntity con status 200 (OK) y el cuerpo del estado proyecto actualizado
     * o status 400 (Bad Request) su el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @PutMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_ACTUALIZARESTADOPROYECTO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> actualizarEstadoOferta(@RequestBody CtEstadosProyecto estadosProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);
        log.debug(LogConstants.LOG_DEBUG_RESTREQUESTPROYECTOCONTROLLER, userLoggedIn, RequestMethod.PUT);
        try {
            CtEstadosProyecto retrievedES = estadosProyectoService.updateEstadosProyecto(estadosProyecto, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert("ctEstadosProyecto",
                    estadosProyecto.getIdEstadoProyecto().toString())).body(retrievedES);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosProyecto.class);
        }
    }

    /**
     * PUT  /estadoProyecto : Activar un estados proyecto existente
     *
     * @param estadoProyecto el estado proyecto que se va a activar
     * @return el ResponseEntity con status 200 (OK) y el cuerpo del estado proyecto activado
     * o status 400 (Bad Request) su el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido activar
     * @throws IntranetException si el susuario loggeado es null
     */
    @PutMapping(value = ApiConstants.ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> activarEstadosProyecto(@RequestBody CtEstadosProyecto estadoProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ACTIVAR_ESTADOPROYECTO, userLoggedIn, RequestMethod.PUT);
        try {
            checkCurrentUserIsLogged(userLoggedIn);
            CtEstadosProyecto retrievedEstadosProyecto = estadosProyectoService.avtivarEstadosProyecto(estadoProyecto, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosProyecto.class.getName(), estadoProyecto.getIdEstadoProyecto().toString())).body(retrievedEstadosProyecto);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtEstadosProyecto.class, estadoProyecto);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /estadosProyecto/:id : metodo que da de baja el estado proyecto con "id" sin eliminarlo de la bbdd
     *
     * @param idEstadoProyecto id del Estado Proyecto
     * @return el ResponseEntity con status 200 (OK)
     * o status 400 (Bad Request) si el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @DeleteMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<Void> darDeBajaEstadoProyecto(@PathVariable Integer idEstadoProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        checkCurrentUserIsLogged(userLoggedIn);
        try {
            CtEstadosProyecto ctEstadosProyecto = estadosProyectoService.bajaEstadosProyecto(idEstadoProyecto, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("ctEstadosProyecto", ctEstadosProyecto.toString())).build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(Void.class);
        }
    }

    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }
}
