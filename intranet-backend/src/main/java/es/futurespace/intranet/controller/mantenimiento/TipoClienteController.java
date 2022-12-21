package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.TipoClienteService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

/**
 * REST controller for managing TipoCliente.
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
public class TipoClienteController {
    private static final Logger log = LogManager.getLogger(TipoClienteController.class);
    private static final String URI_BASE = "/api/tiposCliente/";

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
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_CREARTIPOCLIENTE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> createTipoCliente(@RequestBody CtTiposCliente tipoCliente) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_CREATE_TIPOCLIENTE, SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);
            CtTiposCliente tipoClienteNew = new CtTiposCliente();
            Integer idCiaUsuarioAlta = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioAlta == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            tipoClienteNew.setNombre(tipoCliente.getNombre());
            tipoClienteNew.setIdCiaUsuarioAlta(idCiaUsuarioAlta);

            tipoClienteService.createTipoCliente(tipoClienteNew);

            CtTiposCliente tipoClienteCreated = tipoClienteService.getTipoClienteByName(tipoCliente.getNombre());
            return ResponseEntity.created(new URI(URI_BASE + tipoClienteCreated.getIdTipoCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.TIPOCLIENTE_ENTITY_NAME,
                            tipoClienteCreated.getIdTipoCliente().toString()))
                    .body(tipoClienteCreated);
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
            log.info(FINALLY_RESPONSE, SecurityUtils.getCurrentUserLogin(), httpStatus);
        }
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
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_ACTUALIZARTIPOCLIENTE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> updateTipoCliente(@RequestBody CtTiposCliente tipoCliente) {
        try {
            Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
            if (idEmpleadoCia == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            CtTiposCliente tipoClienteNew = new CtTiposCliente();
            tipoClienteNew.setIdTipoCliente(tipoCliente.getIdTipoCliente());
            tipoClienteNew.setNombre(tipoCliente.getNombre());
            tipoClienteNew.setIdCiaUsuarioModi(idEmpleadoCia);

            tipoClienteService.updateTipoCliente(tipoClienteNew);
            CtTiposCliente result = tipoClienteService.getTipoClienteById(tipoCliente.getIdTipoCliente());
            return ResponseEntity.created(new URI(URI_BASE + result.getIdTipoCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.TIPOCLIENTE_ENTITY_NAME,
                            result.getIdTipoCliente().toString()))
                    .body(result);
        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }

    /**
     * GET /tipoCliente : get all the tipoCliente.
     *
     * @return the ResponseEntity with status 200 (OK) and the list of
     * tipoCliente in body
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTE_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CtTiposCliente>> getAlltipoCliente(@RequestParam boolean filtroActivo) {
        try {
            log.info(LogConstants.LOG_GET_ALLTIPOCLIENTE, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            List<CtTiposCliente> tipoClienteList = (filtroActivo) ?
                    tipoClienteService.getTipoClienteFiltereActive() :
                    tipoClienteService.getAllTipoCliente();
            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            Constants.TIPOCLIENTE_ENTITY_NAME))
                    .body(tipoClienteList);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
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
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_OBTENERTIPOCLIENTEID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> getTipoCliente(@PathVariable Integer idTipoCliente) {
        try {
            log.info(LogConstants.LOG_GET_TIPOCLIENTE, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting tipoDesarrolloFind */
            CtTiposCliente tipoClienteFind = tipoClienteService.getTipoClienteById(idTipoCliente);

            return ResponseEntity.created(new URI(URI_BASE + tipoClienteFind.getIdTipoCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.TIPOCLIENTE_ENTITY_NAME,
                            tipoClienteFind.getIdTipoCliente().toString()))
                    .body(tipoClienteFind);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }


    /**
     * DELETE /tipoCliente/:id : delete the "id" tipoCliente.
     *
     * @param idTipoCliente the id of the tipoCliente to delete
     * @return the ResponseEntity with status 200 (OK)
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping(value = ApiConstants.TIPOCLIENTECONTROLLER_BORRARTIPOCLIENTEID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtTiposCliente> bajaTipoCliente(@PathVariable Integer idTipoCliente) {
        try {
            log.info(LogConstants.LOG_DELETE_TIPOCLIENTE, SecurityUtils.getCurrentUserLogin(), RequestMethod.DELETE);

            /* Check current user */
            Integer idCiaUsuarioBaja = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioBaja == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for tipoDesarrolloAux */
            CtTiposCliente tipoClienteAux = tipoClienteService.getTipoClienteById(idTipoCliente);
            tipoClienteAux.setIdCiaUsuarioBaja(idCiaUsuarioBaja);

            /* Updating tipoDesarrollo in the database */
            tipoClienteService.bajaTipoCliente(tipoClienteAux);

            CtTiposCliente tipoClienteDischarged = tipoClienteService.getTipoClienteById(idTipoCliente);

            return ResponseEntity.created(new URI(URI_BASE + tipoClienteDischarged.getIdTipoCliente()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.TIPOCLIENTE_ENTITY_NAME,
                            tipoClienteDischarged.getIdTipoCliente().toString()))
                    .body(tipoClienteDischarged);

        } catch (IntranetException e) {
            return ResponseEntity.badRequest()
                    .headers(HeaderUtil.createFailureAlert(
                            e.getEntityName(),
                            e.getErrorKey(),
                            e.getDefaultMessage()))
                    .body(null);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            log.info(FINALLY_RESPONSE,
                    SecurityUtils.getCurrentUserLogin(),
                    HttpStatus.OK);
        }
    }
}
