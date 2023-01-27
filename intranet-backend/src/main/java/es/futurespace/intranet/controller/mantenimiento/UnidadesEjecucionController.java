package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
import es.futurespace.intranet.utils.HeaderUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.sql.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;

/**
 * Controller para gestionar las unidades de ejecucion
 */
@RestController
@RequestMapping(ApiConstants.API_PATH)
@CrossOrigin
public class UnidadesEjecucionController {

    private static final Logger log = FsLogManager.getLogger(UnidadesEjecucionController.class);

    private final UnidadesEjecucionService unidadesEjecucionService;

    @Autowired
    public UnidadesEjecucionController(UnidadesEjecucionService unidadesEjecucionService) {
        this.unidadesEjecucionService = unidadesEjecucionService;
    }


    /**
     * POST  /unidadesEjecucion
     * Método que crea una nueva unidad de ejecucion
     *
     * @param unidadEjecucion Unidad de Ejecucion a crear
     * @return ResponseEntity con status 201 (Created) y body de la nueva unidad de ejecucion
     * ResponseEntity con status 400 (Bad Request) si la unidad de ejecucion ya existe
     * ResponseEntity con status 500 (Internal Server Error) si la unidad de ejecucion no se pudo crear
     */
    @PostMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_CREARUNIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtUnidadesEjecucion> createUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer idEmpleadoCia = SecurityUtils.getCurrentUserUidCia();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_CREATE_UNIDADEJECUCION, userLoggedIn, RequestMethod.POST);
        try {
            unidadEjecucion.setIdCiaUsuarioAlta(idEmpleadoCia);
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.createUnidadEjecucion(unidadEjecucion, userLoggedIn);
            return ResponseEntity.created(new URI("/api/unidadesEjecucion/" + retrievedUnidadEjecucion.getIdUnidadEjecucion()))
                    .headers(HeaderUtil.createEntityCreationAlert(CtUnidadesEjecucion.class.getName(),
                            retrievedUnidadEjecucion.getIdUnidadEjecucion().toString())).body(retrievedUnidadEjecucion);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtUnidadesEjecucion.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * método que devuelve la lista con todas las unidades de ejecucion
     **/
    @GetMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_OBTENERLISTAUNIDADES_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CtUnidadesEjecucion>> getAll() throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;

        checkCurrentUserIsLogged(userLoggedIn);

        try {
            List<CtUnidadesEjecucion> unidades = unidadesEjecucionService.getAllUnits();
            return new ResponseEntity<>(unidades, httpStatus);

        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtUnidadesEjecucion.class);
        }
    }


    /**
     * PUT  /unidadesEjecucion
     * Método que actualiza la unidad de ejecucion que se pasa por parametro
     *
     * @param unidadEjecucion Unidad de Ejecucion a actualizar
     * @return ResponseEntity con status 200 (OK) y body de la unidad de ejecucion actualizada
     * ResponseEntity con status 400 (Bad Request) si la unidad de ejecucion no era valida
     * ResponseEntity con status 500 (Internal Server Error) si la unidad de ejecucion no se pudo actualizar
     */
    @PutMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_ACTUALIZARUNIDAD_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtUnidadesEjecucion> updateUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion) throws IntranetException {
        String trid = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_UPDATE_UNIDADEJECUCION, trid, RequestMethod.PUT);
        try {
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.updateUnidadEjecucion(unidadEjecucion, trid);

            return ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(CtUnidadesEjecucion.class.getName(), unidadEjecucion.getIdUnidadEjecucion()
                            .toString())).body(retrievedUnidadEjecucion);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtUnidadesEjecucion.class);
        } finally {
            log.info(FINALLY_RESPONSE, trid, httpStatus);
        }
    }


    /**
     * GET  /unidadesEjecucion
     * Método que devuelve las unidades de ejecucion activas o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por unidades activas (true) o todas (false)
     * @return ResponseEntity con status 200 (OK) y body con unidadEjecucion activas/todas
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @GetMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_OBTENERUNIDADES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UnidadesEjecucionDTO>> searchUnidadesActivas(boolean filtroActivo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_GET_UNIDADEJECUCION, userLoggedIn, RequestMethod.GET);
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList;
        try {
            if (filtroActivo) {
                List<CtUnidadesEjecucion> unidadesEjecucion =
                        unidadesEjecucionService.getUnidadesEjecucionActivasList(userLoggedIn);
                unidadesEjecucionDTOList = unidadesEjecucionService.setEmpleados(unidadesEjecucion, userLoggedIn);
                httpStatus = HttpStatus.OK;

                return new ResponseEntity<>(unidadesEjecucionDTOList, httpStatus);
            } else {
                List<CtUnidadesEjecucion> unidadesEjecucionList =
                        unidadesEjecucionService.getAllUnidadesEjecucionNoPage(userLoggedIn);
                unidadesEjecucionDTOList = unidadesEjecucionService.setEmpleados(unidadesEjecucionList, userLoggedIn);
                httpStatus = HttpStatus.OK;
                return new ResponseEntity<>(unidadesEjecucionDTOList, httpStatus);
            }
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtUnidadesEjecucion.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * DELETE  /unidadesEjecucion/:id
     * Metodo que borra de manera logica la unidad de ejecucion a partir de su id
     *
     * @param id de la unidad de ejecucion a borrar
     * @return ResponseEntity con status 200 (OK)
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @DeleteMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_BORRARUNIDADESID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteUnidadEjecucion(@PathVariable Integer id) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.NOT_IMPLEMENTED;
        log.info(LogConstants.LOG_DELETE_UNIDADEJECUCIONID, userLoggedIn, RequestMethod.DELETE, id);
        try {
            CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionService.deleteUnidadEjecucion(id, userLoggedIn);
            httpStatus = HttpStatus.OK;
            return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(CtUnidadesEjecucion.class.getName(), unidadEjecucion.toString())).build();
        } catch (IntranetException e) {
            log.debug(e);
            throw e;
        } catch (Exception e) {
            log.debug(e);
            throw new IntranetException(Void.class);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }

    /**
     * PUT  /unidadesEjecucion/activas/rangoFechas
     * Método que vuelve a dar de alta una unidad de ejecucion
     *
     * @return ResponseEntity con status 200 (OK) y body con unidades de ejecución del período
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */
    @PutMapping(value = ApiConstants.UNIDADESEJECUCIONCONTROLLER_ALTA_COMPROMISO_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtUnidadesEjecucion> altaUnidadEjecucion(@RequestBody CtUnidadesEjecucion unidadEjecucion) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        HttpStatus httpStatus = HttpStatus.OK;
        log.info(LogConstants.LOG_ALTA_UNIDADEJECUCION, userLoggedIn, RequestMethod.PUT);
        try {
            checkCurrentUserIsLogged(userLoggedIn);
            CtUnidadesEjecucion retrievedUnidadEjecucion = unidadesEjecucionService.altaUnidadEjecucion(unidadEjecucion, userLoggedIn);
            return ResponseEntity.ok().headers(HeaderUtil.createEntityUpdateAlert(CtUnidadesEjecucion.class.getName(), unidadEjecucion.getIdUnidadEjecucion().toString())).body(retrievedUnidadEjecucion);
        } catch (IntranetException e) {
            log.info(e);
            throw e;
        } catch (Exception e) {
            log.info(e);
            throw new IntranetException(CtUnidadesEjecucion.class, unidadEjecucion);
        } finally {
            log.info(FINALLY_RESPONSE, userLoggedIn, httpStatus);
        }
    }


    private void checkCurrentUserIsLogged(String userLoggedIn) throws IntranetException {
        if (userLoggedIn == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }
    }

}