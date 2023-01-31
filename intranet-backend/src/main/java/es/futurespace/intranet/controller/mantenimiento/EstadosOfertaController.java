package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.EstadosOfertaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_GET_ESTADOOFERTA;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class EstadosOfertaController {
    private static final Logger log = LogManager.getLogger(EstadosOfertaController.class);
    private static final String URI_BASE = "/api/estadoOferta/";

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
    @PostMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_CREARESTADOOFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> createEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_CREATE_COMPROMISOESTADOSOFERTA, userLoggedIn, RequestMethod.POST);

        try {
            checkCurrentUserIsLogged(userLoggedIn);
            /* Creating new estadoOferta */
            CtEstadosOferta estadoOfertaCreated = estadosOfertaService.createEstadoOferta(estadoOferta);
            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaCreated.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_ESTADOSOFERTA,
                            estadoOfertaCreated.getIdEstadoOferta().toString()))
                    .body(estadoOfertaCreated);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosOferta.class, estadoOferta);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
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
    @GetMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_OBTENERTODOSESTADOSOFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtEstadosOferta>> getAllEstadosOferta(@RequestParam boolean filtroActivos) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_GET_ALLESTADOSOFERTA, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            checkCurrentUserIsLogged(userLogin);

            List<CtEstadosOferta> estadosOfertaList = (filtroActivos) ?
                    estadosOfertaService.getAllEstadosOfertaFilterActive() :
                    estadosOfertaService.getAllEstadosOferta();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            Constants.ENTITY_NAME_ESTADOSOFERTA))
                    .body(estadosOfertaList);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosOferta.class);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }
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
    @PutMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_ACTUALIZARESTADOOFERTA_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> updateEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_UPDATE_ESTADOOFERTA, SecurityUtils.getCurrentUserLogin(), RequestMethod.PUT);

            /* Check current user */
            Integer idCiaUsuarioModi = SecurityUtils.getCurrentUserUidCia();
            checkCurrentUserIsLogged(idCiaUsuarioModi);

            /* Set params for estadoOferta new */
            estadoOferta.setIdCiaUsuarioModi(idCiaUsuarioModi);

            /* Updating estadoOferta in the database */
            CtEstadosOferta estadoOfertaUpdated = estadosOfertaService.updateEstadoOferta(estadoOferta);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaUpdated.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_ESTADOSOFERTA,
                            estadoOfertaUpdated.getIdEstadoOferta().toString()))
                    .body(estadoOfertaUpdated);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosOferta.class);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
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
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_GET_ESTADOOFERTA, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            checkCurrentUserIsLogged(userLogin);

            /* Getting estadoOfertaFind */
            CtEstadosOferta estadoOfertaFind = estadosOfertaService.getEstadoOfertaById(idEstadoOferta);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaFind.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_ESTADOSOFERTA,
                            estadoOfertaFind.getIdEstadoOferta().toString()))
                    .body(estadoOfertaFind);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosOferta.class);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }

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
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_GET_ESTADOOFERTA, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
           checkCurrentUserIsLogged(userLogin);

            /* Getting estadoOfertaFind */
            CtEstadosOferta estadoOfertaFind = estadosOfertaService.getEstadoOfertaByName(nombreOferta);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaFind.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.ENTITY_NAME_ESTADOSOFERTA,
                            estadoOfertaFind.getIdEstadoOferta().toString()))
                    .body(estadoOfertaFind);

        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(CtEstadosOferta.class);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }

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

    @DeleteMapping(value = ApiConstants.ESTADOSOFERTACONTROLLER_ACTUALIZARFECHABAJAESTADOOFERTAID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<Void> BajaEstadoOferta(@PathVariable Integer idEstadoOferta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
       checkCurrentUserIsLogged(userLoggedIn);

        try {
            CtEstadosOferta ctEstadosOferta = estadosOfertaService.bajaEstadosOferta(idEstadoOferta);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert("ctEstadosProyecto", ctEstadosOferta.toString())).build();
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(Void.class);
        }
    }

    /**
     * PUT  /estadoOferta : Activar un estado de oferta.
     *
     * @param estadoOferta Objeto estado de oferta a activar
     * @return - ResponseEntity con status 200 (OK) y body con el estado de oferta activado,
     * - ResponseEntity con status 400 (Bad Request) si estadoOferta no es válido,
     * - ResponseEntity con status 401 (Unauthorized) si el usuario no esta logeado,
     * - ResponseEntity con status 500 (Internal Server Error) si el estadoOferta no pudo activarse
     */
    @PutMapping(value = ApiConstants.ESTADOS_OFERTA_CONTROLLER_ACTIVAR_ESTADO_OFERTA_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtEstadosOferta> activarEstadosOferta(@RequestBody CtEstadosOferta estadoOferta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ACTIVAR_ESTADOOFERTA, userLoggedIn, RequestMethod.PUT);
        try {
            checkCurrentUserIsLogged(userLoggedIn);
            CtEstadosOferta retrievedEstadosOferta = estadosOfertaService.activarEstadosOferta(estadoOferta, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtEstadosOferta.class.getName(), estadoOferta.getIdEstadoOferta().toString())).body(retrievedEstadosOferta);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtEstadosOferta.class, estadoOferta);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }
    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

    private void checkCurrentUserIsLogged(Integer idCiaUsuarioAlta) throws IntranetException {
        if (idCiaUsuarioAlta == null) {
            throw new IntranetException(HttpStatus.UNAUTHORIZED);
        }
    }



}
