package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(ApiConstants.API_PATH)
public class TipoDesarrolloController {

    private final TipoDesarrolloService tipoDesarrolloService;

    @Autowired
    public TipoDesarrolloController(TipoDesarrolloService tipoDesarrolloService) {
        this.tipoDesarrolloService = tipoDesarrolloService;
    }

    /**
     * POST  /tipoDesarrollo : Crea un nuevo tiepo de desarrollo.
     *
     * @param tipoDesarrollo Objeto tipo de desarrollo a crear
     * @return - ResponseEntity con status 201 (Created) y body con tipoDesarrollo creado,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> createTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        return ResponseEntity.ok(tipoDesarrolloService.createTipoDesarrollo(tipoDesarrollo));
    }


    /**
     * GET  /tipoDesarrollo : Devuelve todos los tipos de desarrollo segun el filtro de entrada.
     *
     * @param filtroActivos Valor booleano que indicia si debemos devolver la lista filtrada por activos o no
     * @return - ResponseEntity con status 200 (OK) y body con una lista de tipos de desarrollo,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo crearse
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposDesarrollo>> getAllTiposDesarrollo(@RequestParam boolean filtroActivos) throws IntranetException {
        return ResponseEntity.ok(filtroActivos ? tipoDesarrolloService.getAllTipoDesarrolloFiltereActive() : tipoDesarrolloService.getAllTipoDesarrollo());
    }

    /**
     * PUT  /tipoDesarrollo : Actuliza un tipo de desarrollo.
     *
     * @param tipoDesarrollo Objeto tipo de desarrollo a actualizar
     * @return - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo actualizado,
     * - ResponseEntity con status 400 (Bad Request) si tipoDesarrollo no es valido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el tipoDesarrollo no pudo actualizarse
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> updateTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        return ResponseEntity.ok(tipoDesarrolloService.updateTipoDesarrollo(tipoDesarrollo));
    }

    /**
     * GET  /tipoDesarrollo/id : Devuelve el tipo de desarrollo con el id asociado.
     *
     * @param idTipoDesarrollo Id del tipo desarrollo a obtener
     * @return - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo obtenido,
     * - ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el tipo de desarrollo
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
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
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo dar de baja el tipo de desarrollo
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.TIPODESARROLLOCONTROLLER_ACTUALIZARFECHABAJA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> dischargeTipoDesarrollo(@PathVariable Integer idTipoDesarrollo) throws IntranetException {
        return ResponseEntity.ok(tipoDesarrolloService.bajaTipoDesarrollo(idTipoDesarrollo));
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.TIPOSDESARROLLOCONTROLLER_ACTIVAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposDesarrollo> activarTipoDesarrollo(@RequestBody CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        return ResponseEntity.ok(tipoDesarrolloService.activarTipoDesarrollo(tipoDesarrollo));
    }
}
