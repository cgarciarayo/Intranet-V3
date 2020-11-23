package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.TipoActividadService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;


/**
 * REST controller for managing CtTiposActividad.
 */
@RestController
@RequestMapping("/api")
public class TipoActividadController {

    private static final Logger log = FsLogManager.getLogger(TipoActividadController.class);

    @Autowired
    private TipoActividadService tipoActividadService;

    /**
     * POST  /ctTiposActividad : Crear un nuevo TipoActividad
     *
     * @param ctTiposActividad el objeto CtTiposActvidad a crear
     * @return el ResponseEntity con estado 201 (Creado) y con el cuerpo del nuevo tipo de actividad, o con estado
     * 400 (Bad Request) si el tipoActividad ya tiene un ID
     */
    @PostMapping(value = "/tipoActividad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTiposActividad> createTipoActividad(@RequestBody CtTiposActividad ctTiposActividad) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - create ctTiposActividad", userLoggedIn, RequestMethod.POST);
        try {
            CtTiposActividad retrievedCtTiposActividad = tipoActividadService.createTipoActividad(ctTiposActividad, userLoggedIn);

            return ResponseEntity.created(new URI("/api/ctTiposActividad/" + retrievedCtTiposActividad.getIdTipoActividad()))
                    .headers(HeaderUtil.createEntityCreationAlert("ctTiposActividad",
                            retrievedCtTiposActividad.getIdTipoActividad().toString())).body(retrievedCtTiposActividad);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(e.getEntityName(), e.getErrorKey(),
                    e.getDefaultMessage())).body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT  /ctTiposActividad : Modifica un CtTiposActividad existente.
     *
     * @param ctTiposActividad el objeto CtTiposActvidada modificar
     * @return el ResponseEntity con estado 200 (OK) y con el cuerpo del tipo de actividad a modificar, o con estado
     * 400 (Bad Request) si el tipoActividad no es valido, o con estado 500 (Internal Server Error) si el CtTiposActividad no
     * puede ser actualizado
     */
    @PutMapping(value = "/tipoActividad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTiposActividad> updateTipoActividad(@RequestBody CtTiposActividad ctTiposActividad) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - update ctTiposActividad", userLoggedIn, RequestMethod.POST);
        try {
            CtTiposActividad result = tipoActividadService.updateTipoActividad(ctTiposActividad, userLoggedIn);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert("CtTiposActividad", ctTiposActividad.getIdTipoActividad().toString()))
                    .body(result);
        } catch (IntranetException e) {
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
     * DELETE  /CtTiposActividad/:id : setea la fechaBaha en tiposEmpleado.
     *
     * @param idTipoActividad el id de tiposEmpleado para setear la fechaBaja
     * @return el ResponseEntity con estado 200 (OK)
     */
    @DeleteMapping(value = "/tipoActividad/{idTipoActividad}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<Void> bajaTipoActividad(@PathVariable Integer idTipoActividad) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info("[{}] {} - baja tipoActividad id[{}]", userLoggedIn, RequestMethod.DELETE, idTipoActividad);
        try {
            CtTiposActividad result = tipoActividadService.bajaTipoActividad(idTipoActividad, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("tipoActividad", result.toString())).build();
        } catch (IntranetException e) {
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
     * GET  /tipoActividad : devuelve todos los tipoActividad.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */
    @GetMapping(value = "/tipoActividad",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public List<CtTiposActividad> getAllTipoActividad(boolean filterActive) {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - all tipoActividad", userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList;
        if (filterActive) {
            resultList = tipoActividadService.getTipoActividadActivas(userLoggedIn, filterActive);
        } else {
            resultList = tipoActividadService.getAllTipoActividad(userLoggedIn, filterActive);
        }
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * GET  /tipoActividad/:id : devuelve tipoActividad.
     *
     * @param idTipoActividad el id del tipoActividad to devolver
     * @return el ResponseEntity con estado 200 (OK) y con el cuerpo de tipoActividad, o con estado 404 (Not Found)
     */
    @GetMapping(value = "/tipoActividad/{idTipoActividad}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public ResponseEntity<CtTiposActividad> getTipoActividad(@PathVariable Integer idTipoActividad) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info("[{}] {} - tipoActividad [{}]", userLoggedIn, RequestMethod.GET, idTipoActividad);
        try {
            CtTiposActividad ctTiposActividad = tipoActividadService.getTipoActividad(idTipoActividad, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ctTiposActividad, httpStatus);
        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(httpStatus);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info("[{}] Response {}", userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /tipoActividad : devuelve Actividad comercial/ Preventa & Desarrollo de proyecto/Producto
     *
     * @return el ResponseEntity con estado 200 (OK) y la lista de Actividad IQA
     */
    @GetMapping(value = "/tipoActividad/iqa",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public List<CtTiposActividad> getAllTipoActividadIQA() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - tipoActividad 20, 21", userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList = tipoActividadService.getAllTipoActividadIQA(userLoggedIn);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * GET  /tipoActividad : devuelve Vacaciones & Desarrollo de proyecto/Producto
     *
     * @return el ResponseEntity con estado 200 (OK) y la lista de  Actividad IQA
     */
    @GetMapping(value = "/tipoActividad/iqa/future",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public List<CtTiposActividad> getAllTipoActividadIQAFuture() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - tipoActividad 1, 21", userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList = tipoActividadService.getAllTipoActividadIQAFuture(userLoggedIn);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * Devuelve todas las actividades para el proyecto 0 incluidas vacaciones para Largo Plazo
     *
     * @return todas las actividades para el proyecto 0 incluidas vacaciones (para Largo Plazo)
     */
    @GetMapping(value = "/tipoActividad/iqa/futureLargoPlazo",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN +"')") // se llama desde Largo Plazo
    public List<CtTiposActividad> getAllTipoActividadIQAFutureLargoPlazo() {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] {} - tipoActividad 21", userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList = tipoActividadService.getAllTipoActividadIQAFutureLargoPlazo(userLoggedIn);
        log.info("[{}] Response {}", userLoggedIn, HttpStatus.OK);
        log.debug("[{}] Elapsed time = {}ms", userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }
}
