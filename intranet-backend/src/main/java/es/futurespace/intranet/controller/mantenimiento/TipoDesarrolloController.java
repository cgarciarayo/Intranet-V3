package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping(ApiConstants.API_PATH)
@Log4j2
public class TipoDesarrolloController {

    private final TipoDesarrolloService tipoDesarrolloService;

    public TipoDesarrolloController(TipoDesarrolloService tipoDesarrolloService) {
        this.tipoDesarrolloService = tipoDesarrolloService;
    }

    /**
     * POST  /tipoDesarrollo : Crea un nuevo tiempo de desarrollo.
     *
     * @param tipoDesarrollo Objeto tipo de desarrollo a crear
     * @return - ResponseEntity con status 201 (Created) y body con tipoDesarrollo creado,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta loggeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @PostMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> createTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_CREATE_TIPODESARROLLO,userLoggedIn,RequestMethod.POST, tipoDesarrollo.getNombre());
            return ResponseEntity.ok(tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * GET  /tipoDesarrollo: Devuelve todos los tipos de desarrollo según el filtro de entrada.
     *
     * @param filtroActivos Valor booleano que indicia si debemos devolver la lista filtrada por activos o no
     * @return - ResponseEntity con status 200 (OK) y body con una lista de tipos de desarrollo,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @GetMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposDesarrollo>> getAllTiposDesarrollo(@RequestParam boolean filtroActivos) throws IntranetException {
        return ResponseEntity.ok(filtroActivos ? tipoDesarrolloService.getAllTipoDesarrolloFiltereActive() : tipoDesarrolloService.getAllTipoDesarrollo());
    }

    /**
     * PUT  /tipoDesarrollo : Actualizar un tipo de desarrollo.
     *
     * @param tipoDesarrollo Objeto tipo de desarrollo a actualizar
     * @return - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo actualizado,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es válido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está loggeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo actualizarse
     */
    @PutMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> updateTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_UPDATE_TIPODESARROLLO,userLoggedIn,RequestMethod.PUT,tipoDesarrollo.getIdTipoDesarrollo());
            return ResponseEntity.ok(tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrollo));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * GET  /tipoDesarrollo/id: Devuelve el tipo de desarrollo con el Id asociado.
     *
     * @param idTipoDesarrollo Id del tipo desarrollo a obtener
     * @return - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo obtenido,
     * - ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está loggeado,
     * - ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el tipo de desarrollo
     */
    @GetMapping(value = "/tipoDesarrollo/{idTipoDesarrollo}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> getTipoDesarrollo(@PathVariable Integer idTipoDesarrollo) throws IntranetException {
        return ResponseEntity.ok(tipoDesarrolloService.getTipoDesarrolloById(idTipoDesarrollo));
    }

    /**
     * DELETE  /tiposDesarrollo/:id : Actualiza la fecha de baja de un tipo de desarrollo
     *
     * @param idTipoDesarrollo Id del tipo desarrollo a borrar
     * @return - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo dado de baja,
     * - ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no está logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo dar de baja el tipo de desarrollo
     */
    @PutMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> dischargeTipoDesarrollo(@PathVariable Integer idTipoDesarrollo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_BAJA_TIPODESARROLLO,userLoggedIn,RequestMethod.PUT,idTipoDesarrollo);
            return ResponseEntity.ok(tipoDesarrolloService.bajaTipoDesarrollo(idTipoDesarrollo));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping(value = ApiConstants.TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> activarTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_ACTIVATE_TIPODESARROLLO,userLoggedIn,RequestMethod.PUT,tipoDesarrollo.getIdTipoDesarrollo());
            return ResponseEntity.ok(tipoDesarrolloService.activarTipoDesarrollo(tipoDesarrollo));
        }catch (IntranetException e){
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(path = "/migracion/tipoDesarrollo/byFechaAltaOrModi/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CtTiposDesarrollo>> getByFechaAltaOrModi(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime fechaInicio = fecha.atStartOfDay();
        Page<CtTiposDesarrollo> estados = tipoDesarrolloService.findByFechaAltaDesdeOrFechaModiDesde(fechaInicio, pageable);
        return new ResponseEntity<>(estados, HttpStatus.OK);
    }
}
