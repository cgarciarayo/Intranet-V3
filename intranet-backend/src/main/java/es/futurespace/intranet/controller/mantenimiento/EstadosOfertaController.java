package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.EstadosOfertaService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_INFO;

@RestController
@RequestMapping(ApiConstants.API_PATH)
public class EstadosOfertaController {
    private static final Logger log = LogManager.getLogger(EstadosOfertaController.class);
    private static final String ENTITY_NAME = "CtEstadosOferta";
    private static final String URI_BASE = "/api/estadoOferta/";

    @Autowired
    EstadosOfertaService estadosOfertaService;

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
    public ResponseEntity<CtEstadosOferta> createEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_INFO + " create estadoOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);

            /* Check current user */
            Integer idCiaUsuarioAlta = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioAlta == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for estadoOfertaNew */
            CtEstadosOferta estadoOfertaNew = new CtEstadosOferta();
            estadoOfertaNew.setNombre(estadoOferta.getNombre());
            estadoOfertaNew.setIdCiaUsuarioAlta(idCiaUsuarioAlta);

            /* Creating new estadoOferta */
            CtEstadosOferta estadoOfertaCreated = estadosOfertaService.createEstadoOferta(estadoOfertaNew);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaCreated.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            estadoOfertaCreated.getIdEstadoOferta().toString()))
                    .body(estadoOfertaCreated);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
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
    public ResponseEntity<List<CtEstadosOferta>> getAllEstadosOferta(@RequestParam boolean filtroActivos) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_INFO + " getAll estadosOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<CtEstadosOferta> estadosOfertaList = (filtroActivos) ?
                    estadosOfertaService.getAllEstadosOfertaFilterActive() :
                    estadosOfertaService.getAllEstadosOferta();

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            ENTITY_NAME))
                    .body(estadosOfertaList);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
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
    public ResponseEntity<CtEstadosOferta> updateEstadoOferta(@RequestBody CtEstadosOferta estadoOferta) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_INFO + " update estadoOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.PUT);

            /* Check current user */
            Integer idCiaUsuarioModi = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioModi == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for estadoOferta new */
            estadoOferta.setIdCiaUsuarioModi(idCiaUsuarioModi);

            /* Updating estadoOferta in the database */
            CtEstadosOferta estadoOfertaUpdated = estadosOfertaService.updateEstadoOferta(estadoOferta);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaUpdated.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            estadoOfertaUpdated.getIdEstadoOferta().toString()))
                    .body(estadoOfertaUpdated);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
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
    public ResponseEntity<CtEstadosOferta> getEstadoOferta(@PathVariable Integer idEstadoOferta) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_INFO + " get estadoOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting estadoOfertaFind */
            CtEstadosOferta estadoOfertaFind = estadosOfertaService.getEstadoOfertaById(idEstadoOferta);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaFind.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            estadoOfertaFind.getIdEstadoOferta().toString()))
                    .body(estadoOfertaFind);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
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
    public ResponseEntity<CtEstadosOferta> getEstadoOfertaByName(@RequestParam String nombreOferta) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_INFO + " get estadoOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting estadoOfertaFind */
            CtEstadosOferta estadoOfertaFind = estadosOfertaService.getEstadoOfertaByName(nombreOferta);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaFind.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            estadoOfertaFind.getIdEstadoOferta().toString()))
                    .body(estadoOfertaFind);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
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
    public ResponseEntity<CtEstadosOferta> dischargeEstadoOferta(@PathVariable Integer idEstadoOferta) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LOG_INFO + " discharge estadoOferta", SecurityUtils.getCurrentUserLogin(), RequestMethod.DELETE);

            /* Check current user */
            Integer idCiaUsuarioBaja = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioBaja == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for estadoOfertaAux */
            CtEstadosOferta estadoOfertaAux = estadosOfertaService.getEstadoOfertaById(idEstadoOferta);
            estadoOfertaAux.setIdCiaUsuarioBaja(idCiaUsuarioBaja);
            estadoOfertaAux.setFechaBaja(new Date(System.currentTimeMillis()));

            /* Updating estadoOferta in the database */
            CtEstadosOferta estadoOfertaDischarged = estadosOfertaService.dischargeEstadoOferta(estadoOfertaAux);

            return ResponseEntity.created(new URI(URI_BASE + estadoOfertaDischarged.getIdEstadoOferta()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            ENTITY_NAME,
                            estadoOfertaDischarged.getIdEstadoOferta().toString()))
                    .body(estadoOfertaDischarged);

        } catch (IntranetException e) {
            httpStatus = HttpStatus.BAD_REQUEST;
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            return new ResponseEntity<>(httpStatus);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    httpStatus);
        }
    }


}
