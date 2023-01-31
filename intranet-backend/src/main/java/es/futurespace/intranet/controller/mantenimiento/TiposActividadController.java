package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.sql.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;


/**
 * REST controller for managing CtTiposActividad.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class TiposActividadController {

    private static final Logger log = FsLogManager.getLogger(TiposActividadController.class);

    private final TiposActividadService tiposActividadService;

    @Autowired
    public TiposActividadController(TiposActividadService tiposActividadService) {
        this.tiposActividadService = tiposActividadService;
    }

    /**
     * POST  /ctTipoActividad : Crear un nuevo TipoActividad
     *
     * @param ctTiposActividad el objeto CtTiposActvidad a crear
     * @return el ResponseEntity con estado 201 (Creado) y con el cuerpo del nuevo tipo de actividad, o con estado
     * 400 (Bad Request) si el tipoActividad ya tiene un ID
     */
    @PostMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_CREARTIPOACTIVIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTiposActividad> createTipoActividad(@RequestBody CtTiposActividad ctTiposActividad) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_CREATE_CTTIPOACTIVIDAD, userLoggedIn, RequestMethod.POST);
        try {
            CtTiposActividad retrievedCtTiposActividad = tiposActividadService.createTipoActividad(ctTiposActividad, userLoggedIn);

            return ResponseEntity.created(new URI("/api/ctTiposActividad/" + retrievedCtTiposActividad.getIdTipoActividad()))
                    .headers(HeaderUtil.createEntityCreationAlert("ctTiposActividad",
                            retrievedCtTiposActividad.getIdTipoActividad().toString())).body(retrievedCtTiposActividad);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtTiposActividad.class, ctTiposActividad);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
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
    @PutMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_ACTUALIZARTIPOACTIVIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtTiposActividad> updateTipoActividad(@RequestBody CtTiposActividad ctTiposActividad) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_CTTIPOACTIVIDAD, userLoggedIn, RequestMethod.POST);
        try {
            CtTiposActividad result = tiposActividadService.updateTipoActividad(ctTiposActividad, userLoggedIn);
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert("CtTiposActividad", ctTiposActividad.getIdTipoActividad().toString()))
                    .body(result);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtTiposActividad.class, ctTiposActividad);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /CtTiposActividad/:id : setea la fechaBaha en tiposEmpleado.
     *
     * @param idTipoActividad el id de tiposEmpleado para setear la fechaBaja
     * @return el ResponseEntity con estado 200 (OK)
     */
    @DeleteMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<Void> bajaTipoActividad(@PathVariable Integer idTipoActividad) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_DELETE_TIPOACTIVIDADID, userLoggedIn, RequestMethod.DELETE, idTipoActividad);
        try {
            CtTiposActividad result = tiposActividadService.bajaTipoActividad(idTipoActividad, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("tipoActividad", result.toString())).build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtTiposActividad.class, idTipoActividad);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /tipoActividad : devuelve todos los tipoActividad.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public List<CtTiposActividad> getAllTipoActividad(boolean filterActive) throws IntranetException {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LOG_INFO + "all tipoActividad", userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList;
        if (filterActive) {
            resultList = tiposActividadService.getTipoActividadActivas(userLoggedIn, filterActive);
        } else {
            resultList = tiposActividadService.getAllTipoActividad(userLoggedIn, filterActive);
        }
        log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD, userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * GET  /tipoActividad : devuelve todos los tipoActividad de IA Semanal.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<CtTiposActividad> getAllTipoActividadIA() throws IntranetException {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_ALLTIPOACTIVIDAD, userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList;
        resultList = tiposActividadService.getAllTipoActividadIA(userLoggedIn);
        log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD, userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }


    /**
     * GET  /tipoActividad/:id : devuelve tipoActividad.
     *
     * @param idTipoActividad el id del tipoActividad to devolver
     * @return el ResponseEntity con estado 200 (OK) y con el cuerpo de tipoActividad, o con estado 404 (Not Found)
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public ResponseEntity<CtTiposActividad> getTipoActividad(@PathVariable Integer idTipoActividad) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_GET_TIPOACTIVIDAD, userLoggedIn, RequestMethod.GET, idTipoActividad);
        try {
            CtTiposActividad ctTiposActividad = tiposActividadService.getTipoActividad(idTipoActividad, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return new ResponseEntity<>(ctTiposActividad, httpStatus);
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtTiposActividad.class, idTipoActividad);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    @PutMapping(value = ApiConstants.TIPOSACTIVIDAD_ACTIVAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposActividad> activarTipoActividad(@RequestBody CtTiposActividad tipoActividad) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_CTTIPOACTIVIDAD, userLoggedIn, RequestMethod.PUT);
        try {
            CtTiposActividad retrievedTipoActividad = tiposActividadService.activarTipoActividad(tipoActividad, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtTiposActividad.class.getName(), tipoActividad.getIdTipoActividad().toString())).body(retrievedTipoActividad);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtTiposActividad.class, tipoActividad);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * GET  /tipoActividad : devuelve Actividad comercial/ Preventa & Desarrollo de proyecto/Producto
     *
     * @return el ResponseEntity con estado 200 (OK) y la lista de Actividad IQA
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public List<CtTiposActividad> getAllTipoActividadIQA() throws IntranetException {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_TIPOACTIVIDAD20_21, userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList = tiposActividadService.getAllTipoActividadIQA(userLoggedIn);
        log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD, userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * GET  /tipoActividad : devuelve Vacaciones & Desarrollo de proyecto/Producto
     *
     * @return el ResponseEntity con estado 200 (OK) y la lista de  Actividad IQA
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQAVACACIONESYDESARROLLO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.USER +"')") // se llama desde actividad laboral
    public List<CtTiposActividad> getAllTipoActividadIQAFuture() throws IntranetException {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_TIPOACTIVIDAD1_21, userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList = tiposActividadService.getAllTipoActividadIQAFuture(userLoggedIn);
        log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD, userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }

    /**
     * Devuelve todas las actividades para el proyecto 0 incluidas vacaciones para Largo Plazo
     *
     * @return todas las actividades para el proyecto 0 incluidas vacaciones (para Largo Plazo)
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADIQALARGOPLAZO_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN +"')") // se llama desde Largo Plazo
    public List<CtTiposActividad> getAllTipoActividadIQAFutureLargoPlazo() throws IntranetException {
        long startTime = System.currentTimeMillis();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_TIPOACTIVIDAD21, userLoggedIn, RequestMethod.GET);
        List<CtTiposActividad> resultList = tiposActividadService.getAllTipoActividadIQAFutureLargoPlazo(userLoggedIn);
        log.info(FINALLY_RESPONSE, userLoggedIn, HttpStatus.OK);
        log.debug(LogConstants.LOG_DEBUG_ELAPSETIMETIPOSACTIVIDAD, userLoggedIn, System.currentTimeMillis() - startTime);
        return resultList;
    }


    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposActividad>> getAllActiveActivityTypesOnDateRange(@RequestParam Date fechaInicio,
                                                                                       @RequestParam Date fechaFin)
            throws IntranetException {

        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
        log.info(LogConstants.LOG_GET_ALLACTIVIDADESACTIVASONDATERANGE,
                userLoggedIn, RequestMethod.GET, fechaInicio, fechaFin);

        try {
            List<CtTiposActividad> tiposActividad = tiposActividadService.getAllActiveActivityTypesOnDateRange
                    (fechaInicio, fechaFin, userUidCia, userLoggedIn);
            return new ResponseEntity<>(tiposActividad, httpStatus);

        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtTiposActividad.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }

    }
}
