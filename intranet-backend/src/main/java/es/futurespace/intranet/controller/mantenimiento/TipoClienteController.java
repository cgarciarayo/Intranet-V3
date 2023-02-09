package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing TipoCliente.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class TipoClienteController {

    private final TipoClienteService tipoClienteService;

    @Autowired
    public TipoClienteController(TipoClienteService tipoClienteService) {
        this.tipoClienteService = tipoClienteService;
    }

    /**
     * POST /TipoCliente : Create a new TipoCliente.
     *
     * @param tipoCliente the tipoCliente to create
     * @return the ResponseEntity with status 201 (Created) and with body the
     * new tipoCliente, or with status 400 (Bad Request) if the
     * tipoCliente has already an ID
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> createTipoCliente(@RequestBody CtTiposCliente tipoCliente) throws IntranetException {
        return ResponseEntity.ok(tipoClienteService.createTipoCliente(tipoCliente));
    }

    /**
     * PUT /tipoCliente : Updates an existing tipoCliente.
     *
     * @param tipoCliente the tipoCliente to update
     * @return the ResponseEntity with status 200 (OK) and with body the updated
     * tipoCliente, or with status 400 (Bad Request) if the tipoCliente
     * is not valid, or with status 500 (Internal Server Error) if the
     * tipoCliente couldnt be updated
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> updateTipoCliente(@RequestBody CtTiposCliente tipoCliente) throws IntranetException {
        return ResponseEntity.ok(tipoClienteService.updateTipoCliente(tipoCliente));
    }

    /**
     * GET /tipoCliente : get all the tipoCliente.
     *
     * @return the ResponseEntity with status 200 (OK) and the list of
     * tipoCliente in body
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposCliente>> getAllTipoCliente(@RequestParam boolean filtroActivo) throws IntranetException {
        List<CtTiposCliente> tiposClientes = filtroActivo ?
                tipoClienteService.getTiposClienteActivos() : tipoClienteService.getAllTipoCliente();
        return ResponseEntity.ok(tiposClientes);
    }

    /**
     * GET  /tipoCliente/id : Devuelve el tipo de desarrollo con el id asociado.
     *
     * @param idTipoCliente Id del tipo desarrollo a obtener
     * @return - ResponseEntity con status 200 (OK) y body con el tipo de desarrollo obtenido,
     * - ResponseEntity con status 400 (Bad Request) si idTipoDesarrollo no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el tipo de desarrollo
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @GetMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> getTipoCliente(@PathVariable Integer idTipoCliente) throws IntranetException {
        return ResponseEntity.ok(tipoClienteService.getTipoClienteById(idTipoCliente));
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.TIPOSCLIENTECONTROLLER_ACTIVAR_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> activarTiposCliente(@RequestBody CtTiposCliente tipoCliente) throws IntranetException {
        return ResponseEntity.ok(tipoClienteService.activarTipoCliente(tipoCliente));
    }

    /**
     * DELETE /tipoCliente/:id : delete the "id" tipoCliente.
     *
     * @param idTipoCliente the id of the tipoCliente to delete
     * @return the ResponseEntity with status 200 (OK)
     */
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> bajaTipoCliente(@PathVariable Integer idTipoCliente) throws IntranetException {
        return ResponseEntity.ok(tipoClienteService.bajaTipoCliente(idTipoCliente));
    }
}
