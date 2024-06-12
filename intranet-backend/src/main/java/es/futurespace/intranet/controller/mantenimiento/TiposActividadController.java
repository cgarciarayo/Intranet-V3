package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.utils.annotations.RoleAnnotations.IsAdmin;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;

/**
 * REST controller for managing CtTiposActividad.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class TiposActividadController {

    private final TiposActividadService tiposActividadService;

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
    @IsAdmin
    @PostMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposActividad> createTipoActividad(@RequestBody CtTiposActividad ctTiposActividad) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_CTTIPOACTIVIDAD, userLoggedIn, RequestMethod.POST,ctTiposActividad.getNombre());

            CtTiposActividad retrievedCtTiposActividad = tiposActividadService.createTipoActividad(ctTiposActividad);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtTiposActividad.class.getName(),
                            retrievedCtTiposActividad.getIdTipoActividad().toString())).body(retrievedCtTiposActividad);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * PUT  /ctTiposActividad : Modifica un CtTiposActividad existente.
     *
     * @param ctTiposActividad el objeto CtTiposActvidada modificar
     * @return el ResponseEntity con estado 200 (OK) y con el cuerpo del tipo de actividad a modificar, o con estado
     * 400 (Bad Request) si el tipoActividad no es válido, o con estado 500 (Internal Server Error) si el CtTiposActividad no
     * puede ser actualizado
     */
    @IsAdmin
    @PutMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposActividad> updateTipoActividad(@RequestBody CtTiposActividad ctTiposActividad) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_UPDATE_CTTIPOACTIVIDAD, userLoggedIn, RequestMethod.POST,ctTiposActividad.getIdTipoActividad());

            CtTiposActividad result = tiposActividadService.updateTipoActividad(ctTiposActividad);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtTiposActividad.class.getName(),
                            ctTiposActividad.getIdTipoActividad().toString())).body(result);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * DELETE  /CtTiposActividad/:id : setea la fechaBaha en tiposEmpleado.
     *
     * @param idTipoActividad el id de tiposEmpleado para setear la fechaBaja
     * @return el ResponseEntity con estado 200 (OK)
     */
    @IsAdmin
    @PutMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaTipoActividad(@PathVariable Integer idTipoActividad) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_DELETE_TIPOACTIVIDADID, userLoggedIn, RequestMethod.DELETE, idTipoActividad);

            CtTiposActividad result = tiposActividadService.bajaTipoActividad(idTipoActividad);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtTiposActividad.class.getName(),
                    result.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /tipoActividad: devuelve todos los tipoActividad.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CtTiposActividad>> getAllTipoActividad(boolean filterActive) {
        return ResponseEntity.ok(tiposActividadService.getAllTipoActividad(filterActive));
    }

    /**
     * GET  /tipoActividad: devuelve los tipoActividad Proyecto 0.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADPROYECTO0CONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CtTiposActividad>> getTipoActividadProyecto0(boolean filterActive) throws IntranetException {
        System.out.println("Get Tipo Actividad Proyecto 0");
        System.out.println(tiposActividadService.getTipoActividadProyecto0(filterActive));
        return ResponseEntity.ok(tiposActividadService.getTipoActividadProyecto0(filterActive));
    }
    /**
     * GET  /tipoActividadProyecto : devuelve un tipoActividad.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CtTiposActividad>> getTipoActividad(boolean filterActive) throws IntranetException{
        System.out.println("Get Tipo Actividad");
        System.out.println(tiposActividadService.getActividad(filterActive));
        return ResponseEntity.ok(tiposActividadService.getActividad(filterActive));
    }
    /**
     * GET  /tipoActividadProyectoEstado : devuelve dos tipoActividad.
     *
     * @return el ResponseEntity con estado 200 (OK) si es correcta
     */

    @GetMapping(value = ApiConstants.TIPOSACTIVIDADPROYECTOESTADOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<List<CtTiposActividad>> getTipoActividadEstados(boolean filterActive) throws IntranetException{
        System.out.println("Get Tipo Actividad Estados");
        System.out.println(tiposActividadService.getActividadOtrosEstados(filterActive));
        return ResponseEntity.ok(tiposActividadService.getActividadOtrosEstados(filterActive));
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
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        log.info(LogConstants.LOG_GET_ALLTIPOACTIVIDAD, userLoggedIn, RequestMethod.GET);
        return tiposActividadService.getAllTipoActividad(false);
    }


    /**
     * GET  /tipoActividad/:id : devuelve tipoActividad.
     *
     * @param idTipoActividad el id del tipoActividad to devolver
     * @return el ResponseEntity con estado 200 (OK) y con el cuerpo de tipoActividad, o con estado 404 (Not Found)
     */
    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_BORRARTIPOACTIVIDADID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposActividad> getTipoActividad(@PathVariable Integer idTipoActividad) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_GET_TIPOACTIVIDAD, userLoggedIn, RequestMethod.GET, idTipoActividad);
            CtTiposActividad ctTiposActividad = tiposActividadService.getTipoActividad(idTipoActividad);
            return new ResponseEntity<>(ctTiposActividad, HttpStatus.OK);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @IsAdmin
    @PutMapping(value = ApiConstants.TIPOSACTIVIDAD_ACTIVAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposActividad> activarTipoActividad(@RequestBody CtTiposActividad tipoActividad) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVATE_CTTIPOACTIVIDAD, userLoggedIn, RequestMethod.PUT,tipoActividad.getIdTipoActividad());
            CtTiposActividad retrievedTipoActividad = tiposActividadService.activarTipoActividad(tipoActividad);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtTiposActividad.class.getName(),
                    tipoActividad.getIdTipoActividad().toString())).body(retrievedTipoActividad);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_OBTENERTIPOACTIVIDADACTIVOSRANGOFECHA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposActividad>> getAllActiveActivityTypesOnDateRange(@RequestParam Date fechaInicio,
                                                                                       @RequestParam Date fechaFin) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            log.info(LogConstants.LOG_GET_ALLACTIVIDADESACTIVASONDATERANGE, userLoggedIn, RequestMethod.GET, fechaInicio, fechaFin);
            List<CtTiposActividad> tiposActividad = tiposActividadService.getAllActiveActivityTypesOnDateRange(fechaInicio, fechaFin);
            return new ResponseEntity<>(tiposActividad, HttpStatus.OK);
        }catch (Exception e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

@GetMapping(value = ApiConstants.TIPOSACTIVIDADCONTROLLER_PERMISOS, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposActividad>> getAllTipoPermisoActivity() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            List<CtTiposActividad> actividadPermisos=tiposActividadService.getAllTipoPermisoActivity();
            return new ResponseEntity<>(actividadPermisos,HttpStatus.OK);
        }catch (Exception e){
            throw new IntranetException(CtTiposActividad.class,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
