package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.ValoresService;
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
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.FINALLY_RESPONSE;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_INFO;

/**
 * Controller para gestionar los Valores
 */
@Controller
@RequestMapping(ApiConstants.API_PATH)
public class ValoresController {

    Integer valoresTipo = 001;

    private static final Logger log = LogManager.getLogger(ValoresController.class);
    private static final String URI_BASE = "/api/valores/";


    private final ValoresService valoresService;

    @Autowired
    public ValoresController(ValoresService valoresService) {
        this.valoresService = valoresService;
    }


    /**
     * POST /valores
     * Método que crea un nuevo valor
     *
     * @param valores Parametro con toda la informacion necesaria para crear el valor
     * @return guarda un valor en base de datos
     */
    @PostMapping(value = ApiConstants.VALORESCONTROLLER_CREARVALORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> createValores(@RequestBody CtValores valores) {
        HttpStatus httpStatus = HttpStatus.OK;
        try {
            log.info(LogConstants.LOG_CREATE_VALORES, SecurityUtils.getCurrentUserLogin(), RequestMethod.POST);

            CtValores valoresNew = new CtValores();

            /* Check current user */
            Integer idCiaUsuarioAlta = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioAlta == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for Valores new */
            valoresNew.setDescripcion(valores.getDescripcion());
            valoresNew.setClave(valores.getClave());
            valoresNew.setTipo(valores.getTipo());
            valoresNew.setValor(valores.getValor());
            valoresNew.setIdCiaUsuarioAlta(idCiaUsuarioAlta);

            /* Creating new Valores */
            valoresService.createValores(valoresNew);

            /* Getting Valores */
            CtValores valoresCreated = valoresService.findValoresByDescripcion(valores.getDescripcion());

            return ResponseEntity.created(new URI(URI_BASE + valoresCreated.getIdValor()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.VALORES_ENTITY_NAME,
                            valoresCreated.getIdValor().toString()))
                    .body(valoresCreated);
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
     * GET  /compromiso : Devuelve todos los estados
     * Metodo que devuelve los valores activos o totales en funcion del parametro de entrada
     *
     * @param filtroActivo Boolean indicativo de si se filtra por compromisos activos (true) o todos (false)
     * @return una lista con todas los valores de la tabla CM_VALORES
     */
    @GetMapping(value = ApiConstants.VALORESCONTROLLER_OBTENERVALORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<List<CtValores>> getAllValores(@RequestParam boolean filtroActivo) {
        try {
            log.info(LogConstants.LOG_GET_ALLVALORES, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            List<CtValores> valoresList = (filtroActivo) ?
                    valoresService.getValoresFiltereActive() :
                    valoresService.getAllValores();


            return ResponseEntity.ok()
                    .headers(HeaderUtil.createAlert(
                            Constants.VALORES_ENTITY_NAME))
                    .body(valoresList);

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
     * DELETE  /valores/:id
     * Metodo que borra de manera logica el valor a partir de su id
     *
     * @param idValores id del valor a borrar de manera logica
     * @return un valor entero con la cantidad de filas actualizadas (0 es un no borrado, y 1 un borrado)
     */
    @DeleteMapping(value = ApiConstants.VALORESCONTROLLER_BORRARVALORESID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    //@PreAuthorize("hasAnyRole('"+ AuthoritiesConstants.ADMIN + ","+ AuthoritiesConstants.ADMINIQA+"')")
    public ResponseEntity<CtValores> deleteValores(@PathVariable Integer idValores) {

        try {
            log.info(LogConstants.LOG_DELETE_VALORES, SecurityUtils.getCurrentUserLogin(), RequestMethod.DELETE);

            /* Check current user */
            Integer idCiaUsuarioBaja = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioBaja == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for Valores */
            CtValores valoresAux = valoresService.findValoresByIdValores(idValores);

            /* Updating Valores in the database */
            valoresService.bajaValores(valoresAux);

            CtValores valoresDischarged = valoresService.findValoresByIdValores(idValores);

            return ResponseEntity.created(new URI(URI_BASE + valoresDischarged.getIdValor()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.VALORES_ENTITY_NAME,
                            valoresDischarged.getIdValor().toString()))
                    .body(valoresDischarged);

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
     * PUT  /valores
     * Metodo que actualiza el valor pasado por parametro
     *
     * @param valores el valor a actualizar
     * @return ResponseEntity con status 200 (OK) y body del valor actualizado
     * ResponseEntity con status 400 (Bad Request) si el valor no es valido
     * ResponseEntity con status 500 (Internal Server Error) si el valor no se pudo actualizar
     */
    @PutMapping(value = ApiConstants.VALORESCONTROLLER_ACTUALIZARVALORES_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> updateValores(@RequestBody CtValores valores) {
        try {
            log.info(LogConstants.LOG_UPDATE_VALORES, SecurityUtils.getCurrentUserLogin(), RequestMethod.PUT);

            /* Check current user */
            Integer idCiaUsuarioModi = SecurityUtils.getCurrentUserUidCia();
            if (idCiaUsuarioModi == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Set params for ValoresNew */
            CtValores valoresNew = new CtValores();
            valoresNew.setIdValor(valores.getIdValor());
            valoresNew.setDescripcion(valores.getDescripcion());
            valoresNew.setValor(valores.getValor());
            valoresNew.setTipo(valores.getTipo());
            valoresNew.setClave(valores.getClave());
            valoresNew.setIdCiaUsuarioModi(idCiaUsuarioModi);



            /* Updating Valores in the database */
            valoresService.updateValores(valoresNew);

            /* Getting Valores */
            CtValores valoresUpdated = valoresService.findValoresByIdValores(valores.getIdValor());

            return ResponseEntity.created(new URI(URI_BASE + valoresUpdated.getIdValor()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.VALORES_ENTITY_NAME,
                            valoresUpdated.getIdValor().toString()))
                    .body(valoresUpdated);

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
     * GET  /valores/:id
     * Metodo que devuelve un valor a partir del id
     *
     * @param idValores id  del valor
     * @return ResponseEntity con status 200 (OK) y body con el valor
     * ResponseEntity con status 400 (Bad Request)
     * ResponseEntity con status 500 (Internal Server Error)
     */

    @GetMapping(value = ApiConstants.VALORESCONTROLLER_OBTENERVALORESID_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CtValores> getValores(@PathVariable Integer idValores) {
        try {
            log.info(LogConstants.LOG_GET_VALORES, SecurityUtils.getCurrentUserLogin(), RequestMethod.GET);

            /* Check current user */
            String userLogin = SecurityUtils.getCurrentUserLogin();
            if (userLogin == null) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            /* Getting Valores */
            CtValores valoresFind = valoresService.findValoresByIdValores(idValores);

            return ResponseEntity.created(new URI(URI_BASE + valoresFind.getIdValor()))
                    .headers(HeaderUtil.createEntityCreationAlert(
                            Constants.VALORES_ENTITY_NAME,
                            valoresFind.getIdValor().toString()))
                    .body(valoresFind);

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



