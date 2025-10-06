package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TiposProyectoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class TiposProyectoController {

    private final TiposProyectoService tiposProyectoService;

    public TiposProyectoController(TiposProyectoService tiposProyectoService) {
        this.tiposProyectoService = tiposProyectoService;
    }

    /**
     * POST  /tiposProyecto :Crear un nuevo tipo de proyecto
     * Devuelve UNAUTHORIZED si no hay un usuario logeado <br>
     * Devuelve BAD_REQUEST si el tipo de proyecto que intenta crear tiene el nombre null
     *
     * @param tiposProyecto tipo de proyecto a crear
     * @return ResponseEntity con el tipo de proyecto creado
     */
    @PostMapping(value = ApiConstants.TIPOSPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> createTipoProyecto(@RequestBody CtTiposProyecto tiposProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_CREATE_TIPOPROYECTO,userLoggedIn,RequestMethod.POST,tiposProyecto.getNombre());
            return ResponseEntity.ok(tiposProyectoService.createTipoProyectos(tiposProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * GET  /tiposProyecto : Devuelve todos los tipos de proyecto de la cache <br>
     *
     * @param filterActive indica si se cogen todos los tipos o solo los activos
     * @return ResponseEntity con la lista de todos los tipos
     */
    @GetMapping(value = ApiConstants.TIPOSPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposProyecto>> getAllTiposProyecto(@RequestParam boolean filterActive) {
        return ResponseEntity.ok(tiposProyectoService.getAllTipoProyectos(filterActive));
    }


    /**
     * PUT  /tiposProyecto : Actualizar tipos de proyecto <br>
     * Devuelve OK si la actualizacion ha sido exitosa <br>
     * Devuelve UNATHORIZED si el usuario que la realiza no existe <br>
     * Devuelve BAD_REQUEST si el id del tipo no existe en la BBDD
     *
     * @param tiposProyecto tipo de proyecto existente con datos nuevos
     * @return ResponseEntity con el tipo de proyecto creado y/o la respuesta pertinente
     */
    @PutMapping(value = ApiConstants.TIPOSPROYECTOCONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> updateTipoProyecto(@RequestBody CtTiposProyecto tiposProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_UPDATE_TIPOPROYECTO,userLoggedIn,RequestMethod.PUT,tiposProyecto.getIdTipoProyecto());
            return ResponseEntity.ok(tiposProyectoService.updateTipoProyectos(tiposProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

    }

    /**
     * GET  /tiposProyecto/:id :Devuelve un tipo de proyecto <br>
     * Devuelve un OK con el proyecto si este existe <br>
     * Devuelve un NOT_FOUND en caso de no encontrar un proyecto con ese id <br>
     *
     * @param idTipoProyecto id del tipo de proyecto a encontrar
     * @return ResponseEntity con el tipo de proyecto y/o la respuesta pertinente
     */
    @GetMapping(value = ApiConstants.TIPOSPROYECTOCONTROLLER_OBTENERPROYECTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> getTipoProyecto(@PathVariable Integer idTipoProyecto) throws IntranetException {
        return ResponseEntity.ok(tiposProyectoService.getTipoProyectos(idTipoProyecto));
    }

    /**
     * DELETE  /tiposProyecto/:id : actualizar la fecha de baja <br>
     * Devuelve NOT_FOUND si el proyecto que se intento dar de baja no existe <br>
     *
     * @param idTipoProyecto id del tipo de proyecto a dar de baja
     * @return ResponseEntity con el tipo de proyecto dado de baja y/o la respuesta pretinente
     */
    @DeleteMapping(value = ApiConstants.TIPOSPROYECTOCONTROLLER_BORRARPROYECTOID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> bajaTiposProyecto(@PathVariable Integer idTipoProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_BAJA_TIPOPROYECTO,userLoggedIn,RequestMethod.DELETE,idTipoProyecto);
            return ResponseEntity.ok(tiposProyectoService.bajaTipoProyectos(idTipoProyecto));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que devuelve Ok al activar una categoría de proyecto(tipo de proyecto)
     * @param tiposProyecto Categoría de proyecto(tipo de proyecto) seleccionada
     * @return ResponseEntity con la categoría de proyecto(tipo de proyecto) activada y/o la respuesta pertinente
     * @throws IntranetException
     */
    @PutMapping(value = ApiConstants.TIPOSPROYECTO_ACTIVAR_PATH,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposProyecto> activarTipoProyectos(@RequestBody CtTiposProyecto tiposProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_ACTIVATE_TIPOPROYECTO, userLoggedIn, RequestMethod.PUT, tiposProyecto.getIdTipoProyecto());
            return ResponseEntity.ok(tiposProyectoService.ActivarTipoProyecto(tiposProyecto));
        }catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Endpoint para obtener proyectos por fecha de alta o modificación con paginación.
     *
     * @param fecha Fecha mínima para filtrar.
     * @param page  Número de página (por defecto 0).
     * @param size  Tamaño de la página (por defecto 10).
     * @return Página de proyectos que cumplen con los criterios.
     */
    @GetMapping(path = "/tiposProyecto/byFechaAltaOrModi/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtTiposProyecto>> getByFechaAltaOrModi(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "500") int size) {

        Pageable pageable = (Pageable) PageRequest.of(page, size, Sort.by("idTipoProyecto").ascending());
        Page<CtTiposProyecto> proyectos = tiposProyectoService.getByFechaAltaOrFechaModi(fecha, page, size);
        return ResponseEntity.ok(proyectos);
    }

}
