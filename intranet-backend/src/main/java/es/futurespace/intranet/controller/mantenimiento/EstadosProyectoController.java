package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.EstadosProyectoService;
import es.futurespace.intranet.utils.HeaderUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Rest controller for managing CtEstadosProyecto.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class EstadosProyectoController {

    private static final Logger log = LogManager.getLogger(EstadosProyectoController.class);

    @Autowired
    private EstadosProyectoService estadosProyectoService;


    /**
     * GET /estadosProyecto: metodo que devuelve todos los estados Proyecto
     * @param filterActive  parametro booleano que define si se devuelven todos
     *                      los EstadosProyecto o solo los activos
     * @return la lista de todos los estados proyecro
     * @throws IntranetException si el usuario loggeado es null
     */
    @GetMapping(value = "/estadosProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.COMERCIAL + "')")
    public List<CtEstadosProyecto> getAllEstadosProyecto(boolean filterActive) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info("[{}] {} - all estados proyecto", userLoggedIn, RequestMethod.GET);
        List<CtEstadosProyecto> resultList = estadosProyectoService.getAllEstadosProyecto(userLoggedIn, filterActive);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] resultList.size = {}", userLoggedIn, resultList.size());
        return resultList;
    }

    /**
     * GET  /estadosProyecto/:id :Devuelve un estado
     */
/*
    @RequestMapping(value = "/estadosProyecto/{id}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.COMERCIAL + "')")
    public ResponseEntity<EstadosProyecto> getEstadoOfertaProyecto(@PathVariable Long id) {

        EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();

        EstadosProyecto estadosOfertaAux = estadosProyectoCache.getEstadosProyectoById(id);
        return Optional.ofNullable(estadosOfertaAux)
                .map(result -> new ResponseEntity<>(
                        result,
                        HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
*/

    /**
     * POST  /estadosProyecto :Crear un nuevo estado de proyecto
     * @param estadosProyecto el estado proyecto a crear
     * @return el ResponseEntity con statuys 201 (Created) y el cuerpo del estado proyecto creado
     * o status 400 (Bad Request) su el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException IntranetException si el usuario loggeado es null
     */
    @PostMapping(value = "/estadosProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
    public ResponseEntity<CtEstadosProyecto> createEstadosProyecto(@RequestBody CtEstadosProyecto estadosProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - create ctEstadosProyecto", userLoggedIn, RequestMethod.POST);
        try {
            CtEstadosProyecto retrievedES = estadosProyectoService.createEstadosProyecto(estadosProyecto, userLoggedIn);
            return ResponseEntity.created(new URI("/api/ctEstadosProyecto/" + retrievedES.getIdEstadosProyecto()))
                    .headers(HeaderUtil.createEntityCreationAlert("ctEstadosProyecto",
                            retrievedES.getIdEstadosProyecto().toString())).body(retrievedES);
        } catch (IntranetException e){
            httpStatus  = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e){
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Responde {}", userLoggedIn, httpStatus);
        }
    }

    /**
     *
     * PUT  /estadosProyecto : Actualizar un estados proyecto existente
     * @param estadosProyecto el estado proyecto que se va a actualizar
     * @return el ResponseEntity con status 200 (OK) y el cuerpo del estado proyecto actualizado
     * o status 400 (Bad Request) su el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @PutMapping(value = "/estadosProyecto",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "," + AuthoritiesConstants.JEFE_PROYECTO + "," + AuthoritiesConstants.DIRECTOR + "," + AuthoritiesConstants.COMERCIAL + "')")
    public ResponseEntity<CtEstadosProyecto> updateEstadoOferta(@RequestBody CtEstadosProyecto estadosProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        HttpStatus httpStatus = HttpStatus.OK;
        log.debug("REST request to update ctEstadosProyecto : {}", userLoggedIn, RequestMethod.PUT);
        try {
            CtEstadosProyecto retrievedES = estadosProyectoService.updateEstadosProyecto(estadosProyecto, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert("ctEstadosProyecto", estadosProyecto.getIdEstadosProyecto()
                    .toString())).body(retrievedES);
        } catch (IntranetException e){
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(),
                            e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }


    /**
     * DELETE  /estadosProyecto/:id : metodo que da de baja el estado proyecto con "id" sin eliminarlo de la bbdd
     * @param idEstadoProyecto
     * @return el ResponseEntity con status 200 (OK)
     * o status 400 (Bad Request) si el estado proyecto no es valido
     * o status 500 (Internal Server Error) si el estado proyecto no se ha podido actualizar
     * @throws IntranetException si el susuario loggeado es null
     */
    @DeleteMapping(value = "/estadosProyecto/{idEstadoProyecto}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('" + AuthoritiesConstants.ADMIN + "')")
    public ResponseEntity<Void> BajaEstadoProyecto(@PathVariable Integer idEstadoProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        HttpStatus httpStatus = HttpStatus.OK;
        log.debug("[{}] {} baja ctEstadosProyecto : {}", userLoggedIn, RequestMethod.DELETE, idEstadoProyecto);
        try {
            CtEstadosProyecto ctEstadosProyecto = estadosProyectoService.bajaEstadosProyecto(idEstadoProyecto, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("ctEstadosProyecto", ctEstadosProyecto.toString())).build();

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert
                    (e.getEntityName(), e.getErrorKey(), e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }
}
