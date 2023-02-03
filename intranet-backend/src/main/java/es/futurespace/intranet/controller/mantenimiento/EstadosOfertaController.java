package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.EstadosOfertaService;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class EstadosOfertaController {
    private final EstadosOfertaService estadosOfertaService;

    @Autowired
    public EstadosOfertaController(EstadosOfertaService estadosOfertaService) {
        this.estadosOfertaService = estadosOfertaService;
    }

    /**
     * POST  /estadoOferta: Crea un nuevo estado de oferta.
     *
     * @param estadoOferta Objeto estado de oferta a crear
     * @return - ResponseEntity con status 201 (Created) y body con estadoOferta creado,
     * - ResponseEntity con status 400 (Bad Request) si estadoOferta no es válido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el estadoOferta no pudo crearse
     */
    @Secured({AuthoritiesConstants.RRHH_ADMIN})
    @PostMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> createEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        return ResponseEntity.ok(estadosOfertaService.createEstadoOferta(estadoOferta));
    }


    /**
     * GET  /estadoOferta : Devuelve todos los estados de oferta según el filtro de entrada.
     *
     * @param filtroActivos Valor booleano que indica si debemos devolver la lista filtrada por activos o no
     * @return - ResponseEntity con status 200 (OK) y body con una lista de estados de oferta,
     * - ResponseEntity con status 400 (Bad Request) si se lanza Intranet exception,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) no se pudo devolver la lista
     */
    @GetMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_OBTENERTODOSESTADOSOFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtEstadosOferta>> getAllEstadosOferta(@RequestParam boolean filtroActivos) throws IntranetException {
        List<CtEstadosOferta> estadosOfertaList = (filtroActivos) ?
                estadosOfertaService.getAllEstadosOfertaActivas() : estadosOfertaService.getAllEstadosOferta();

        return ResponseEntity.ok(estadosOfertaList);
    }

    /**
     * PUT  /estadoOferta : Actuliza un estado de oferta.
     *
     * @param estadoOferta Objeto estado de oferta a actualizar
     * @return - ResponseEntity con status 200 (OK) y body con el estado de oferta actualizado,
     * - ResponseEntity con status 400 (Bad Request) si estadoOferta no es válido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el estadoOferta no pudo actualizarse
     */
    @Secured({AuthoritiesConstants.RRHH_ADMIN})
    @PutMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_ACTUALIZARESTADOOFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> updateEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        return ResponseEntity.ok(estadosOfertaService.updateEstadoOferta(estadoOferta));
    }

    /**
     * GET  /estadoOferta/id : Devuelve el estado de oferta con el id asociado.
     *
     * @param idEstadoOferta Id del estado de oferta a obtener
     * @return - ResponseEntity con status 200 (OK) y body con el estado de oferta obtenido,
     * - ResponseEntity con status 400 (Bad Request) si idEstadoOferta no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el estado de oferta
     */
    @GetMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_OBTENERESTADOOFERTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> getEstadoOferta(@PathVariable Integer idEstadoOferta) throws IntranetException {
        return ResponseEntity.ok(estadosOfertaService.getEstadoOfertaById(idEstadoOferta));
    }

    /**
     * GET  /estadoOferta/nombre : Devuelve el estado de oferta con el nombre asociado.
     *
     * @param nombreOferta Nombre con el que se define un estado de oferta a obtener
     * @return - ResponseEntity con status 200 (OK) y body con el estado de oferta obtenido,
     * - ResponseEntity con status 400 (Bad Request) si idEstadoOferta no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) no se pudo obtener el estado de oferta
     */
    @GetMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_OBTENERNOMBREESTADOOFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> getEstadoOfertaByName(@RequestParam String nombreOferta) throws IntranetException {
        return ResponseEntity.ok(estadosOfertaService.getEstadoOfertaByName(nombreOferta));
    }

    /**
     * DELETE  /estadoOferta/:id : Actualiza la fecha de baja de un estado de oferta
     *
     * @param idEstadoOferta Id del estado de oferta a dar de baja
     * @return - ResponseEntity con status 200 (OK) y body con el estado de oferta dado de baja,
     * - ResponseEntity con status 400 (Bad Request) si idEstadoOferta no existe,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si no se pudo dar de baja el estado de oferta
     */
    @Secured({AuthoritiesConstants.RRHH_ADMIN})
    @DeleteMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaEstadoOferta(@PathVariable Integer idEstadoOferta) throws IntranetException {
        estadosOfertaService.bajaEstadosOferta(idEstadoOferta);
        return ResponseEntity.ok().build();
    }

    @Secured({AuthoritiesConstants.RRHH_ADMIN})
    @PutMapping(value = ApiConstants.ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> activarEstadosOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        return ResponseEntity.ok(estadosOfertaService.activarEstadosOferta(estadoOferta));
    }
}
