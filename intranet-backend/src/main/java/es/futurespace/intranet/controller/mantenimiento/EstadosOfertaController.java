package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.EstadosOfertaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@Log4j2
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PostMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> createEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_CREATE_ESTADOOFERTA,userLoggedIn,RequestMethod.POST);
            CtEstadosOferta retrievedES = estadosOfertaService.createEstadoOferta(estadoOferta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(CtEstadosOferta.class.getName(),
                    retrievedES.getIdEstadoOferta().toString())).body(retrievedES);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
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
    @GetMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_PATH,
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> updateEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.debug(LogConstants.LOG_DEBUG_RESTREQUESTOFERTACONTROLLER, userLoggedIn, RequestMethod.PUT,estadoOferta.getIdEstadoOferta());
            CtEstadosOferta retrievedES = estadosOfertaService.updateEstadoOferta(estadoOferta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosOferta.class.getName(),
                    estadoOferta.getIdEstadoOferta().toString())).body(retrievedES);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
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
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> bajaEstadoOferta(@PathVariable Integer idEstadoOferta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_BAJA_ESTADOOFERTA,userLoggedIn,RequestMethod.PUT,idEstadoOferta);
            CtEstadosOferta ctEstadosOferta = estadosOfertaService.bajaEstadosOferta(idEstadoOferta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtEstadosOferta.class.getName(),
                    ctEstadosOferta.toString())).build();
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    @PutMapping(value = ApiConstants.ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> activarEstadosOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);

        try {
            log.info(LogConstants.LOG_ACTIVAR_ESTADOOFERTA, userLoggedIn, RequestMethod.PUT);
            CtEstadosOferta retrievedEstadosOferta = estadosOfertaService.activarEstadosOferta(estadoOferta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosOferta.class.getName(),
                    estadoOferta.getIdEstadoOferta().toString())).body(retrievedEstadosOferta);
        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
