package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.EstadosProyectoService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Rest controller for managing CtEstadosProyecto.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
@Log4j2
public class EstadosProyectoController {

    private final EstadosProyectoService estadosProyectoService;

    @Autowired
    public EstadosProyectoController(EstadosProyectoService estadosProyectoService) {
        this.estadosProyectoService = estadosProyectoService;
    }

    /**
     * GET /estadosProyecto: método que devuelve todos los estados Proyecto
     *
     * @param filterActive parametro booleano que define si se devuelven todos los EstadosProyecto o solo los activos
     * @return la lista de todos los estados proyecro
     * @throws IntranetException si el usuario loggeado es null
     */
    @GetMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Page<CtEstadosProyecto> getAllEstadosProyecto(Pageable pageable,boolean filterActive) throws IntranetException {
        return estadosProyectoService.getAllEstadosProyecto(pageable,filterActive);
    }
    /**
     * GET /estadosProyecto: metodo que devuelve todos los estados Proyecto
     *
     * @param filterActive parametro booleano que define si se devuelven todos los EstadosProyecto o solo los activos
     * @return la lista de todos los estados proyecro
     * @throws IntranetException si el usuario loggeado es null
     */
    @GetMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLERLIST_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<CtEstadosProyecto> getAllEstadosProyectoList(boolean filterActive) throws IntranetException {
        return estadosProyectoService.getAllEstadosProyectoList(filterActive);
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
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        List<CtEstadosProyecto> resultList;
        resultList = estadosProyectoService.getEstadosProyectoForActiveProjectsOrAllProjects(filterActive);
        return new ResponseEntity<>(resultList, HttpStatus.OK);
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> createEstadosProyecto(@RequestBody CtEstadosProyecto estadosProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_ESTADOPROYECTO,userLoggedIn,RequestMethod.POST);
            CtEstadosProyecto retrievedES = estadosProyectoService.createEstadosProyecto(estadosProyecto);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtEstadosProyecto.class.getName(),
                            retrievedES.getIdEstadoProyecto().toString())).body(retrievedES);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> actualizarEstadoProyecto(@RequestBody CtEstadosProyecto estadosProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.debug(LogConstants.LOG_DEBUG_RESTREQUESTPROYECTOCONTROLLER, userLoggedIn, RequestMethod.PUT,estadosProyecto);
            log.info(LogConstants.LOG_INFO_ACTUALIZARESTADOPROYECTO, userLoggedIn, RequestMethod.PUT,estadosProyecto.getIdEstadoProyecto());
            CtEstadosProyecto retrievedES = estadosProyectoService.updateEstadosProyecto(estadosProyecto);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosProyecto.class.getName(),
                    estadosProyecto.getIdEstadoProyecto().toString())).body(retrievedES);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.ESTADOS_PROYECTO_CONTROLLER_ACTIVAR_ESTADO_PROYECTO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosProyecto> activarEstadosProyecto(@RequestBody CtEstadosProyecto estadoProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVAR_ESTADOPROYECTO, userLoggedIn, RequestMethod.PUT,estadoProyecto.getIdEstadoProyecto());
            CtEstadosProyecto retrievedEstadosProyecto = estadosProyectoService.activarEstadosProyecto(estadoProyecto);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosProyecto.class.getName(),
                    estadoProyecto.getIdEstadoProyecto().toString())).body(retrievedEstadosProyecto);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT  /estadosProyecto/:id : metodo que da de baja el estado proyecto con "id" sin eliminarlo de la bbdd
     *
     * @param idEstadoProyecto id del Estado Proyecto
     * @return el ResponseEntity con status 200 (OK)
     * o status 400 (Bad Request) si el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.ESTADOSPROYECTOCONTROLLER_BORRARESTADOPROYECTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<Void> darDeBajaEstadoProyecto(@PathVariable Integer idEstadoProyecto) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_BAJA_ESTADOPROYECTO,userLoggedIn,RequestMethod.PUT,idEstadoProyecto);
            CtEstadosProyecto ctEstadosProyecto = estadosProyectoService.bajaEstadosProyecto(idEstadoProyecto);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtEstadosProyecto.class.getName(),
                    ctEstadosProyecto.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
